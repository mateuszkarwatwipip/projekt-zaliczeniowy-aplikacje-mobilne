package com.example.phtv1

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.CountDownTimer

class LightSensorController(
    context: Context,
    private val appState: AppState
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
    private var countDownTimer: CountDownTimer? = null

    init {
        appState.hasSensor = lightSensor != null
    }

    fun startListening() {
        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    fun startSession(durationSeconds: Int = 10, onSessionFinished: () -> Unit = {}) {
        if (appState.isMeasuring) return

        appState.isMeasuring = true
        appState.resetujStatystyki()
        appState.secondsLeft = durationSeconds

        countDownTimer = object : CountDownTimer(durationSeconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                appState.secondsLeft = (millisUntilFinished / 1000).toInt()
                appState.dodajProbe(appState.currentLux)
            }

            override fun onFinish() {
                appState.isMeasuring = false
                appState.secondsLeft = 0
                onSessionFinished()
            }
        }.start()
    }

    fun resetSession() {
        countDownTimer?.cancel()
        appState.isMeasuring = false
        appState.resetujStatystyki()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_LIGHT) {
            appState.aktualizujOdczyt(event.values[0])
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Nie wymagane dla czujnika światła
    }
}