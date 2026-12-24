package com.yiming.jkbms.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.yiming.jkbms.model.BleDeviceUi
import com.yiming.jkbms.model.BottomTab
import com.yiming.jkbms.model.ChartMetricSource
import com.yiming.jkbms.model.GaugeMetricSource
import com.yiming.jkbms.model.ParsedMetrics
import com.yiming.jkbms.model.ThemeMode
import com.yiming.jkbms.model.TrendSample

class MainViewModel : ViewModel() {
    var passwordInput by mutableStateOf("")
    var statusText by mutableStateOf("待机")
    var scanButtonText by mutableStateOf("开始扫描")
    var devicesUi by mutableStateOf(listOf<BleDeviceUi>())
    var selectedAddress by mutableStateOf<String?>(null)
    var selectedTab by mutableStateOf(BottomTab.INFO)
    var latestMetrics by mutableStateOf<ParsedMetrics?>(null)
    var useAppFont by mutableStateOf(true)
    var themeMode by mutableStateOf(ThemeMode.DARK)
    var splitScreenInfoOnly by mutableStateOf(false)
    var backgroundCollectionEnabled by mutableStateOf(false)
    var gaugeEnabled by mutableStateOf(false)
    var gaugeSource by mutableStateOf(GaugeMetricSource.POWER)
    var gaugeCurrentMax by mutableStateOf(60f)
    var gaugePowerMax by mutableStateOf(3000f)
    var gaugeVoltageMax by mutableStateOf(86f)
    var bleConnected by mutableStateOf(false)
    var bleSignalRssi by mutableStateOf<Int?>(null)
    var bleActivityFlash by mutableStateOf(false)
    var chartRecording by mutableStateOf(true)
    var chartPlayback by mutableStateOf(false)
    var chartSource by mutableStateOf(ChartMetricSource.VOLTAGE)
    var secondChartSource by mutableStateOf(ChartMetricSource.CURRENT)
    var secondChartEnabled by mutableStateOf(true)
    var chartSamples by mutableStateOf(listOf<TrendSample>())
}
