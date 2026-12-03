package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.DetectionLog
import com.example.model.ScanRadius
import com.example.model.TargetType
import com.example.model.ThermalTarget
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ThermalRadarState(
    val sensorName: String = "FLIR-MOD-C",
    val batteryPercent: Int = 88,
    val ambientTemp: Float = 23.5f,
    val azimuthHeading: Int = 30,
    val azimuthCompass: String = "NE",
    val scanRadius: ScanRadius = ScanRadius.METERS_50,
    val minThreshold: Float = 35.0f,
    val maxThreshold: Float = 42.0f,
    val isScanning: Boolean = true,
    val alertToneOn: Boolean = true,
    val sweepAngle: Float = 0f,
    val targets: List<ThermalTarget> = emptyList(),
    val selectedTargetId: String? = "T-01",
    val logs: List<DetectionLog> = emptyList(),
    val isCalibrating: Boolean = false,
    val showLogDialog: Boolean = false
)

class ThermalRadarViewModel : ViewModel() {
    private val _state = MutableStateFlow(ThermalRadarState())
    val state: StateFlow<ThermalRadarState> = _state.asStateFlow()

    private var scanJob: Job? = null

    init {
        // Initialize default targets matching reference spec
        val initialTargets = listOf(
            ThermalTarget(
                id = "T-01",
                type = TargetType.HUMAN,
                distanceMeters = 18.4f,
                angleDegrees = 125f,
                temperatureCelsius = 36.9f,
                speedKmh = 2.4f,
                headingDegrees = 110f
            ),
            ThermalTarget(
                id = "T-02",
                type = TargetType.ANIMAL,
                distanceMeters = 9.2f,
                angleDegrees = 45f,
                temperatureCelsius = 38.5f,
                speedKmh = 4.1f,
                headingDegrees = 30f
            ),
            ThermalTarget(
                id = "T-03",
                type = TargetType.HUMAN,
                distanceMeters = 42.1f,
                angleDegrees = 210f,
                temperatureCelsius = 36.7f,
                speedKmh = 1.2f,
                headingDegrees = 200f
            )
        )
        _state.update { it.copy(targets = initialTargets) }
        startRadarLoop()
    }

    private fun startRadarLoop() {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            while (isActive) {
                delay(50) // 20 fps sweep & movement update
                if (_state.value.isScanning) {
                    _state.update { current ->
                        val newSweep = (current.sweepAngle + 3f) % 360f
                        // Simulate slight target motion
                        val updatedTargets = current.targets.map { target ->
                            val angleShift = (Math.random() - 0.5f).toFloat() * 0.5f
                            val distShift = (Math.random() - 0.5f).toFloat() * 0.1f
                            target.copy(
                                angleDegrees = (target.angleDegrees + angleShift + 360f) % 360f,
                                distanceMeters = (target.distanceMeters + distShift).coerceIn(2f, current.scanRadius.meters)
                            )
                        }
                        current.copy(
                            sweepAngle = newSweep,
                            targets = updatedTargets
                        )
                    }
                }
            }
        }
    }

    fun setScanRadius(radius: ScanRadius) {
        _state.update { it.copy(scanRadius = radius) }
    }

    fun setThresholds(min: Float, max: Float) {
        _state.update { it.copy(minThreshold = min, maxThreshold = max) }
    }

    fun toggleScanning() {
        _state.update { it.copy(isScanning = !it.isScanning) }
    }

    fun toggleAlertTone() {
        _state.update { it.copy(alertToneOn = !it.alertToneOn) }
    }

    fun selectTarget(targetId: String?) {
        _state.update { it.copy(selectedTargetId = targetId) }
    }

    fun calibrateSensor() {
        viewModelScope.launch {
            _state.update { it.copy(isCalibrating = true) }
            delay(1200)
            _state.update { it.copy(isCalibrating = false, ambientTemp = 23.8f) }
        }
    }

    fun recordLog() {
        val currentSelected = _state.value.targets.find { it.id == _state.value.selectedTargetId }
            ?: _state.value.targets.firstOrNull()

        if (currentSelected != null) {
            val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val timeStr = formatter.format(Date())
            val newLog = DetectionLog(
                id = "LOG-${System.currentTimeMillis()}",
                timestamp = timeStr,
                targetId = currentSelected.id,
                type = currentSelected.type,
                distance = currentSelected.distanceMeters,
                temperature = currentSelected.temperatureCelsius,
                azimuth = currentSelected.angleDegrees
            )
            _state.update { it.copy(logs = listOf(newLog) + it.logs, showLogDialog = true) }
        } else {
            _state.update { it.copy(showLogDialog = true) }
        }
    }

    fun setShowLogDialog(show: Boolean) {
        _state.update { it.copy(showLogDialog = show) }
    }

    fun clearLogs() {
        _state.update { it.copy(logs = emptyList()) }
    }

    fun addCustomTarget(type: TargetType) {
        val newId = "T-0${_state.value.targets.size + 1}"
        val angle = (_state.value.sweepAngle + 45f) % 360f
        val distance = 15f + (Math.random() * 20f).toFloat()
        val temp = when (type) {
            TargetType.HUMAN -> 36.8f + (Math.random() * 1.2f).toFloat()
            TargetType.ANIMAL -> 38.0f + (Math.random() * 2.5f).toFloat()
            TargetType.ANOMALY -> 43.0f + (Math.random() * 5.0f).toFloat()
        }
        val newTarget = ThermalTarget(
            id = newId,
            type = type,
            distanceMeters = distance,
            angleDegrees = angle,
            temperatureCelsius = temp,
            speedKmh = 2.0f,
            headingDegrees = angle
        )
        _state.update { it.copy(targets = it.targets + newTarget, selectedTargetId = newId) }
    }
}
