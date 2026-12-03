package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Zero-permission, ultra-low-CPU procedural audio engine for Cake Sort.
 * - Synthesizes crisp marimba/chime SFX buffers once in memory.
 * - Synthesizes a soothing 8-bar patisserie music-box loop played natively via
 *   AudioTrack MODE_STATIC + setLoopPoints (0% Kotlin CPU polling while looping).
 */
class PatisserieSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private val sfxAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    private val musicAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()
    private val audioFormat = AudioFormat.Builder()
        .setSampleRate(sampleRate)
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
        .build()

    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var musicEnabledFlag: Boolean = true

    @Volatile
    private var isForeground: Boolean = true

    @Volatile
    private var initialized = false

    private lateinit var pickUpPcm: ShortArray
    private lateinit var placePlatePcm: ShortArray
    private lateinit var sliceJumpPcm: ShortArray
    private lateinit var cakeCompletePcm: ShortArray
    private lateinit var winFanfarePcm: ShortArray
    private lateinit var wheelTickPcm: ShortArray
    private lateinit var boosterPcm: ShortArray

    private var musicTrack: AudioTrack? = null
    private val musicLock = Any()

    init {
        scope.launch {
            pickUpPcm = synthTone(freqStart = 440.0, freqEnd = 587.33, durationMs = 55, decay = 28.0, gain = 0.25)
            placePlatePcm = synthTone(freqStart = 293.66, freqEnd = 220.0, durationMs = 75, decay = 22.0, gain = 0.30)
            sliceJumpPcm = synthTone(freqStart = 523.25, freqEnd = 783.99, durationMs = 85, decay = 19.0, gain = 0.26)
            cakeCompletePcm = synthChord(freqs = doubleArrayOf(523.25, 659.25, 783.99, 1046.50), durationMs = 290, gain = 0.28)
            winFanfarePcm = synthArpeggio(freqs = doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51), noteMs = 82, gain = 0.27)
            wheelTickPcm = synthTone(freqStart = 920.0, freqEnd = 660.0, durationMs = 24, decay = 62.0, gain = 0.20)
            boosterPcm = synthArpeggio(freqs = doubleArrayOf(659.25, 783.99, 987.77), noteMs = 55, gain = 0.24)
            val musicLoop = synthBakeryWaltzLoop()
            initialized = true
            prepareMusicTrack(musicLoop)
            syncMusicPlayback()
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        musicEnabledFlag = enabled
        syncMusicPlayback()
    }

    fun setForeground(foreground: Boolean) {
        isForeground = foreground
        syncMusicPlayback()
    }

    fun playPickUp() = playBuffer(if (initialized) pickUpPcm else null)
    fun playPlacePlate() = playBuffer(if (initialized) placePlatePcm else null)
    fun playSliceJump() = playBuffer(if (initialized) sliceJumpPcm else null)
    fun playCakeComplete() = playBuffer(if (initialized) cakeCompletePcm else null)
    fun playWinFanfare() = playBuffer(if (initialized) winFanfarePcm else null)
    fun playWheelTick() = playBuffer(if (initialized) wheelTickPcm else null)
    fun playBooster() = playBuffer(if (initialized) boosterPcm else null)

    private fun prepareMusicTrack(pcm: ShortArray) {
        synchronized(musicLock) {
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(musicAttributes)
                    .setAudioFormat(audioFormat)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setLoopPoints(0, pcm.size, -1)
                musicTrack = track
            }
        }
    }

    private fun syncMusicPlayback() {
        if (!initialized) return
        scope.launch(Dispatchers.IO) {
            synchronized(musicLock) {
                val track = musicTrack ?: return@synchronized
                val shouldPlay = musicEnabledFlag && isForeground
                runCatching {
                    if (shouldPlay && track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                        track.play()
                    } else if (!shouldPlay && track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.pause()
                    }
                }
            }
        }
    }

    private fun playBuffer(buffer: ShortArray?) {
        if (!enabled || buffer == null) return
        scope.launch(Dispatchers.IO) {
            runCatching {
                val byteSize = buffer.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(sfxAttributes)
                    .setAudioFormat(audioFormat)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteSize)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.setNotificationMarkerPosition(buffer.size)
                track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                    override fun onMarkerReached(t: AudioTrack?) {
                        runCatching {
                            t?.stop()
                            t?.release()
                        }
                    }

                    override fun onPeriodicNotification(t: AudioTrack?) = Unit
                })
                track.play()
            }
        }
    }

    /**
     * Synthesizes a soothing 8-bar C-major / Fmaj7 / Dm7 / G7 patisserie music-box loop (~9.6s)
     * with seamless loop boundaries.
     */
    private fun synthBakeryWaltzLoop(): ShortArray {
        val beatSec = 0.40 // 150 BPM waltz feel (1.2s per 3-beat bar, 8 bars = 9.6s)
        val totalBeats = 24
        val totalSamples = (sampleRate * beatSec * totalBeats).toInt()
        val mix = DoubleArray(totalSamples)

        // Warm music-box chord pads (bars 1..8)
        val barChords = arrayOf(
            doubleArrayOf(261.63, 329.63, 392.00), // C
            doubleArrayOf(220.00, 261.63, 329.63), // Am
            doubleArrayOf(174.61, 220.00, 261.63), // F
            doubleArrayOf(196.00, 246.94, 293.66), // G
            doubleArrayOf(261.63, 329.63, 392.00), // C
            doubleArrayOf(174.61, 220.00, 261.63), // F
            doubleArrayOf(146.83, 174.61, 220.00), // Dm
            doubleArrayOf(196.00, 246.94, 293.66)  // G
        )

        // Cheerful bakery melody notes per beat (24 beats)
        val melody = doubleArrayOf(
            523.25, 659.25, 783.99,
            659.25, 523.25, 440.00,
            523.25, 587.33, 659.25,
            587.33, 493.88, 392.00,
            523.25, 659.25, 783.99,
            880.00, 783.99, 659.25,
            587.33, 659.25, 523.25,
            587.33, 493.88, 392.00
        )

        // Render soft bass + chord notes on beat 1 of each 3-beat bar
        for (bar in 0 until 8) {
            val startSample = (bar * 3 * beatSec * sampleRate).toInt()
            val durSamples = (3 * beatSec * sampleRate).toInt()
            val chord = barChords[bar]
            for (j in 0 until durSamples) {
                val idx = startSample + j
                if (idx >= totalSamples) break
                val t = j.toDouble() / sampleRate
                val env = (j / (sampleRate * 0.03)).coerceAtMost(1.0) * exp(-2.2 * t)
                var chordSample = 0.0
                for (f in chord) {
                    chordSample += sin(2.0 * PI * f * t)
                }
                mix[idx] += (chordSample / chord.size) * env * 0.055
            }
        }

        // Render gentle bell/celesta melody on every beat
        for (beat in 0 until totalBeats) {
            val startSample = (beat * beatSec * sampleRate).toInt()
            val durSamples = (beatSec * 1.4 * sampleRate).toInt()
            val freq = melody[beat]
            for (j in 0 until durSamples) {
                val idx = (startSample + j) % totalSamples
                val t = j.toDouble() / sampleRate
                val env = (j / (sampleRate * 0.01)).coerceAtMost(1.0) * exp(-5.2 * t)
                val tone = sin(2.0 * PI * freq * t) + 0.12 * sin(4.0 * PI * freq * t)
                mix[idx] += tone * env * 0.055
            }
        }

        // Smooth fade at loop edges (10ms) to guarantee zero click
        val fadeSamples = (sampleRate * 0.01).toInt()
        for (i in 0 until fadeSamples) {
            val w = i.toDouble() / fadeSamples
            mix[i] *= w
            mix[totalSamples - 1 - i] *= w
        }

        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            out[i] = (mix[i] * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthTone(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        decay: Double,
        gain: Double
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / count
            val freq = freqStart + (freqEnd - freqStart) * progress
            phase += 2.0 * PI * freq / sampleRate
            val attack = (i / (sampleRate * 0.005)).coerceAtMost(1.0)
            val env = attack * exp(-decay * t)
            val wave = sin(phase) + 0.22 * sin(phase * 2.0)
            out[i] = (wave * env * gain * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthChord(freqs: DoubleArray, durationMs: Int, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val attack = (i / (sampleRate * 0.01)).coerceAtMost(1.0)
            val env = attack * exp(-9.0 * t)
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t)
            }
            val sample = (sum / freqs.size) * env * gain * Short.MAX_VALUE
            out[i] = sample.toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthArpeggio(freqs: DoubleArray, noteMs: Int, gain: Double): ShortArray {
        val noteSamples = (sampleRate * noteMs) / 1000
        val total = noteSamples * freqs.size + (sampleRate * 140) / 1000
        val out = ShortArray(total)
        for ((idx, freq) in freqs.withIndex()) {
            val start = idx * noteSamples
            val len = if (idx == freqs.lastIndex) total - start else noteSamples * 2
            for (j in 0 until len) {
                val pos = start + j
                if (pos >= total) break
                val t = j.toDouble() / sampleRate
                val attack = (j / (sampleRate * 0.006)).coerceAtMost(1.0)
                val env = attack * exp(-10.0 * t)
                val wave = sin(2.0 * PI * freq * t) + 0.15 * sin(4.0 * PI * freq * t)
                val mixed = out[pos] + (wave * env * gain * 0.7 * Short.MAX_VALUE).toInt()
                out[pos] = mixed.coerceIn(-32767, 32767).toShort()
            }
        }
        return out
    }

    fun release() {
        synchronized(musicLock) {
            runCatching {
                musicTrack?.stop()
                musicTrack?.release()
                musicTrack = null
            }
        }
        scope.cancel()
    }
}
