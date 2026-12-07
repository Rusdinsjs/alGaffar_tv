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
                    type = HudWidgetType.BRAND.key,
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
        assertEquals(HudWidgetType.BRAND, plan.topLeft[0].widget)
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

    @Test
    fun `resolveHudLayoutPlan supports top-center, bottom-center, and ONE_SLIDE_PRAYER_TIME`() {
        val stateCfg = StateSlideshowConfig(
            stateKey = SlideshowTargetState.WAKTU_JUMAT.key,
            hudItems = listOf(
                HudItemConfig(
                    type = HudWidgetType.BRAND.key,
                    visible = true,
                    position = SlideshowGroup.POS_TOP_CENTER,
                    priority = 1
                ),
                HudItemConfig(
                    type = HudWidgetType.ONE_SLIDE_PRAYER_TIME.key,
                    visible = true,
                    position = SlideshowGroup.POS_BOTTOM_CENTER,
                    priority = 1
                )
            )
        )

        val plan = resolveHudLayoutPlan(stateCfg)

        assertEquals(1, plan.topCenter.size)
        assertEquals(HudWidgetType.BRAND, plan.topCenter[0].widget)
        assertEquals(1, plan.bottomCenter.size)
        assertEquals(HudWidgetType.ONE_SLIDE_PRAYER_TIME, plan.bottomCenter[0].widget)
    }

    @Test
    fun `assignGroupToState binds named Library group and hides HUD for Tartil and Tarhim`() {
        val customSlide = SlideItem(id = "slide_jumat_1", title = "Kas Jum'at", type = "text", enabled = true)
        val namedGroup = SlideshowGroup(
            id = "grp_jumat",
            name = "Group Jumat",
            enabled = true,
            slideIds = listOf(customSlide.id),
            hudItems = listOf(
                HudItemConfig(type = HudWidgetType.BRAND.key, visible = true, position = SlideshowGroup.POS_TOP_LEFT, priority = 1),
                HudItemConfig(type = HudWidgetType.ONE_SLIDE_PRAYER_TIME.key, visible = true, position = SlideshowGroup.POS_BOTTOM_RIGHT, priority = 2)
            )
        )
        val base = AppStateSettings(
            slides = SlideItem.defaultSystemSlides() + customSlide,
            slideGroups = listOf(namedGroup)
        )

        val boundJumat = base.assignGroupToState(SlideshowTargetState.WAKTU_JUMAT.key, namedGroup.id)
        val jumatResolved = boundJumat.resolveStateSlideshow(SlideshowTargetState.WAKTU_JUMAT)
        assertEquals(namedGroup.id, jumatResolved.groupId)
        assertEquals(listOf(customSlide.id), jumatResolved.slideIds)
        assertTrue(jumatResolved.hudConfigFor(HudWidgetType.BRAND).visible)
        assertTrue(jumatResolved.hudConfigFor(HudWidgetType.ONE_SLIDE_PRAYER_TIME).visible)

        // Assigning the same group to Tartil keeps slides but strips HUDs because supportsHud == false
        val boundTartil = boundJumat.assignGroupToState(SlideshowTargetState.TARTIL.key, namedGroup.id)
        val tartilResolved = boundTartil.resolveStateSlideshow(SlideshowTargetState.TARTIL)
        assertEquals(listOf(customSlide.id), tartilResolved.slideIds)
        assertTrue(tartilResolved.hudItems.none { it.visible })
    }

    @Test
    fun `standby Area Slide only displays slides from its Area group independently of Fullscreen group`() {
        val areaSlide = SlideItem(id = "slide_area_only", title = "Slide Area", type = "text", enabled = true)
        val fsSlide = SlideItem(id = "slide_fs_only", title = "Slide Fullscreen", type = "text", enabled = true)
        val areaGroup = SlideshowGroup(
            id = "grp_area",
            name = "Group Area 1",
            enabled = true,
            slideIds = listOf(areaSlide.id),
            displayArea = id.algaffar.jwstv.domain.model.SlideshowDisplayArea.SLIDESHOW_BOX.key
        )
        val fsGroup = SlideshowGroup(
            id = "grp_fs",
            name = "Group Fullscreen 1",
            enabled = true,
            slideIds = listOf(fsSlide.id),
            displayArea = id.algaffar.jwstv.domain.model.SlideshowDisplayArea.FULLSCREEN.key
        )
        val base = AppStateSettings(
            slides = SlideItem.defaultSystemSlides() + areaSlide + fsSlide,
            slideGroups = listOf(areaGroup, fsGroup)
        )

        val bound = base
            .assignGroupToState(SlideshowTargetState.STANDBY.key, areaGroup.id, isAreaSlide = true)
            .assignGroupToState(SlideshowTargetState.STANDBY.key, fsGroup.id, isAreaSlide = false)

        assertEquals(
            listOf(areaSlide.id),
            bound.resolveSlidesForState(SlideshowTargetState.STANDBY, isAreaSlide = true).map { it.id }
        )
        assertEquals(
            listOf(fsSlide.id),
            bound.resolveSlidesForState(SlideshowTargetState.STANDBY, isAreaSlide = false).map { it.id }
        )
    }

    @Test
    fun `default mode merges all enabled groups on matching surface and excludes ungrouped slides`() {
        val slideA1 = SlideItem(id = "s_a1", title = "Area 1", type = "text", enabled = true)
        val slideA2 = SlideItem(id = "s_a2", title = "Area 2", type = "text", enabled = true)
        val slideFs = SlideItem(id = "s_fs", title = "Fullscreen 1", type = "text", enabled = true)
        val ungroupedSlide = SlideItem(id = "s_loose", title = "Tanpa Group", type = "text", enabled = true)

        val areaGroup1 = SlideshowGroup(
            id = "grp_a1",
            name = "Group Area 1",
            enabled = true,
            slideIds = listOf(slideA1.id),
            displayArea = id.algaffar.jwstv.domain.model.SlideshowDisplayArea.SLIDESHOW_BOX.key
        )
        val areaGroup2 = SlideshowGroup(
            id = "grp_a2",
            name = "Group Area 2",
            enabled = true,
            slideIds = listOf(slideA2.id),
            displayArea = id.algaffar.jwstv.domain.model.SlideshowDisplayArea.SLIDESHOW_BOX.key
        )
        val fsGroup1 = SlideshowGroup(
            id = "grp_fs1",
            name = "Group FS 1",
            enabled = true,
            slideIds = listOf(slideFs.id),
            displayArea = id.algaffar.jwstv.domain.model.SlideshowDisplayArea.FULLSCREEN.key
        )

        val settings = AppStateSettings(
            slides = listOf(slideA1, slideA2, slideFs, ungroupedSlide),
            slideGroups = listOf(areaGroup1, areaGroup2, fsGroup1)
        )

        // Default on Area Slide merges all Area groups and excludes ungrouped & Fullscreen slides
        assertEquals(
            listOf(slideA1.id, slideA2.id),
            settings.resolveSlidesForState(SlideshowTargetState.STANDBY, isAreaSlide = true).map { it.id }
        )
        // Default on Fullscreen merges all Fullscreen groups and excludes ungrouped & Area slides
        assertEquals(
            listOf(slideFs.id),
            settings.resolveSlidesForState(SlideshowTargetState.STANDBY, isAreaSlide = false).map { it.id }
        )
    }

    @Test
    fun `assignGroupsToState supports multi-select groups and resets to Default when empty`() {
        val s1 = SlideItem(id = "s1", title = "S1", type = "text", enabled = true)
        val s2 = SlideItem(id = "s2", title = "S2", type = "text", enabled = true)
        val s3 = SlideItem(id = "s3", title = "S3", type = "text", enabled = true)
        val g1 = SlideshowGroup(
            id = "g1",
            name = "G1",
            enabled = true,
            slideIds = listOf(s1.id),
            displayArea = id.algaffar.jwstv.domain.model.SlideshowDisplayArea.FULLSCREEN.key
        )
        val g2 = SlideshowGroup(
            id = "g2",
            name = "G2",
            enabled = true,
            slideIds = listOf(s2.id),
            displayArea = id.algaffar.jwstv.domain.model.SlideshowDisplayArea.FULLSCREEN.key
        )
        val g3 = SlideshowGroup(
            id = "g3",
            name = "G3",
            enabled = true,
            slideIds = listOf(s3.id),
            displayArea = id.algaffar.jwstv.domain.model.SlideshowDisplayArea.FULLSCREEN.key
        )
        val base = AppStateSettings(
            slides = listOf(s1, s2, s3),
            slideGroups = listOf(g1, g2, g3)
        )

        // Select 2 of 3 groups
        val twoSelected = base.assignGroupsToState(
            SlideshowTargetState.WAKTU_JUMAT.key,
            listOf(g1.id, g3.id)
        )
        val resolvedTwo = twoSelected.resolveStateSlideshow(SlideshowTargetState.WAKTU_JUMAT)
        assertEquals(listOf(g1.id, g3.id), resolvedTwo.resolvedGroupIds())
        assertEquals(listOf(s1.id, s3.id), resolvedTwo.slideIds)

        // Reset to Default (empty selection) -> merges all 3 enabled Fullscreen groups
        val backToDefault = twoSelected.assignGroupsToState(
            SlideshowTargetState.WAKTU_JUMAT.key,
            emptyList()
        )
        val resolvedDefault = backToDefault.resolveStateSlideshow(SlideshowTargetState.WAKTU_JUMAT)
        assertTrue(resolvedDefault.resolvedGroupIds().isEmpty())
        assertEquals(listOf(s1.id, s2.id, s3.id), resolvedDefault.slideIds)
    }

    @Test
    fun `resolveGroupSlideEntries isolates HUD and overlays per group in Default and multi-select modes`() {
        val s1 = SlideItem(id = "s1", title = "Slide Group A", type = "text", enabled = true)
        val s2 = SlideItem(id = "s2", title = "Slide Group B", type = "text", enabled = true)

        val hudA = HudWidgetType.entries.map { w ->
            HudItemConfig(
                type = w.key,
                visible = (w == HudWidgetType.BRAND),
                position = w.defaultPosition,
                priority = w.defaultPriority
            )
        }
        val hudB = HudWidgetType.entries.map { w ->
            HudItemConfig(
                type = w.key,
                visible = (w == HudWidgetType.CARD_NEXT_PRAYER),
                position = w.defaultPosition,
                priority = w.defaultPriority
            )
        }

        val grpA = SlideshowGroup(
            id = "grp_a",
            name = "Group A",
            enabled = true,
            slideIds = listOf(s1.id),
            displayArea = id.algaffar.jwstv.domain.model.SlideshowDisplayArea.FULLSCREEN.key,
            overlayIds = listOf("ov_a"),
            hudItems = hudA
        )
        val grpB = SlideshowGroup(
            id = "grp_b",
            name = "Group B",
            enabled = true,
            slideIds = listOf(s2.id),
            displayArea = id.algaffar.jwstv.domain.model.SlideshowDisplayArea.FULLSCREEN.key,
            overlayIds = listOf("ov_b"),
            hudItems = hudB
        )

        val defaultSettings = AppStateSettings(
            slides = listOf(s1, s2),
            slideGroups = listOf(grpA, grpB)
        )

        // 1. Default mode: both groups play, each strictly keeping ONLY its own HUD and overlays
        val defaultEntries = defaultSettings.resolveGroupSlideEntries(SlideshowTargetState.STANDBY)
        assertEquals(listOf("s1" to "grp_a", "s2" to "grp_b"), defaultEntries.map { it.slide.id to it.ownerGroup?.id })
        assertTrue(defaultEntries[0].effectiveConfig.hudConfigFor(HudWidgetType.BRAND).visible)
        assertFalse(defaultEntries[0].effectiveConfig.hudConfigFor(HudWidgetType.CARD_NEXT_PRAYER).visible)
        assertEquals(listOf("ov_a"), defaultEntries[0].effectiveConfig.overlayIds)

        assertFalse(defaultEntries[1].effectiveConfig.hudConfigFor(HudWidgetType.BRAND).visible)
        assertTrue(defaultEntries[1].effectiveConfig.hudConfigFor(HudWidgetType.CARD_NEXT_PRAYER).visible)
        assertEquals(listOf("ov_b"), defaultEntries[1].effectiveConfig.overlayIds)

        // 2. Multi-checklist mode: selecting both groups also preserves strict per-group HUD isolation
        val multiSettings = defaultSettings.assignGroupsToState(
            SlideshowTargetState.WAKTU_JUMAT.key,
            listOf(grpA.id, grpB.id)
        )
        val multiEntries = multiSettings.resolveGroupSlideEntries(SlideshowTargetState.WAKTU_JUMAT)
        assertEquals(listOf("s1" to "grp_a", "s2" to "grp_b"), multiEntries.map { it.slide.id to it.ownerGroup?.id })
        assertTrue(multiEntries[0].effectiveConfig.hudConfigFor(HudWidgetType.BRAND).visible)
        assertFalse(multiEntries[0].effectiveConfig.hudConfigFor(HudWidgetType.CARD_NEXT_PRAYER).visible)
        assertFalse(multiEntries[1].effectiveConfig.hudConfigFor(HudWidgetType.BRAND).visible)
        assertTrue(multiEntries[1].effectiveConfig.hudConfigFor(HudWidgetType.CARD_NEXT_PRAYER).visible)
    }

    @Test
    fun `near adzan forces next prayer into bottom-right and hides other bottom-right HUD widgets`() {
        val stateCfg = StateSlideshowConfig(
            stateKey = SlideshowTargetState.WAKTU_JUMAT.key,
            hudItems = listOf(
                HudItemConfig(type = HudWidgetType.BRAND.key, visible = true, position = SlideshowGroup.POS_TOP_LEFT, priority = 1),
                HudItemConfig(type = HudWidgetType.QR_INFAQ.key, visible = true, position = SlideshowGroup.POS_BOTTOM_RIGHT, priority = 1),
                HudItemConfig(type = HudWidgetType.LIST_OVERLAY.key, visible = true, position = SlideshowGroup.POS_BOTTOM_RIGHT, priority = 2),
                HudItemConfig(type = HudWidgetType.CARD_NEXT_PRAYER.key, visible = false, position = SlideshowGroup.POS_TOP_RIGHT, priority = 3)
            )
        )

        val plan = resolveHudLayoutPlan(
            stateConfig = stateCfg,
            forceShowNextPrayer = true,
            isTartilOrTarhim = false
        )

        assertEquals(listOf(HudWidgetType.BRAND), plan.topLeft.map { it.widget })
        assertTrue(plan.topRight.isEmpty())
        assertEquals(listOf(HudWidgetType.CARD_NEXT_PRAYER), plan.bottomRight.map { it.widget })
    }
}
