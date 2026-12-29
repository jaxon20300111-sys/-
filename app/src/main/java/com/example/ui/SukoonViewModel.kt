package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientSoundEngine
import com.example.audio.QuranAudioEngine
import com.example.audio.QuranPlaybackState
import com.example.data.AmbientSoundType
import com.example.data.AppLanguage
import com.example.data.AppTab
import com.example.data.CatalogLoadState
import com.example.data.FeaturedRecitationItem
import com.example.data.Mp3QuranAudioSourceProvider
import com.example.data.QuranCatalog
import com.example.data.RecitationEdition
import com.example.data.RepeatMode
import com.example.data.SukoonEnvironments
import com.example.data.SukoonPreferences
import com.example.data.SukoonPreferencesRepository
import com.example.data.TimerMode
import com.example.data.stringsFor
import com.example.timer.TimerEngine
import com.example.timer.TimerNotificationHelper
import com.example.timer.TimerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class SukoonViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = SukoonPreferencesRepository(application)
    private val audioSourceProvider = Mp3QuranAudioSourceProvider()

    val preferences: StateFlow<SukoonPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SukoonPreferences(),
    )

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _isFocusSessionOpen = MutableStateFlow(false)
    val isFocusSessionOpen: StateFlow<Boolean> = _isFocusSessionOpen.asStateFlow()

    private val _isFullPlayerOpen = MutableStateFlow(false)
    val isFullPlayerOpen: StateFlow<Boolean> = _isFullPlayerOpen.asStateFlow()

    private val _openProfileReciterId = MutableStateFlow<String?>(null)
    val openProfileReciterId: StateFlow<String?> = _openProfileReciterId.asStateFlow()

    private val _catalogState = MutableStateFlow<CatalogLoadState>(CatalogLoadState.Loading)
    val catalogState: StateFlow<CatalogLoadState> = _catalogState.asStateFlow()

    private val _showCustomDurationDialog = MutableStateFlow(false)
    val showCustomDurationDialog: StateFlow<Boolean> = _showCustomDurationDialog.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _ambientPlayingEffective = MutableStateFlow(false)
    val ambientPlayingEffective: StateFlow<Boolean> = _ambientPlayingEffective.asStateFlow()

    private val ambientEngine = AmbientSoundEngine(viewModelScope)

    private val audioEngine = QuranAudioEngine(
        context = application,
        sourceProvider = audioSourceProvider,
        scope = viewModelScope,
        onTrackCompleted = ::handleTrackCompleted,
        onSkipNext = ::nextSurah,
        onSkipPrevious = ::previousSurah,
        onPositionSnapshot = { reciterId, surahNumber, positionMs, editionId ->
            viewModelScope.launch {
                prefsRepo.setLastPosition(positionMs)
                if (editionId.isNotBlank()) prefsRepo.setEditionId(editionId)
                prefsRepo.recordRecent(reciterId, surahNumber, positionMs, editionId)
            }
        },
        onPlaybackStarted = {
            if (preferences.value.muteAmbientDuringQuran) {
                ambientEngine.stop()
                _ambientPlayingEffective.value = false
            }
        },
    )
    val playbackState: StateFlow<QuranPlaybackState> = audioEngine.state

    private val timerEngine = TimerEngine(
        scope = viewModelScope,
        onCountdownFinished = ::handleTimerFinished,
    )
    val timerState: StateFlow<TimerState> = timerEngine.state

    private var initialHydrated = false

    init {
        TimerNotificationHelper.ensureChannel(application)
        viewModelScope.launch {
            _catalogState.value = audioSourceProvider.loadCatalog()
        }
        viewModelScope.launch {
            // Hydrate from real persisted DataStore emission (never the default placeholder!)
            val initialPrefs = prefsRepo.preferencesFlow.first()
            audioEngine.setVolume(initialPrefs.quranVolume)
            audioEngine.setPlaybackSpeed(initialPrefs.playbackSpeed)
            timerEngine.configureInitial(initialPrefs.defaultTimerMode, initialPrefs.defaultDurationMinutes)
            audioEngine.selectTrackMetadata(
                reciter = QuranCatalog.reciterById(initialPrefs.selectedReciterId),
                surah = QuranCatalog.surahByNumber(initialPrefs.selectedSurahNumber),
                savedPositionMs = initialPrefs.lastPositionMs,
                editionId = initialPrefs.selectedEditionId,
            )
            initialHydrated = true
            syncAmbientEngine(initialPrefs)

            prefsRepo.preferencesFlow.collect { prefs ->
                audioEngine.setVolume(prefs.quranVolume)
                audioEngine.setPlaybackSpeed(prefs.playbackSpeed)
                syncAmbientEngine(prefs)
            }
        }
        viewModelScope.launch {
            playbackState.collect {
                if (initialHydrated) {
                    syncAmbientEngine(preferences.value)
                }
            }
        }
    }

    private fun syncAmbientEngine(prefs: SukoonPreferences) {
        val isQuranPlaying = playbackState.value.isPlaying
        val shouldSilenceForQuran = prefs.muteAmbientDuringQuran && isQuranPlaying
        val shouldPlay = prefs.ambientSound != AmbientSoundType.NONE && !shouldSilenceForQuran
        ambientEngine.update(
            sound = prefs.ambientSound,
            volume = prefs.ambientVolume,
            enabled = shouldPlay,
        )
        _ambientPlayingEffective.value = shouldPlay
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun openFocusSession() {
        _isFocusSessionOpen.value = true
    }

    fun closeFocusSession() {
        _isFocusSessionOpen.value = false
    }

    fun openFullPlayer() {
        _isFullPlayerOpen.value = true
    }

    fun closeFullPlayer() {
        _isFullPlayerOpen.value = false
    }

    fun openReciterProfile(reciterId: String) {
        _openProfileReciterId.value = reciterId
    }

    fun closeReciterProfile() {
        _openProfileReciterId.value = null
    }

    fun setCustomDurationDialogVisible(visible: Boolean) {
        _showCustomDurationDialog.value = visible
    }

    fun clearBannerMessage() {
        _bannerMessage.value = null
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            _catalogState.value = CatalogLoadState.Loading
            _catalogState.value = audioSourceProvider.loadCatalog()
        }
    }

    fun getEditionsForReciter(reciterId: String): List<RecitationEdition> =
        audioSourceProvider.getEditionsForReciter(reciterId)

    // Timer actions
    fun setTimerMode(mode: TimerMode) {
        timerEngine.setMode(mode)
        viewModelScope.launch { prefsRepo.setTimerMode(mode) }
    }

    fun selectPresetDuration(minutes: Int) {
        timerEngine.setDurationMinutes(minutes)
        viewModelScope.launch {
            prefsRepo.setTimerMode(TimerMode.COUNTDOWN)
            prefsRepo.setDefaultDuration(minutes)
        }
    }

    fun startOrPauseTimer() {
        val st = timerState.value
        if (st.isRunning) {
            timerEngine.pause()
        } else {
            val freshStart = !st.isPaused
            timerEngine.startOrResume()
            if (freshStart && preferences.value.autoPlayQuranOnSessionStart && !playbackState.value.isPlaying) {
                val prefs = preferences.value
                playSurah(
                    reciterId = prefs.selectedReciterId,
                    surahNumber = prefs.selectedSurahNumber,
                    resumeFromMs = prefs.lastPositionMs,
                    preferredEditionId = prefs.selectedEditionId,
                )
            }
        }
    }

    fun resetTimer() {
        timerEngine.reset()
    }

    private fun handleTimerFinished() {
        val prefs = preferences.value
        val strings = stringsFor(prefs.language)
        if (prefs.autoStopQuranOnTimerFinish && playbackState.value.isPlaying) {
            audioEngine.pause()
        }
        if (prefs.timerNotificationsEnabled) {
            TimerNotificationHelper.showSessionComplete(
                context = getApplication(),
                title = strings.timerFinishedTitle,
                body = strings.timerFinishedBody,
            )
        }
        _bannerMessage.value = strings.timerFinishedTitle
    }

    // Quran library & player actions
    fun selectReciter(reciterId: String) {
        val reciter = QuranCatalog.reciterById(reciterId)
        val currentSurah = playbackState.value.surah
        val wasPlaying = playbackState.value.isPlaying
        viewModelScope.launch {
            prefsRepo.setReciter(reciterId)
            prefsRepo.setEditionId("")
            prefsRepo.setLastPosition(0L)
        }
        if (wasPlaying) {
            audioEngine.play(reciter, currentSurah, 0L, preferredEditionId = "")
        } else {
            audioEngine.selectTrackMetadata(reciter, currentSurah, 0L, editionId = "")
        }
    }

    fun selectEdition(reciterId: String, editionId: String) {
        val reciter = QuranCatalog.reciterById(reciterId)
        val editions = audioSourceProvider.getEditionsForReciter(reciterId)
        val edition = editions.firstOrNull { it.id == editionId } ?: return
        val currentSurah = playbackState.value.surah
        val targetSurah = if (currentSurah.number in edition.availableSurahs) {
            currentSurah
        } else {
            QuranCatalog.surahByNumber(edition.availableSurahs.minOrNull() ?: 1)
        }
        viewModelScope.launch {
            prefsRepo.setReciter(reciterId)
            prefsRepo.setEditionId(editionId)
            prefsRepo.setSurah(targetSurah.number)
            prefsRepo.setLastPosition(0L)
        }
        if (playbackState.value.isPlaying) {
            audioEngine.play(reciter, targetSurah, 0L, preferredEditionId = editionId)
        } else {
            audioEngine.selectTrackMetadata(reciter, targetSurah, 0L, editionId = editionId)
        }
    }

    fun playSurah(
        reciterId: String,
        surahNumber: Int,
        resumeFromMs: Long = 0L,
        preferredEditionId: String = "",
        preferMujawwad: Boolean = false,
    ) {
        val reciter = QuranCatalog.reciterById(reciterId)
        val surah = QuranCatalog.surahByNumber(surahNumber)
        val effectiveEditionId = preferredEditionId.ifBlank {
            if (preferences.value.selectedReciterId == reciter.id && !preferMujawwad) {
                preferences.value.selectedEditionId
            } else {
                ""
            }
        }
        viewModelScope.launch {
            prefsRepo.setReciter(reciter.id)
            prefsRepo.setSurah(surah.number)
            if (effectiveEditionId.isNotBlank()) {
                prefsRepo.setEditionId(effectiveEditionId)
            } else {
                prefsRepo.setEditionId("")
            }
            prefsRepo.recordRecent(reciter.id, surah.number, resumeFromMs, effectiveEditionId)
        }
        if (preferences.value.muteAmbientDuringQuran) {
            ambientEngine.stop()
            _ambientPlayingEffective.value = false
        }
        audioEngine.play(
            reciter = reciter,
            surah = surah,
            resumeFromMs = resumeFromMs,
            preferredEditionId = effectiveEditionId,
            preferMujawwad = preferMujawwad,
        )
    }

    fun playFeatured(item: FeaturedRecitationItem) {
        playSurah(
            reciterId = item.reciterId,
            surahNumber = item.surahNumber,
            resumeFromMs = 0L,
            preferMujawwad = item.preferMujawwad,
        )
    }

    fun togglePlayPause() {
        val st = playbackState.value
        if (!st.isPlaying && preferences.value.muteAmbientDuringQuran) {
            ambientEngine.stop()
            _ambientPlayingEffective.value = false
        }
        audioEngine.togglePlayPause()
    }

    fun retryPlayback() {
        val st = playbackState.value
        viewModelScope.launch {
            _catalogState.value = CatalogLoadState.Loading
            _catalogState.value = audioSourceProvider.loadCatalog()
            audioEngine.play(st.reciter, st.surah, st.positionMs, preferredEditionId = st.editionId)
        }
    }

    fun seekTo(positionMs: Long) = audioEngine.seekTo(positionMs)
    fun seekForward() = audioEngine.seekBy(10_000L)
    fun seekBackward() = audioEngine.seekBy(-10_000L)

    fun nextSurah() {
        val current = playbackState.value
        val available = availableSurahsForCurrent(current)
        if (available.isEmpty()) return
        val nextNum = if (preferences.value.shuffleEnabled && available.size > 1) {
            val candidates = available.filterNot { it == current.surah.number }
            candidates[Random.nextInt(candidates.size)]
        } else {
            val idx = available.indexOf(current.surah.number)
            if (idx == -1 || idx + 1 >= available.size) available.first() else available[idx + 1]
        }
        playSurah(current.reciter.id, nextNum, 0L, preferredEditionId = current.editionId)
    }

    fun previousSurah() {
        val current = playbackState.value
        if (current.positionMs > 5000L) {
            audioEngine.seekTo(0L)
            return
        }
        val available = availableSurahsForCurrent(current)
        if (available.isEmpty()) return
        val idx = available.indexOf(current.surah.number)
        val prevNum = if (idx <= 0) available.last() else available[idx - 1]
        playSurah(current.reciter.id, prevNum, 0L, preferredEditionId = current.editionId)
    }

    private fun availableSurahsForCurrent(current: QuranPlaybackState): List<Int> {
        val editions = audioSourceProvider.getEditionsForReciter(current.reciter.id)
        val matched = editions.firstOrNull { it.id == current.editionId } ?: editions.firstOrNull()
        return matched?.availableSurahs?.sorted() ?: (1..114).toList()
    }

    fun cycleRepeatMode() {
        val next = when (preferences.value.repeatMode) {
            RepeatMode.PLAYLIST -> RepeatMode.REPEAT_SURAH
            RepeatMode.REPEAT_SURAH -> RepeatMode.NONE
            RepeatMode.NONE -> RepeatMode.PLAYLIST
        }
        viewModelScope.launch { prefsRepo.setRepeatMode(next) }
    }

    fun toggleShuffle() {
        val next = !preferences.value.shuffleEnabled
        viewModelScope.launch { prefsRepo.setShuffleEnabled(next) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        audioEngine.setPlaybackSpeed(clamped)
        viewModelScope.launch { prefsRepo.setPlaybackSpeed(clamped) }
    }

    fun setQuranVolume(volume: Float) {
        audioEngine.setVolume(volume)
        viewModelScope.launch { prefsRepo.setQuranVolume(volume) }
    }

    fun toggleFavorite(reciterId: String, surahNumber: Int) {
        viewModelScope.launch { prefsRepo.toggleFavorite(reciterId, surahNumber) }
    }

    fun toggleFavoriteReciter(reciterId: String) {
        viewModelScope.launch { prefsRepo.toggleFavoriteReciter(reciterId) }
    }

    private fun handleTrackCompleted() {
        val st = playbackState.value
        when (preferences.value.repeatMode) {
            RepeatMode.REPEAT_SURAH -> playSurah(st.reciter.id, st.surah.number, 0L, preferredEditionId = st.editionId)
            RepeatMode.PLAYLIST -> nextSurah()
            RepeatMode.NONE -> Unit
        }
    }

    // Ambient sound actions
    fun selectAmbientSound(sound: AmbientSoundType) {
        viewModelScope.launch { prefsRepo.setAmbientSound(sound) }
    }

    fun stopAllAmbient() {
        ambientEngine.stop()
        _ambientPlayingEffective.value = false
        viewModelScope.launch { prefsRepo.setAmbientSound(AmbientSoundType.NONE) }
    }

    fun setAmbientVolume(volume: Float) {
        viewModelScope.launch { prefsRepo.setAmbientVolume(volume) }
    }

    // Environments & Settings
    fun selectEnvironment(id: String) {
        val valid = SukoonEnvironments.byId(id).id
        viewModelScope.launch { prefsRepo.setEnvironment(valid) }
    }

    fun setAmbientEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAmbientEffects(enabled) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(dark) }
    }

    fun setAutoPlayOnStart(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoPlayOnStart(enabled) }
    }

    fun setAutoStopOnFinish(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoStopOnFinish(enabled) }
    }

    fun setMuteAmbientDuringQuran(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setMuteAmbientDuringQuran(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setNotificationsEnabled(enabled) }
    }

    fun resetPreferences() {
        ambientEngine.stop()
        _ambientPlayingEffective.value = false
        audioEngine.pause()
        audioEngine.setPlaybackSpeed(1.0f)
        timerEngine.reset()
        viewModelScope.launch {
            prefsRepo.resetAll()
            timerEngine.configureInitial(TimerMode.COUNTDOWN, 30)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerEngine.release()
        audioEngine.release()
        ambientEngine.stop()
    }
}
