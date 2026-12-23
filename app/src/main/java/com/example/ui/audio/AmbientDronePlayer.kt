package com.example.ui.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

enum class DroneMode(val labelEn: String, val labelHi: String, val baseHz: Double) {
    TANPURA_SA_PA("Tanpura (Sa–Pa)", "तानपूरा (सा–प)", 146.83),   // Warm D3
    OM_RESONANCE("Om Resonance (136.1 Hz)", "ॐ नाद (136.1 Hz)", 136.10), // Classic cosmic Om pitch
    DEEP_SHANKH_HUM("Deep Temple Hum", "गहन मंदिर नाद", 110.00)
}

/**
 * Procedural offline continuous Tanpura / Om ambient drone synthesizer using AudioTrack.
 * Zero audio asset downloads or network calls required.
 */
class AmbientDronePlayer {
    private var job: Job? = null
    private var track: AudioTrack? = null
    @Volatile
    var isPlaying: Boolean = false
        private set

    fun start(scope: CoroutineScope, mode: DroneMode, volume: Float = 0.25f) {
        stop()
        val safeVol = volume.coerceIn(0.05f, 0.7f)
        isPlaying = true
        job = scope.launch(Dispatchers.Default) {
            val sampleRate = 22050
            // 2-second seamless harmonic buffer
            val numSamples = sampleRate * 2
            val buffer = ShortArray(numSamples)
            val base = mode.baseHz
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val breath = 0.85 + 0.15 * sin(2.0 * PI * 0.5 * t)
                val wave = when (mode) {
                    DroneMode.TANPURA_SA_PA ->
                        0.45 * sin(2.0 * PI * base * t) +
                            0.25 * sin(2.0 * PI * (base * 1.5) * t) +
                            0.18 * sin(2.0 * PI * (base * 2.0) * t) +
                            0.12 * sin(2.0 * PI * (base * 3.0) * t)
                    DroneMode.OM_RESONANCE ->
                        0.55 * sin(2.0 * PI * base * t) +
                            0.28 * sin(2.0 * PI * (base * 2.0) * t) +
                            0.12 * sin(2.0 * PI * (base * 0.5) * t) +
                            0.05 * sin(2.0 * PI * (base * 4.0) * t)
                    DroneMode.DEEP_SHANKH_HUM ->
                        0.60 * sin(2.0 * PI * base * t) +
                            0.25 * sin(2.0 * PI * (base * 1.5) * t) +
                            0.15 * sin(2.0 * PI * (base * 2.0) * t)
                }
                val v = (wave * breath * Short.MAX_VALUE * safeVol).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[i] = v.toShort()
            }

            runCatching {
                val localTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track = localTrack
                localTrack.play()
                while (isActive && isPlaying) {
                    localTrack.write(buffer, 0, buffer.size)
                }
                localTrack.stop()
                localTrack.release()
            }
        }
    }

    fun stop() {
        isPlaying = false
        job?.cancel()
        job = null
        runCatching {
            track?.stop()
            track?.release()
            track = null
        }
    }
}
