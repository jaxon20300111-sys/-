package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranPlaybackState
import com.example.data.AppLanguage
import com.example.data.SukoonEnvironments
import com.example.data.SukoonPreferences
import com.example.data.SukoonStrings
import com.example.data.TimerMode
import com.example.timer.TimerState
import com.example.timer.formatCountdownParts
import com.example.timer.formatTimerParts
import com.example.ui.components.LiquidGlassOrb
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MiniAudioBar
import com.example.ui.components.SerenityTimerRing
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmBeige
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PresetMinutes = listOf(5, 10, 15, 30, 45, 60, 90)

@Composable
fun HomeScreen(
    prefs: SukoonPreferences,
    strings: SukoonStrings,
    timerState: TimerState,
    playback: QuranPlaybackState,
    showCustomDurationDialog: Boolean,
    onSetMode: (TimerMode) -> Unit,
    onSelectPreset: (Int) -> Unit,
    onShowCustomDuration: () -> Unit,
    onDismissCustomDuration: () -> Unit,
    onStartOrPause: () -> Unit,
    onReset: () -> Unit,
    onOpenFocusSession: () -> Unit,
    onOpenEnvironments: () -> Unit,
    onOpenSettings: () -> Unit,
    onExpandPlayer: () -> Unit,
    onToggleQuranPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val isArabic = prefs.language == AppLanguage.ARABIC
    val activeScene = remember(prefs.selectedEnvironmentId) {
        SukoonEnvironments.byId(prefs.selectedEnvironmentId)
    }
    val (hh, mm, ss) = if (timerState.mode == TimerMode.COUNTDOWN) {
        formatCountdownParts(timerState.displayTimeMs)
    } else {
        formatTimerParts(timerState.displayTimeMs)
    }

    val statusLabel = when {
        timerState.isFinished -> strings.timerFinishedTitle
        timerState.isRunning -> strings.sessionActiveLabel
        timerState.isPaused -> strings.pause
        timerState.mode == TimerMode.STOPWATCH -> strings.modeStopwatch
        else -> strings.modeCountdown
    }

    val etaLabel = remember(timerState.isRunning, timerState.displayTimeMs / 30_000L, timerState.mode, strings.finishesAtPrefix) {
        if (timerState.isRunning && timerState.mode == TimerMode.COUNTDOWN && timerState.displayTimeMs > 0L) {
            val finishTime = Date(System.currentTimeMillis() + timerState.displayTimeMs)
            val formatted = SimpleDateFormat("HH:mm", Locale.US).format(finishTime)
            "${strings.finishesAtPrefix} $formatted"
        } else {
            ""
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val isCompactHeight = maxHeight < 700.dp
        val ringDiameter = if (isCompactHeight) 236.dp else 284.dp
        val sectionGap = if (isCompactHeight) 12.dp else 18.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(if (isCompactHeight) 6.dp else 10.dp))

            // Symmetrical floating Liquid Glass top header
            Box(modifier = Modifier.fillMaxWidth()) {
                LiquidGlassOrb(
                    icon = Icons.Outlined.Landscape,
                    contentDescription = strings.navEnvironments,
                    onClick = onOpenEnvironments,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .testTag("home_environments_button"),
                )

                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = strings.brandArabic,
                        fontFamily = AmiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 33.sp,
                        color = SoftIvory,
                        lineHeight = 36.sp,
                    )
                    Text(
                        text = strings.brandEnglish,
                        fontFamily = PlusJakartaFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 9.5.sp,
                        letterSpacing = 4.5.sp,
                        color = SoftGold.copy(alpha = 0.88f),
                    )
                }

                LiquidGlassOrb(
                    icon = Icons.Rounded.Fullscreen,
                    contentDescription = strings.focusMode,
                    onClick = onOpenFocusSession,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("home_focus_button"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.peacefulGreeting(),
                style = MaterialTheme.typography.bodyMedium,
                color = WarmBeige.copy(alpha = 0.90f),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Floating Liquid Glass scene indicator capsule
            LiquidGlassSurface(
                shape = RoundedCornerShape(20.dp),
                cornerRadius = 20.dp,
                elevation = 8.dp,
                onClick = onOpenEnvironments,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Landscape,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (isArabic) activeScene.titleAr else activeScene.titleEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftIvory.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(sectionGap))

            // Liquid Glass segmented mode switcher
            TimerModePill(
                mode = timerState.mode,
                strings = strings,
                onSelectMode = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSetMode(it)
                },
            )

            Spacer(modifier = Modifier.height(sectionGap))

            // Centerpiece: Floating Liquid Glass circular timer lens vessel
            SerenityTimerRing(
                hours = hh,
                minutes = mm,
                seconds = ss,
                progress = timerState.progress,
                isRunning = timerState.isRunning,
                isCountdown = timerState.mode == TimerMode.COUNTDOWN,
                statusLabel = statusLabel,
                etaLabel = etaLabel,
                ringSize = ringDiameter,
                modifier = Modifier.testTag("serenity_timer_ring"),
            )

            Spacer(modifier = Modifier.height(sectionGap))

            // Sculpted Liquid Glass transport controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                LiquidGlassOrb(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = strings.reset,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onReset()
                    },
                    modifier = Modifier.testTag("timer_reset_button"),
                )

                LiquidGlassPrimaryButton(
                    label = when {
                        timerState.isRunning -> strings.pause
                        timerState.isPaused -> strings.resume
                        else -> strings.start
                    },
                    icon = if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onStartOrPause()
                    },
                    modifier = Modifier
                        .widthIn(min = 160.dp)
                        .testTag("timer_start_pause_button"),
                )

                LiquidGlassOrb(
                    icon = Icons.Rounded.Tune,
                    contentDescription = strings.customDuration,
                    onClick = onShowCustomDuration,
                    modifier = Modifier.testTag("timer_custom_button"),
                )
            }

            Spacer(modifier = Modifier.height(sectionGap))

            // Liquid Glass preset duration pills
            AnimatedVisibility(
                visible = timerState.mode == TimerMode.COUNTDOWN,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                val activeMinutes = (timerState.targetDurationMs / 60_000L).toInt()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PresetMinutes.forEach { minutes ->
                        val selected = activeMinutes == minutes
                        LiquidGlassSurface(
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("preset_$minutes"),
                            shape = RoundedCornerShape(24.dp),
                            cornerRadius = 24.dp,
                            strong = selected,
                            accentGlow = selected,
                            elevation = if (selected) 12.dp else 6.dp,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPreset(minutes)
                            },
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp).height(48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "$minutes ${strings.minutesLabel}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    ),
                                    color = if (selected) SoftGold else SoftIvory.copy(alpha = 0.88f),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(sectionGap))

            // Floating Liquid Glass compact Quran audio card
            MiniAudioBar(
                playback = playback,
                language = prefs.language,
                strings = strings,
                onExpand = onExpandPlayer,
                onTogglePlay = onToggleQuranPlay,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = WarmBeige.copy(alpha = 0.62f),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(18.dp))
        }
    }

    if (showCustomDurationDialog) {
        CustomDurationDialog(
            initialMinutes = (timerState.targetDurationMs / 60_000L).toInt().coerceIn(1, 180),
            strings = strings,
            onDismiss = onDismissCustomDuration,
            onConfirm = { minutes ->
                onSelectPreset(minutes)
                onDismissCustomDuration()
            },
        )
    }
}

