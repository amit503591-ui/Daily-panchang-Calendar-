package com.example.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Offline, zero-permission temple bell chime synthesizer and optional on-device
 * Text-to-Speech chanting helper.
 */
object DevotionalAudioHelper {

    fun playTempleBell(scope: CoroutineScope) {
        scope.launch(Dispatchers.Default) {
            runCatching {
                val sampleRate = 22050
                val durationSec = 1.4
                val numSamples = (sampleRate * durationSec).toInt()
                val samples = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-2.8 * t)
                    // Fundamental bell frequency (~528 Hz) + warm overtones
                    val wave = 0.55 * sin(2.0 * PI * 528.0 * t) +
                        0.28 * sin(2.0 * PI * 1056.0 * t) * exp(-1.5 * t) +
                        0.17 * sin(2.0 * PI * 1584.0 * t) * exp(-2.2 * t)
                    val v = (wave * env * Short.MAX_VALUE * 0.45).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    samples[i] = v.toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep((durationSec * 1000).toLong())
                track.stop()
                track.release()
            }
        }
    }

    fun playConchShankh(scope: CoroutineScope) {
        scope.launch(Dispatchers.Default) {
            runCatching {
                val sampleRate = 22050
                val durationSec = 2.0
                val numSamples = (sampleRate * durationSec).toInt()
                val samples = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val attack = (t / 0.25).coerceIn(0.0, 1.0)
                    val release = ((durationSec - t) / 0.45).coerceIn(0.0, 1.0)
                    val env = attack * release
                    val vibrato = 1.0 + 0.008 * sin(2.0 * PI * 4.5 * t)
                    val base = 220.0 * vibrato
                    val wave = 0.60 * sin(2.0 * PI * base * t) +
                        0.28 * sin(2.0 * PI * (base * 2.0) * t) +
                        0.12 * sin(2.0 * PI * (base * 3.0) * t)
                    val v = (wave * env * Short.MAX_VALUE * 0.42).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    samples[i] = v.toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep((durationSec * 1000).toLong())
                track.stop()
                track.release()
            }
        }
    }

    class ChantingSpeaker(context: Context) {
        private var ready = false
        private var tts: TextToSpeech? = null
        @Volatile
        var isSpeaking: Boolean = false
            private set

        init {
            tts = TextToSpeech(context.applicationContext) { status ->
                ready = status == TextToSpeech.SUCCESS
            }
        }

        fun speak(text: String, hindiPreferred: Boolean = true, speechRate: Float = 0.85f) {
            val engine = tts ?: return
            if (!ready) return
            runCatching {
                val targetLocale = if (hindiPreferred) Locale("hi", "IN") else Locale.US
                val result = engine.setLanguage(targetLocale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.US)
                }
                engine.setSpeechRate(speechRate.coerceIn(0.6f, 1.4f))
                engine.speak(text.take(3800), TextToSpeech.QUEUE_FLUSH, null, "surya_chant")
                isSpeaking = true
            }
        }

        fun stop() {
            runCatching {
                tts?.stop()
                isSpeaking = false
            }
        }

        fun release() {
            runCatching {
                tts?.stop()
                tts?.shutdown()
                tts = null
                isSpeaking = false
            }
        }
    }
}
