package com.example.model

enum class TargetType(val label: String) {
    HUMAN("HUMAN"),
    ANIMAL("ANIMAL"),
    ANOMALY("ANOMALY")
}

data class ThermalTarget(
    val id: String,
    val type: TargetType,
    val distanceMeters: Float,
    val angleDegrees: Float, // 0 to 360
    val temperatureCelsius: Float,
    val speedKmh: Float,
    val headingDegrees: Float,
    val xOffset: Float = 0f,
    val yOffset: Float = 0f
)

data class DetectionLog(
    val id: String,
    val timestamp: String,
    val targetId: String,
    val type: TargetType,
    val distance: Float,
    val temperature: Float,
    val azimuth: Float
)

enum class ScanRadius(val meters: Float, val label: String) {
    METERS_10(10f, "10M"),
    METERS_25(25f, "25M"),
    METERS_50(50f, "50M")
}
