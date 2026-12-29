package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaMetadata
import android.media.MediaPlayer
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.PowerManager
import com.example.data.AudioSourceResult
import com.example.data.QuranAudioSourceProvider
import com.example.data.QuranCatalog
import com.example.data.Reciter
import com.example.data.Surah
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuranPlaybackState(
    val reciter: Reciter = QuranCatalog.reciters.first(),
    val surah: Surah = QuranCatalog.surahByNumber(18),
    val editionId: String = "",
    val riwayahLabel: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isPrepared: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 0.85f,
    val playbackSpeed: Float = 1.0f,
    val sourceLabel: String = "",
    val errorAr: String? = null,
    val errorEn: String? = null,
) {
    val progress: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

/**
 * Real streaming Quran recitation audio engine backed by Android MediaPlayer and MediaSession
 * for lock-screen & system media controls. Strictly uses resolved URLs from QuranAudioSourceProvider.
 */
class QuranAudioEngine(
    private val context: Context,
    private val sourceProvider: QuranAudioSourceProvider,
    private val scope: CoroutineScope,
    private val onTrackCompleted: () -> Unit,
    private val onSkipNext: () -> Unit,
    private val onSkipPrevious: () -> Unit,
    private val onPositionSnapshot: (reciterId: String, surahNumber: Int, positionMs: Long, editionId: String) -> Unit,
    private val onPlaybackStarted: () -> Unit,
) {
    private val _state = MutableStateFlow(QuranPlaybackState())
    val state: StateFlow<QuranPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var mediaSession: MediaSession? = null
    private var loadJob: Job? = null
    private var progressJob: Job? = null
    private var activeStreamKey: String? = null
    private var lastSnapshotMs: Long = 0L
    private var pendingSeekMs: Long = 0L

    init {
        initMediaSession()
    }

    private fun initMediaSession() {
        runCatching {
            mediaSession = MediaSession(context, "SukoonQuranSession").apply {
                setCallback(object : MediaSession.Callback() {
                    override fun onPlay() {
                        togglePlayPause()
                    }

                    override fun onPause() {
                        pause()
                    }

                    override fun onSeekTo(pos: Long) {
                        seekTo(pos)
                    }

                    override fun onSkipToNext() {
                        onSkipNext()
                    }

                    override fun onSkipToPrevious() {
                        onSkipPrevious()
                    }
                })
                isActive = true
            }
        }
    }

    fun selectTrackMetadata(
        reciter: Reciter,
        surah: Surah,
        savedPositionMs: Long = 0L,
        editionId: String = "",
    ) {
        val currentKey = "${reciter.id}:${surah.number}:$editionId"
        if (activeStreamKey == currentKey && (_state.value.isPrepared || _state.value.isBuffering)) return
        if (activeStreamKey != null && activeStreamKey != currentKey) {
            loadJob?.cancel()
            releasePlayerOnly()
            activeStreamKey = null
        }
        _state.update {
            it.copy(
                reciter = reciter,
                surah = surah,
                editionId = editionId,
                riwayahLabel = "",
                isPlaying = false,
                isBuffering = false,
                isPrepared = false,
                positionMs = savedPositionMs.coerceAtLeast(0L),
                durationMs = 0L,
                errorAr = null,
                errorEn = null,
            )
        }
        updateMediaSessionMetadata(reciter, surah, 0L)
        updatePlaybackSessionState()
    }

    fun play(
        reciter: Reciter,
        surah: Surah,
        resumeFromMs: Long = 0L,
        preferredEditionId: String = "",
        preferMujawwad: Boolean = false,
    ) {
        val key = "${reciter.id}:${surah.number}:$preferredEditionId:$preferMujawwad"
        val existing = mediaPlayer
        if (activeStreamKey == key && existing != null && _state.value.isPrepared) {
            onPlaybackStarted()
            runCatching {
                if (resumeFromMs > 0L && kotlin.math.abs(existing.currentPosition - resumeFromMs) > 2000L) {
                    existing.seekTo(resumeFromMs.toInt())
                }
                applyPlaybackSpeed(existing, _state.value.playbackSpeed)
                existing.start()
                _state.update { it.copy(isPlaying = true, isBuffering = false, errorAr = null, errorEn = null) }
                updatePlaybackSessionState()
                startProgressLoop()
            }
            return
        }

        loadJob?.cancel()
        releasePlayerOnly()
        activeStreamKey = key
        pendingSeekMs = resumeFromMs.coerceAtLeast(0L)

        _state.update {
            it.copy(
                reciter = reciter,
                surah = surah,
                editionId = preferredEditionId,
                isPlaying = false,
                isBuffering = true,
                isPrepared = false,
                positionMs = pendingSeekMs,
                durationMs = 0L,
                errorAr = null,
                errorEn = null,
            )
        }
        updateMediaSessionMetadata(reciter, surah, 0L)
        updatePlaybackSessionState()

        loadJob = scope.launch {
            when (val result = sourceProvider.resolveSurahUrl(reciter, surah, preferredEditionId, preferMujawwad)) {
                is AudioSourceResult.Unavailable -> {
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            isPrepared = false,
                            errorAr = result.reasonAr,
                            errorEn = result.reasonEn,
                        )
                    }
                    updatePlaybackSessionState()
                }
                is AudioSourceResult.Ready -> {
                    _state.update {
                        it.copy(
                            sourceLabel = result.serverLabel,
                            editionId = result.editionId,
                            riwayahLabel = result.riwayahLabel,
                        )
                    }
                    prepareAndStartMediaPlayer(reciter, surah, result.url, result.editionId)
                }
            }
        }
    }

    private fun prepareAndStartMediaPlayer(
        reciter: Reciter,
        surah: Surah,
        url: String,
        editionId: String,
    ) {
        try {
            val mp = MediaPlayer().apply {
                setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                val vol = _state.value.volume
                setVolume(vol, vol)
                setDataSource(url)

                setOnPreparedListener { player ->
                    val duration = player.duration.toLong().coerceAtLeast(0L)
                    if (pendingSeekMs in 1 until duration) {
                        runCatching { player.seekTo(pendingSeekMs.toInt()) }
                    }
                    pendingSeekMs = 0L
                    onPlaybackStarted()
                    applyPlaybackSpeed(player, _state.value.playbackSpeed)
                    player.start()
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPrepared = true,
                            isPlaying = true,
                            durationMs = duration,
                            positionMs = player.currentPosition.toLong().coerceAtLeast(0L),
                            errorAr = null,
                            errorEn = null,
                        )
                    }
                    updateMediaSessionMetadata(reciter, surah, duration)
                    updatePlaybackSessionState()
                    startProgressLoop()
                    onPositionSnapshot(reciter.id, surah.number, player.currentPosition.toLong(), editionId)
                }

                setOnInfoListener { _, what, _ ->
                    when (what) {
                        MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
                            _state.update { it.copy(isBuffering = true) }
                            updatePlaybackSessionState()
                        }
                        MediaPlayer.MEDIA_INFO_BUFFERING_END -> {
                            _state.update { it.copy(isBuffering = false) }
                            updatePlaybackSessionState()
                        }
                    }
                    false
                }

                setOnCompletionListener {
                    stopProgressLoop()
                    _state.update { it.copy(isPlaying = false, isBuffering = false, positionMs = it.durationMs) }
                    updatePlaybackSessionState()
                    onTrackCompleted()
                }

                setOnErrorListener { _, _, _ ->
                    stopProgressLoop()
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isBuffering = false,
                            isPrepared = false,
                            errorAr = "تعذر تشغيل ملف التلاوة. يرجى التحقق من اتصال الإنترنت وإعادة المحاولة.",
                            errorEn = "Could not stream this recitation. Please check your connection and retry.",
                        )
                    }
                    updatePlaybackSessionState()
                    true
                }

                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    isPrepared = false,
                    errorAr = "حدث خطأ أثناء تهيئة مشغل الصوت.",
                    errorEn = "Unable to initialize the audio player.",
                )
            }
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        val mp = mediaPlayer
        if (current.isPlaying && mp != null) {
            pause()
        } else if (current.isPrepared && mp != null) {
            onPlaybackStarted()
            runCatching {
                applyPlaybackSpeed(mp, current.playbackSpeed)
                mp.start()
                _state.update { it.copy(isPlaying = true, errorAr = null, errorEn = null) }
                updatePlaybackSessionState()
                startProgressLoop()
            }
        } else if (!current.isBuffering) {
            play(current.reciter, current.surah, current.positionMs, current.editionId)
        }
    }

    fun pause() {
        val mp = mediaPlayer
        val pos = runCatching { mp?.currentPosition?.toLong() }.getOrNull() ?: _state.value.positionMs
        runCatching {
            if (mp?.isPlaying == true) mp.pause()
        }
        stopProgressLoop()
        _state.update { it.copy(isPlaying = false, isBuffering = false, positionMs = pos) }
        updatePlaybackSessionState()
        val st = _state.value
        onPositionSnapshot(st.reciter.id, st.surah.number, pos, st.editionId)
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L))
        runCatching {
            if (_state.value.isPrepared) {
                mediaPlayer?.seekTo(clamped.toInt())
            }
        }
        _state.update { it.copy(positionMs = clamped) }
        updatePlaybackSessionState()
    }

    fun seekBy(deltaMs: Long) {
        val target = (_state.value.positionMs + deltaMs).coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L))
        seekTo(target)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        runCatching {
            mediaPlayer?.setVolume(clamped, clamped)
        }
        _state.update { it.copy(volume = clamped) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        _state.update { it.copy(playbackSpeed = clamped) }
        val mp = mediaPlayer
        if (mp != null && _state.value.isPrepared) {
            applyPlaybackSpeed(mp, clamped)
        }
        updatePlaybackSessionState()
    }

    private fun applyPlaybackSpeed(mp: MediaPlayer, speed: Float) {
        runCatching {
            val params = mp.playbackParams
            params.speed = speed.coerceIn(0.75f, 1.5f)
            mp.playbackParams = params
        }
    }

    private fun startProgressLoop() {
        stopProgressLoop()
        progressJob = scope.launch {
            while (true) {
                val mp = mediaPlayer ?: break
                val current = _state.value
                if (!current.isPlaying) break
                val pos = runCatching { mp.currentPosition.toLong() }.getOrNull() ?: break
                val dur = runCatching { mp.duration.toLong() }.getOrNull() ?: current.durationMs
                _state.update {
                    it.copy(
                        positionMs = pos.coerceAtLeast(0L),
                        durationMs = if (dur > 0L) dur else it.durationMs,
                    )
                }
                val now = System.currentTimeMillis()
                if (now - lastSnapshotMs > 5000L) {
                    lastSnapshotMs = now
                    onPositionSnapshot(
                        current.reciter.id,
                        current.surah.number,
                        pos.coerceAtLeast(0L),
                        current.editionId,
                    )
                }
                delay(350L)
            }
        }
    }

    private fun stopProgressLoop() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun updateMediaSessionMetadata(reciter: Reciter, surah: Surah, durationMs: Long) {
        runCatching {
            val metadata = MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, "سورة ${surah.nameAr} • ${surah.nameEn}")
                .putString(MediaMetadata.METADATA_KEY_ARTIST, reciter.nameAr)
                .putLong(MediaMetadata.METADATA_KEY_DURATION, durationMs)
                .build()
            mediaSession?.setMetadata(metadata)
        }
    }

    private fun updatePlaybackSessionState() {
        runCatching {
            val st = _state.value
            val stateCode = when {
                st.errorAr != null -> PlaybackState.STATE_ERROR
                st.isBuffering -> PlaybackState.STATE_BUFFERING
                st.isPlaying -> PlaybackState.STATE_PLAYING
                st.isPrepared -> PlaybackState.STATE_PAUSED
                else -> PlaybackState.STATE_STOPPED
            }
            val playbackState = PlaybackState.Builder()
                .setActions(
                    PlaybackState.ACTION_PLAY or
                        PlaybackState.ACTION_PAUSE or
                        PlaybackState.ACTION_PLAY_PAUSE or
                        PlaybackState.ACTION_SEEK_TO or
                        PlaybackState.ACTION_SKIP_TO_NEXT or
                        PlaybackState.ACTION_SKIP_TO_PREVIOUS,
                )
                .setState(stateCode, st.positionMs, if (st.isPlaying) st.playbackSpeed else 0f)
                .build()
            mediaSession?.setPlaybackState(playbackState)
        }
    }

    private fun releasePlayerOnly() {
        stopProgressLoop()
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun release() {
        loadJob?.cancel()
        releasePlayerOnly()
        runCatching {
            mediaSession?.isActive = false
            mediaSession?.release()
        }
        mediaSession = null
    }
}
