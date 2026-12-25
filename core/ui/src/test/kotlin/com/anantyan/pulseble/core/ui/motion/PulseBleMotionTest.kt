package com.anantyan.pulseble.core.ui.motion

import androidx.compose.animation.core.Spring
import com.anantyan.pulseble.core.ui.theme.PulseBleTypography
import com.anantyan.pulseble.core.ui.theme.TabularFiguresSetting
import com.anantyan.pulseble.core.ui.theme.tabular
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PulseBleMotionTest {

    @Test
    fun standardSpring_usesNoBouncyMediumLowPhysics() {
        val spec = PulseBleMotion.standardSpring<Float>()
        assertEquals(Spring.DampingRatioNoBouncy, spec.dampingRatio)
        assertEquals(Spring.StiffnessMediumLow, spec.stiffness)
    }

    @Test
    fun zeroFlickerMotionSpecs_constructCleanTransitions() {
        assertEquals(260, PulseBleMotion.ScreenSlideDurationMs)
        assertEquals(80, PulseBleMotion.ScreenExitFadeDelayMs)
        assertNotNull(PulseBleMotion.screenEnterTransition())
        assertNotNull(PulseBleMotion.screenExitTransition())
        assertNotNull(PulseBleMotion.screenPopEnterTransition())
        assertNotNull(PulseBleMotion.screenPopExitTransition())
        assertNotNull(PulseBleMotion.paneEnterTransition())
        assertNotNull(PulseBleMotion.paneExitTransition())
        assertNotNull(PulseBleMotion.overlayEnterTransition())
        assertNotNull(PulseBleMotion.overlayExitTransition())
        assertNotNull(PulseBleMotion.tabTransitionSpec(isForward = true))
        assertNotNull(PulseBleMotion.tabTransitionSpec(isForward = false))
        assertNotNull(PulseBleMotion.bannerTransitionSpec())
    }

    @Test
    fun tabularExtension_appliesTnumFeatureSetting() {
        assertNull(PulseBleTypography.bodyLarge.fontFeatureSettings)
        assertEquals(TabularFiguresSetting, PulseBleTypography.bodyLarge.tabular.fontFeatureSettings)
        assertEquals(TabularFiguresSetting, PulseBleTypography.labelSmall.fontFeatureSettings)
        assertEquals(TabularFiguresSetting, PulseBleTypography.labelMedium.fontFeatureSettings)
    }
}
