package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.DetectionLog
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.RadarGreen
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalDarkBg
import com.example.ui.theme.TargetHumanRed

@Composable
fun LogHistoryDialog(
    logs: List<DetectionLog>,
    onDismiss: () -> Unit,
    onClearLogs: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = TacticalDarkBg,
            border = androidx.compose.foundation.BorderStroke(1.dp, RadarGreen)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TACTICAL DETECTION LOGS (${logs.size})",
                        color = RadarGreen,
                        fontSize = 14.sp
                    )
                    OutlinedButton(
                        onClick = onClearLogs,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TargetHumanRed),
                        border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(TargetHumanRed))
                    ) {
                        Text(text = "CLEAR", fontSize = 10.sp)
                    }
                }

                if (logs.isEmpty()) {
                    Text(
                        text = "No snapshots recorded yet.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(logs) { log ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(TacticalBorder.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                    .border(1.dp, TacticalBorder, RoundedCornerShape(4.dp))
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "[${log.timestamp}] ${log.targetId} (${log.type})", color = RadarCyan, fontSize = 11.sp)
                                    Text(text = "${log.temperature}°C", color = TargetHumanRed, fontSize = 11.sp)
                                }
                                Text(
                                    text = "DIST: ${log.distance}M | AZIMUTH: ${log.azimuth.toInt()}°",
                                    color = RadarGreen,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RadarGreen),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(RadarGreen))
                ) {
                    Text(text = "CLOSE", fontSize = 11.sp)
                }
            }
        }
    }
}
