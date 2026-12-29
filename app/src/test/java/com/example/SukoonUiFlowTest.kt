package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class SukoonUiFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `verify home timer controls focus session full player reciter profile and navigation tabs work`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(400L)

        // Home screen displays centerpiece timer, primary controls, and mini Quran player
        composeRule.onNodeWithTag("serenity_timer_ring").assertIsDisplayed()
        composeRule.onNodeWithTag("timer_start_pause_button").assertIsDisplayed()
        composeRule.onNodeWithTag("mini_audio_bar").performScrollTo().assertIsDisplayed()

        // Switch to stopwatch and back to countdown
        composeRule.onNodeWithTag("mode_stopwatch").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.onNodeWithTag("mode_countdown").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(300L)

        // Start, pause, and reset timer
        composeRule.onNodeWithTag("timer_start_pause_button").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(1200L)
        composeRule.onNodeWithTag("timer_start_pause_button").performClick()
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.onNodeWithTag("timer_reset_button").performClick()
        composeRule.mainClock.advanceTimeBy(250L)

        // Enter & exit Focus Session
        composeRule.onNodeWithTag("home_focus_button").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.onNodeWithTag("focus_exit_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(400L)

        // Expand Full Player, toggle playback speed & shuffle, then open Reciter Profile & close
        composeRule.onNodeWithTag("mini_audio_bar").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.onNodeWithTag("player_speed_125").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("player_shuffle_button").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("player_open_profile").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.onNodeWithTag("profile_favorite_reciter").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("profile_close_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(450L)

        // Visit Quran tab, switch to Reciters sub-tab, filter by Egypt, then search surah
        composeRule.onNodeWithTag("nav_quran").performClick()
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.onNodeWithTag("quran_subtab_1").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.onNodeWithTag("filter_region_egypt").performClick()
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.onNodeWithTag("reciter_card_minshawi").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_search_input").performTextInput("الكهف")
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.onNodeWithTag("surah_row_18").assertIsDisplayed()

        // Visit Environments tab & switch scene
        composeRule.onNodeWithTag("nav_environments").performClick()
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.onNodeWithTag("env_card_desert_night").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300L)

        // Visit Settings tab & toggle language
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.onNodeWithTag("lang_english").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.onNodeWithTag("lang_arabic").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
    }
}
