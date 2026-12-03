package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ScanRadius
import com.example.model.TargetType
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.RadarGreen
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalSurface

@Composable
fun ControlDock(
    scanRadius: ScanRadius,
    minThreshold: Float,
    maxThreshold: Float,
    alertToneOn: Boolean,
    isCalibrating: Boolean,
    onRadiusChanged: (ScanRadius) -> Unit,
    onThresholdChanged: (Float, Float) -> Unit,
    onCalibrate: () -> Unit,
    onRecordLog: () -> Unit,
    onToggleAlert: () -> Unit,
    onShowLogs: () -> Unit,
    onAddTarget: (TargetType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(TacticalSurface.copy(alpha = 0.95f), RoundedCornerShape(8.dp))
            .border(1.dp, TacticalBorder, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Radius Selector & Quick Add Targets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RADIUS:",
                color = RadarGreen,
                fontSize = 11.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ScanRadius.entries.forEach { radius ->
                    val isSelected = scanRadius == radius
                    OutlinedButton(
                        onClick = { onRadiusChanged(radius) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) RadarGreen.copy(alpha = 0.2f) else Color.Transparent,
                            contentColor = if (isSelected) RadarGreen else RadarGreen.copy(alpha = 0.6f)
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) RadarGreen else TacticalBorder)
                        ),
                        modifier = Modifier.padding(0.dp)
                    ) {
                        Text(text = radius.label, fontSize = 10.sp)
                    }
                }
            }
        }

        // Row 2: Add simulation targets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "SIMULATE:", color = RadarCyan, fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(
                    onClick = { onAddTarget(TargetType.HUMAN) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(Color.Red.copy(alpha = 0.5f)))
                ) {
                    Text("+HUMAN", fontSize = 9.sp)
                }
                OutlinedButton(
                    onClick = { onAddTarget(TargetType.ANIMAL) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Magenta),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(Color.Magenta.copy(alpha = 0.5f)))
                ) {
                    Text("+ANIMAL", fontSize = 9.sp)
                }
                OutlinedButton(
                    onClick = { onAddTarget(TargetType.ANOMALY) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Yellow),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(Color.Yellow.copy(alpha = 0.5f)))
                ) {
                    Text("+ANOMALY", fontSize = 9.sp)
                }
            }
        }

        // Row 3: Action Buttons ([CALIBRATE], [RECORD LOG], [LOGS], [TONE])
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TacticalButton(
                text = if (isCalibrating) "CALIBRATING..." else "[CALIBRATE]",
                onClick = onCalibrate,
                color = RadarCyan
            )
            TacticalButton(
                text = "[RECORD LOG]",
                onClick = onRecordLog,
                color = RadarGreen
            )
            TacticalButton(
                text = "[LOGS]",
                onClick = onShowLogs,
                color = RadarGreen
            )
            TacticalButton(
                text = if (alertToneOn) "[TONE: ON]" else "[TONE: OFF]",
                onClick = onToggleAlert,
                color = if (alertToneOn) RadarGreen else Color.Gray
            )
        }
    }
}

@Composable
fun TacticalButton(
    text: String,
    onClick: () -> Unit,
    color: Color
) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = color.copy(alpha = 0.1f),
            contentColor = color
        ),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            brush = androidx.compose.ui.graphics.SolidColor(color.copy(alpha = 0.6f))
        )
    ) {
        Text(text = text, fontSize = 9.sp)
    }
}
