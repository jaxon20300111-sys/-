package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranPlaybackState
import com.example.data.AppLanguage
import com.example.data.EnvironmentScene
import com.example.data.SukoonPreferences
import com.example.data.SukoonStrings
import com.example.data.TimerMode
import com.example.timer.TimerState
import com.example.timer.formatCountdownParts
import com.example.timer.formatTimerParts
import com.example.ui.components.AmbientBackground
import com.example.ui.components.LiquidGlassOrb
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MiniAudioBar
import com.example.ui.components.SerenityTimerRing
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmBeige

@Composable
fun FocusSessionScreen(
    scene: EnvironmentScene,
    prefs: SukoonPreferences,
    strings: SukoonStrings,
    timerState: TimerState,
    playback: QuranPlaybackState,
    onExit: () -> Unit,
    onStartOrPause: () -> Unit,
    onReset: () -> Unit,
    onExpandPlayer: () -> Unit,
    onToggleQuranPlay: () -> Unit,
) {
    BackHandler(onBack = onExit)
    val isArabic = prefs.language == AppLanguage.ARABIC
    val (hh, mm, ss) = if (timerState.mode == TimerMode.COUNTDOWN) {
        formatCountdownParts(timerState.displayTimeMs)
    } else {
        formatTimerParts(timerState.displayTimeMs)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientBackground(
            scene = scene,
            effectsEnabled = prefs.ambientEffectsEnabled,
            extraScrimAlpha = 0.06f,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiquidGlassOrb(
                    icon = Icons.Rounded.Close,
                    contentDescription = strings.exitFocus,
                    onClick = onExit,
                    modifier = Modifier.testTag("focus_exit_button"),
                )
                LiquidGlassSurface(
                    shape = RoundedCornerShape(20.dp),
                    cornerRadius = 20.dp,
                    elevation = 8.dp,
                ) {
                    Text(
                        text = if (isArabic) scene.titleAr else scene.titleEn,
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftIvory.copy(alpha = 0.90f),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
                Spacer(modifier = Modifier.size(48.dp))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = strings.brandArabic,
                    fontFamily = AmiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    color = SoftIvory.copy(alpha = 0.94f),
                )
                Spacer(modifier = Modifier.height(22.dp))

                SerenityTimerRing(
                    hours = hh,
                    minutes = mm,
                    seconds = ss,
                    progress = timerState.progress,
                    isRunning = timerState.isRunning,
                    isCountdown = timerState.mode == TimerMode.COUNTDOWN,
                    statusLabel = if (timerState.isRunning) strings.sessionActiveLabel else strings.focusMode,
                    ringSize = 304.dp,
                )

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    LiquidGlassOrb(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = strings.reset,
                        onClick = onReset,
                        modifier = Modifier.testTag("focus_reset_button"),
                    )

                    LiquidGlassPrimaryButton(
                        label = if (timerState.isRunning) strings.pause else strings.start,
                        icon = if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        onClick = onStartOrPause,
                        modifier = Modifier
                            .widthIn(min = 160.dp)
                            .testTag("focus_start_pause_button"),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmBeige.copy(alpha = 0.70f),
                    textAlign = TextAlign.Center,
                )
            }

            MiniAudioBar(
                playback = playback,
                language = prefs.language,
                strings = strings,
                onExpand = onExpandPlayer,
                onTogglePlay = onToggleQuranPlay,
            )
        }
    }
}
