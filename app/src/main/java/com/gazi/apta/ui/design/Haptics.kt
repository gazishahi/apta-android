package com.gazi.apta.ui.design

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator

@Suppress("DEPRECATION")
object Haptics {

    private fun vibrator(context: Context): Vibrator =
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    /** Short tick as compass sweeps near Qibla */
    fun qiblaTick(context: Context) {
        vibrator(context).vibrate(
            VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    }

    /** Double-pulse when aligned with Qibla */
    fun qiblaFound(context: Context) {
        vibrator(context).vibrate(
            VibrationEffect.createWaveform(longArrayOf(0, 50, 30, 80), -1)
        )
    }

    /** Light tap for selection feedback */
    fun selection(context: Context) {
        vibrator(context).vibrate(
            VibrationEffect.createOneShot(15, 50)
        )
    }
}
