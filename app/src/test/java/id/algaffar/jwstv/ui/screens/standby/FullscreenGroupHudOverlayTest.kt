package id.algaffar.jwstv.ui.screens.standby

import androidx.compose.ui.unit.dp
import id.algaffar.jwstv.domain.model.AppStateSettings
import id.algaffar.jwstv.domain.model.HudItemConfig
import id.algaffar.jwstv.domain.model.HudWidgetType
import id.algaffar.jwstv.domain.model.SlideItem
import id.algaffar.jwstv.domain.model.SlideshowGroup
import id.algaffar.jwstv.domain.model.SlideshowTargetState
import id.algaffar.jwstv.domain.model.StateSlideshowConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test
    fun `state hud collision shifts lower priority widget in same corner`() {
        val stateCfg = StateSlideshowConfig(
            stateKey = SlideshowTargetState.STANDBY.key,
            hudItems = listOf(
                HudItemConfig(
                    type = HudWidgetType.CARD_TANGGAL.key,
                    visible = true,
                    position = SlideshowGroup.POS_TOP_LEFT,
                    priority = 2
                ),
                HudItemConfig(
                    type = HudWidgetType.BRAND_SIMPLE.key,
                    visible = true,
                    position = SlideshowGroup.POS_TOP_LEFT,
                    priority = 1
                ),
                HudItemConfig(
                    type = HudWidgetType.QR_INFAQ.key,
                    visible = true,
                    position = SlideshowGroup.POS_BOTTOM_RIGHT,
                    priority = 1
                ),
                HudItemConfig(
                    type = HudWidgetType.QR_FINANCE.key,
                    visible = true,
                    position = SlideshowGroup.POS_BOTTOM_RIGHT,
                    priority = 3
                ),
                HudItemConfig(
                    type = HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL.key,
                    visible = true,
                    position = SlideshowGroup.POS_BOTTOM_LEFT,
                    priority = 4
                )
            )
        )

        val plan = resolveHudLayoutPlan(stateCfg)

        assertEquals(2, plan.topLeft.size)
        assertEquals(HudWidgetType.BRAND_SIMPLE, plan.topLeft[0].widget)
        assertFalse(plan.topLeft[0].isShifted)
        assertEquals(0, plan.topLeft[0].slotIndex)

        assertEquals(HudWidgetType.CARD_TANGGAL, plan.topLeft[1].widget)
        assertTrue(plan.topLeft[1].isShifted)
        assertEquals(1, plan.topLeft[1].slotIndex)

        assertEquals(2, plan.bottomRight.size)
        assertEquals(HudWidgetType.QR_INFAQ, plan.bottomRight[0].widget)
        assertFalse(plan.bottomRight[0].isShifted)
        assertEquals(HudWidgetType.QR_FINANCE, plan.bottomRight[1].widget)
        assertTrue(plan.bottomRight[1].isShifted)

        assertTrue(plan.showCarousel)
        assertFalse(plan.carouselAtTop)
        assertEquals(225, plan.bottomEdgeInsetDp)
    }

    @Test
    fun `state slideshow normalizes all 9 hud widgets and cascades library deletion`() {
        val customSlide = SlideItem(id = "custom_1", title = "Info Kajian", type = "text", enabled = true)
        val initial = AppStateSettings(
            slides = SlideItem.defaultSystemSlides() + customSlide,
            stateSlideshows = mapOf(
                SlideshowTargetState.TARTIL.key to StateSlideshowConfig(
                    stateKey = SlideshowTargetState.TARTIL.key,
                    slideIds = listOf(SlideItem.DEFAULT_WELCOME_ID, customSlide.id)
                )
            )
        )

        val normalizedHuds = initial.resolveStateSlideshow(SlideshowTargetState.TARTIL).normalizedHudItems()
        assertEquals(9, normalizedHuds.size)
        assertEquals(
            listOf(SlideItem.DEFAULT_WELCOME_ID, customSlide.id),
            initial.resolveSlidesForState(SlideshowTargetState.TARTIL).map { it.id }
        )

        val afterDelete = initial.deleteSlideFromLibrary(customSlide.id)
        assertEquals(
            listOf(SlideItem.DEFAULT_WELCOME_ID),
            afterDelete.resolveSlidesForState(SlideshowTargetState.TARTIL).map { it.id }
        )
    }
}
