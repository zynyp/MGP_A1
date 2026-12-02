package app.gdt.csgocaseopeningsim.models

import kotlin.math.floor
import kotlin.math.sqrt

import kotlin.time.Duration.Companion.milliseconds

import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener

import android.hardware.SensorManager

import android.os.SystemClock

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope

import androidx.compose.ui.hapticfeedback.HapticFeedbackType

import app.gdt.csgocaseopeningsim.managers.MLS

class ModelTokens(app: Application) : AndroidViewModel(app) {
    private companion object {
        private const val TIER_MAX_BASE  : Float = 5.6f
        private const val TIER_MULTIPLIER: Float = 1.18f

        private const val PROGRESS_DRAIN_SECS: Float = 0.64f
        private const val     TIME_RESTART_MS: Float = 3600.0f

        private const val TOKEN_MULTIPLIER: Float = 1.44f

        private const val SHAKE_AMT_THRESHOLD: Float =  18.6f
        private const val SHAKE_DEBOUNCE_MS  : Float = 120.0f
    }

    private var tier = 0

    private val _amtProgress = MutableStateFlow(0.0f)
            val  amtProgress = _amtProgress.asStateFlow()

    val amtMax: Float; get() { return TIER_MAX_BASE * (tier + 1) * TIER_MULTIPLIER }

    val nTokensEarnable: Int; get() { return floor(TOKEN_MULTIPLIER * (tier + 1) * TIER_MULTIPLIER).toInt() }

    private var           timeCurrMs: Long = 0
    private var timeLastProgressedMs: Long = 0
    private var     timeLastShakenMs: Long = 0

    private val managerSensor =
        app.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val _channelHaptic = Channel<HapticFeedbackType>(Channel.BUFFERED)
            val  channelHaptic = _channelHaptic.receiveAsFlow()

    private val flowShake: Flow<Unit> = callbackFlow {
        val accelerometer = managerSensor.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accelerometer == null) {
            close()
            return@callbackFlow
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(evt: SensorEvent?) {
                if (evt == null) return

                val x = evt.values[0]
                val y = evt.values[1]
                val z = evt.values[2]

                val magForce = sqrt(x * x + y * y + z * z) - SensorManager.STANDARD_GRAVITY
                if (magForce > SHAKE_AMT_THRESHOLD) {
                    if (timeCurrMs - timeLastShakenMs < SHAKE_DEBOUNCE_MS) return

                    timeLastShakenMs = timeCurrMs
                    trySend(Unit)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        managerSensor.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        awaitClose { managerSensor.unregisterListener(listener) }
    }

    init {
        viewModelScope.launch { flowShake.collect { makeProgress() } }
        viewModelScope.launch {
            var timeLastMs = SystemClock.elapsedRealtime()
            timeLastProgressedMs = timeLastMs

            while (isActive) {
                timeCurrMs = SystemClock.elapsedRealtime()

                val deltaSecs = (timeCurrMs - timeLastMs) / 1000.0f
                timeLastMs = timeCurrMs

                _amtProgress.value -= PROGRESS_DRAIN_SECS * tier * TIER_MULTIPLIER * deltaSecs

                if (tier > 0 && _amtProgress.value <= 0.0f) {
                    tier--
                    _amtProgress.value = amtMax / 3.0f
                }

                if (_amtProgress.value > amtMax) {
                    MLS.nTokens += nTokensEarnable

                    tier++
                    _amtProgress.value = amtMax / 2.0f
                }

                if (timeCurrMs - timeLastProgressedMs > TIME_RESTART_MS) {
                    tier = 0
                    _amtProgress.value = 0.0f
                }

                delay(16.milliseconds)
            }
        }
    }

    fun makeProgress() {
        _amtProgress.value += 1.0f
        timeLastProgressedMs = timeCurrMs

        viewModelScope.launch {
            _channelHaptic.send(if (_amtProgress.value > amtMax) HapticFeedbackType.Reject else HapticFeedbackType.KeyboardTap)
        }
    }
}
