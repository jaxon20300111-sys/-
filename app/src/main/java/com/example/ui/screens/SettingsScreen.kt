package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.QuranCatalog
import com.example.data.SukoonPreferences
import com.example.data.SukoonStrings
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PureHighlight
import com.example.ui.theme.SerenityError
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmBeige

private val DefaultDurations = listOf(5, 10, 15, 30, 45, 60, 90)

@Composable
fun SettingsScreen(
    prefs: SukoonPreferences,
    strings: SukoonStrings,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetDefaultDuration: (Int) -> Unit,
    onSetDefaultReciter: (String) -> Unit,
    onSetAutoPlay: (Boolean) -> Unit,
    onSetAutoStop: (Boolean) -> Unit,
    onSetMuteAmbient: (Boolean) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSetQuranVolume: (Float) -> Unit,
    onSetAmbientVolume: (Float) -> Unit,
    onResetPreferences: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isArabic = prefs.language == AppLanguage.ARABIC
    var showResetDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onSetNotifications(granted)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = strings.settingsTitle,
                        fontFamily = AmiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 31.sp,
                        color = SoftIvory,
                    )
                    Text(
                        text = strings.settingsSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmBeige.copy(alpha = 0.82f),
                    )
                }
            }

            // Grouped Liquid Glass panel: Language & Appearance
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(28.dp),
                    cornerRadius = 28.dp,
                    elevation = 16.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SettingsSectionHeader(Icons.Rounded.Language, strings.languageLabel)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LiquidOptionPill(
                                label = "العربية",
                                selected = prefs.language == AppLanguage.ARABIC,
                                onClick = { onSetLanguage(AppLanguage.ARABIC) },
                                modifier = Modifier.weight(1f).testTag("lang_arabic"),
                            )
                            LiquidOptionPill(
                                label = "English",
                                selected = prefs.language == AppLanguage.ENGLISH,
                                onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                                modifier = Modifier.weight(1f).testTag("lang_english"),
                            )
                        }

                        GlassHairlineDivider()

                        SettingsSectionHeader(Icons.Rounded.Palette, strings.appearanceLabel)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LiquidOptionPill(
                                label = strings.darkMode,
                                selected = prefs.darkTheme,
                                onClick = { onSetDarkTheme(true) },
                                modifier = Modifier.weight(1f).testTag("theme_dark"),
                            )
                            LiquidOptionPill(
                                label = strings.lightMode,
                                selected = !prefs.darkTheme,
                                onClick = { onSetDarkTheme(false) },
                                modifier = Modifier.weight(1f).testTag("theme_light"),
                            )
                        }
                    }
                }
            }

            // Grouped Liquid Glass panel: Timer defaults
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(28.dp),
                    cornerRadius = 28.dp,
                    elevation = 16.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SettingsSectionHeader(Icons.Rounded.Timer, strings.defaultDurationLabel)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DefaultDurations.forEach { min ->
                                LiquidOptionPill(
                                    label = "$min ${strings.minutesLabel}",
                                    selected = prefs.defaultDurationMinutes == min,
                                    onClick = { onSetDefaultDuration(min) },
                                    modifier = Modifier.testTag("default_duration_$min"),
                                )
                            }
                        }

                        GlassHairlineDivider()

                        SettingsToggleRow(
                            title = strings.autoPlayLabel,
                            subtitle = strings.autoPlayDesc,
                            checked = prefs.autoPlayQuranOnSessionStart,
                            onCheckedChange = onSetAutoPlay,
                            tag = "toggle_auto_play",
                        )

                        GlassHairlineDivider()

                        SettingsToggleRow(
                            title = strings.autoStopLabel,
                            subtitle = strings.autoStopDesc,
                            checked = prefs.autoStopQuranOnTimerFinish,
                            onCheckedChange = onSetAutoStop,
                            tag = "toggle_auto_stop",
                        )
                    }
                }
            }

            // Grouped Liquid Glass panel: Audio & Reciters
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(28.dp),
                    cornerRadius = 28.dp,
                    elevation = 16.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SettingsSectionHeader(Icons.Rounded.GraphicEq, strings.defaultReciterLabel)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            QuranCatalog.reciters.forEach { reciter ->
                                LiquidOptionPill(
                                    label = if (isArabic) reciter.shortNameAr else reciter.shortNameEn,
                                    selected = prefs.selectedReciterId == reciter.id,
                                    onClick = { onSetDefaultReciter(reciter.id) },
                                    modifier = Modifier.testTag("default_reciter_${reciter.id}"),
                                )
                            }
                        }

                        GlassHairlineDivider()

                        SettingsToggleRow(
                            title = strings.muteAmbientWithQuranLabel,
                            subtitle = strings.muteAmbientWithQuranDesc,
                            checked = prefs.muteAmbientDuringQuran,
                            onCheckedChange = onSetMuteAmbient,
                            tag = "toggle_mute_ambient",
                        )

                        GlassHairlineDivider()

                        Column {
                            Text(
                                text = "${strings.quranVolumeLabel}: ${(prefs.quranVolume * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmBeige,
                            )
                            Slider(
                                value = prefs.quranVolume,
                                onValueChange = onSetQuranVolume,
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = SoftGold,
                                    activeTrackColor = ChampagneGold,
                                    inactiveTrackColor = PureHighlight.copy(alpha = 0.18f),
                                ),
                            )
                        }

                        Column {
                            Text(
                                text = "${strings.ambientVolumeLabel}: ${(prefs.ambientVolume * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmBeige,
                            )
                            Slider(
                                value = prefs.ambientVolume,
                                onValueChange = onSetAmbientVolume,
                                valueRange = 0f..0.75f,
                                colors = SliderDefaults.colors(
                                    thumbColor = SoftGold,
                                    activeTrackColor = ChampagneGold,
                                    inactiveTrackColor = PureHighlight.copy(alpha = 0.18f),
                                ),
                            )
                        }
                    }
                }
            }

            // Grouped Liquid Glass panel: Notifications & Verified Source
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(28.dp),
                    cornerRadius = 28.dp,
                    elevation = 16.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SettingsSectionHeader(Icons.Rounded.NotificationsNone, strings.notificationsLabel)
                        SettingsToggleRow(
                            title = strings.notificationsLabel,
                            subtitle = strings.notificationsDesc,
                            checked = prefs.timerNotificationsEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSetNotifications(enable)
                                }
                            },
                            tag = "toggle_notifications",
                        )

                        GlassHairlineDivider()

                        Text(
                            text = strings.audioSourceSection,
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftGold,
                        )
                        Text(
                            text = strings.audioSourceValue,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmBeige.copy(alpha = 0.80f),
                        )
                    }
                }
            }

            // Reset button
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    cornerRadius = 24.dp,
                    elevation = 10.dp,
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth().testTag("reset_preferences_button"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = SerenityError,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = strings.resetPreferences,
                            style = MaterialTheme.typography.titleSmall,
                            color = SerenityError,
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(104.dp)) }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = Color(0xEB0E151B),
            titleContentColor = SoftIvory,
            textContentColor = WarmBeige,
            title = { Text(strings.resetConfirmTitle) },
            text = { Text(strings.resetConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetPreferences()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SerenityError,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(strings.cancel, color = WarmBeige)
                }
            },
        )
    }
}

@Composable
private fun GlassHairlineDivider() {
    HorizontalDivider(
        thickness = 0.6.dp,
        color = PureHighlight.copy(alpha = 0.11f),
    )
}

@Composable
private fun SettingsSectionHeader(icon: ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = SoftGold)
    }
}

@Composable
private fun LiquidOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LiquidGlassSurface(
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(18.dp),
        cornerRadius = 18.dp,
        strong = selected,
        accentGlow = selected,
        elevation = if (selected) 10.dp else 4.dp,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (selected) SoftGold else SoftIvory.copy(alpha = 0.86f),
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = SoftIvory)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = WarmBeige.copy(alpha = 0.72f))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MidnightBlack,
                checkedTrackColor = ChampagneGold,
                uncheckedThumbColor = SoftIvory,
                uncheckedTrackColor = PureHighlight.copy(alpha = 0.14f),
                uncheckedBorderColor = PureHighlight.copy(alpha = 0.22f),
            ),
            modifier = Modifier.testTag(tag),
        )
    }
}
