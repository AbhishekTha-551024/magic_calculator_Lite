package com.magiclite.calculator.core.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.magiclite.calculator.core.logic.SettingsManager
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Hardware gestures that reveal a forced result.
 *
 * Every detector only fires when its switch is armed in the backstage and a magic effect is
 * selected. A single cooldown guards [Callback.onMagicTrigger] so that gestures which share an
 * accelerometer reading (face down, tilt, flip count, shake) cannot fire twice in a row.
 */
class MagicSensors(
    context: Context,
    private val settingsManager: SettingsManager,
    private val listener: Callback
) : SensorEventListener {

    interface Callback {
        fun onMagicTrigger(triggerType: String)
        fun onLuckyTrigger(value: Int)
        fun onShakeCount(count: Int)
    }

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val prox = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private val light = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val magnetic = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val shakeDetector = ShakeDetector { count ->
        fireIfArmed("SHAKE")
        listener.onShakeCount(count)
    }.apply { threshold = 7.0f }

    var isLuckyActive: Boolean = false
    var flipAlreadyPerformed = false

    private var lastFireAt = 0L
    private var proxNear = false
    private var lightPeak = 0f
    private var shadowFired = false
    private var fieldBaseline = -1f
    private var magnetFired = false
    private var faceDown = false
    private var tiltFired = false
    private var flipCount = 0
    private var gyroEnergy = 0f
    private var gyroWindowStart = 0L

    fun resume() {
        val mode = SensorManager.SENSOR_DELAY_UI
        accel?.let { sensorManager.registerListener(this, it, mode) }
        prox?.let { sensorManager.registerListener(this, it, mode) }
        light?.let { sensorManager.registerListener(this, it, mode) }
        magnetic?.let { sensorManager.registerListener(this, it, mode) }
        gyro?.let { sensorManager.registerListener(this, it, mode) }
    }

    fun pause() = sensorManager.unregisterListener(this)

    fun destroy() = pause()

    override fun onSensorChanged(event: SensorEvent) {
        if (settingsManager.activeMagic == "LUCKY" && isLuckyActive) {
            when (event.sensor.type) {
                Sensor.TYPE_PROXIMITY -> if (event.values[0] < 5.0f) listener.onLuckyTrigger(1)
                Sensor.TYPE_LIGHT -> if (event.values[0] < 5) listener.onLuckyTrigger(5)
                Sensor.TYPE_ACCELEROMETER -> if (event.values[2] < -8.5f) listener.onLuckyTrigger(2)
            }
            return
        }

        when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY -> onProximity(event)
            Sensor.TYPE_LIGHT -> onLight(event)
            Sensor.TYPE_MAGNETIC_FIELD -> onMagnetic(event)
            Sensor.TYPE_GYROSCOPE -> onGyroscope(event)
            Sensor.TYPE_ACCELEROMETER -> onAccelerometer(event)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    // ── Detectors ────────────────────────────────────────────────────────────

    /** Hand waved over the earpiece. */
    private fun onProximity(event: SensorEvent) {
        val near = event.values[0] < event.sensor.maximumRange.coerceAtMost(5.0f)
        if (near && !proxNear) fireIfArmed("PROXIMITY")
        proxNear = near
    }

    /** Shadow cast over the ambient light sensor. */
    private fun onLight(event: SensorEvent) {
        val lux = event.values[0]
        if (lux > 20f) {
            lightPeak = lux
            shadowFired = false
        } else if (!shadowFired && lightPeak > 20f && lux < lightPeak * 0.15f) {
            shadowFired = true
            fireIfArmed("LIGHT")
        }
    }

    /** Magnet brought close to the field sensor. */
    private fun onMagnetic(event: SensorEvent) {
        val v = event.values
        val strength = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
        if (fieldBaseline < 0f) {
            fieldBaseline = strength
            return
        }
        val deviation = strength - fieldBaseline
        fieldBaseline += deviation * 0.02f
        if (!magnetFired && abs(deviation) > 45f) {
            magnetFired = true
            fireIfArmed("MAGNETIC")
        } else if (magnetFired && abs(deviation) < 15f) {
            magnetFired = false
        }
    }

    /** Wrist spin — angular velocity integrated over a short window. */
    private fun onGyroscope(event: SensorEvent) {
        val now = System.currentTimeMillis()
        if (now - gyroWindowStart > 400L) {
            gyroWindowStart = now
            gyroEnergy = 0f
        }
        val v = event.values
        gyroEnergy += abs(v[0]) + abs(v[1]) + abs(v[2])
        if (gyroEnergy > 5f) {
            gyroEnergy = 0f
            fireIfArmed("GYRO")
        }
    }

    /** Shake, tilt, face-down flip and the three-flip counter all read the accelerometer. */
    private fun onAccelerometer(event: SensorEvent) {
        shakeDetector.onSensorChanged(event)

        val v = event.values
        val z = v[2]

        if (z < -6.0f && !faceDown) {
            faceDown = true
            flipCount++
            if (flipCount >= 3 && settingsManager.isTriggerEnabled("ROTATE_FLIPS")) {
                flipCount = 0
                fireIfArmed("ROTATE_FLIPS")
            } else {
                fireIfArmed("FACE_DOWN")
            }
        } else if (z > 6.0f) {
            faceDown = false
        }

        val tilt = Math.toDegrees(
            atan2(sqrt(v[0] * v[0] + v[1] * v[1]).toDouble(), abs(z).toDouble())
        ).toFloat()
        if (!tiltFired && tilt > 78f) {
            tiltFired = true
            fireIfArmed("TILT")
        } else if (tiltFired && tilt < 40f) {
            tiltFired = false
        }
    }

    // ── Firing ───────────────────────────────────────────────────────────────

    /** @return true when the gesture was passed on to the calculator screen. */
    private fun fireIfArmed(trigger: String): Boolean {
        if (settingsManager.activeMagic == "NONE") return false
        if (!settingsManager.isTriggerEnabled(trigger)) return false

        val now = System.currentTimeMillis()
        if (now - lastFireAt < TRIGGER_COOLDOWN) return true
        lastFireAt = now
        listener.onMagicTrigger(trigger)
        return true
    }

    private companion object {
        private const val TRIGGER_COOLDOWN = 1200L
    }
}
