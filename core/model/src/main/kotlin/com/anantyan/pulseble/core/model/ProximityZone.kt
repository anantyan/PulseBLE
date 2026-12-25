package com.anantyan.pulseble.core.model

/**
 * 6-Zone Proximity mapping derived from RSSI thresholds.
 */
enum class ProximityZone(
    val categoryName: String,
    val distanceDescription: String,
    val minRssi: Int,
    val maxRssi: Int,
    val ringIndex: Int, // 0 (innermost) to 4 (outermost), 5 for lost
) {
    VERY_CLOSE(
        categoryName = "Sangat Kuat (Sangat Dekat)",
        distanceDescription = "< 1 meter",
        minRssi = -30,
        maxRssi = -10,
        ringIndex = 0,
    ),
    CLOSE(
        categoryName = "Kuat (Dekat)",
        distanceDescription = "1 – 3 meter",
        minRssi = -50,
        maxRssi = -30,
        ringIndex = 1,
    ),
    MODERATE(
        categoryName = "Cukup / Baik",
        distanceDescription = "3 – 10 meter",
        minRssi = -70,
        maxRssi = -50,
        ringIndex = 2,
    ),
    WEAK(
        categoryName = "Lemah",
        distanceDescription = "10 – 20 meter",
        minRssi = -80,
        maxRssi = -70,
        ringIndex = 3,
    ),
    VERY_WEAK(
        categoryName = "Sangat Lemah / Putus-putus",
        distanceDescription = "> 20 meter (Batas jangkauan)",
        minRssi = -90,
        maxRssi = -80,
        ringIndex = 4,
    ),
    LOST(
        categoryName = "Sinyal Hilang (Lost)",
        distanceDescription = "Terputus / Di luar jangkauan",
        minRssi = Int.MIN_VALUE,
        maxRssi = -90,
        ringIndex = 5,
    );

    companion object {
        fun fromRssi(rssi: Int): ProximityZone = when {
            rssi >= -30 -> VERY_CLOSE
            rssi >= -50 -> CLOSE
            rssi >= -70 -> MODERATE
            rssi >= -80 -> WEAK
            rssi >= -90 -> VERY_WEAK
            else -> LOST
        }
    }
}
