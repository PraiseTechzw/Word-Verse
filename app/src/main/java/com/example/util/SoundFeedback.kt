package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.View
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Low-latency synthesized warm musical chime engine (marimba / kalimba / celesta tones).
 * Replaces harsh ToneGenerator dialer beeps and prevents thread-per-tap leaks by routing
 * all playback through a single lightweight daemon executor.
 */
object SoundFeedback {
    private const val SAMPLE_RATE = 22050

    // Cozy C-major pentatonic scale spanning two octaves for combo pitch escalation
    private val PENTATONIC_HZ = doubleArrayOf(
        523.25, // C5
        587.33, // D5
        659.25, // E5
        783.99, // G5
        880.00, // A5
        1046.50, // C6
        1174.66, // D6
        1318.51  // E6
    )

    private var enabled: Boolean = true
    private var hapticsEnabled: Boolean = true

    private val audioExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "wordverse-audio").apply { isDaemon = true }
    }

    // Small pre-cached PCM buffers for instant zero-lag common sounds
    private val tapPcm: ShortArray by lazy { synthesizeTap() }
    private val wrongPcm: ShortArray by lazy { synthesizeWrong() }
    private val tickPcm: ShortArray by lazy { synthesizeTick() }
    private val coinPcm: ShortArray by lazy { synthesizeCoin() }
    private val purchasePcm: ShortArray by lazy { synthesizePurchase() }
    private val victoryPcm: ShortArray by lazy { synthesizeVictory() }
    private val levelUpPcm: ShortArray by lazy { synthesizeLevelUp() }
    private val achievementPcm: ShortArray by lazy { synthesizeAchievement() }
    private val correctCache: Array<ShortArray> by lazy {
        Array(PENTATONIC_HZ.size) { idx -> synthesizeChime(PENTATONIC_HZ[idx], durationMs = 210, amplitude = 0.32) }
    }

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
    }

    fun setHapticsEnabled(isEnabled: Boolean) {
        hapticsEnabled = isEnabled
    }

    private fun performHaptic(view: View?, constant: Int) {
        if (!hapticsEnabled) return
        view?.performHapticFeedback(constant)
    }

    private fun playPcm(pcm: ShortArray) {
        if (!enabled) return
        audioExecutor.execute {
            if (!enabled) return@execute
            var track: AudioTrack? = null
            try {
                val byteSize = pcm.size * 2
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val format = AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
                track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteSize)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L) / SAMPLE_RATE
                Thread.sleep(durationMs + 35L)
            } catch (e: Exception) {
                Log.w("SoundFeedback", "Audio playback skipped: ${e.message}")
            } finally {
                try {
                    track?.stop()
                } catch (_: Exception) {
                }
                try {
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    /** Subtle warm wooden click for letter taps & buttons. */
    fun tap(view: View? = null) {
        performHaptic(view, HapticFeedbackConstants.KEYBOARD_TAP)
        playPcm(tapPcm)
    }

    /** Soft tick for spin wheel segments, sliders, and toggles. */
    fun tick(view: View? = null) {
        performHaptic(view, HapticFeedbackConstants.CLOCK_TICK)
        playPcm(tickPcm)
    }

    /**
     * Warm musical chime that ascends smoothly up a C-major pentatonic scale
     * as [combo] rises (e.g., 0 = C5, 1 = D5, 2 = E5, ..., 7+ = E6).
     */
    fun correct(view: View? = null, combo: Int = 0) {
        val haptic = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        performHaptic(view, haptic)
        val idx = combo.coerceIn(0, correctCache.lastIndex)
        playPcm(correctCache[idx])
    }

    /** Gentle soft wood-thud for incorrect guesses — never harsh or jarring. */
    fun wrong(view: View? = null) {
        val haptic = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        performHaptic(view, haptic)
        playPcm(wrongPcm)
    }

    /** Sparkling dual-bell chime when earning coins or claiming daily gifts. */
    fun coin(view: View? = null) {
        performHaptic(view, HapticFeedbackConstants.VIRTUAL_KEY)
        playPcm(coinPcm)
    }

    /** Satisfying warm shimmer chord when buying or equipping a shop item. */
    fun purchase(view: View? = null) {
        val haptic = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        performHaptic(view, haptic)
        playPcm(purchasePcm)
    }

    /** Joyful major-9th ascending marimba arpeggio on stage victory. */
    fun victory(view: View? = null) {
        performHaptic(view, HapticFeedbackConstants.LONG_PRESS)
        playPcm(victoryPcm)
    }

    /** Bright triumphant fanfare chime on player level-up. */
    fun levelUp(view: View? = null) {
        performHaptic(view, HapticFeedbackConstants.LONG_PRESS)
        playPcm(levelUpPcm)
    }

    /** Sparkling royal chord fanfare on achievement badge unlock. */
    fun achievement(view: View? = null) {
        val haptic = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        performHaptic(view, haptic)
        playPcm(achievementPcm)
    }

    // --- PCM Warm Waveform Synthesizers ---

    private fun synthesizeTap(): ShortArray {
        val count = (SAMPLE_RATE * 0.042).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val env = attackEnvelope(t, 0.002) * exp(-t * 95.0)
            val freq = 340.0 + 180.0 * exp(-t * 120.0)
            val sample = (sin(2.0 * PI * freq * t) * 0.78 + sin(4.0 * PI * freq * t) * 0.22) * env * 0.19
            toPcm16(sample)
        }
    }

    private fun synthesizeTick(): ShortArray {
        val count = (SAMPLE_RATE * 0.028).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val env = attackEnvelope(t, 0.001) * exp(-t * 145.0)
            val sample = sin(2.0 * PI * 920.0 * t) * env * 0.14
            toPcm16(sample)
        }
    }

    private fun synthesizeChime(freqHz: Double, durationMs: Int, amplitude: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val attack = attackEnvelope(t, 0.006)
            val envMain = attack * exp(-t * 10.5)
            val envOvertone = attack * exp(-t * 22.0)
            val envShimmer = attack * exp(-t * 32.0)
            val wave =
                sin(2.0 * PI * freqHz * t) * envMain * 0.70 +
                    sin(2.0 * PI * freqHz * 2.0 * t) * envOvertone * 0.22 +
                    sin(2.0 * PI * freqHz * 3.0 * t) * envShimmer * 0.08
            toPcm16(wave * amplitude)
        }
    }

    private fun synthesizeWrong(): ShortArray {
        val count = (SAMPLE_RATE * 0.19).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val env = attackEnvelope(t, 0.005) * exp(-t * 18.0)
            val freq = 220.0 - 62.0 * (t / 0.19).coerceIn(0.0, 1.0)
            val wave = sin(2.0 * PI * freq * t) * 0.8 + sin(2.0 * PI * (freq * 1.5) * t) * 0.2
            toPcm16(wave * env * 0.24)
        }
    }

    private fun synthesizeCoin(): ShortArray =
        mixNotes(
            totalMs = 310,
            notes = listOf(
                Triple(987.77, 0, 140),  // B5
                Triple(1318.51, 65, 230) // E6
            ),
            amplitude = 0.25
        )

    private fun synthesizePurchase(): ShortArray =
        mixNotes(
            totalMs = 420,
            notes = listOf(
                Triple(523.25, 0, 220),  // C5
                Triple(659.25, 55, 240), // E5
                Triple(783.99, 110, 280),// G5
                Triple(1046.50, 165, 250)// C6
            ),
            amplitude = 0.26
        )

    private fun synthesizeVictory(): ShortArray =
        mixNotes(
            totalMs = 680,
            notes = listOf(
                Triple(523.25, 0, 260),   // C5
                Triple(659.25, 85, 280),  // E5
                Triple(783.99, 170, 320), // G5
                Triple(987.77, 255, 340), // B5
                Triple(1046.50, 340, 340) // C6
            ),
            amplitude = 0.29
        )

    private fun synthesizeLevelUp(): ShortArray =
        mixNotes(
            totalMs = 760,
            notes = listOf(
                Triple(587.33, 0, 250),   // D5
                Triple(739.99, 90, 270),  // F#5
                Triple(880.00, 180, 310), // A5
                Triple(1174.66, 270, 480),// D6
                Triple(880.00, 270, 400)  // A5 harmony
            ),
            amplitude = 0.30
        )

    private fun synthesizeAchievement(): ShortArray =
        mixNotes(
            totalMs = 640,
            notes = listOf(
                Triple(659.25, 0, 220),   // E5
                Triple(783.99, 75, 220),  // G5
                Triple(987.77, 150, 260), // B5
                Triple(1318.51, 225, 410) // E6 sparkle
            ),
            amplitude = 0.28
        )

    private fun mixNotes(
        totalMs: Int,
        notes: List<Triple<Double, Int, Int>>,
        amplitude: Double
    ): ShortArray {
        val totalSamples = (SAMPLE_RATE * totalMs) / 1000
        val mix = DoubleArray(totalSamples)
        for ((freq, startMs, durMs) in notes) {
            val startIdx = (SAMPLE_RATE * startMs) / 1000
            val durSamples = (SAMPLE_RATE * durMs) / 1000
            for (j in 0 until durSamples) {
                val idx = startIdx + j
                if (idx >= totalSamples) break
                val t = j.toDouble() / SAMPLE_RATE
                val env = attackEnvelope(t, 0.006) * exp(-t * 8.5)
                val over = attackEnvelope(t, 0.006) * exp(-t * 20.0)
                mix[idx] += (sin(2.0 * PI * freq * t) * 0.72 * env +
                    sin(2.0 * PI * freq * 2.0 * t) * 0.28 * over) * amplitude
            }
        }
        return ShortArray(totalSamples) { i -> toPcm16(mix[i]) }
    }

    private fun attackEnvelope(t: Double, attackSec: Double): Double =
        if (t < attackSec) (t / attackSec).coerceIn(0.0, 1.0) else 1.0

    private fun toPcm16(sample: Double): Short =
        (sample.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
}
