package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.View

object SoundFeedback {
    private var enabled: Boolean = true
    private var hapticsEnabled: Boolean = true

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

    private fun playTone(tone: Int, durationMs: Int, volume: Int = 55) {
        if (!enabled) return
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, volume)
            tg.startTone(tone, durationMs)
            // Release gently on a short background thread so ToneGenerator doesn't leak native handles
            Thread {
                try {
                    Thread.sleep((durationMs + 100).toLong())
                    tg.release()
                } catch (_: Exception) {
                }
            }.start()
        } catch (e: Exception) {
            Log.w("SoundFeedback", "Tone playback skipped: ${e.message}")
        }
    }

    fun tap(view: View? = null) {
        performHaptic(view, HapticFeedbackConstants.KEYBOARD_TAP)
        playTone(ToneGenerator.TONE_PROP_BEEP, 28, 30)
    }

    fun correct(view: View? = null) {
        val haptic = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        performHaptic(view, haptic)
        playTone(ToneGenerator.TONE_PROP_ACK, 120, 60)
    }

    fun wrong(view: View? = null) {
        val haptic = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        performHaptic(view, haptic)
        playTone(ToneGenerator.TONE_PROP_NACK, 140, 55)
    }

    fun victory(view: View? = null) {
        performHaptic(view, HapticFeedbackConstants.LONG_PRESS)
        playTone(ToneGenerator.TONE_PROP_BEEP2, 240, 70)
    }
}
