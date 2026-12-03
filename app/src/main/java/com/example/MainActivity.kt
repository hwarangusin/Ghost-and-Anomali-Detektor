package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ControlDock
import com.example.ui.LogHistoryDialog
import com.example.ui.RadarCanvas
import com.example.ui.ThermalPiPView
import com.example.ui.ThermalRadarState
import com.example.ui.ThermalRadarViewModel
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.RadarGreen
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalDarkBg
import com.example.ui.theme.ThermalRadarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThermalRadarTheme {
                val viewModel: ThermalRadarViewModel = viewModel()
                val state by viewModel.state.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = TacticalDarkBg
                ) { innerPadding ->
                    ThermalRadarScreen(
                        state = state,
                        onScanRadiusChanged = viewModel::setScanRadius,
                        onThresholdChanged = viewModel::setThresholds,
                        onToggleScanning = viewModel::toggleScanning,
                        onToggleAlert = viewModel::toggleAlertTone,
                        onSelectTarget = viewModel::selectTarget,
                        onCalibrate = viewModel::calibrateSensor,
                        onRecordLog = viewModel::recordLog,
                        onShowLogs = { viewModel.setShowLogDialog(true) },
                        onDismissLogs = { viewModel.setShowLogDialog(false) },
                        onClearLogs = viewModel::clearLogs,
                        onAddTarget = viewModel::addCustomTarget,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ThermalRadarScreen(
    state: ThermalRadarState,
    onScanRadiusChanged: (com.example.model.ScanRadius) -> Unit,
    onThresholdChanged: (Float, Float) -> Unit,
    onToggleScanning: () -> Unit,
    onToggleAlert: () -> Unit,
    onSelectTarget: (String?) -> Unit,
    onCalibrate: () -> Unit,
    onRecordLog: () -> Unit,
    onShowLogs: () -> Unit,
    onDismissLogs: () -> Unit,
    onClearLogs: () -> Unit,
    onAddTarget: (com.example.model.TargetType) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedTarget = state.targets.find { it.id == state.selectedTargetId } ?: state.targets.firstOrNull()

    Box(modifier = modifier.fillMaxSize()) {
        // Central Radar Canvas
        RadarCanvas(
            sweepAngle = state.sweepAngle,
            targets = state.targets,
            selectedTargetId = state.selectedTargetId,
            scanRadius = state.scanRadius,
            onTargetSelected = onSelectTarget,
            modifier = Modifier.fillMaxSize()
        )

        // UI Overlay Layer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
        ) {
            // Top Status Telemetry Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TacticalDarkBg.copy(alpha = 0.9f), RoundedCornerShape(4.dp))
                    .border(1.dp, TacticalBorder, RoundedCornerShape(4.dp))
                    .padding(8.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    Text(text = "BAT: ${state.batteryPercent}% 🔋", color = RadarGreen, fontSize = 11.sp)
                    Text(text = "SENSOR: ${state.sensorName}", color = RadarCyan, fontSize = 11.sp)
                    Text(text = "AMB: ${state.ambientTemp}°C", color = RadarGreen, fontSize = 11.sp)
                    Text(text = "HDG: ${state.azimuthHeading.toString().padStart(3, '0')}° ${state.azimuthCompass}", color = RadarGreen, fontSize = 11.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    Text(text = "MODE: BIO-RADAR | RADIUS: ${state.scanRadius.label}", color = RadarGreen, fontSize = 11.sp)
                    Text(text = "ACTIVE TARGETS: ${state.targets.size}", color = if (state.targets.isNotEmpty()) Color.Red else RadarGreen, fontSize = 11.sp)
                }
            }

            // Middle layer: Selected target details banner if any
            if (selectedTarget != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .background(TacticalDarkBg.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                        .border(1.dp, RadarCyan.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "TARGET: ${selectedTarget.id} | ${selectedTarget.type} | DIST: ${selectedTarget.distanceMeters}M | TEMP: ${selectedTarget.temperatureCelsius}°C | AZ: ${selectedTarget.angleDegrees.toInt()}°",
                        color = RadarCyan,
                        fontSize = 11.sp
                    )
                }
            }

            // Bottom layer: PiP view + Control Dock
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // PiP Thermal View (Bottom Left)
                    ThermalPiPView(selectedTarget = selectedTarget)

                    // Scan Status summary box (Bottom Right)
                    Column(
                        modifier = Modifier
                            .background(TacticalDarkBg.copy(alpha = 0.9f), RoundedCornerShape(4.dp))
                            .border(1.dp, TacticalBorder, RoundedCornerShape(4.dp))
                            .padding(8.dp),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp)
                    ) {
                        Text(text = "SCAN STATUS: ${if (state.isScanning) "ACTIVE" else "PAUSED"}", color = RadarGreen, fontSize = 10.sp)
                        Text(text = "SENSITIVITY: HIGH", color = RadarGreen, fontSize = 10.sp)
                        Text(text = "BIO-FILTER: ON (${state.minThreshold}°C-${state.maxThreshold}°C)", color = RadarGreen, fontSize = 10.sp)
                    }
                }

                // Control Dock
                ControlDock(
                    scanRadius = state.scanRadius,
                    minThreshold = state.minThreshold,
                    maxThreshold = state.maxThreshold,
                    alertToneOn = state.alertToneOn,
                    isCalibrating = state.isCalibrating,
                    onRadiusChanged = onScanRadiusChanged,
                    onThresholdChanged = onThresholdChanged,
                    onCalibrate = onCalibrate,
                    onRecordLog = onRecordLog,
                    onToggleAlert = onToggleAlert,
                    onShowLogs = onShowLogs,
                    onAddTarget = onAddTarget
                )
            }
        }

        // Calibration overlay alert
        if (state.isCalibrating) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "CALIBRATING THERMAL SENSOR MATRIX...",
                    color = RadarCyan,
                    fontSize = 16.sp
                )
            }
        }

        // Log History Dialog
        if (state.showLogDialog) {
            LogHistoryDialog(
                logs = state.logs,
                onDismiss = onDismissLogs,
                onClearLogs = onClearLogs
            )
        }
    }
}
