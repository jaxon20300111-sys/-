package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranPlaybackState
import com.example.data.AmbientSoundType
import com.example.data.AppLanguage
import com.example.data.CatalogLoadState
import com.example.data.FeaturedRecitationItem
import com.example.data.LibrarySortOption
import com.example.data.QuranCatalog
import com.example.data.ReciterRegion
import com.example.data.ReciterStyleFilter
import com.example.data.ResolvedReciter
import com.example.data.SukoonPreferences
import com.example.data.SukoonStrings
import com.example.data.filterReciters
import com.example.data.filterSurahs
import com.example.data.normalizeArabicForSearch
import com.example.timer.formatAudioTime
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MiniAudioBar
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PureHighlight
import com.example.ui.theme.SerenitySuccess
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmBeige

@Composable
fun QuranScreen(
    prefs: SukoonPreferences,
    strings: SukoonStrings,
    playback: QuranPlaybackState,
    catalogState: CatalogLoadState,
    ambientPlayingEffective: Boolean,
    onRetryCatalog: () -> Unit,
    onOpenReciterProfile: (String) -> Unit,
    onPlayFeatured: (FeaturedRecitationItem) -> Unit,
    onPlaySurah: (reciterId: String, surahNumber: Int, resumeMs: Long) -> Unit,
    onToggleFavorite: (reciterId: String, surahNumber: Int) -> Unit,
    onToggleFavoriteReciter: (reciterId: String) -> Unit,
    onTogglePlay: () -> Unit,
    onExpandPlayer: () -> Unit,
    onSelectAmbient: (AmbientSoundType) -> Unit,
    onStopAllAmbient: () -> Unit,
    onSetAmbientVolume: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isArabic = prefs.language == AppLanguage.ARABIC
    var searchQuery by remember { mutableStateOf("") }
    // 0 = Featured, 1 = Reciters, 2 = Surahs, 3 = Favorites, 4 = Recent
    var activeSubTab by remember { mutableIntStateOf(0) }
    var selectedRegion by remember { mutableStateOf(ReciterRegion.ALL) }
    var selectedStyle by remember { mutableStateOf(ReciterStyleFilter.ALL) }
    var selectedSort by remember { mutableStateOf(LibrarySortOption.CURATED) }

    val availableReciterIds = remember(catalogState) {
        when (catalogState) {
            is CatalogLoadState.Ready -> catalogState.reciters.map { it.reciter.id }.toSet()
            else -> emptySet()
        }
    }

    // Build honest list of reciters: live-verified when Ready, curated catalog metadata when Loading/Unavailable
    val baseResolvedReciters = remember(catalogState) {
        when (catalogState) {
            is CatalogLoadState.Ready -> catalogState.reciters
            else -> QuranCatalog.reciters.map { ResolvedReciter(reciter = it, editions = emptyList()) }
        }
    }

    val filteredReciters by remember(baseResolvedReciters, searchQuery, selectedRegion, selectedStyle, selectedSort) {
        derivedStateOf {
            filterReciters(
                query = searchQuery,
                region = selectedRegion,
                style = selectedStyle,
                sort = selectedSort,
                all = baseResolvedReciters,
            )
        }
    }

    val filteredSurahs by remember(searchQuery) {
        derivedStateOf { filterSurahs(searchQuery) }
    }

    val featuredSurahs = remember {
        QuranCatalog.featuredSurahNumbers.map { QuranCatalog.surahByNumber(it) }
    }

    val favoriteReciters by remember(baseResolvedReciters, prefs.favoriteReciters) {
        derivedStateOf {
            baseResolvedReciters.filter { it.reciter.id in prefs.favoriteReciters }
        }
    }

    val favoriteSurahs by remember(prefs.favorites, searchQuery) {
        derivedStateOf {
            val q = searchQuery.trim()
            val qNorm = normalizeArabicForSearch(q)
            prefs.favorites.mapNotNull { key ->
                val parts = key.split(":")
                if (parts.size != 2) return@mapNotNull null
                val reciter = QuranCatalog.reciterById(parts[0])
                val num = parts[1].toIntOrNull() ?: return@mapNotNull null
                val surah = QuranCatalog.surahByNumber(num)
                if (q.isNotEmpty() &&
                    !normalizeArabicForSearch(surah.nameAr).contains(qNorm) &&
                    !surah.nameEn.contains(q, ignoreCase = true) &&
                    !normalizeArabicForSearch(reciter.nameAr).contains(qNorm)
                ) {
                    null
                } else {
                    reciter to surah
                }
            }.sortedBy { it.second.number }
        }
    }

    val isSearching = searchQuery.isNotBlank()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header + source status
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = strings.quranTitle,
                        fontFamily = AmiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 31.sp,
                        color = SoftIvory,
                    )
                    Text(
                        text = strings.quranSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmBeige.copy(alpha = 0.80f),
                    )
                    when (catalogState) {
                        is CatalogLoadState.Ready -> Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 2.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(SerenitySuccess),
                            )
                            Text(
                                text = "${catalogState.totalLiveReciters} ${strings.liveRecitersSuffix} • ${catalogState.providerName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftGold.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        is CatalogLoadState.Loading -> Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 2.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(13.dp),
                                color = ChampagneGold,
                                strokeWidth = 2.dp,
                            )
                            Text(
                                text = strings.catalogLoading,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmBeige.copy(alpha = 0.78f),
                            )
                        }
                        is CatalogLoadState.Unavailable -> {
                            // Rendered below as an honest offline card with Retry button
                        }
                    }
                }
            }

            // Offline / provider unavailable banner
            if (catalogState is CatalogLoadState.Unavailable) {
                item {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(22.dp),
                        cornerRadius = 22.dp,
                        elevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("catalog_unavailable_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = SoftGold, modifier = Modifier.size(20.dp))
                                Text(
                                    text = strings.catalogOfflineTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SoftIvory,
                                )
                            }
                            Text(
                                text = if (isArabic) catalogState.reasonAr else catalogState.reasonEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmBeige.copy(alpha = 0.82f),
                            )
                            Button(
                                onClick = onRetryCatalog,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = MidnightBlack,
                                ),
                                modifier = Modifier.testTag("catalog_retry_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.retry)
                            }
                        }
                    }
                }
            }

            // Active Mini Audio Player
            item {
                MiniAudioBar(
                    playback = playback,
                    language = prefs.language,
                    strings = strings,
                    onExpand = onExpandPlayer,
                    onTogglePlay = onTogglePlay,
                )
            }

            // Global Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            strings.searchSurahHint,
                            color = WarmBeige.copy(alpha = 0.62f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = SoftGold)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.cancel, tint = WarmBeige)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = PureHighlight.copy(alpha = 0.20f),
                        focusedContainerColor = Color(0x6E0B1622),
                        unfocusedContainerColor = Color(0x520B1622),
                        focusedTextColor = SoftIvory,
                        unfocusedTextColor = SoftIvory,
                        cursorColor = ChampagneGold,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_input"),
                )
            }

            // Library Sub-Tabs (Hidden when showing unified search results across reciters + surahs)
            if (!isSearching) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            0 to strings.tabFeatured,
                            1 to strings.tabReciters,
                            2 to strings.tabAllSurahs,
                            3 to strings.tabFavorites,
                            4 to strings.tabRecent,
                        ).forEach { (idx, label) ->
                            FilterGlassChip(
                                label = label,
                                selected = activeSubTab == idx,
                                onClick = { activeSubTab = idx },
                                modifier = Modifier.testTag("quran_subtab_$idx"),
                            )
                        }
                    }
                }
            }

            // Content
            if (isSearching) {
                if (filteredReciters.isNotEmpty()) {
                    item {
                        Text(
                            text = "${strings.recitersTitle} (${filteredReciters.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = SoftGold,
                        )
                    }
                    items(filteredReciters.take(8), key = { "search_rec_${it.reciter.id}" }) { item ->
                        ReciterLibraryCard(
                            item = item,
                            isArabic = isArabic,
                            strings = strings,
                            isSelected = item.reciter.id == prefs.selectedReciterId,
                            isFavorite = item.reciter.id in prefs.favoriteReciters,
                            onOpenProfile = { onOpenReciterProfile(item.reciter.id) },
                            onToggleFavorite = { onToggleFavoriteReciter(item.reciter.id) },
                        )
                    }
                }
                if (filteredSurahs.isNotEmpty()) {
                    item {
                        Text(
                            text = "${strings.tabAllSurahs} (${filteredSurahs.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = SoftGold,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    items(filteredSurahs, key = { "search_surah_${it.number}" }) { surah ->
                        val isCurrent = playback.surah.number == surah.number &&
                            playback.reciter.id == prefs.selectedReciterId
                        val isFav = "${prefs.selectedReciterId}:${surah.number}" in prefs.favorites
                        SurahRowCard(
                            surah = surah,
                            reciterSubtitle = null,
                            isArabic = isArabic,
                            strings = strings,
                            isCurrent = isCurrent,
                            isPlaying = isCurrent && playback.isPlaying,
                            isFavorite = isFav,
                            onPlay = {
                                if (isCurrent) onTogglePlay()
                                else onPlaySurah(prefs.selectedReciterId, surah.number, 0L)
                            },
                            onToggleFavorite = { onToggleFavorite(prefs.selectedReciterId, surah.number) },
                        )
                    }
                }
                if (filteredReciters.isEmpty() && filteredSurahs.isEmpty()) {
                    item {
                        LibraryEmptyStateCard(
                            icon = Icons.Outlined.Search,
                            title = strings.emptySearch,
                            hint = "",
                        )
                    }
                }
            } else {
                when (activeSubTab) {
                    // --- Featured Recitations & Editorial Collections ---
                    0 -> {
                        item {
                            Text(
                                text = strings.recitersTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = SoftGold,
                            )
                        }
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(baseResolvedReciters.take(12), key = { "top_rec_${it.reciter.id}" }) { item ->
                                    val reciter = item.reciter
                                    val isSelected = reciter.id == prefs.selectedReciterId
                                    LiquidGlassSurface(
                                        shape = RoundedCornerShape(22.dp),
                                        cornerRadius = 22.dp,
                                        strong = isSelected,
                                        accentGlow = isSelected,
                                        onClick = { onOpenReciterProfile(reciter.id) },
                                        modifier = Modifier
                                            .width(120.dp)
                                            .testTag("featured_reciter_${reciter.id}"),
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 14.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            ReciterMonogramCrest(
                                                reciter = reciter,
                                                isArabic = isArabic,
                                                size = 48.dp,
                                                selected = isSelected,
                                            )
                                            Text(
                                                text = if (isArabic) reciter.shortNameAr else reciter.shortNameEn,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isSelected) SoftGold else SoftIvory,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // All 9 Editorial Featured Collections
                        QuranCatalog.featuredCollections.forEach { collection ->
                            item(key = "col_header_${collection.id}") {
                                Column(modifier = Modifier.padding(top = 6.dp)) {
                                    Text(
                                        text = if (isArabic) collection.titleAr else collection.titleEn,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = SoftIvory,
                                    )
                                    Text(
                                        text = if (isArabic) collection.subtitleAr else collection.subtitleEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarmBeige.copy(alpha = 0.72f),
                                    )
                                }
                            }
                            item(key = "col_row_${collection.id}") {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(
                                        collection.items,
                                        key = { "${collection.id}_${it.reciterId}_${it.surahNumber}" },
                                    ) { item ->
                                        val isPlayingItem = playback.isPlaying &&
                                            playback.reciter.id == item.reciterId &&
                                            playback.surah.number == item.surahNumber
                                        val isAvailable = catalogState !is CatalogLoadState.Ready ||
                                            item.reciterId in availableReciterIds
                                        FeaturedRecitationCard(
                                            item = item,
                                            isArabic = isArabic,
                                            isPlaying = isPlayingItem,
                                            isAvailable = isAvailable,
                                            onPlay = { onPlayFeatured(item) },
                                            onOpenProfile = { onOpenReciterProfile(item.reciterId) },
                                        )
                                    }
                                }
                            }
                        }

                        // Featured Surahs quick list
                        item {
                            Text(
                                text = strings.featuredSurahsTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = SoftIvory,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                        items(featuredSurahs, key = { "feat_surah_${it.number}" }) { surah ->
                            val isCurrent = playback.surah.number == surah.number &&
                                playback.reciter.id == prefs.selectedReciterId
                            val isFav = "${prefs.selectedReciterId}:${surah.number}" in prefs.favorites
                            SurahRowCard(
                                surah = surah,
                                reciterSubtitle = null,
                                isArabic = isArabic,
                                strings = strings,
                                isCurrent = isCurrent,
                                isPlaying = isCurrent && playback.isPlaying,
                                isFavorite = isFav,
                                onPlay = {
                                    if (isCurrent) onTogglePlay()
                                    else onPlaySurah(prefs.selectedReciterId, surah.number, 0L)
                                },
                                onToggleFavorite = { onToggleFavorite(prefs.selectedReciterId, surah.number) },
                            )
                        }

                        // Ambient nature sound mixer card
                        item {
                            AmbientSoundCard(
                                prefs = prefs,
                                strings = strings,
                                isArabic = isArabic,
                                isQuranPlaying = playback.isPlaying,
                                ambientPlayingEffective = ambientPlayingEffective,
                                onSelectAmbient = onSelectAmbient,
                                onStopAll = onStopAllAmbient,
                                onSetVolume = onSetAmbientVolume,
                            )
                        }
                    }

                    // --- Full Reciters Library with Region / Style / Sort Filters ---
                    1 -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ReciterRegion.entries.forEach { region ->
                                        FilterGlassChip(
                                            label = if (isArabic) region.titleAr else region.titleEn,
                                            selected = selectedRegion == region,
                                            onClick = { selectedRegion = region },
                                            modifier = Modifier.testTag("filter_region_${region.name.lowercase()}"),
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ReciterStyleFilter.entries.forEach { style ->
                                        FilterGlassChip(
                                            label = if (isArabic) style.titleAr else style.titleEn,
                                            selected = selectedStyle == style,
                                            onClick = { selectedStyle = style },
                                            modifier = Modifier.testTag("filter_style_${style.name.lowercase()}"),
                                        )
                                    }
                                    LibrarySortOption.entries.forEach { sort ->
                                        FilterGlassChip(
                                            label = "${strings.sortLabel}: ${if (isArabic) sort.titleAr else sort.titleEn}",
                                            selected = selectedSort == sort,
                                            onClick = { selectedSort = sort },
                                            modifier = Modifier.testTag("filter_sort_${sort.name.lowercase()}"),
                                        )
                                    }
                                }
                            }
                        }

                        if (filteredReciters.isEmpty()) {
                            item {
                                LibraryEmptyStateCard(
                                    icon = Icons.Outlined.Search,
                                    title = strings.emptySearch,
                                    hint = "",
                                )
                            }
                        } else {
                            items(filteredReciters, key = { "lib_rec_${it.reciter.id}" }) { item ->
                                ReciterLibraryCard(
                                    item = item,
                                    isArabic = isArabic,
                                    strings = strings,
                                    isSelected = item.reciter.id == prefs.selectedReciterId,
                                    isFavorite = item.reciter.id in prefs.favoriteReciters,
                                    onOpenProfile = { onOpenReciterProfile(item.reciter.id) },
                                    onToggleFavorite = { onToggleFavoriteReciter(item.reciter.id) },
                                )
                            }
                        }
                    }

                    // --- All 114 Surahs ---
                    2 -> {
                        items(filteredSurahs, key = { "all_surah_${it.number}" }) { surah ->
                            val isCurrent = playback.surah.number == surah.number &&
                                playback.reciter.id == prefs.selectedReciterId
                            val isFav = "${prefs.selectedReciterId}:${surah.number}" in prefs.favorites
                            SurahRowCard(
                                surah = surah,
                                reciterSubtitle = null,
                                isArabic = isArabic,
                                strings = strings,
                                isCurrent = isCurrent,
                                isPlaying = isCurrent && playback.isPlaying,
                                isFavorite = isFav,
                                onPlay = {
                                    if (isCurrent) onTogglePlay()
                                    else onPlaySurah(prefs.selectedReciterId, surah.number, 0L)
                                },
                                onToggleFavorite = { onToggleFavorite(prefs.selectedReciterId, surah.number) },
                            )
                        }
                    }

                    // --- Favorites (Reciters + Surahs) ---
                    3 -> {
                        if (favoriteReciters.isEmpty() && favoriteSurahs.isEmpty()) {
                            item {
                                LibraryEmptyStateCard(
                                    icon = Icons.Outlined.FavoriteBorder,
                                    title = strings.emptyFavorites,
                                    hint = strings.emptyFavoritesHint,
                                )
                            }
                        } else {
                            if (favoriteReciters.isNotEmpty()) {
                                item {
                                    Text(
                                        text = strings.favoriteRecitersTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SoftGold,
                                    )
                                }
                                items(favoriteReciters, key = { "fav_rec_${it.reciter.id}" }) { item ->
                                    ReciterLibraryCard(
                                        item = item,
                                        isArabic = isArabic,
                                        strings = strings,
                                        isSelected = item.reciter.id == prefs.selectedReciterId,
                                        isFavorite = true,
                                        onOpenProfile = { onOpenReciterProfile(item.reciter.id) },
                                        onToggleFavorite = { onToggleFavoriteReciter(item.reciter.id) },
                                    )
                                }
                            }
                            if (favoriteSurahs.isNotEmpty()) {
                                item {
                                    Text(
                                        text = strings.favoriteSurahsTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SoftGold,
                                        modifier = Modifier.padding(top = 4.dp),
                                    )
                                }
                                items(favoriteSurahs, key = { "fav_${it.first.id}:${it.second.number}" }) { (reciter, surah) ->
                                    val isCurrent = playback.surah.number == surah.number && playback.reciter.id == reciter.id
                                    SurahRowCard(
                                        surah = surah,
                                        reciterSubtitle = if (isArabic) reciter.shortNameAr else reciter.shortNameEn,
                                        isArabic = isArabic,
                                        strings = strings,
                                        isCurrent = isCurrent,
                                        isPlaying = isCurrent && playback.isPlaying,
                                        isFavorite = true,
                                        onPlay = {
                                            if (isCurrent) onTogglePlay()
                                            else onPlaySurah(reciter.id, surah.number, 0L)
                                        },
                                        onToggleFavorite = { onToggleFavorite(reciter.id, surah.number) },
                                    )
                                }
                            }
                        }
                    }

                    // --- Recently Played ---
                    else -> {
                        val recents = prefs.recentlyPlayed
                        if (recents.isEmpty()) {
                            item {
                                LibraryEmptyStateCard(
                                    icon = Icons.Outlined.History,
                                    title = strings.emptyRecent,
                                    hint = strings.emptyRecentHint,
                                )
                            }
                        } else {
                            items(recents, key = { "recent_${it.reciterId}:${it.surahNumber}" }) { recent ->
                                val reciter = QuranCatalog.reciterById(recent.reciterId)
                                val surah = QuranCatalog.surahByNumber(recent.surahNumber)
                                val isCurrent = playback.surah.number == surah.number && playback.reciter.id == reciter.id
                                val isFav = "${reciter.id}:${surah.number}" in prefs.favorites
                                val reciterName = if (isArabic) reciter.shortNameAr else reciter.shortNameEn
                                val subtitle = if (recent.positionMs > 5000L) {
                                    "$reciterName • ${strings.resumeFromPrefix} ${formatAudioTime(recent.positionMs)}"
                                } else {
                                    reciterName
                                }
                                SurahRowCard(
                                    surah = surah,
                                    reciterSubtitle = subtitle,
                                    isArabic = isArabic,
                                    strings = strings,
                                    isCurrent = isCurrent,
                                    isPlaying = isCurrent && playback.isPlaying,
                                    isFavorite = isFav,
                                    onPlay = {
                                        if (isCurrent) onTogglePlay()
                                        else onPlaySurah(reciter.id, surah.number, recent.positionMs)
                                    },
                                    onToggleFavorite = { onToggleFavorite(reciter.id, surah.number) },
                                )
                            }
                        }
                    }
                }
            }

            // Transparent source attribution footer
            item {
                Text(
                    text = strings.catalogAttribution,
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmBeige.copy(alpha = 0.56f),
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            item { Spacer(modifier = Modifier.height(120.dp)) }
        }
    }
}

@Composable
private fun AmbientSoundCard(
    prefs: SukoonPreferences,
    strings: SukoonStrings,
    isArabic: Boolean,
    isQuranPlaying: Boolean,
    ambientPlayingEffective: Boolean,
    onSelectAmbient: (AmbientSoundType) -> Unit,
    onStopAll: () -> Unit,
    onSetVolume: (Float) -> Unit,
) {
    LiquidGlassSurface(
        shape = RoundedCornerShape(24.dp),
        cornerRadius = 24.dp,
        elevation = 12.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.ambientTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftIvory,
                    )
                    if (isQuranPlaying && prefs.muteAmbientDuringQuran && prefs.ambientSound != AmbientSoundType.NONE) {
                        Text(
                            text = strings.ambientMutedNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftGold.copy(alpha = 0.85f),
                        )
                    }
                }
                if (prefs.ambientSound != AmbientSoundType.NONE) {
                    FilterGlassChip(
                        label = strings.ambientOffAll,
                        selected = false,
                        onClick = onStopAll,
                        modifier = Modifier.testTag("ambient_stop_all"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AmbientSoundType.entries.forEach { sound ->
                    val selected = prefs.ambientSound == sound
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(18.dp),
                        cornerRadius = 18.dp,
                        accentGlow = selected,
                        elevation = 6.dp,
                        onClick = { onSelectAmbient(sound) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("ambient_chip_${sound.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = ambientIcon(sound),
                                contentDescription = null,
                                tint = if (selected) SoftGold else WarmBeige.copy(alpha = 0.78f),
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) sound.titleAr else sound.titleEn,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) SoftGold else SoftIvory.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }

            if (prefs.ambientSound != AmbientSoundType.NONE) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${strings.ambientVolumeLabel} (${(prefs.ambientVolume * 100).toInt()}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ambientPlayingEffective) WarmBeige else WarmBeige.copy(alpha = 0.55f),
                )
                Slider(
                    value = prefs.ambientVolume,
                    onValueChange = onSetVolume,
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

private fun ambientIcon(sound: AmbientSoundType): ImageVector = when (sound) {
    AmbientSoundType.NONE -> Icons.AutoMirrored.Rounded.VolumeOff
    AmbientSoundType.RAIN -> Icons.Rounded.Grain
    AmbientSoundType.FOREST -> Icons.Rounded.Forest
    AmbientSoundType.WATER -> Icons.Rounded.Water
    AmbientSoundType.OCEAN -> Icons.Rounded.Waves
    AmbientSoundType.WIND -> Icons.Rounded.Air
}
