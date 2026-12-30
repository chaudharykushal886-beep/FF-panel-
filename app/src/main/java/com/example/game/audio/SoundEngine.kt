package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

enum class SoundEvent {
  SHOT_AR,
  SHOT_SMG,
  SHOT_SHOTGUN,
  SHOT_SNIPER,
  HIT,
  HEADSHOT,
  KILL,
  GLOO_DEPLOY,
  GRENADE_THROW,
  GRENADE_BOOM,
  HEAL,
  REVIVE,
  VICTORY,
  PLANE_JUMP,
}

class SoundEngine {
  private val sampleRate = 22050
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private val cache = mutableMapOf<SoundEvent, ShortArray>()

  @Volatile var enabled: Boolean = true

  init {
    scope.launch {
      SoundEvent.entries.forEach { event -> cache[event] = synthesize(event) }
    }
  }

  fun play(event: SoundEvent) {
    if (!enabled) return
    val pcm = cache[event] ?: return
    scope.launch {
      try {
        val byteLen = pcm.size * 2
        val track =
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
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
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(byteLen)
            .build()
        track.write(pcm, 0, pcm.size)
        track.play()
        val durationMs = (pcm.size * 1000L / sampleRate) + 40L
        kotlinx.coroutines.delay(durationMs)
        track.stop()
        track.release()
      } catch (_: Throwable) {
        // Silently ignore audio device errors on emulators/muted devices
      }
    }
  }

  private fun synthesize(event: SoundEvent): ShortArray {
    return when (event) {
      SoundEvent.SHOT_AR -> noiseBurst(0.085f, decay = 24f, toneFreq = 180f, gain = 0.55f)
      SoundEvent.SHOT_SMG -> noiseBurst(0.055f, decay = 32f, toneFreq = 260f, gain = 0.42f)
      SoundEvent.SHOT_SHOTGUN -> noiseBurst(0.18f, decay = 13f, toneFreq = 95f, gain = 0.78f)
      SoundEvent.SHOT_SNIPER -> noiseBurst(0.22f, decay = 11f, toneFreq = 120f, gain = 0.85f)
      SoundEvent.HIT -> toneSweep(0.045f, 950f, 620f, 0.35f)
      SoundEvent.HEADSHOT -> dualTone(0.12f, 1320f, 1760f, 0.5f)
      SoundEvent.KILL -> dualTone(0.20f, 660f, 990f, 0.48f)
      SoundEvent.GLOO_DEPLOY -> toneSweep(0.16f, 420f, 1280f, 0.45f)
      SoundEvent.GRENADE_THROW -> toneSweep(0.12f, 280f, 540f, 0.32f)
      SoundEvent.GRENADE_BOOM -> noiseBurst(0.38f, decay = 6.5f, toneFreq = 58f, gain = 0.9f)
      SoundEvent.HEAL -> dualTone(0.24f, 520f, 780f, 0.35f)
      SoundEvent.REVIVE -> arpeggio(listOf(523f, 659f, 784f, 1046f), 0.34f, 0.42f)
      SoundEvent.VICTORY -> arpeggio(listOf(523f, 659f, 784f, 1046f, 1318f), 0.52f, 0.48f)
      SoundEvent.PLANE_JUMP -> toneSweep(0.28f, 620f, 180f, 0.4f)
    }
  }

  private fun noiseBurst(durSec: Float, decay: Float, toneFreq: Float, gain: Float): ShortArray {
    val n = (sampleRate * durSec).toInt()
    return ShortArray(n) { i ->
      val t = i.toFloat() / sampleRate
      val env = exp(-t * decay)
      val noise = Random.nextFloat() * 2f - 1f
      val punch = sin(2.0 * PI * toneFreq * t).toFloat()
      val v = ((noise * 0.65f + punch * 0.35f) * env * gain).coerceIn(-1f, 1f)
      (v * Short.MAX_VALUE).toInt().toShort()
    }
  }

  private fun toneSweep(durSec: Float, fStart: Float, fEnd: Float, gain: Float): ShortArray {
    val n = (sampleRate * durSec).toInt()
    var phase = 0.0
    return ShortArray(n) { i ->
      val p = i.toFloat() / n
      val freq = fStart + (fEnd - fStart) * p
      phase += 2.0 * PI * freq / sampleRate
      val env = (1f - p) * (1f - p)
      val v = (sin(phase).toFloat() * env * gain).coerceIn(-1f, 1f)
      (v * Short.MAX_VALUE).toInt().toShort()
    }
  }

  private fun dualTone(durSec: Float, f1: Float, f2: Float, gain: Float): ShortArray {
    val n = (sampleRate * durSec).toInt()
    return ShortArray(n) { i ->
      val p = i.toFloat() / n
      val t = i.toFloat() / sampleRate
      val f = if (p < 0.45f) f1 else f2
      val env = (1f - p * 0.85f)
      val v = (sin(2.0 * PI * f * t).toFloat() * env * gain).coerceIn(-1f, 1f)
      (v * Short.MAX_VALUE).toInt().toShort()
    }
  }

  private fun arpeggio(freqs: List<Float>, totalDurSec: Float, gain: Float): ShortArray {
    val n = (sampleRate * totalDurSec).toInt()
    return ShortArray(n) { i ->
      val p = i.toFloat() / n
      val idx = (p * freqs.size).toInt().coerceIn(0, freqs.lastIndex)
      val t = i.toFloat() / sampleRate
      val env = (1f - p * 0.6f)
      val v = (sin(2.0 * PI * freqs[idx] * t).toFloat() * env * gain).coerceIn(-1f, 1f)
      (v * Short.MAX_VALUE).toInt().toShort()
    }
  }
}
