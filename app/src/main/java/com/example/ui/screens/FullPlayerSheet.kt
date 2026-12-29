package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.QuranPlaybackState
import com.example.data.AppLanguage
import com.example.data.EnvironmentScene
import com.example.data.RepeatMode as SukoonRepeatMode
import com.example.data.SukoonPreferences
import com.example.data.SukoonStrings
import com.example.timer.formatAudioTime
import com.example.ui.components.AmbientBackground
import com.example.ui.components.EqualizerBars
import com.example.ui.components.LiquidGlassOrb
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.PureHighlight
import com.example.ui.theme.SerenitySuccess
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmBeige

private val PlaybackSpeeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)

@Composable
fun FullPlayerSheet(
    scene: EnvironmentScene,
    prefs: SukoonPreferences,
    strings: SukoonStrings,
    playback: QuranPlaybackState,
    onClose: () -> Unit,
    onOpenReciterProfile: (String) -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekForward: () -> Unit,
    onSeekBackward: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onSetSpeed: (Float) -> Unit,
    onToggleFavorite: () -> Unit,
    onSetVolume: (Float) -> Unit,
    onRetry: () -> Unit,
) {
    BackHandler(onBack = onClose)
    val glass = LocalLiquidGlass.current
    val reducedMotion = LocalReducedMotion.current
    val isArabic = prefs.language == AppLanguage.ARABIC
    val isFavorite = "${playback.reciter.id}:${playback.surah.number}" in prefs.favorites

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    val effectiveProgress = if (isDragging) dragFraction else playback.progress
    val effectivePositionMs = if (isDragging && playback.durationMs > 0L) {
        (dragFraction * playback.durationMs).toLong()
    } else {
        playback.positionMs
    }

    val haloTransition = rememberInfiniteTransition(label = "medallion_halo")
    val artScale by haloTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (playback.isPlaying && !reducedMotion) 1.028f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "art_scale",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientBackground(
            scene = scene,
            effectsEnabled = prefs.ambientEffectsEnabled,
            extraScrimAlpha = 0.24f,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(4.5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(PureHighlight.copy(alpha = 0.34f)),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiquidGlassOrb(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = strings.closeSheet,
                    onClick = onClose,
                    modifier = Modifier.testTag("full_player_close"),
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = strings.nowPlaying,
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftIvory.copy(alpha = 0.92f),
                    )
                    if (playback.isPlaying || playback.isPrepared) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(SerenitySuccess),
                            )
                            Text(
                                text = strings.connectedBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmBeige.copy(alpha = 0.76f),
                            )
                        }
                    }
                }

                LiquidGlassOrb(
                    icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = strings.tabFavorites,
                    tint = if (isFavorite) ChampagneGold else SoftIvory,
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("full_player_favorite"),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Framed Liquid Glass Quranic geometric medallion artwork
            LiquidGlassSurface(
                shape = RoundedCornerShape(36.dp),
                cornerRadius = 36.dp,
                strong = true,
                accentGlow = playback.isPlaying,
                shimmer = playback.isPlaying,
                elevation = 26.dp,
                modifier = Modifier
                    .fillMaxWidth(0.70f)
                    .aspectRatio(1f)
                    .graphicsLayer {
                        scaleX = if (playback.isPlaying && !reducedMotion) artScale else 1f
                        scaleY = if (playback.isPlaying && !reducedMotion) artScale else 1f
                    },
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_quran_artwork)
                } else {
                    null
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                        .clip(RoundedCornerShape(30.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        model = R.drawable.img_quran_artwork,
                        contentDescription = strings.quranTitle,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = playback.surah.number.toString(),
                            fontFamily = PlusJakartaFamily,
                            fontSize = 13.sp,
                            letterSpacing = 2.5.sp,
                            color = SoftGold.copy(alpha = 0.90f),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = playback.surah.nameAr,
                            fontFamily = AmiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 34.sp,
                            color = SoftIvory,
                        )
                        if (playback.isPlaying) {
                            Spacer(modifier = Modifier.height(8.dp))
                            EqualizerBars(isPlaying = true, color = SoftGold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main floating Liquid Glass playback card
            LiquidGlassSurface(
                shape = RoundedCornerShape(30.dp),
                cornerRadius = 30.dp,
                strong = true,
                accentGlow = playback.isPlaying,
                elevation = 22.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (isArabic) "سورة ${playback.surah.nameAr}" else "Surah ${playback.surah.nameEn}",
                        fontFamily = AmiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 29.sp,
                        color = SoftIvory,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(2.dp))

                    // Reciter button (opens dedicated Reciter Profile)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(role = Role.Button) {
                                onOpenReciterProfile(playback.reciter.id)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("player_open_profile"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (isArabic) playback.reciter.nameAr else playback.reciter.nameEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = SoftGold.copy(alpha = 0.94f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Active edition / Riwayah label & source badge
                    val editionBadge = playback.sourceLabel.ifBlank {
                        playback.riwayahLabel.ifBlank {
                            if (isArabic) playback.reciter.styleAr else playback.reciter.styleEn
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(PureHighlight.copy(alpha = 0.08f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = editionBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmBeige.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Graceful error or buffering state
                    val errMsg = if (isArabic) playback.errorAr else playback.errorEn
                    if (errMsg != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = errMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = MidnightBlack,
                            ),
                            modifier = Modifier.testTag("player_retry_button"),
                        ) {
                            Text(strings.retry)
                        }
                    } else if (playback.isBuffering) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                color = ChampagneGold,
                                strokeWidth = 2.dp,
                            )
                            Text(
                                text = strings.connectingBadge,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftGold,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Translucent scrub-on-release timeline slider (LTR)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Slider(
                                value = effectiveProgress,
                                onValueChange = { frac ->
                                    isDragging = true
                                    dragFraction = frac
                                },
                                onValueChangeFinished = {
                                    if (playback.durationMs > 0L) {
                                        onSeekTo((dragFraction * playback.durationMs).toLong())
                                    }
                                    isDragging = false
                                },
                                enabled = playback.durationMs > 0L,
                                colors = SliderDefaults.colors(
                                    thumbColor = SoftGold,
                                    activeTrackColor = ChampagneGold,
                                    inactiveTrackColor = PureHighlight.copy(alpha = 0.18f),
                                ),
                                modifier = Modifier.testTag("player_seek_slider"),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = formatAudioTime(effectivePositionMs),
                                    fontFamily = PlusJakartaFamily,
                                    fontSize = 12.sp,
                                    color = WarmBeige.copy(alpha = 0.80f),
                                )
                                Text(
                                    text = formatAudioTime(playback.durationMs),
                                    fontFamily = PlusJakartaFamily,
                                    fontSize = 12.sp,
                                    color = WarmBeige.copy(alpha = 0.80f),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Sculpted Liquid Glass media transport orbs (LTR)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LiquidGlassOrb(
                                icon = Icons.Rounded.SkipPrevious,
                                contentDescription = strings.previousSurah,
                                onClick = onPrevious,
                                modifier = Modifier.testTag("player_previous"),
                            )
                            LiquidGlassOrb(
                                icon = Icons.Rounded.Replay10,
                                contentDescription = strings.seekBack10,
                                onClick = onSeekBackward,
                                modifier = Modifier.testTag("player_seek_back"),
                            )

                            if (playback.isBuffering) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(SoftGold, ChampagneGold))),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(28.dp),
                                        color = MidnightBlack,
                                        strokeWidth = 2.5.dp,
                                    )
                                }
                            } else {
                                LiquidGlassOrb(
                                    icon = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playback.isPlaying) strings.pause else strings.start,
                                    onClick = onTogglePlay,
                                    luminous = true,
                                    size = 72.dp,
                                    iconSize = 36.dp,
                                    modifier = Modifier.testTag("player_play_pause"),
                                )
                            }

                            LiquidGlassOrb(
                                icon = Icons.Rounded.Forward10,
                                contentDescription = strings.seekForward10,
                                onClick = onSeekForward,
                                modifier = Modifier.testTag("player_seek_forward"),
                            )
                            LiquidGlassOrb(
                                icon = Icons.Rounded.SkipNext,
                                contentDescription = strings.nextSurah,
                                onClick = onNext,
                                modifier = Modifier.testTag("player_next"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Playback speed pills (0.75x / 1.0x / 1.25x / 1.5x)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PlaybackSpeeds.forEach { speed ->
                                val selected = kotlin.math.abs(playback.playbackSpeed - speed) < 0.01f
                                val label = if (speed == 1.0f) "1.0x" else "${speed}x"
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                            if (selected) {
                                                Brush.verticalGradient(
                                                    listOf(glass.accent.copy(alpha = 0.30f), glass.accentSecondary.copy(alpha = 0.16f)),
                                                )
                                            } else {
                                                Brush.verticalGradient(listOf(PureHighlight.copy(alpha = 0.08f), Color.Transparent))
                                            },
                                        )
                                        .clickable(role = Role.RadioButton) { onSetSpeed(speed) }
                                        .padding(horizontal = 14.dp)
                                        .testTag("player_speed_${(speed * 100).toInt()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = PlusJakartaFamily,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) SoftGold else SoftIvory.copy(alpha = 0.80f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Floating Liquid Glass volume, shuffle & repeat panel
            LiquidGlassSurface(
                shape = RoundedCornerShape(24.dp),
                cornerRadius = 24.dp,
                elevation = 14.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LiquidGlassSurface(
                            shape = RoundedCornerShape(20.dp),
                            cornerRadius = 20.dp,
                            accentGlow = prefs.shuffleEnabled,
                            elevation = 6.dp,
                            onClick = onToggleShuffle,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("player_shuffle_button"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    tint = if (prefs.shuffleEnabled) SoftGold else WarmBeige,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (prefs.shuffleEnabled) strings.shuffleOn else strings.shuffleOff,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (prefs.shuffleEnabled) SoftGold else WarmBeige,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        LiquidGlassSurface(
                            shape = RoundedCornerShape(20.dp),
                            cornerRadius = 20.dp,
                            accentGlow = prefs.repeatMode != SukoonRepeatMode.NONE,
                            elevation = 6.dp,
                            onClick = onCycleRepeat,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("player_repeat_button"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = if (prefs.repeatMode == SukoonRepeatMode.REPEAT_SURAH) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    contentDescription = null,
                                    tint = if (prefs.repeatMode != SukoonRepeatMode.NONE) SoftGold else WarmBeige,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (prefs.repeatMode) {
                                        SukoonRepeatMode.NONE -> strings.repeatNone
                                        SukoonRepeatMode.REPEAT_SURAH -> strings.repeatSurah
                                        SukoonRepeatMode.PLAYLIST -> strings.repeatPlaylist
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (prefs.repeatMode != SukoonRepeatMode.NONE) SoftGold else WarmBeige,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = SoftGold, modifier = Modifier.size(20.dp))
                        Text(strings.quranVolumeLabel, style = MaterialTheme.typography.bodyMedium, color = SoftIvory)
                    }

                    Slider(
                        value = prefs.quranVolume,
                        onValueChange = onSetVolume,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = SoftGold,
                            activeTrackColor = ChampagneGold,
                            inactiveTrackColor = PureHighlight.copy(alpha = 0.18f),
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.catalogAttribution,
                style = MaterialTheme.typography.labelSmall,
                color = WarmBeige.copy(alpha = 0.56f),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
