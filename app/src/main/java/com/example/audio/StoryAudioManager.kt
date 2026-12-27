package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class AudioPlaybackState(
  val isMusicPlaying: Boolean = false,
  val musicVolume: Float = 0.45f,
  val isNarrating: Boolean = false,
  val narratingEventId: String? = null,
  val isTtsReady: Boolean = false,
  val ttsUnavailable: Boolean = false,
  val currentNarratorName: String? = null,
)

/**
 * Coordinates two offline audio channels:
 * 1. A synthesized Indian classical ambient drone & Raag Bhupali chime engine via AudioTrack.
 * 2. Character voice narration via on-device TextToSpeech with gentle music ducking.
 */
class StoryAudioManager(context: Context) {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val _state = MutableStateFlow(AudioPlaybackState())
  val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

  private var musicJob: Job? = null
  private var tts: TextToSpeech? = null
  private var pendingSpeak: Triple<String, String, Float>? = null

  init {
    try {
      tts = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          val engine = tts
          val indiaLocale = Locale("en", "IN")
          val result = engine?.setLanguage(indiaLocale)
          if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine?.setLanguage(Locale.ENGLISH)
          }
          engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
              _state.update { it.copy(isNarrating = true) }
            }

            override fun onDone(utteranceId: String?) {
              _state.update {
                it.copy(isNarrating = false, narratingEventId = null)
              }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
              _state.update {
                it.copy(isNarrating = false, narratingEventId = null)
              }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
              _state.update {
                it.copy(isNarrating = false, narratingEventId = null)
              }
            }
          })
          _state.update { it.copy(isTtsReady = true, ttsUnavailable = false) }
          pendingSpeak?.let { (eventId, text, pitch) ->
            pendingSpeak = null
            speakInternal(eventId, text, pitch)
          }
        } else {
          _state.update { it.copy(isTtsReady = false, ttsUnavailable = true) }
        }
      }
    } catch (_: Throwable) {
      _state.update { it.copy(isTtsReady = false, ttsUnavailable = true) }
    }
  }

  fun toggleAmbientMusic() {
    if (_state.value.isMusicPlaying) {
      stopAmbientMusic()
    } else {
      startAmbientMusic()
    }
  }

  fun startAmbientMusic() {
    if (_state.value.isMusicPlaying && musicJob?.isActive == true) return
    _state.update { it.copy(isMusicPlaying = true) }
    musicJob?.cancel()
    musicJob = scope.launch {
      runAmbientSynthLoop()
    }
  }

  fun stopAmbientMusic() {
    _state.update { it.copy(isMusicPlaying = false) }
    musicJob?.cancel()
    musicJob = null
  }

  fun setMusicVolume(volume: Float) {
    _state.update { it.copy(musicVolume = volume.coerceIn(0f, 1f)) }
  }

  fun toggleNarration(
    eventId: String,
    narratorName: String,
    script: String,
    pitch: Float = 1.0f,
    autoStartMusic: Boolean = true,
  ) {
    val current = _state.value
    if (current.isNarrating && current.narratingEventId == eventId) {
      stopNarration()
      return
    }
    if (autoStartMusic && !current.isMusicPlaying) {
      startAmbientMusic()
    }
    _state.update {
      it.copy(
        narratingEventId = eventId,
        currentNarratorName = narratorName,
      )
    }
    if (current.isTtsReady) {
      speakInternal(eventId, script, pitch)
    } else {
      pendingSpeak = Triple(eventId, script, pitch)
    }
  }

  private fun speakInternal(eventId: String, script: String, pitch: Float) {
    val engine = tts ?: return
    engine.stop()
    engine.setPitch(pitch.coerceIn(0.75f, 1.25f))
    engine.setSpeechRate(0.92f)
    val params = Bundle().apply {
      putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
    }
    val status = engine.speak(script, TextToSpeech.QUEUE_FLUSH, params, "story_$eventId")
    if (status == TextToSpeech.SUCCESS) {
      _state.update { it.copy(isNarrating = true, narratingEventId = eventId) }
    } else {
      _state.update { it.copy(isNarrating = false, narratingEventId = null) }
    }
  }

  fun stopNarration() {
    pendingSpeak = null
    try {
      tts?.stop()
    } catch (_: Throwable) {
      // Ignore stop errors during teardown
    }
    _state.update { it.copy(isNarrating = false, narratingEventId = null) }
  }

  private fun runAmbientSynthLoop() {
    val sampleRate = 22050
    val bufferFrames = 2048
    val minBytes = AudioTrack.getMinBufferSize(
      sampleRate,
      AudioFormat.CHANNEL_OUT_MONO,
      AudioFormat.ENCODING_PCM_16BIT,
    ).coerceAtLeast(bufferFrames * 2)

    val track = try {
      AudioTrack.Builder()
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
        .setBufferSizeInBytes(minBytes * 2)
        .setTransferMode(AudioTrack.MODE_STREAM)
        .build()
    } catch (_: Throwable) {
      _state.update { it.copy(isMusicPlaying = false) }
      return
    }

    // Soft tanpura drone in C3 (Sa) / G3 (Pa) / C4 (Sa) + Raag Bhupali pentatonic chimes
    val saLow = 130.81
    val paLow = 196.00
    val saMid = 261.63
    val bhupaliNotes = doubleArrayOf(
      261.63, // Sa
      293.66, // Re
      329.63, // Ga
      392.00, // Pa
      440.00, // Dha
      523.25, // Sa'
      440.00, // Dha
      392.00, // Pa
      329.63, // Ga
      293.66, // Re
    )

    val pcm = ShortArray(bufferFrames)
    var sampleIndex = 0L
    var chimeIndex = 0
    var chimeStartSample = sampleRate.toLong() * 1
    var nextChimeGapSamples = sampleRate.toLong() * 3
    var currentChimeFreq = bhupaliNotes[0]

    try {
      track.play()
      while (scope.isActive && _state.value.isMusicPlaying) {
        val snapshot = _state.value
        // Smoothly duck background music when character voice is speaking
        val duckFactor = if (snapshot.isNarrating) 0.42f else 1.0f
        val gain = snapshot.musicVolume * duckFactor * 0.24f

        for (i in 0 until bufferFrames) {
          val t = sampleIndex.toDouble() / sampleRate

          // Warm tanpura-style harmonic drone with slow breathing envelope
          val breathSa = 0.55 + 0.45 * sin(2.0 * PI * 0.11 * t)
          val breathPa = 0.55 + 0.45 * sin(2.0 * PI * 0.08 * t + 1.3)
          val drone = (
            sin(2.0 * PI * saLow * t) * 0.36 * breathSa +
              sin(2.0 * PI * saLow * 2.0 * t) * 0.14 * breathSa +
              sin(2.0 * PI * paLow * t) * 0.24 * breathPa +
              sin(2.0 * PI * saMid * t) * 0.16 * (0.6 + 0.4 * sin(2.0 * PI * 0.14 * t + 2.1))
            )

          // Gentle sitar/santoor-inspired plucked pentatonic note
          if (sampleIndex - chimeStartSample >= nextChimeGapSamples) {
            chimeStartSample = sampleIndex
            currentChimeFreq = bhupaliNotes[chimeIndex % bhupaliNotes.size]
            chimeIndex++
            nextChimeGapSamples = sampleRate.toLong() * (if (chimeIndex % 3 == 0) 4 else 3)
          }
          val noteAge = (sampleIndex - chimeStartSample).toDouble() / sampleRate
          val note = if (noteAge in 0.0..4.5) {
            val attack = (noteAge / 0.06).coerceAtMost(1.0)
            val decay = exp(-noteAge * 1.15)
            val harmonic = sin(2.0 * PI * currentChimeFreq * noteAge) * 0.72 +
              sin(2.0 * PI * currentChimeFreq * 2.0 * noteAge) * 0.20 +
              sin(2.0 * PI * currentChimeFreq * 3.0 * noteAge) * 0.08
            harmonic * attack * decay * 0.55
          } else {
            0.0
          }

          val fadeIn = (t / 0.8).coerceIn(0.0, 1.0)
          val sample = ((drone + note) * gain * fadeIn).coerceIn(-0.98, 0.98)
          pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
          sampleIndex++
        }
        track.write(pcm, 0, bufferFrames)
      }
    } catch (_: Throwable) {
      // Gracefully end loop on audio teardown
    } finally {
      try {
        track.stop()
        track.release()
      } catch (_: Throwable) {
        // Ignore
      }
    }
  }

  fun release() {
    stopAmbientMusic()
    stopNarration()
    try {
      tts?.shutdown()
    } catch (_: Throwable) {
      // Ignore
    }
    tts = null
    scope.cancel()
  }
}
