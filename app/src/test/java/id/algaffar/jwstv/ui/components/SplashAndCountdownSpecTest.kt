package id.algaffar.jwstv.ui.components

import id.algaffar.jwstv.ui.components.hud.computeFlipFacePlacement
import id.algaffar.jwstv.ui.components.hud.formatCountdownMMSS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SplashAndCountdownSpecTest {

    @Test
    fun splashScreenUsesTenSecondDurationAndPermanentCredit() {
        assertEquals(10_000L, DEFAULT_SPLASH_DURATION_MS)
        assertEquals("by @roesch-alGaffar", SPLASH_PERMANENT_CREDIT)
        assertFalse(SPLASH_PERMANENT_CREDIT.startsWith("@by"))
    }

    @Test
    fun formatCountdownMMSSPadsMinutesAndSecondsConsistently() {
        assertEquals("00:00", formatCountdownMMSS(0L))
        assertEquals("00:09", formatCountdownMMSS(9L))
        assertEquals("02:00", formatCountdownMMSS(120L))
        assertEquals("14:35", formatCountdownMMSS(875L))
        assertEquals("105:04", formatCountdownMMSS(6304L))
    }

    @Test
    fun flipFacePlacementCoversFullDigitHeightAcrossTopAndBottomHalves() {
        val top = computeFlipFacePlacement(halfHeightPx = 220, isTopHalf = true)
        val bottom = computeFlipFacePlacement(halfHeightPx = 220, isTopHalf = false)

        // Full digit container must always be measured at 2x half-flap height (440px), not clamped to 220px
        assertEquals(440, top.fullHeightPx)
        assertEquals(440, bottom.fullHeightPx)

        // Reported height must match half-flap height so parent Box does not auto-center oversized child
        assertEquals(220, top.visibleHeightPx)
        assertEquals(220, bottom.visibleHeightPx)

        // Top half shows full-face rows [0, 220), bottom half shows [220, 440) -> contiguous 0px seam
        assertEquals(0, top.yOffsetPx)
        assertEquals(-220, bottom.yOffsetPx)
        val topVisibleEndInFullFace = -top.yOffsetPx + top.visibleHeightPx
        val bottomVisibleStartInFullFace = -bottom.yOffsetPx
        val bottomVisibleEndInFullFace = -bottom.yOffsetPx + bottom.visibleHeightPx
        assertEquals(topVisibleEndInFullFace, bottomVisibleStartInFullFace)
        assertEquals(bottom.fullHeightPx, bottomVisibleEndInFullFace)
    }
}
