package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sukoonDataStore: DataStore<Preferences> by preferencesDataStore(name = "sukoon_prefs")

class SukoonPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val ENVIRONMENT_ID = stringPreferencesKey("environment_id")
        val AMBIENT_EFFECTS = booleanPreferencesKey("ambient_effects")
        val TIMER_MODE = stringPreferencesKey("timer_mode")
        val DEFAULT_DURATION = intPreferencesKey("default_duration")
        val AUTO_PLAY_ON_START = booleanPreferencesKey("auto_play_on_start")
        val AUTO_STOP_ON_FINISH = booleanPreferencesKey("auto_stop_on_finish")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val EDITION_ID = stringPreferencesKey("edition_id")
        val SURAH_NUMBER = intPreferencesKey("surah_number")
        val QURAN_VOLUME = floatPreferencesKey("quran_volume")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val AMBIENT_SOUND = stringPreferencesKey("ambient_sound")
        val AMBIENT_VOLUME = floatPreferencesKey("ambient_volume")
        val MUTE_AMBIENT_WITH_QURAN = booleanPreferencesKey("mute_ambient_with_quran")
        val REPEAT_MODE = stringPreferencesKey("repeat_mode")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")
        val FAVORITES = stringSetPreferencesKey("favorites")
        val FAVORITE_RECITERS = stringSetPreferencesKey("favorite_reciters")
        val RECENTLY_PLAYED = stringPreferencesKey("recently_played")
    }

    val preferencesFlow: Flow<SukoonPreferences> = context.sukoonDataStore.data.map { prefs ->
        val language = prefs[Keys.LANGUAGE]?.let { code ->
            AppLanguage.entries.firstOrNull { it.code == code }
        } ?: AppLanguage.ARABIC

        val timerMode = prefs[Keys.TIMER_MODE]?.let { name ->
            TimerMode.entries.firstOrNull { it.name == name }
        } ?: TimerMode.COUNTDOWN

        val repeatMode = prefs[Keys.REPEAT_MODE]?.let { name ->
            RepeatMode.entries.firstOrNull { it.name == name }
        } ?: RepeatMode.PLAYLIST

        val ambientSound = prefs[Keys.AMBIENT_SOUND]?.let { id ->
            AmbientSoundType.entries.firstOrNull { it.id == id }
        } ?: AmbientSoundType.NONE

        val recents = parseRecents(prefs[Keys.RECENTLY_PLAYED].orEmpty())

        SukoonPreferences(
            language = language,
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            selectedEnvironmentId = prefs[Keys.ENVIRONMENT_ID] ?: "forest",
            ambientEffectsEnabled = prefs[Keys.AMBIENT_EFFECTS] ?: true,
            defaultTimerMode = timerMode,
            defaultDurationMinutes = (prefs[Keys.DEFAULT_DURATION] ?: 30).coerceIn(1, 240),
            autoPlayQuranOnSessionStart = prefs[Keys.AUTO_PLAY_ON_START] ?: false,
            autoStopQuranOnTimerFinish = prefs[Keys.AUTO_STOP_ON_FINISH] ?: true,
            timerNotificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            selectedReciterId = prefs[Keys.RECITER_ID] ?: "minshawi",
            selectedEditionId = prefs[Keys.EDITION_ID] ?: "",
            selectedSurahNumber = (prefs[Keys.SURAH_NUMBER] ?: 18).coerceIn(1, 114),
            quranVolume = (prefs[Keys.QURAN_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            playbackSpeed = (prefs[Keys.PLAYBACK_SPEED] ?: 1.0f).coerceIn(0.75f, 1.5f),
            shuffleEnabled = prefs[Keys.SHUFFLE_ENABLED] ?: false,
            ambientSound = ambientSound,
            ambientVolume = (prefs[Keys.AMBIENT_VOLUME] ?: 0.25f).coerceIn(0f, 1f),
            muteAmbientDuringQuran = prefs[Keys.MUTE_AMBIENT_WITH_QURAN] ?: true,
            repeatMode = repeatMode,
            lastPositionMs = (prefs[Keys.LAST_POSITION_MS] ?: 0L).coerceAtLeast(0L),
            favorites = prefs[Keys.FAVORITES] ?: emptySet(),
            favoriteReciters = prefs[Keys.FAVORITE_RECITERS] ?: emptySet(),
            recentlyPlayed = recents,
        )
    }

    suspend fun setLanguage(language: AppLanguage) = update { it[Keys.LANGUAGE] = language.code }
    suspend fun setDarkTheme(dark: Boolean) = update { it[Keys.DARK_THEME] = dark }
    suspend fun setEnvironment(id: String) = update { it[Keys.ENVIRONMENT_ID] = id }
    suspend fun setAmbientEffects(enabled: Boolean) = update { it[Keys.AMBIENT_EFFECTS] = enabled }
    suspend fun setTimerMode(mode: TimerMode) = update { it[Keys.TIMER_MODE] = mode.name }
    suspend fun setDefaultDuration(minutes: Int) = update { it[Keys.DEFAULT_DURATION] = minutes.coerceIn(1, 240) }
    suspend fun setAutoPlayOnStart(enabled: Boolean) = update { it[Keys.AUTO_PLAY_ON_START] = enabled }
    suspend fun setAutoStopOnFinish(enabled: Boolean) = update { it[Keys.AUTO_STOP_ON_FINISH] = enabled }
    suspend fun setNotificationsEnabled(enabled: Boolean) = update { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    suspend fun setReciter(id: String) = update { it[Keys.RECITER_ID] = id }
    suspend fun setEditionId(id: String) = update { it[Keys.EDITION_ID] = id }
    suspend fun setSurah(number: Int) = update { it[Keys.SURAH_NUMBER] = number.coerceIn(1, 114) }
    suspend fun setQuranVolume(volume: Float) = update { it[Keys.QURAN_VOLUME] = volume.coerceIn(0f, 1f) }
    suspend fun setPlaybackSpeed(speed: Float) = update { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.75f, 1.5f) }
    suspend fun setShuffleEnabled(enabled: Boolean) = update { it[Keys.SHUFFLE_ENABLED] = enabled }
    suspend fun setAmbientSound(sound: AmbientSoundType) = update { it[Keys.AMBIENT_SOUND] = sound.id }
    suspend fun setAmbientVolume(volume: Float) = update { it[Keys.AMBIENT_VOLUME] = volume.coerceIn(0f, 1f) }
    suspend fun setMuteAmbientDuringQuran(enabled: Boolean) = update { it[Keys.MUTE_AMBIENT_WITH_QURAN] = enabled }
    suspend fun setRepeatMode(mode: RepeatMode) = update { it[Keys.REPEAT_MODE] = mode.name }
    suspend fun setLastPosition(positionMs: Long) = update { it[Keys.LAST_POSITION_MS] = positionMs.coerceAtLeast(0L) }

    suspend fun toggleFavorite(reciterId: String, surahNumber: Int) {
        val key = "$reciterId:$surahNumber"
        context.sukoonDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(key)) current.remove(key)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun toggleFavoriteReciter(reciterId: String) {
        context.sukoonDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_RECITERS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(reciterId)) current.remove(reciterId)
            prefs[Keys.FAVORITE_RECITERS] = current
        }
    }

    suspend fun recordRecent(
        reciterId: String,
        surahNumber: Int,
        positionMs: Long,
        editionId: String = "",
    ) {
        context.sukoonDataStore.edit { prefs ->
            val existing = parseRecents(prefs[Keys.RECENTLY_PLAYED].orEmpty())
                .filterNot { it.reciterId == reciterId && it.surahNumber == surahNumber }
            val updated = listOf(
                RecentRecitation(
                    reciterId = reciterId,
                    surahNumber = surahNumber,
                    positionMs = positionMs.coerceAtLeast(0L),
                    timestampMs = System.currentTimeMillis(),
                    editionId = editionId,
                )
            ) + existing
            prefs[Keys.RECENTLY_PLAYED] = serializeRecents(updated.take(20))
        }
    }

    suspend fun resetAll() {
        context.sukoonDataStore.edit { it.clear() }
    }

    private suspend fun update(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.sukoonDataStore.edit(block)
    }

    private fun serializeRecents(list: List<RecentRecitation>): String =
        list.joinToString(";") {
            "${it.reciterId}|${it.surahNumber}|${it.positionMs}|${it.timestampMs}|${it.editionId}"
        }

    private fun parseRecents(raw: String): List<RecentRecitation> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size < 4) return@mapNotNull null
            val surah = parts[1].toIntOrNull() ?: return@mapNotNull null
            val pos = parts[2].toLongOrNull() ?: 0L
            val ts = parts[3].toLongOrNull() ?: 0L
            val editionId = parts.getOrNull(4).orEmpty()
            RecentRecitation(parts[0], surah, pos, ts, editionId)
        }
    }
}
