package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.QuranPlaybackState
import com.example.data.AppLanguage
import com.example.data.SukoonStrings
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmBeige

@Composable
fun MiniAudioBar(
    playback: QuranPlaybackState,
    language: AppLanguage,
    strings: SukoonStrings,
    onExpand: () -> Unit,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalLiquidGlass.current
    val isArabic = language == AppLanguage.ARABIC
    val surahLabel = if (isArabic) "سورة ${playback.surah.nameAr}" else "Surah ${playback.surah.nameEn}"
    val reciterLabel = if (isArabic) playback.reciter.nameAr else playback.reciter.nameEn

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mini_audio_bar"),
        shape = RoundedCornerShape(28.dp),
        cornerRadius = 28.dp,
        strong = true,
        accentGlow = playback.isPlaying,
        shimmer = playback.isPlaying,
        elevation = 20.dp,
        onClick = onExpand,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    glass.accent.copy(alpha = if (playback.isPlaying) 0.28f else 0.16f),
                                    glass.accentSecondary.copy(alpha = if (playback.isPlaying) 0.20f else 0.08f),
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (playback.isPlaying) {
                        EqualizerBars(isPlaying = true, color = SoftGold)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = surahLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftIvory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = when {
                            playback.isBuffering -> strings.buffering
                            playback.errorAr != null -> strings.audioUnavailableTitle
                            else -> reciterLabel
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (playback.errorAr != null) MaterialTheme.colorScheme.error else WarmBeige.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (playback.isBuffering) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = SoftGold,
                            strokeWidth = 2.dp,
                        )
                    }
                } else {
                    LiquidGlassOrb(
                        icon = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playback.isPlaying) strings.pause else strings.start,
                        onClick = onTogglePlay,
                        luminous = true,
                        tint = MidnightBlack,
                        size = 48.dp,
                        iconSize = 22.dp,
                        modifier = Modifier.testTag("mini_play_pause_button"),
                    )
                }
            }

            if (playback.durationMs > 0L) {
                LinearProgressIndicator(
                    progress = { playback.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp),
                    color = ChampagneGold,
                    trackColor = Color.Transparent,
                )
            }
        }
    }
}
