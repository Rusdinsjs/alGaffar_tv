package id.algaffar.jwstv.ui.screens.standby

import androidx.compose.ui.unit.dp
import id.algaffar.jwstv.domain.model.SlideshowGroup
import org.junit.Assert.assertEquals
import org.junit.Test

class FullscreenGroupHudOverlayTest {

    @Test
    fun `near adzan forces bottom-right hidden corner even when group showNextPrayerCard is false`() {
        val defaultGroup = SlideshowGroup.defaultGroups().first().copy(
            showNextPrayerCard = false,
            nextPrayerPosition = SlideshowGroup.POS_TOP_LEFT // stale position ignored when group toggle is off
        )

        val hidden = computeFullscreenHiddenCorners(
            group = defaultGroup,
            forceShowNextPrayer = true
        )
        val insets = computeFullscreenSafeAreaInsets(
            group = defaultGroup,
            forceShowNextPrayer = true
        )

        assertEquals(setOf(SlideshowGroup.POS_BOTTOM_RIGHT), hidden)
        assertEquals(0.dp, insets.bottomRight)
        assertEquals(0.dp, insets.bottomLeft)
    }

    @Test
    fun `no corners hidden when neither group nor near-adzan threshold triggers next prayer`() {
        val group = SlideshowGroup.defaultGroups().first().copy(showNextPrayerCard = false)

        val hidden = computeFullscreenHiddenCorners(
            group = group,
            forceShowNextPrayer = false
        )

        assertEquals(emptySet<String>(), hidden)
    }

    @Test
    fun `explicit group next prayer corner hides matching corner and preserves carousel insets`() {
        val group = SlideshowGroup.defaultGroups().first().copy(
            showNextPrayerCard = true,
            nextPrayerPosition = SlideshowGroup.POS_TOP_RIGHT,
            showPrayerCarousel = true,
            hudCarouselPosition = SlideshowGroup.HUD_CAROUSEL_BOTTOM
        )

        val hidden = computeFullscreenHiddenCorners(
            group = group,
            forceShowNextPrayer = false
        )
        val insets = computeFullscreenSafeAreaInsets(
            group = group,
            forceShowNextPrayer = false
        )

        assertEquals(setOf(SlideshowGroup.POS_TOP_RIGHT), hidden)
        assertEquals(0.dp, insets.topRight)
        assertEquals(225.dp, insets.bottomLeft)
        assertEquals(225.dp, insets.bottomRight)
    }

    @Test
    fun `tartil and tarhim keep status card clearance without hiding corners for next prayer`() {
        val group = SlideshowGroup.defaultGroups().first().copy(showNextPrayerCard = true)

        val hidden = computeFullscreenHiddenCorners(
            group = group,
            forceShowNextPrayer = true,
            isTartilOrTarhim = true
        )
        val tarhimInsets = computeFullscreenSafeAreaInsets(
            group = group,
            forceShowNextPrayer = true,
            isTartilOrTarhim = true,
            isTarhim = true
        )

        assertEquals(emptySet<String>(), hidden)
        assertEquals(150.dp, tarhimInsets.bottomRight)
        assertEquals(0.dp, tarhimInsets.bottomLeft)
    }
}
