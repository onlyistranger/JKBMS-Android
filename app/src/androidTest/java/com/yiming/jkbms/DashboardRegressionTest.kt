package com.yiming.jkbms

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DashboardRegressionTest {
    private val compose = createAndroidComposeRule<MainActivity>()
    private val resetPreferences = object : ExternalResource() {
        override fun before() {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            check(
                context.getSharedPreferences("jkbms_prefs", Context.MODE_PRIVATE).edit()
                    .clear()
                    .putBoolean("pref_split_screen_info_only", true)
                    .commit()
            )
        }
    }

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(resetPreferences).around(compose)

    @Test
    fun compactPreferenceKeepsFullscreenNavigationAfterRecreation() {
        compose.onNodeWithText("设置").assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("设置").assertIsDisplayed().performClick()
        compose.onNodeWithText("分屏信息").assertIsDisplayed()
    }

    @Test
    fun bmsChartSourcesSurviveRecreationAndPlaybackKeepsRecording() {
        compose.onNodeWithText("图表").performClick()
        compose.onNodeWithText("暂停录制").assertIsDisplayed()
        compose.onNodeWithText("图表 1 · 电压 (V) ▾").performClick()
        compose.onNodeWithText("电池功率 (W)").performClick()
        compose.onNodeWithText("图表 2 · 电流 (A) ▾").assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("图表 1 · 电池功率 (W) ▾").assertIsDisplayed()
        compose.onNodeWithText("图表 2 · 电流 (A) ▾").assertIsDisplayed()
        compose.onNodeWithText("回读全程").performClick()
        compose.onNodeWithText("暂停录制").assertIsDisplayed()
        compose.onNodeWithText("自动录制中；回读不影响采集").assertIsDisplayed()
    }

    @Test
    fun onlyBmsFeaturesRemainVisibleAndBleConnectionPageIsAvailable() {
        compose.onNodeWithText("信息").assertIsDisplayed()
        compose.onAllNodesWithText("MOCK", substring = true).assertCountEquals(0)
        compose.onAllNodesWithText("GPS测速", substring = true).assertCountEquals(0)
        compose.onAllNodesWithText("蓝牙屏幕", substring = true).assertCountEquals(0)

        compose.onNodeWithText("蓝牙").performClick()
        compose.onNodeWithText("扫描到的蓝牙设备").assertIsDisplayed()
        compose.onNodeWithText("连接并读取").assertIsDisplayed()

        compose.onNodeWithText("设置").performClick()
        compose.onNodeWithText("后台 BMS 采集").assertIsDisplayed()
        compose.onAllNodesWithText("首页 MOCK 按钮", substring = true).assertCountEquals(0)
        compose.onAllNodesWithText("GPS", substring = true).assertCountEquals(0)
    }
}