@Composable
private fun TimerModePill(
    mode: TimerMode,
    strings: SukoonStrings,
    onSelectMode: (TimerMode) -> Unit,
) {
    val glass = LocalLiquidGlass.current
    LiquidGlassSurface(
        shape = RoundedCornerShape(28.dp),
        cornerRadius = 28.dp,
        elevation = 10.dp,
        modifier = Modifier.height(50.dp),
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(
                TimerMode.COUNTDOWN to strings.modeCountdown,
                TimerMode.STOPWATCH to strings.modeStopwatch,
            ).forEach { (itemMode, label) ->
                val active = mode == itemMode
                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            if (active) {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        glass.accent.copy(alpha = 0.30f),
                                        glass.accentSecondary.copy(alpha = 0.16f),
                                    ),
                                )
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            },
                        )
                        .clickable(role = Role.Tab) { onSelectMode(itemMode) }
                        .padding(horizontal = 22.dp)
                        .testTag("mode_${itemMode.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (active) SoftGold else WarmBeige.copy(alpha = 0.78f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomDurationDialog(
    initialMinutes: Int,
    strings: SukoonStrings,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var value by remember { mutableFloatStateOf(initialMinutes.toFloat()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xEB0E151B),
        titleContentColor = SoftIvory,
        textContentColor = WarmBeige,
        title = { Text(strings.customDuration, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${value.toInt()} ${strings.minutesLabel}",
                    fontFamily = PlusJakartaFamily,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraLight,
                    color = SoftGold,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Slider(
                    value = value,
                    onValueChange = { value = it },
                    valueRange = 1f..180f,
                    colors = SliderDefaults.colors(
                        thumbColor = SoftGold,
                        activeTrackColor = ChampagneGold,
                        inactiveTrackColor = SoftIvory.copy(alpha = 0.2f),
                    ),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(value.toInt().coerceIn(1, 180)) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = MidnightBlack,
                ),
            ) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = WarmBeige)
            }
        },
    )
}
