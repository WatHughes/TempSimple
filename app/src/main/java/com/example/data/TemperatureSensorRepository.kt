package com.example.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

enum class TemperatureSensorSource {
    INFRARED_OBJECT,
    AMBIENT
}

sealed interface TemperatureReadingState {
    data class Reading(
        val fahrenheit: Float,
        val source: TemperatureSensorSource
    ) : TemperatureReadingState

    data class WaitingForData(
        val source: TemperatureSensorSource
    ) : TemperatureReadingState

    data object SensorUnavailable : TemperatureReadingState
}

interface TemperatureRepository {
    fun observeTemperature(): Flow<TemperatureReadingState>
}

class HardwareTemperatureRepository(
    context: Context
) : TemperatureRepository {

    private val sensorManager: SensorManager? =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    override fun observeTemperature(): Flow<TemperatureReadingState> = callbackFlow {
        val manager = sensorManager
        if (manager == null) {
            trySend(TemperatureReadingState.SensorUnavailable)
            close()
            return@callbackFlow
        }

        val resolved = resolveBestTemperatureSensor(manager)
        if (resolved == null) {
            trySend(TemperatureReadingState.SensorUnavailable)
            close()
            return@callbackFlow
        }

        val (sensor, source) = resolved
        trySend(TemperatureReadingState.WaitingForData(source))

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val celsius = event?.values?.firstOrNull() ?: return
                if (!celsius.isFinite()) return
                val fahrenheit = celsiusToFahrenheit(celsius)
                trySend(
                    TemperatureReadingState.Reading(
                        fahrenheit = fahrenheit,
                        source = source
                    )
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val registered = manager.registerListener(
            listener,
            sensor,
            SensorManager.SENSOR_DELAY_UI
        )
        if (!registered) {
            trySend(TemperatureReadingState.SensorUnavailable)
            close()
            return@callbackFlow
        }

        awaitClose {
            manager.unregisterListener(listener)
        }
    }

    private fun resolveBestTemperatureSensor(
        manager: SensorManager
    ): Pair<Sensor, TemperatureSensorSource>? {
        val infraredObjectSensor = findInfraredObjectSensor(manager)
        if (infraredObjectSensor != null) {
            return infraredObjectSensor to TemperatureSensorSource.INFRARED_OBJECT
        }

        val ambientSensor = manager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)
        if (ambientSensor != null) {
            return ambientSensor to TemperatureSensorSource.AMBIENT
        }

        return null
    }

    private fun findInfraredObjectSensor(manager: SensorManager): Sensor? {
        val allSensors = manager.getSensorList(Sensor.TYPE_ALL)
        return allSensors.firstOrNull { sensor ->
            if (sensor.type == Sensor.TYPE_AMBIENT_TEMPERATURE) return@firstOrNull false
            val descriptor = "${sensor.stringType.orEmpty()} ${sensor.name.orEmpty()}".lowercase()
            val excluded = EXCLUDED_KEYWORDS.any { descriptor.contains(it) }
            if (excluded) return@firstOrNull false

            val matchesIrThermometer =
                descriptor.contains("thermometer") ||
                    descriptor.contains("mlx906") ||
                    descriptor.contains("ir_temp") ||
                    descriptor.contains("object_temp") ||
                    (descriptor.contains("infrared") && descriptor.contains("temp")) ||
                    (descriptor.contains("thermal") && descriptor.contains("object"))
            matchesIrThermometer
        }
    }

    companion object {
        private val EXCLUDED_KEYWORDS = listOf(
            "battery",
            "cpu",
            "gpu",
            "charger",
            "pmic",
            "blaster",
            "proximity",
            "skin"
        )

        fun celsiusToFahrenheit(celsius: Float): Float = (celsius * 9f / 5f) + 32f
    }
}
