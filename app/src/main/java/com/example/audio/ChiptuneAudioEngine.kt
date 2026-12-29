package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh

enum class SfxType {
    FLAP,
    SCORE,
    CRASH,
    POWERUP,
    ITEM_SHIELD,
    ITEM_BOOST,
    ITEM_SLOWMO,
    ITEM_MAGNET,
    ITEM_CUPCAKE,
    ITEM_HEART,
    SHIELD_BREAK,
    ACHIEVEMENT,
    THUNDER,
    HURT,
    HEAL,
    SIREN,
    UFO_CHARGE
}

data class MelodyPreset(
    val id: String,
    val title: String,
    val notes: List<Double>
)

object RetroMelodies {
    val presets = listOf(
        MelodyPreset("mario_overworld", "MARIO OVERWORLD", listOf(329.63, 329.63, 0.0, 329.63, 0.0, 261.63, 329.63, 0.0, 392.0, 0.0, 0.0, 0.0, 196.0, 0.0, 0.0, 0.0)),
        MelodyPreset("mario_underground", "MARIO UNDERGROUND", listOf(261.63, 523.25, 440.0, 493.88, 349.23, 392.0, 0.0, 261.63, 523.25, 440.0, 493.88, 349.23, 392.0, 0.0, 293.66, 0.0)),
        MelodyPreset("mario_castle", "MARIO CASTLE", listOf(196.0, 220.0, 246.94, 261.63, 196.0, 220.0, 246.94, 261.63, 174.61, 196.0, 220.0, 246.94, 164.81, 174.61, 196.0, 0.0)),
        MelodyPreset("tetris_theme", "TETRIS THEME", listOf(329.63, 246.94, 261.63, 293.66, 261.63, 246.94, 220.0, 220.0, 261.63, 329.63, 293.66, 261.63, 246.94, 261.63, 293.66, 329.63)),
        MelodyPreset("pacman_fever", "PAC-MAN FEVER", listOf(246.94, 493.88, 369.99, 308.68, 493.88, 369.99, 308.68, 0.0, 261.63, 523.25, 392.0, 329.63, 523.25, 392.0, 329.63, 0.0)),
        MelodyPreset("zelda_dungeon", "ZELDA DUNGEON", listOf(220.0, 0.0, 220.0, 246.94, 261.63, 0.0, 261.63, 293.66, 329.63, 0.0, 329.63, 349.23, 392.0, 0.0, 349.23, 329.63)),
        MelodyPreset("megaman_hero", "MEGAMAN STAGE", listOf(329.63, 392.0, 440.0, 523.25, 440.0, 392.0, 329.63, 0.0, 293.66, 349.23, 392.0, 493.88, 392.0, 349.23, 293.66, 0.0)),
        MelodyPreset("contra_jungle", "CONTRA JUNGLE", listOf(196.0, 261.63, 329.63, 392.0, 196.0, 261.63, 329.63, 392.0, 174.61, 220.0, 261.63, 349.23, 164.81, 196.0, 246.94, 329.63)),
        MelodyPreset("galaga_arcade", "GALAGA ARCADE", listOf(523.25, 0.0, 392.0, 0.0, 329.63, 0.0, 261.63, 0.0, 587.33, 0.0, 440.0, 0.0, 349.23, 0.0, 293.66, 0.0)),
        MelodyPreset("donkey_kong", "DONKEY KONG", listOf(261.63, 293.66, 329.63, 0.0, 261.63, 293.66, 329.63, 0.0, 392.0, 349.23, 329.63, 293.66, 261.63, 0.0, 196.0, 0.0)),
        MelodyPreset("castlevania", "CASTLEVANIA", listOf(220.0, 329.63, 261.63, 329.63, 246.94, 329.63, 220.0, 329.63, 196.0, 293.66, 220.0, 293.66, 174.61, 261.63, 164.81, 246.94)),
        MelodyPreset("classic_default", "CLASSIC FLAPPY", listOf(392.0, 0.0, 349.23, 0.0, 329.63, 349.23, 392.0, 0.0, 440.0, 0.0, 392.0, 349.23, 329.63, 0.0, 293.66, 0.0))
    )

