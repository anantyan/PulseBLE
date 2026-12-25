package com.anantyan.pulseble.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DistanceCalculatorTest {

    @Test
    fun testProximityZoneMapping() {
        assertEquals(ProximityZone.VERY_CLOSE, DistanceCalculator.getProximityZone(-10))
        assertEquals(ProximityZone.VERY_CLOSE, DistanceCalculator.getProximityZone(-25))
        assertEquals(ProximityZone.VERY_CLOSE, DistanceCalculator.getProximityZone(-30))

        assertEquals(ProximityZone.CLOSE, DistanceCalculator.getProximityZone(-31))
        assertEquals(ProximityZone.CLOSE, DistanceCalculator.getProximityZone(-45))
        assertEquals(ProximityZone.CLOSE, DistanceCalculator.getProximityZone(-50))

        assertEquals(ProximityZone.MODERATE, DistanceCalculator.getProximityZone(-51))
        assertEquals(ProximityZone.MODERATE, DistanceCalculator.getProximityZone(-65))
        assertEquals(ProximityZone.MODERATE, DistanceCalculator.getProximityZone(-70))

        assertEquals(ProximityZone.WEAK, DistanceCalculator.getProximityZone(-71))
        assertEquals(ProximityZone.WEAK, DistanceCalculator.getProximityZone(-79))
        assertEquals(ProximityZone.WEAK, DistanceCalculator.getProximityZone(-80))

        assertEquals(ProximityZone.VERY_WEAK, DistanceCalculator.getProximityZone(-81))
        assertEquals(ProximityZone.VERY_WEAK, DistanceCalculator.getProximityZone(-88))
        assertEquals(ProximityZone.VERY_WEAK, DistanceCalculator.getProximityZone(-90))

        assertEquals(ProximityZone.LOST, DistanceCalculator.getProximityZone(-91))
        assertEquals(ProximityZone.LOST, DistanceCalculator.getProximityZone(-100))
    }

    @Test
    fun testLogDistanceFormulaDistanceEstimation() {
        val distanceAt1m = DistanceCalculator.calculateDistanceMeters(
            rssi = -59.0,
            txPower1m = -59,
            pathLossExponent = 2.0,
        )
        assertEquals(1.0, distanceAt1m, 0.05)

        val closeDistance = DistanceCalculator.calculateDistanceMeters(
            rssi = -40.0,
            txPower1m = -59,
            pathLossExponent = 2.0,
        )
        assertTrue(closeDistance < 1.0)

        val farDistance = DistanceCalculator.calculateDistanceMeters(
            rssi = -79.0,
            txPower1m = -59,
            pathLossExponent = 2.0,
        )
        assertTrue(farDistance > 5.0)
    }

    @Test
    fun testEmaLowPassFilterSmoothsNoise() {
        val smoothed1 = DistanceCalculator.applyEmaFilter(-50, null)
        assertEquals(-50.0, smoothed1, 0.01)

        val smoothed2 = DistanceCalculator.applyEmaFilter(-70, smoothed1, alpha = 0.35)
        assertEquals(-57.0, smoothed2, 0.1)

        val smoothed3 = DistanceCalculator.applyEmaFilter(-70, smoothed2, alpha = 0.35)
        assertEquals(-61.5, smoothed3, 0.2)
    }
}
