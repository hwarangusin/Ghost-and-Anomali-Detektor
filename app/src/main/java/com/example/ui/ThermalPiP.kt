package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TargetType
import com.example.model.ThermalTarget
import com.example.ui.theme.RadarCyan

@Composable
fun ThermalPiPView(
    selectedTarget: ThermalTarget?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(130.dp)
            .height(100.dp)
            .border(1.5.dp, RadarCyan.copy(alpha = 0.7f), androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
            .background(Color.Black)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Ironbow thermal gradient background (Dark purple/blue to warm orange/yellow)
            val brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFB74D), // warm center (heat source)
                    Color(0xFFE65100), // orange
                    Color(0xFF4A148C), // purple
                    Color(0xFF0D0826)  // dark blue/black
                ),
                center = Offset(width * 0.5f, height * 0.55f),
                radius = width * 0.7f
            )
            drawRect(brush = brush)

            // Draw silhouette based on target type
            if (selectedTarget != null) {
                when (selectedTarget.type) {
                    TargetType.HUMAN -> {
                        val cx = width * 0.5f
                        val cy = height * 0.5f
                        drawCircle(color = Color.White, radius = 8f, center = Offset(cx, cy - 22f))
                        drawRect(
                            color = Color(0xFFFFEE58),
                            topLeft = Offset(cx - 10f, cy - 12f),
                            size = androidx.compose.ui.geometry.Size(20f, 36f)
                        )
                    }
                    TargetType.ANIMAL -> {
                        val cx = width * 0.5f
                        val cy = height * 0.55f
                        drawOval(
                            color = Color(0xFFFF9800),
                            topLeft = Offset(cx - 16f, cy - 10f),
                            size = androidx.compose.ui.geometry.Size(32f, 20f)
                        )
                    }
                    TargetType.ANOMALY -> {
                        val cx = width * 0.5f
                        val cy = height * 0.5f
                        drawCircle(
                            color = Color(0xFFFFEB3B),
                            radius = 16f,
                            center = Offset(cx, cy)
                        )
                    }
                }
            }

            // Crosshair overlay inside PiP
            drawLine(
                color = Color.White.copy(alpha = 0.4f),
                start = Offset(width * 0.5f, 0f),
                end = Offset(width * 0.5f, height),
                strokeWidth = 0.5f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.4f),
                start = Offset(0f, height * 0.5f),
                end = Offset(width, height * 0.5f),
                strokeWidth = 0.5f
            )
        }

        Text(
            text = selectedTarget?.let { "${it.id}: ${it.temperatureCelsius}°C" } ?: "THERMAL FEED",
            color = Color.White,
            fontSize = 9.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}