    fun byId(id: String): MelodyPreset = presets.firstOrNull { it.id == id } ?: presets.first()
}

private enum class Wave { SQUARE, SAW, TRIANGLE, SINE }

class ChiptuneAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile var masterVolume: Float = 0.8f
    @Volatile var sfxEnabled: Boolean = true
    @Volatile var bgmEnabled: Boolean = true
    @Volatile var retroBitcrush: Boolean = false
    @Volatile var currentPresetId: String = "mario_overworld"

    private var bgmJob: Job? = null
    private var previewJob: Job? = null

    fun playSfx(type: SfxType) {
        if (!sfxEnabled || masterVolume <= 0.01f) return
        scope.launch {
            val pcm = synthesizeSfx(type)
            playPcmBuffer(pcm)
        }
    }

    fun startBgm() {
        if (!bgmEnabled || bgmJob?.isActive == true) return
        stopPreview()
        bgmJob = scope.launch {
            var step = 0
            while (isActive && bgmEnabled) {
                if (masterVolume > 0.01f) {
                    val melody = RetroMelodies.byId(currentPresetId).notes
                    val mel = melody[step % melody.size]
                    val bass = if (step % 2 == 0 && mel > 0) mel * 0.25 else 0.0
                    val pcm = synthesizeBgmStep(mel, bass, 0.165f)
                    playPcmBuffer(pcm)
                }
                step++
                delay(180L)
            }
        }
    }

    fun stopBgm() {
        bgmJob?.cancel()
        bgmJob = null
    }

    fun previewMelody(presetId: String) {
        stopBgm()
        stopPreview()
        currentPresetId = presetId
        previewJob = scope.launch {
            val melody = RetroMelodies.byId(presetId).notes
            for (step in melody.indices) {
                if (!isActive) break
                val mel = melody[step]
                val bass = if (step % 2 == 0 && mel > 0) mel * 0.25 else 0.0
                val pcm = synthesizeBgmStep(mel, bass, 0.165f)
                playPcmBuffer(pcm)
                delay(180L)
            }
        }
    }

    fun stopPreview() {
        previewJob?.cancel()
        previewJob = null
    }

    fun release() {
        stopBgm()
        stopPreview()
    }

    private fun synthesizeBgmStep(melFreq: Double, bassFreq: Double, durSec: Float): ShortArray {
        val count = (sampleRate * durSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phaseMel = 0.0
        var phaseBass = 0.0
        for (i in 0 until count) {
            val env = (1.0f - (i.toFloat() / count)).coerceIn(0.05f, 1f)
            var sample = 0.0
            if (melFreq > 0.0) {
                phaseMel += melFreq / sampleRate
                sample += waveSample(Wave.SQUARE, phaseMel) * 0.12 * env
            }
            if (bassFreq > 0.0) {
                phaseBass += bassFreq / sampleRate
                sample += waveSample(Wave.SQUARE, phaseBass) * 0.09 * env
            }
            out[i] = quantizeSample(sample)
        }
        return out
    }

    private fun synthesizeSfx(type: SfxType): ShortArray {
        return when (type) {
            SfxType.FLAP -> renderSweep(0.08f, 140.0, 380.0, Wave.SQUARE, 0.14)
            SfxType.SCORE -> renderSequence(listOf(Triple(523.25, 0.06f, Wave.SQUARE), Triple(659.25, 0.12f, Wave.SQUARE)), 0.15)
            SfxType.CRASH -> renderSweep(0.25f, 120.0, 30.0, Wave.SAW, 0.24)
            SfxType.POWERUP -> renderSweep(0.15f, 440.0, 880.0, Wave.SINE, 0.20)
            SfxType.ITEM_SHIELD -> renderSequence(listOf(Triple(220.0, 0.06f, Wave.SQUARE), Triple(330.0, 0.06f, Wave.SQUARE), Triple(440.0, 0.10f, Wave.SQUARE)), 0.18)
            SfxType.ITEM_BOOST -> renderSweep(0.18f, 200.0, 950.0, Wave.SAW, 0.18)
            SfxType.ITEM_SLOWMO -> renderSweep(0.32f, 880.0, 220.0, Wave.SINE, 0.16)
            SfxType.ITEM_MAGNET -> renderSequence(listOf(Triple(330.0, 0.08f, Wave.TRIANGLE), Triple(660.0, 0.08f, Wave.TRIANGLE), Triple(440.0, 0.12f, Wave.TRIANGLE)), 0.18)
            SfxType.ITEM_CUPCAKE -> renderSequence(listOf(Triple(523.0, 0.07f, Wave.SINE), Triple(659.0, 0.07f, Wave.SINE), Triple(784.0, 0.10f, Wave.SINE)), 0.18)
            SfxType.ITEM_HEART -> renderSequence(listOf(Triple(392.0, 0.09f, Wave.SINE), Triple(523.0, 0.09f, Wave.SINE), Triple(659.0, 0.09f, Wave.SINE), Triple(784.0, 0.11f, Wave.SINE)), 0.18)
            SfxType.SHIELD_BREAK -> renderSweep(0.20f, 300.0, 80.0, Wave.SQUARE, 0.20)
            SfxType.ACHIEVEMENT -> renderSequence(listOf(Triple(523.25, 0.08f, Wave.TRIANGLE), Triple(659.25, 0.08f, Wave.TRIANGLE), Triple(783.99, 0.08f, Wave.TRIANGLE), Triple(1046.5, 0.12f, Wave.TRIANGLE)), 0.20)
            SfxType.THUNDER -> renderSweep(0.34f, 75.0, 25.0, Wave.SAW, 0.30)
            SfxType.HURT -> renderSweep(0.18f, 220.0, 60.0, Wave.SQUARE, 0.24)
            SfxType.HEAL -> renderSweep(0.20f, 330.0, 660.0, Wave.SINE, 0.20)
            SfxType.SIREN -> renderSequence(listOf(Triple(800.0, 0.15f, Wave.SAW), Triple(420.0, 0.15f, Wave.SAW), Triple(800.0, 0.15f, Wave.SAW)), 0.18)
            SfxType.UFO_CHARGE -> renderSweep(0.22f, 220.0, 720.0, Wave.TRIANGLE, 0.16)
        }
    }

    private fun renderSweep(durSec: Float, fStart: Double, fEnd: Double, wave: Wave, gain: Double): ShortArray {
        val count = (sampleRate * durSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = fStart + (fEnd - fStart) * t
            phase += freq / sampleRate
            val env = (1f - t).coerceIn(0.03f, 1f)
            out[i] = quantizeSample(waveSample(wave, phase) * gain * env)
        }
        return out
    }

    private fun renderSequence(notes: List<Triple<Double, Float, Wave>>, gain: Double): ShortArray {
        val chunks = notes.map { (freq, dur, wave) ->
            renderSweep(dur, freq, freq, wave, gain)
        }
        val total = chunks.sumOf { it.size }
        val out = ShortArray(total)
        var pos = 0
        for (c in chunks) {
            System.arraycopy(c, 0, out, pos, c.size)
            pos += c.size
        }
        return out
    }

    private fun waveSample(wave: Wave, phase: Double): Double {
        val frac = phase - phase.toLong()
        return when (wave) {
            Wave.SQUARE -> if (frac < 0.5) 1.0 else -1.0
            Wave.SAW -> 2.0 * frac - 1.0
            Wave.TRIANGLE -> 1.0 - 4.0 * kotlin.math.abs(frac - 0.5)
            Wave.SINE -> sin(2.0 * PI * frac)
        }
    }

    private fun quantizeSample(raw: Double): Short {
        var s = raw * masterVolume
        if (retroBitcrush) {
            s = (tanh(s * 1.8) * 12.0).roundToInt() / 12.0
        }
        return (s.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
    }

    private fun playPcmBuffer(pcm: ShortArray) {
        try {
            val byteLen = pcm.size * 2
            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(byteLen)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val playMs = ((pcm.size.toFloat() / sampleRate) * 1000f).toLong() + 60L
            scope.launch {
                delay(playMs)
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
        } catch (_: Exception) {
        }
    }
}
