package com.denisijcu.nemesismobile

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

class SoundManager(context: Context) {
    // Generador de tonos tipo "Bip" de computadora vieja
    private val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    // Motor de vibración
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    // Sonido: "Procesando" (Bip corto)
    fun playClick() {
        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
    }

    // Sonido: "Seguro" (Ping agudo positivo)
    fun playSafe() {
        toneGen.startTone(ToneGenerator.TONE_CDMA_PIP, 150)
    }

    // 🚨 ALARMA DE AMENAZA (Sonido grave + Vibración Táctica)
    fun playThreatAlert() {
        // 1. Sonido de Alarma
        toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 700)

        // 2. Vibración (Patrón: Espera 0ms, Vibra 500ms)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(500)
        }
    }
}