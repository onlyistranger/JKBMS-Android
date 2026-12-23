package com.yiming.jkbms

import com.yiming.jkbms.model.JkFrameAssembler
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class JkFrameAssemblerTest {
    @Test
    fun reassemblesTwentyByteNotifications() {
        val assembler = JkFrameAssembler()
        val frame = validFrame(0x02)
        var output = emptyList<ByteArray>()
        frame.asList().chunked(20).forEach { chunk ->
            output = assembler.append(chunk.toByteArray())
        }

        assertEquals(1, output.size)
        assertArrayEquals(frame, output.single())
    }

    @Test
    fun keepsAnIncompleteHeaderAcrossCallbacks() {
        val assembler = JkFrameAssembler()
        val frame = validFrame(0x03)

        assertEquals(0, assembler.append(byteArrayOf(0x12, 0x55)).size)
        assertEquals(0, assembler.append(byteArrayOf(0xAA.toByte(), 0xEB.toByte())).size)
        val output = assembler.append(byteArrayOf(0x90.toByte()) + frame.copyOfRange(4, frame.size))

        assertEquals(1, output.size)
        assertArrayEquals(frame, output.single())
    }

    @Test
    fun skipsNoiseAndReturnsAllFramesFromAStickyCallback() {
        val assembler = JkFrameAssembler()
        val first = validFrame(0x02)
        val second = validFrame(0x03)
        val sticky = byteArrayOf(0x01, 0x02, 0x03) + first + byteArrayOf(0x44) + second

        val output = assembler.append(sticky)

        assertEquals(2, output.size)
        assertArrayEquals(first, output[0])
        assertArrayEquals(second, output[1])
    }

    @Test
    fun retainsAHeaderPrefixAfterACompleteFrame() {
        val assembler = JkFrameAssembler()
        val first = validFrame(0x02)
        val second = validFrame(0x03)

        assertEquals(1, assembler.append(first + byteArrayOf(0x55, 0xAA.toByte()), ::validCrc).size)
        val output = assembler.append(byteArrayOf(0xEB.toByte(), 0x90.toByte()) + second.copyOfRange(4, second.size))

        assertEquals(1, output.size)
        assertArrayEquals(second, output.single())
    }

    @Test
    fun resynchronizesAfterAFrameWithAMissingFragment() {
        val assembler = JkFrameAssembler()
        val lost = validFrame(0x02)
        val expected = validFrame(0x03)

        val output = assembler.append(
            lost.copyOfRange(0, 280) + expected,
            ::validCrc
        )

        assertEquals(1, output.size)
        assertArrayEquals(expected, output.single())
    }

    private fun validFrame(type: Int): ByteArray {
        return ByteArray(300).also {
            it[0] = 0x55
            it[1] = 0xAA.toByte()
            it[2] = 0xEB.toByte()
            it[3] = 0x90.toByte()
            it[4] = type.toByte()
            for (index in 0 until 299) {
                it[299] = ((it[299].toInt() and 0xFF) + (it[index].toInt() and 0xFF)).toByte()
            }
        }
    }

    private fun validCrc(frame: ByteArray): Boolean {
        var sum = 0
        for (index in 0 until 299) sum = (sum + (frame[index].toInt() and 0xFF)) and 0xFF
        return frame[299].toInt() and 0xFF == sum
    }
}
