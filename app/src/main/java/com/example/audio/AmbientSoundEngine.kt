package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.AmbientSoundType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Synthesizes soft, organic, seamlessly looping nature ambient soundscapes directly via AudioTrack.
 * Works 100% offline with zero broken external audio links and independent soft volume control.
 */
class AmbientSoundEngine(private val scope: CoroutineScope) {

    private var playJob: Job? = null
    private var currentSound: AmbientSoundType = AmbientSoundType.NONE
    @Volatile private var targetVolume: Float = 0.25f

    fun update(sound: AmbientSoundType, volume: Float, enabled: Boolean) {
        targetVolume = volume.coerceIn(0f, 0.75f)
        if (!enabled || sound == AmbientSoundType.NONE) {
            stop()
            return
        }
        if (sound == currentSound && playJob?.isActive == true) {
            return
        }
        stop()
        currentSound = sound
        startLoop(sound)
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        currentSound = AmbientSoundType.NONE
    }

    private fun startLoop(sound: AmbientSoundType) {
        playJob = scope.launch(Dispatchers.Default) {
            val sampleRate = 22_050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(4096)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormatBuilderCompat.build(sampleRate),
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            val buffer = ShortArray(2048)
            val random = Random(sound.ordinal * 7919 + 42)
            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0
            var brown = 0.0
            var lp = 0.0
            var phase = 0.0
            var currentGain = 0.0

            runCatching {
                track.play()
                while (isActive) {
                    val desiredGain = targetVolume.toDouble()
                    for (i in buffer.indices) {
                        // Gentle fade-in/fade-out smoothing to prevent clicks
                        currentGain += (desiredGain - currentGain) * 0.0015
                        phase += 1.0 / sampleRate
                        val white = random.nextDouble(-1.0, 1.0)

                        val sample = when (sound) {
                            AmbientSoundType.RAIN -> {
                                b0 = 0.997 * b0 + white * 0.029
                                b1 = 0.985 * b1 + white * 0.032
                                b2 = 0.950 * b2 + white * 0.048
                                val pink = (b0 + b1 + b2 + white * 0.08) * 0.35
                                val patter = 0.92 + 0.08 * sin(phase * 2.0 * PI * 0.22)
                                lp += (pink * patter - lp) * 0.28
                                lp * 0.72
                            }
                            AmbientSoundType.FOREST -> {
                                brown = (brown + 0.02 * white) / 1.02
                                val breeze = 0.45 + 0.55 * (0.5 + 0.5 * sin(phase * 2.0 * PI * 0.09))
                                val rustle = white * 0.03 * breeze
                                lp += (brown * 2.2 * breeze + rustle - lp) * 0.08
                                lp * 0.70
                            }
                            AmbientSoundType.WATER -> {
                                b0 = 0.96 * b0 + white * 0.04
                                val trickle = 0.78 + 0.22 * sin(phase * 2.0 * PI * 0.55) *
                                    (0.6 + 0.4 * sin(phase * 2.0 * PI * 1.13))
                                lp += (b0 * 1.6 * trickle - lp) * 0.19
                                lp * 0.65
                            }
                            AmbientSoundType.OCEAN -> {
                                brown = (brown + 0.018 * white) / 1.018
                                val waveCycle = 0.5 + 0.5 * sin(phase * 2.0 * PI * 0.115 - PI / 2.0)
                                val crest = waveCycle * waveCycle
                                val foam = white * 0.07 * crest
                                val raw = brown * (1.2 + 2.6 * crest) + foam
                                lp += (raw - lp) * (0.04 + 0.12 * crest)
                                lp * 0.72
                            }
                            AmbientSoundType.WIND -> {
                                brown = (brown + 0.015 * white) / 1.015
                                val swell = 0.35 + 0.65 * (0.5 + 0.5 * sin(phase * 2.0 * PI * 0.07))
                                val raw = brown * 2.8 * swell
                                lp += (raw - lp) * 0.055
                                lp * 0.68
                            }
                            AmbientSoundType.NONE -> 0.0
                        }

                        val scaled = (sample * currentGain * Short.MAX_VALUE * 0.55)
                            .coerceIn(Short.MIN_VALUE.toDouble(), Short.MAX_VALUE.toDouble())
                        buffer[i] = scaled.toInt().toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            }

            runCatching {
                track.stop()
                track.release()
            }
        }
    }
}

private object AudioFormatBuilderCompat {
    fun build(sampleRate: Int): AudioFormat = AudioFormat.Builder()
        .setSampleRate(sampleRate)
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
        .build()
}
