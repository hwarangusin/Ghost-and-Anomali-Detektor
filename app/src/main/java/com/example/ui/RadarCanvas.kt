package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.model.ScanRadius
import com.example.model.TargetType
import com.example.model.ThermalTarget
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.RadarGreen
import com.example.ui.theme.RadarGreenDim
import com.example.ui.theme.TargetAnimalOrange
import com.example.ui.theme.TargetAnomalyYellow
import com.example.ui.theme.TargetHumanRed
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun RadarCanvas(
    sweepAngle: Float,
    targets: List<ThermalTarget>,
    selectedTargetId: String?,
    scanRadius: ScanRadius,
    onTargetSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(targets, scanRadius) {
                    detectTapGestures { offset ->
                        val width = size.width.toFloat()
                        val height = size.height.toFloat()
                        val centerX = width / 2f
                        val centerY = height / 2f
                        val maxRadius = minOf(centerX, centerY) * 0.9f

                        // Check which target was tapped
                        for (target in targets) {
                            val angleRad = Math.toRadians((target.angleDegrees - 90).toDouble())
                            val rRatio = (target.distanceMeters / scanRadius.meters).coerceIn(0f, 1f)
                            val targetX = centerX + (maxRadius * rRatio * cos(angleRad)).toFloat()
                            val targetY = centerY + (maxRadius * rRatio * sin(angleRad)).toFloat()

                            val distanceToTap = sqrt(
                                (offset.x - targetX) * (offset.x - targetX) +
                                        (offset.y - targetY) * (offset.y - targetY)
                            )
                            if (distanceToTap <= 40f) { // touch radius
                                onTargetSelected(target.id)
                                break
                            }
                        }
                    }
                }
        ) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val maxRadius = minOf(centerX, centerY) * 0.9f

            drawRadarBackground(centerX, centerY, maxRadius, scanRadius)
            drawSweepLine(centerX, centerY, maxRadius, sweepAngle)
            drawTargets(centerX, centerY, maxRadius, targets, selectedTargetId, scanRadius)
        }
    }
}

private fun DrawScope.drawRadarBackground(
    centerX: Float,
    centerY: Float,
    maxRadius: Float,
    scanRadius: ScanRadius
) {
    val gridColor = RadarGreen.copy(alpha = 0.25f)
    val ringColor = RadarGreen.copy(alpha = 0.35f)

    // Concentric Rings
    val numRings = 3
    for (i in 1..numRings) {
        val radius = maxRadius * (i.toFloat() / numRings.toFloat())
        drawCircle(
            color = ringColor,
            radius = radius,
            center = Offset(centerX, centerY),
            style = Stroke(width = 1.5f)
        )
    }

    // Crosshair Lines
    drawLine(
        color = gridColor,
        start = Offset(centerX - maxRadius, centerY),
        end = Offset(centerX + maxRadius, centerY),
        strokeWidth = 1f
    )
    drawLine(
        color = gridColor,
        start = Offset(centerX, centerY - maxRadius),
        end = Offset(centerX, centerY + maxRadius),
        strokeWidth = 1f
    )

    // Diagonal Crosshairs for Tactical HUD feel
    val diagOffset = maxRadius * 0.7071f
    drawLine(
        color = gridColor.copy(alpha = 0.15f),
        start = Offset(centerX - diagOffset, centerY - diagOffset),
        end = Offset(centerX + diagOffset, centerY + diagOffset),
        strokeWidth = 1f
    )
    drawLine(
        color = gridColor.copy(alpha = 0.15f),
        start = Offset(centerX - diagOffset, centerY + diagOffset),
        end = Offset(centerX + diagOffset, centerY - diagOffset),
        strokeWidth = 1f
    )

    // Center Crosshair Box
    drawRect(
        color = RadarGreen,
        topLeft = Offset(centerX - 4f, centerY - 4f),
        size = androidx.compose.ui.geometry.Size(8f, 8f),
        style = Fill
    )
}

private fun DrawScope.drawSweepLine(
    centerX: Float,
    centerY: Float,
    maxRadius: Float,
    sweepAngle: Float
) {
    // Sweep Sector / Line
    val angleRad = Math.toRadians((sweepAngle - 90).toDouble())
    val endX = centerX + (maxRadius * cos(angleRad)).toFloat()
    val endY = centerY + (maxRadius * sin(angleRad)).toFloat()

    // Draw sweep trail sector
    val sectorPath = Path().apply {
        moveTo(centerX, centerY)
        lineTo(endX, endY)
        // Draw arc or approximate wedge
        val prevAngleRad = Math.toRadians((sweepAngle - 93 - 90).toDouble())
        // For simplicity, draw glowing line and wedge
        close()
    }

    drawArc(
        color = RadarGreenDim,
        startAngle = sweepAngle - 30f,
        sweepAngle = 30f,
        useCenter = true,
        topLeft = Offset(centerX - maxRadius, centerY - maxRadius),
        size = androidx.compose.ui.geometry.Size(maxRadius * 2f, maxRadius * 2f),
        style = Fill
    )

    drawLine(
        color = RadarGreen,
        start = Offset(centerX, centerY),
        end = Offset(endX, endY),
        strokeWidth = 2.5f
    )
}

private fun DrawScope.drawTargets(
    centerX: Float,
    centerY: Float,
    maxRadius: Float,
    targets: List<ThermalTarget>,
    selectedTargetId: String?,
    scanRadius: ScanRadius
) {
    for (target in targets) {
        val angleRad = Math.toRadians((target.angleDegrees - 90).toDouble())
        val rRatio = (target.distanceMeters / scanRadius.meters).coerceIn(0f, 1f)
        val x = centerX + (maxRadius * rRatio * cos(angleRad)).toFloat()
        val y = centerY + (maxRadius * rRatio * sin(angleRad)).toFloat()

        val color = when (target.type) {
            TargetType.HUMAN -> TargetHumanRed
            TargetType.ANIMAL -> TargetAnimalOrange
            TargetType.ANOMALY -> TargetAnomalyYellow
        }

        val isSelected = target.id == selectedTargetId

        // Motion vector trail
        val tailAngleRad = Math.toRadians((target.angleDegrees - 90 - 15).toDouble())
        val tailX = x - (15f * cos(tailAngleRad)).toFloat()
        val tailY = y - (15f * sin(tailAngleRad)).toFloat()
        drawLine(
            color = color.copy(alpha = 0.5f),
            start = Offset(x, y),
            end = Offset(tailX, tailY),
            strokeWidth = 2f
        )

        // Draw selection halo if selected
        if (isSelected) {
            drawCircle(
                color = RadarCyan,
                radius = 12f,
                center = Offset(x, y),
                style = Stroke(width = 2f)
            )
        }

        // Draw target blip
        val blipRadius = when (target.type) {
            TargetType.HUMAN -> 6f
            TargetType.ANIMAL -> 5f
            TargetType.ANOMALY -> 7f
        }

        drawCircle(
            color = color,
            radius = blipRadius,
            center = Offset(x, y),
            style = Fill
        )

        // Outer glow
        drawCircle(
            color = color.copy(alpha = 0.3f),
            radius = blipRadius + 4f,
            center = Offset(x, y),
            style = Stroke(width = 1f)
        )
    }
}
