package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranPlaybackState
import com.example.data.AppLanguage
import com.example.data.EnvironmentScene
import com.example.data.QuranCatalog
import com.example.data.RecitationEdition
import com.example.data.SukoonPreferences
import com.example.data.SukoonStrings
import com.example.data.filterSurahs
import com.example.timer.formatAudioTime
import com.example.ui.components.AmbientBackground
import com.example.ui.components.LiquidGlassOrb
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PureHighlight
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmBeige

@Composable
fun ReciterProfileScreen(
    reciterId: String,
    scene: EnvironmentScene,
    prefs: SukoonPreferences,
    strings: SukoonStrings,
    playback: QuranPlaybackState,
    editions: List<RecitationEdition>,
    onClose: () -> Unit,
    onSelectEdition: (reciterId: String, editionId: String) -> Unit,
    onPlaySurah: (reciterId: String, surahNumber: Int, resumeMs: Long, editionId: String) -> Unit,
    onTogglePlay: () -> Unit,
    onToggleFavoriteSurah: (reciterId: String, surahNumber: Int) -> Unit,
    onToggleFavoriteReciter: (reciterId: String) -> Unit,
    onRetryCatalog: () -> Unit,
) {
    BackHandler(onBack = onClose)

    val isArabic = prefs.language == AppLanguage.ARABIC
    val reciter = remember(reciterId) { QuranCatalog.reciterById(reciterId) }
    val isReciterFav = reciter.id in prefs.favoriteReciters

    var selectedEditionId by remember(reciterId, editions, prefs.selectedEditionId) {
        mutableStateOf(
            editions.firstOrNull { it.id == prefs.selectedEditionId }?.id
                ?: editions.firstOrNull()?.id.orEmpty(),
        )
    }
    val activeEdition = remember(editions, selectedEditionId) {
        editions.firstOrNull { it.id == selectedEditionId } ?: editions.firstOrNull()
    }

    var searchQuery by remember { mutableStateOf("") }
    val availableSurahs by remember(activeEdition, searchQuery) {
        derivedStateOf {
            val base = if (activeEdition != null) {
                QuranCatalog.surahs.filter { it.number in activeEdition.availableSurahs }
            } else {
                emptyList()
            }
            filterSurahs(searchQuery, base)
        }
    }

    val recentForReciter = remember(prefs.recentlyPlayed, reciterId) {
        prefs.recentlyPlayed.filter { it.reciterId == reciterId }.take(4)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientBackground(
            scene = scene,
            effectsEnabled = prefs.ambientEffectsEnabled,
            extraScrimAlpha = 0.24f,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LiquidGlassOrb(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.closeProfile,
                        onClick = onClose,
                        modifier = Modifier.testTag("profile_close_button"),
                    )
                    Text(
                        text = strings.openProfile,
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftIvory.copy(alpha = 0.90f),
                    )
                    LiquidGlassOrb(
                        icon = if (isReciterFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isReciterFav) strings.favoritedReciter else strings.favoriteReciter,
                        tint = if (isReciterFav) ChampagneGold else SoftIvory,
                        onClick = { onToggleFavoriteReciter(reciter.id) },
                        modifier = Modifier.testTag("profile_favorite_reciter"),
                    )
                }
            }

            // Hero glass profile header
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(30.dp),
                    cornerRadius = 30.dp,
                    strong = true,
                    accentGlow = playback.reciter.id == reciter.id && playback.isPlaying,
                    elevation = 20.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReciterMonogramCrest(
                            reciter = reciter,
                            isArabic = isArabic,
                            size = 78.dp,
                            selected = true,
                        )
                        Text(
                            text = if (isArabic) reciter.nameAr else reciter.nameEn,
                            fontFamily = if (isArabic) AmiriFamily else MaterialTheme.typography.headlineSmall.fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isArabic) 28.sp else 22.sp,
                            color = SoftIvory,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (isArabic) reciter.nameEn else reciter.nameAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmBeige.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ChampagneGold.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = if (isArabic) reciter.region.titleAr else reciter.region.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftGold,
                                )
                            }
                            if (activeEdition != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(PureHighlight.copy(alpha = 0.12f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                ) {
                                    Text(
                                        text = "${activeEdition.availableSurahs.size} ${strings.surahsSuffix}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftIvory.copy(alpha = 0.88f),
                                    )
                                }
                            }
                        }

                        if (activeEdition != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            val firstPlayable = recentForReciter.firstOrNull()?.surahNumber
                                ?.takeIf { it in activeEdition.availableSurahs }
                                ?: activeEdition.availableSurahs.minOrNull()
                                ?: 1
                            LiquidGlassPrimaryButton(
                                label = strings.playSelected,
                                icon = Icons.Rounded.PlayArrow,
                                onClick = {
                                    onPlaySurah(reciter.id, firstPlayable, 0L, activeEdition.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_play_button"),
                            )
                        }
                    }
                }
            }

            // Bio panel
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    cornerRadius = 22.dp,
                    elevation = 10.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = strings.reciterBioTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = SoftGold,
                            )
                        }
                        Text(
                            text = if (isArabic) reciter.bioAr else reciter.bioEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftIvory.copy(alpha = 0.88f),
                        )
                        Text(
                            text = strings.catalogAttribution,
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmBeige.copy(alpha = 0.62f),
                        )
                    }
                }
            }

            // Editions / Riwayat selector or honest offline notice
            if (editions.isEmpty()) {
                item {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(22.dp),
                        cornerRadius = 22.dp,
                        elevation = 10.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = strings.reciterUnavailableNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftIvory.copy(alpha = 0.86f),
                                textAlign = TextAlign.Center,
                            )
                            Button(
                                onClick = onRetryCatalog,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = MidnightBlack,
                                ),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.retry)
                            }
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = strings.editionsTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftGold,
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        editions.forEach { edition ->
                            FilterGlassChip(
                                label = edition.nameAr,
                                selected = edition.id == activeEdition?.id,
                                onClick = {
                                    selectedEditionId = edition.id
                                    onSelectEdition(reciter.id, edition.id)
                                },
                                modifier = Modifier.testTag("profile_edition_${edition.id}"),
                            )
                        }
                    }
                }

                // Recently played for this reciter
                if (recentForReciter.isNotEmpty()) {
                    item {
                        Text(
                            text = strings.tabRecent,
                            style = MaterialTheme.typography.titleSmall,
                            color = SoftGold,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    items(recentForReciter, key = { "rec_${it.surahNumber}" }) { recent ->
                        val surah = QuranCatalog.surahByNumber(recent.surahNumber)
                        val isCurrent = playback.reciter.id == reciter.id && playback.surah.number == surah.number
                        val isFav = "${reciter.id}:${surah.number}" in prefs.favorites
                        SurahRowCard(
                            surah = surah,
                            reciterSubtitle = if (recent.positionMs > 5000L) {
                                "${strings.resumeFromPrefix} ${formatAudioTime(recent.positionMs)}"
                            } else null,
                            isArabic = isArabic,
                            strings = strings,
                            isCurrent = isCurrent,
                            isPlaying = isCurrent && playback.isPlaying,
                            isFavorite = isFav,
                            onPlay = {
                                if (isCurrent) onTogglePlay()
                                else onPlaySurah(reciter.id, surah.number, recent.positionMs, activeEdition?.id.orEmpty())
                            },
                            onToggleFavorite = { onToggleFavoriteSurah(reciter.id, surah.number) },
                        )
                    }
                }

                // Available Surahs header & search
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${strings.availableSurahsTitle} (${availableSurahs.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = SoftGold,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(strings.searchSurahHint, color = WarmBeige.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = SoftGold) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = strings.cancel, tint = WarmBeige)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ChampagneGold,
                                unfocusedBorderColor = PureHighlight.copy(alpha = 0.18f),
                                focusedContainerColor = Color(0x660B1622),
                                unfocusedContainerColor = Color(0x4D0B1622),
                                focusedTextColor = SoftIvory,
                                unfocusedTextColor = SoftIvory,
                                cursorColor = ChampagneGold,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("profile_search_input"),
                        )
                    }
                }

                if (availableSurahs.isEmpty()) {
                    item {
                        LibraryEmptyStateCard(
                            icon = Icons.Outlined.Search,
                            title = strings.emptySearch,
                            hint = "",
                        )
                    }
                } else {
                    items(availableSurahs, key = { "surah_${it.number}" }) { surah ->
                        val isCurrent = playback.reciter.id == reciter.id && playback.surah.number == surah.number
                        val isFav = "${reciter.id}:${surah.number}" in prefs.favorites
                        SurahRowCard(
                            surah = surah,
                            reciterSubtitle = activeEdition?.riwayahAr,
                            isArabic = isArabic,
                            strings = strings,
                            isCurrent = isCurrent,
                            isPlaying = isCurrent && playback.isPlaying,
                            isFavorite = isFav,
                            onPlay = {
                                if (isCurrent) onTogglePlay()
                                else onPlaySurah(reciter.id, surah.number, 0L, activeEdition?.id.orEmpty())
                            },
                            onToggleFavorite = { onToggleFavoriteSurah(reciter.id, surah.number) },
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }
}
