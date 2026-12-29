package com.example.data

import androidx.annotation.DrawableRes

enum class AppLanguage(val isRtl: Boolean, val code: String) {
    ARABIC(true, "ar"),
    ENGLISH(false, "en"),
}

enum class AppTab {
    HOME,
    QURAN,
    ENVIRONMENTS,
    SETTINGS,
}

enum class TimerMode {
    COUNTDOWN,
    STOPWATCH,
}

enum class RepeatMode {
    NONE,
    REPEAT_SURAH,
    PLAYLIST,
}

enum class ReciterRegion(val titleAr: String, val titleEn: String) {
    ALL("الكل", "All"),
    EGYPT("مصر", "Egypt"),
    SAUDI_GULF("السعودية والخليج", "Saudi & Gulf"),
    OTHER("العالم الإسلامي", "Muslim World"),
}

enum class ReciterStyleFilter(val titleAr: String, val titleEn: String) {
    ALL("الكل", "All"),
    MURATTAL("مرتل", "Murattal"),
    MUJAWWAD("مجود", "Mujawwad"),
}

enum class LibrarySortOption(val titleAr: String, val titleEn: String) {
    CURATED("مختار", "Curated"),
    NAME("الاسم", "Name"),
    AVAILABLE_COUNT("عدد السور", "Surahs"),
}

enum class AmbientEffectType {
    NONE,
    MIST,
    STARS,
    RAIN,
    GLOW,
    RIPPLES,
}

enum class AmbientSoundType(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
) {
    NONE("none", "بلا صوت", "Off", "هدوء تام", "Pure silence"),
    RAIN("rain", "مطر هادئ", "Gentle Rain", "قطرات مطر ناعمة", "Soft falling rainfall"),
    FOREST("forest", "أجواء الغابة", "Forest", "نسيم بين الأشجار", "Breeze through pines"),
    WATER("water", "ماء جارٍ", "Flowing Water", "خرير جدول هادئ", "Soft woodland stream"),
    OCEAN("ocean", "أمواج البحر", "Ocean Waves", "أمواج متهادية", "Calm rolling tide"),
    WIND("wind", "رياح ساكنة", "Quiet Wind", "هبوب ليلي لطيف", "Gentle night breeze"),
}

data class EnvironmentScene(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    @param:DrawableRes val imageRes: Int,
    val effect: AmbientEffectType,
    val isLightScene: Boolean,
    val recommendedAmbient: AmbientSoundType,
    val scrimAlpha: Float = 0.50f,
)

/**
 * Represents a real, live-resolved Moshaf (recitation edition) returned by the official audio provider.
 */
data class RecitationEdition(
    val id: String,
    val nameAr: String,
    val riwayahAr: String,
    val styleLabelAr: String,
    val isMujawwad: Boolean,
    val serverUrl: String,
    val availableSurahs: Set<Int>,
    val providerName: String,
) {
    fun urlForSurah(surah: Surah): String {
        val base = if (serverUrl.endsWith("/")) serverUrl else "$serverUrl/"
        return "$base${surah.paddedNumber}.mp3"
    }
}

data class Reciter(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val shortNameAr: String,
    val shortNameEn: String,
    val styleAr: String,
    val styleEn: String,
    val region: ReciterRegion,
    val bioAr: String,
    val bioEn: String,
    val apiMatchKeywords: List<String>,
    val preferredMoshafKeywords: List<String> = emptyList(),
    val tags: Set<String> = emptySet(),
    val isDynamic: Boolean = false,
)

data class ResolvedReciter(
    val reciter: Reciter,
    val editions: List<RecitationEdition>,
) {
    val isAvailable: Boolean get() = editions.isNotEmpty()
    val defaultEdition: RecitationEdition? get() = editions.firstOrNull()
    val hasMujawwad: Boolean get() = editions.any { it.isMujawwad }
    val hasMurattal: Boolean get() = editions.any { !it.isMujawwad }
    val totalAvailableSurahs: Int get() = editions.maxOfOrNull { it.availableSurahs.size } ?: 0
}

data class Surah(
    val number: Int,
    val nameAr: String,
    val nameEn: String,
    val ayahCount: Int,
    val isMeccan: Boolean,
) {
    val paddedNumber: String get() = number.toString().padStart(3, '0')
}

data class FeaturedRecitationItem(
    val reciterId: String,
    val surahNumber: Int,
    val noteAr: String,
    val noteEn: String,
    val preferMujawwad: Boolean = false,
)

data class FeaturedCollection(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val items: List<FeaturedRecitationItem>,
)

data class RecentRecitation(
    val reciterId: String,
    val surahNumber: Int,
    val positionMs: Long,
    val timestampMs: Long,
    val editionId: String = "",
)

data class SukoonPreferences(
    val language: AppLanguage = AppLanguage.ARABIC,
    val darkTheme: Boolean = true,
    val selectedEnvironmentId: String = "forest",
    val ambientEffectsEnabled: Boolean = true,
    val defaultTimerMode: TimerMode = TimerMode.COUNTDOWN,
    val defaultDurationMinutes: Int = 30,
    val autoPlayQuranOnSessionStart: Boolean = false,
    val autoStopQuranOnTimerFinish: Boolean = true,
    val timerNotificationsEnabled: Boolean = true,
    val selectedReciterId: String = "minshawi",
    val selectedEditionId: String = "",
    val selectedSurahNumber: Int = 18,
    val quranVolume: Float = 0.85f,
    val playbackSpeed: Float = 1.0f,
    val shuffleEnabled: Boolean = false,
    val ambientSound: AmbientSoundType = AmbientSoundType.NONE,
    val ambientVolume: Float = 0.25f,
    val muteAmbientDuringQuran: Boolean = true,
    val repeatMode: RepeatMode = RepeatMode.PLAYLIST,
    val lastPositionMs: Long = 0L,
    val favorites: Set<String> = emptySet(),
    val favoriteReciters: Set<String> = emptySet(),
    val recentlyPlayed: List<RecentRecitation> = emptyList(),
)

sealed interface CatalogLoadState {
    data object Loading : CatalogLoadState
    data class Ready(
        val reciters: List<ResolvedReciter>,
        val providerName: String,
        val totalLiveReciters: Int,
    ) : CatalogLoadState
    data class Unavailable(
        val reasonAr: String,
        val reasonEn: String,
    ) : CatalogLoadState
}

sealed interface AudioSourceResult {
    data class Ready(
        val url: String,
        val providerName: String,
        val serverLabel: String,
        val editionId: String,
        val riwayahLabel: String,
    ) : AudioSourceResult
    data class Unavailable(val reasonAr: String, val reasonEn: String) : AudioSourceResult
}
