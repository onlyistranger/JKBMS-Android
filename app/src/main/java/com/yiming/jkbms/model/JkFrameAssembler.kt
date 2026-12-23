package com.yiming.jkbms.model

/**
 * Reassembles fixed-length JK notification frames from arbitrary BLE chunks.
 *
 * A notification can contain a partial frame, multiple frames, or bytes left
 * over from a previous callback. The assembler resynchronizes on the protocol
 * header and keeps a possible header prefix when a callback ends mid-header.
 */
class JkFrameAssembler(
    private val frameLength: Int = DEFAULT_FRAME_LENGTH,
    header: ByteArray = DEFAULT_HEADER
) {
    private val header = header.copyOf()
    private val buffer = ArrayList<Byte>()

    init {
        require(frameLength >= this.header.size) { "frameLength must include the header" }
    }

    fun clear() {
        buffer.clear()
    }

    fun append(
        chunk: ByteArray,
        isValidFrame: (ByteArray) -> Boolean = { true }
    ): List<ByteArray> {
        if (chunk.isEmpty()) return emptyList()
        chunk.forEach(buffer::add)

        val frames = ArrayList<ByteArray>()
        while (true) {
            val start = findHeader()
            if (start < 0) {
                retainHeaderPrefix()
                break
            }
            if (start > 0) buffer.subList(0, start).clear()
            if (buffer.size < frameLength) break

            val candidate = buffer.subList(0, frameLength).toByteArray()
            if (!isValidFrame(candidate)) {
                /*
                 * A lost notification can shift the next valid frame into the
                 * tail of a bad candidate. Drop one byte and search again
                 * instead of discarding the entire candidate.
                 */
                buffer.removeAt(0)
                continue
            }
            frames += candidate
            buffer.subList(0, frameLength).clear()
        }
        return frames
    }

    private fun findHeader(): Int {
        if (buffer.size < header.size) return -1
        val lastStart = buffer.size - header.size
        for (start in 0..lastStart) {
            var matches = true
            for (index in header.indices) {
                if (buffer[start + index] != header[index]) {
                    matches = false
                    break
                }
            }
            if (matches) return start
        }
        return -1
    }

    private fun retainHeaderPrefix() {
        val keep = longestHeaderPrefixSuffix()
        if (buffer.size > keep) {
            buffer.subList(0, buffer.size - keep).clear()
        }
    }

    private fun longestHeaderPrefixSuffix(): Int {
        val maxLength = minOf(header.size - 1, buffer.size)
        for (length in maxLength downTo 1) {
            val start = buffer.size - length
            var matches = true
            for (index in 0 until length) {
                if (buffer[start + index] != header[index]) {
                    matches = false
                    break
                }
            }
            if (matches) return length
        }
        return 0
    }

    companion object {
        private const val DEFAULT_FRAME_LENGTH = 300
        private val DEFAULT_HEADER = byteArrayOf(
            0x55.toByte(), 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte()
        )
    }
}
