package id.algaffar.jwstv.ui.components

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
}
