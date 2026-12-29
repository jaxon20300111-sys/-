package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FeaturedRecitationItem
import com.example.data.QuranCatalog
import com.example.data.Reciter
import com.example.data.ResolvedReciter
import com.example.data.SukoonStrings
import com.example.data.Surah
import com.example.ui.components.EqualizerBars
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.PureHighlight
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmBeige

/**
 * Refined calligraphic monogram crest used for reciters (zero fabricated photos).
 */
@Composable
fun ReciterMonogramCrest(
    reciter: Reciter,
    isArabic: Boolean,
    size: Dp = 46.dp,
    selected: Boolean = false,
) {
    val label = if (isArabic) {
        reciter.shortNameAr.trim().take(1)
    } else {
        reciter.shortNameEn.trim().take(1).uppercase()
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (selected) {
                    Brush.linearGradient(listOf(SoftGold, ChampagneGold))
                } else {
                    Brush.linearGradient(
                        listOf(
                            PureHighlight.copy(alpha = 0.16f),
                            ChampagneGold.copy(alpha = 0.14f),
                        ),
                    )
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = if (isArabic) AmiriFamily else PlusJakartaFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.44f).sp,
            color = if (selected) MidnightBlack else SoftGold,
        )
    }
}

@Composable
fun FilterGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(role = Role.Tab, onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = if (selected) ChampagneGold.copy(alpha = 0.24f) else PureHighlight.copy(alpha = 0.08f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) ChampagneGold.copy(alpha = 0.85f) else PureHighlight.copy(alpha = 0.16f),
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = if (selected) SoftGold else SoftIvory.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ReciterLibraryCard(
    item: ResolvedReciter,
    isArabic: Boolean,
    strings: SukoonStrings,
    isSelected: Boolean,
    isFavorite: Boolean,
    onOpenProfile: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reciter = item.reciter
    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("reciter_card_${reciter.id}"),
        shape = RoundedCornerShape(22.dp),
        cornerRadius = 22.dp,
        strong = isSelected,
        accentGlow = isSelected,
        elevation = if (isSelected) 16.dp else 10.dp,
        onClick = onOpenProfile,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ReciterMonogramCrest(
                reciter = reciter,
                isArabic = isArabic,
                size = 48.dp,
                selected = isSelected,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (isArabic) reciter.nameAr else reciter.nameEn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isSelected) SoftGold else SoftIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val regionLabel = if (isArabic) reciter.region.titleAr else reciter.region.titleEn
                val styleLabel = if (isArabic) reciter.styleAr else reciter.styleEn
                Text(
                    text = "$regionLabel • $styleLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmBeige.copy(alpha = 0.76f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.isAvailable) {
                    Text(
                        text = "${item.totalAvailableSurahs} ${strings.surahsSuffix}" +
                            if (item.editions.size > 1) " • ${item.editions.size} ${if (isArabic) "روايات" else "editions"}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold.copy(alpha = 0.85f),
                        maxLines = 1,
                    )
                }
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("favorite_reciter_${reciter.id}"),
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isFavorite) strings.favoritedReciter else strings.favoriteReciter,
                    tint = if (isFavorite) ChampagneGold else WarmBeige.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun FeaturedRecitationCard(
    item: FeaturedRecitationItem,
    isArabic: Boolean,
    isPlaying: Boolean,
    isAvailable: Boolean,
    onPlay: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val reciter = QuranCatalog.reciterById(item.reciterId)
    val surah = QuranCatalog.surahByNumber(item.surahNumber)

    LiquidGlassSurface(
        shape = RoundedCornerShape(24.dp),
        cornerRadius = 24.dp,
        strong = isPlaying,
        accentGlow = isPlaying,
        elevation = 14.dp,
        onClick = onPlay,
        modifier = Modifier
            .width(196.dp)
            .testTag("featured_${item.reciterId}_${item.surahNumber}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ChampagneGold.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (isArabic) item.noteAr else item.noteEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold,
                        maxLines = 1,
                    )
                }
                if (isPlaying) {
                    EqualizerBars(isPlaying = true, color = SoftGold)
                } else {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                if (isAvailable) ChampagneGold.copy(alpha = 0.24f) else PureHighlight.copy(alpha = 0.08f),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = if (isAvailable) SoftGold else WarmBeige.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isArabic) "سورة ${surah.nameAr}" else "Surah ${surah.nameEn}",
                    fontFamily = if (isArabic) AmiriFamily else PlusJakartaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isArabic) 22.sp else 16.sp,
                    color = SoftIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isArabic) reciter.shortNameAr else reciter.shortNameEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmBeige.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(onClick = onOpenProfile),
                )
            }
        }
    }
}

@Composable
fun SurahRowCard(
    surah: Surah,
    reciterSubtitle: String?,
    isArabic: Boolean,
    strings: SukoonStrings,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LiquidGlassSurface(
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        strong = isCurrent,
        accentGlow = isCurrent,
        elevation = if (isCurrent) 14.dp else 8.dp,
        onClick = onPlay,
        modifier = modifier
            .fillMaxWidth()
            .testTag("surah_row_${surah.number}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isCurrent) ChampagneGold.copy(alpha = 0.22f) else PureHighlight.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                if (isPlaying) {
                    EqualizerBars(isPlaying = true, color = ChampagneGold)
                } else {
                    Text(
                        text = surah.number.toString(),
                        fontFamily = PlusJakartaFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (isCurrent) SoftGold else WarmBeige,
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) "سورة ${surah.nameAr}" else surah.nameEn,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (isCurrent) SoftGold else SoftIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = "${if (surah.isMeccan) strings.meccan else strings.medinan} • ${surah.ayahCount} ${strings.ayahsSuffix}"
                Text(
                    text = if (reciterSubtitle != null) "$reciterSubtitle • $meta" else meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmBeige.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("favorite_surah_${surah.number}"),
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = strings.tabFavorites,
                    tint = if (isFavorite) ChampagneGold else WarmBeige.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp),
                )
            }

            IconButton(onClick = onPlay) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isCurrent) ChampagneGold else PureHighlight.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) strings.pause else strings.start,
                        tint = if (isCurrent) MidnightBlack else SoftIvory,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun LibraryEmptyStateCard(
    icon: ImageVector,
    title: String,
    hint: String,
    modifier: Modifier = Modifier,
) {
    LiquidGlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        cornerRadius = 22.dp,
        elevation = 10.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null, tint = SoftGold.copy(alpha = 0.74f), modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = SoftIvory, textAlign = TextAlign.Center)
            if (hint.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(hint, style = MaterialTheme.typography.bodySmall, color = WarmBeige.copy(alpha = 0.74f), textAlign = TextAlign.Center)
            }
        }
    }
}
