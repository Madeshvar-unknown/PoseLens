package com.example.camera

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import com.example.model.SensorTelemetry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Tracks real hardware orientation (horizon roll, camera pitch, hand steadiness, and downward
 * stow detection) with smooth low-pass damping and delta-gated emissions for rock-solid UI performance.
 */
class HorizonSensorTracker(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val gravitySensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _telemetry = MutableStateFlow(SensorTelemetry())
    val telemetry: StateFlow<SensorTelemetry> = _telemetry.asStateFlow()

    private var smoothX = 0f
    private var smoothY = 9.81f
    private var smoothZ = 0f
    private var prevMagDelta = 0f
    private var initialized = false
    private var isStarted = false
    private var lastEmitMs = 0L

    fun start() {
        if (isStarted || gravitySensor == null) return
        try {
            sensorManager?.registerListener(this, gravitySensor, SensorManager.SENSOR_DELAY_UI)
            isStarted = true
        } catch (_: Throwable) {
        }
    }

    fun stop() {
        if (!isStarted) return
        try {
            sensorManager?.unregisterListener(this)
        } catch (_: Throwable) {
        }
        isStarted = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        val gx = event.values[0]
        val gy = event.values[1]
        val gz = event.values[2]

        if (!initialized) {
            smoothX = gx
            smoothY = gy
            smoothZ = gz
            initialized = true
        } else {
            val alpha = 0.16f
            val dx = gx - smoothX
            val dy = gy - smoothY
            val dz = gz - smoothZ
            val delta = sqrt(dx * dx + dy * dy + dz * dz)
            prevMagDelta = prevMagDelta * 0.8f + delta * 0.2f

            smoothX += alpha * dx
            smoothY += alpha * dy
            smoothZ += alpha * dz
        }

        val now = SystemClock.elapsedRealtime()
        if (now - lastEmitMs < 100L) return

        val rollRad = atan2(smoothX.toDouble(), smoothY.toDouble())
        val rollDeg = (rollRad * 180.0 / PI).toFloat().coerceIn(-45f, 45f)

        val xyMag = sqrt((smoothX * smoothX + smoothY * smoothY).toDouble())
        val pitchRad = atan2((-smoothZ).toDouble(), xyMag.coerceAtLeast(0.01))
        val pitchDeg = (pitchRad * 180.0 / PI).toFloat()

        val isLevel = abs(rollDeg) <= 1.8f && abs(pitchDeg) < 62f
        val isSteady = prevMagDelta < 0.35f
        val isPointedAtGround = smoothZ > 7.8f && abs(smoothY) < 5.5f

        val prev = _telemetry.value
        val changedMeaningfully =
            abs(rollDeg - prev.rollDegrees) >= 0.45f ||
                abs(pitchDeg - prev.pitchDegrees) >= 1.2f ||
                isLevel != prev.isLevel ||
                isSteady != prev.isSteady ||
                isPointedAtGround != prev.isPointedAtGround

        if (changedMeaningfully) {
            lastEmitMs = now
            _telemetry.value = SensorTelemetry(
                rollDegrees = rollDeg,
                pitchDegrees = pitchDeg,
                isLevel = isLevel,
                isSteady = isSteady,
                isPointedAtGround = isPointedAtGround
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
