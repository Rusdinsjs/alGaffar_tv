package id.algaffar.jwstv.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SlideshowGroupResolutionTest {

    @Test
    fun `single library slide can belong to multiple groups via slideIds`() {
        val sharedSlide = SlideItem(
            id = "shared-kajian",
            title = "Poster Kajian",
            type = "image",
            source = SlideItem.SOURCE_UPLOAD,
            imageUrl = "slides/kajian.jpg",
            duration = 12,
            enabled = true
        )
        val library = SlideItem.defaultSystemSlides() + sharedSlide

        val groupStandby = SlideshowGroup(
            id = "g-standby",
            name = "Standby",
            enabled = true,
            slideIds = listOf(SlideItem.DEFAULT_WELCOME_ID, sharedSlide.id),
            displayArea = SlideshowDisplayArea.SLIDESHOW_BOX.key,
            targetStates = listOf(SlideshowTargetState.STANDBY.key)
        )
        val groupTartil = SlideshowGroup(
            id = "g-tartil",
            name = "Tartil",
            enabled = true,
            slideIds = listOf(sharedSlide.id, SlideItem.DEFAULT_ANALOG_CLOCK_ID),
            displayArea = SlideshowDisplayArea.FULLSCREEN.key,
            targetStates = listOf(SlideshowTargetState.TARTIL.key)
        )

        val settings = AppStateSettings(
            slides = library,
            slideGroups = listOf(groupStandby, groupTartil)
        )

        val standbyGroups = settings.resolveGroupsForState(
            SlideshowTargetState.STANDBY,
            SlideshowDisplayArea.SLIDESHOW_BOX
        )
        val tartilGroups = settings.resolveGroupsForState(
            SlideshowTargetState.TARTIL,
            SlideshowDisplayArea.FULLSCREEN
        )

        assertEquals(1, standbyGroups.size)
        assertEquals(listOf(SlideItem.DEFAULT_WELCOME_ID, sharedSlide.id), standbyGroups.first().activeSlidesFor(settings).map { it.id })

        assertEquals(1, tartilGroups.size)
        assertEquals(listOf(sharedSlide.id, SlideItem.DEFAULT_ANALOG_CLOCK_ID), tartilGroups.first().activeSlidesFor(settings).map { it.id })
    }

    @Test
    fun `holiday standby temporarily replaces daily standby and falls back when absent`() {
        val dailySlide = SlideItem(id = "s-daily", title = "Daily", type = "text", enabled = true)
        val eidSlide = SlideItem(id = "s-eid", title = "Eid", type = "text", enabled = true)

        val dailyGroup = SlideshowGroup(
            id = "g-daily",
            enabled = true,
            slideIds = listOf(dailySlide.id),
            displayArea = SlideshowDisplayArea.BOTH.key,
            targetStates = listOf(SlideshowTargetState.STANDBY.key)
        )
        val eidStandbyGroup = SlideshowGroup(
            id = "g-eid-standby",
            enabled = true,
            slideIds = listOf(eidSlide.id),
            displayArea = SlideshowDisplayArea.SLIDESHOW_BOX.key,
            targetStates = listOf(SlideshowTargetState.IDUL_FITRI.key),
            showInStandbyBox = true,
            showInFullscreenArea = false
        )

        val settingsWithEid = AppStateSettings(
            slides = SlideItem.defaultSystemSlides() + dailySlide + eidSlide,
            slideGroups = listOf(dailyGroup, eidStandbyGroup)
        )

        val eidResult = settingsWithEid.resolveGroupsForState(
            SlideshowTargetState.IDUL_FITRI,
            SlideshowDisplayArea.SLIDESHOW_BOX
        )
        assertEquals(listOf("g-eid-standby"), eidResult.map { it.id })

        // No dedicated group for IDUL_ADHA in SLIDESHOW_BOX -> falls back to daily STANDBY group
        val adhaFallback = settingsWithEid.resolveGroupsForState(
            SlideshowTargetState.IDUL_ADHA,
            SlideshowDisplayArea.SLIDESHOW_BOX
        )
        assertEquals(listOf("g-daily"), adhaFallback.map { it.id })

        // Legacy merged keys map cleanly to STANDBY / IDUL_FITRI / IDUL_ADHA
        assertEquals(SlideshowTargetState.STANDBY, SlideshowTargetState.fromKey("standby_slideshow"))
        assertEquals(SlideshowTargetState.IDUL_FITRI, SlideshowTargetState.fromKey("idul_fitri_standby"))
        assertEquals(SlideshowTargetState.IDUL_ADHA, SlideshowTargetState.fromKey("idul_adha_standby"))

        // Legacy removed slideshow state keys `info_qurban_standby` and `info_qurban` resolve to null
        assertEquals(null, SlideshowTargetState.fromKey("info_qurban_standby"))
        assertEquals(null, SlideshowTargetState.fromKey("info_qurban"))
        assertEquals(AppState.STANDBY, AppState.fromSerialName("info_qurban_standby"))
        assertEquals(AppState.INFO_QURBAN, AppState.fromSerialName("info_qurban"))

        // System slide `iduladha_qurban` is active when enabled in Area Slide or Fullscreen
        val qurbanSlide = SlideItem(
            id = "slide-qurban",
            title = "Daftar Qurban",
            type = "iduladha_qurban",
            source = SlideItem.SOURCE_SYSTEM,
            enabled = true
        )
        val qurbanSlideGroup = SlideshowGroup(
            id = "g-qurban-slide",
            enabled = true,
            standbySlideIds = listOf("slide-qurban"),
            fullscreenSlideIds = listOf("slide-qurban"),
            targetStates = listOf(SlideshowTargetState.STANDBY.key)
        )
        val qurbanSlidesSettings = AppStateSettings(
            slides = SlideItem.defaultSystemSlides() + qurbanSlide,
            slideGroups = listOf(qurbanSlideGroup)
        )
        assertEquals(
            listOf("iduladha_qurban"),
            qurbanSlideGroup.activeSlidesFor(qurbanSlidesSettings, SlideshowDisplayArea.SLIDESHOW_BOX).map { it.type }
        )
        assertEquals(
            listOf("iduladha_qurban"),
            qurbanSlideGroup.activeSlidesFor(qurbanSlidesSettings, SlideshowDisplayArea.FULLSCREEN).map { it.type }
        )
    }

    @Test
    fun `empty or disabled groups always fall back to welcome and analog_clock in every state`() {
        val settings = AppStateSettings(
            slides = SlideItem.defaultSystemSlides(),
            slideGroups = emptyList()
        )

        for (state in SlideshowTargetState.entries) {
            val resolved = settings.resolveGroupsForState(state)
            assertTrue("Expected fallback group for $state", resolved.isNotEmpty())
            val slideTypes = resolved.first().activeSlidesFor(settings).map { it.type }
            assertEquals(listOf("welcome", "analog_clock"), slideTypes)
        }
    }

    @Test
    fun `overlay and qr render areas and positions resolve independently`() {
        val group = SlideshowGroup(
            id = "g-pos",
            overlayRenderArea = OverlayRenderArea.FULLSCREEN.key,
            overlayPosition = SlideshowGroup.POS_TOP_LEFT,
            qrRenderArea = OverlayRenderArea.SLIDESHOW_BOX.key,
            qrPositionMode = SlideshowGroup.QR_POS_AUTO_OPPOSITE
        )

        assertEquals(OverlayRenderArea.FULLSCREEN, group.resolvedOverlayArea())
        assertEquals(OverlayRenderArea.SLIDESHOW_BOX, group.resolvedQrArea())
        assertEquals(SlideshowGroup.POS_TOP_RIGHT, group.qrCardPosition)

        val explicitQrGroup = group.copy(qrPositionMode = SlideshowGroup.POS_BOTTOM_LEFT)
        assertEquals(SlideshowGroup.POS_BOTTOM_LEFT, explicitQrGroup.qrCardPosition)
    }

    @Test
    fun `standbyExtras and fullscreenExtras configure overlay and QR content and positions independently`() {
        val overlays = listOf(
            FloatingOverlayItem(id = "ov-1", title = "Adab", message = "Luruskan shaf"),
            FloatingOverlayItem(id = "ov-2", title = "Kajian", message = "Kajian ba'da Maghrib")
        )
        val group = SlideshowGroup(
            id = "g-dual",
            targetStates = listOf(SlideshowTargetState.STANDBY.key),
            showInStandbyBox = true,
            showInFullscreenArea = true,
            standbyExtras = SlideshowOverlaySettings(
                overlayIds = listOf("ov-1"),
                overlayPosition = SlideshowGroup.POS_BOTTOM_LEFT,
                qrContentIds = listOf(SlideshowOverlaySettings.QR_CONTENT_INFAQ),
                qrPositionMode = SlideshowGroup.QR_POS_AUTO_OPPOSITE
            ),
            fullscreenExtras = SlideshowOverlaySettings(
                overlayIds = listOf("ov-2"),
                overlayPosition = SlideshowGroup.POS_TOP_RIGHT,
                qrContentIds = listOf(SlideshowOverlaySettings.QR_CONTENT_FINANCE),
                qrPositionMode = SlideshowGroup.POS_BOTTOM_LEFT
            ),
            showIdentitySimple = true,
            hudHeaderPosition = SlideshowGroup.HUD_HEADER_TOP_REVERSED,
            showPrayerCarousel = true,
            hudCarouselPosition = SlideshowGroup.HUD_CAROUSEL_LEFT,
            showNextPrayerCard = true,
            nextPrayerPosition = SlideshowGroup.POS_TOP_LEFT
        )

        assertTrue(group.hasStandbyTargetState)
        assertTrue(group.hasFullscreenTargetState)
        assertEquals(SlideshowDisplayArea.BOTH, group.derivedDisplayArea())

        val sb = group.extrasFor(isFullscreen = false)
        assertEquals(listOf("ov-1"), sb.resolveActiveOverlays(overlays).map { it.id })
        assertEquals(SlideshowGroup.POS_BOTTOM_LEFT, sb.normalizedOverlayPosition)
        assertEquals(listOf(SlideshowOverlaySettings.QR_CONTENT_INFAQ), sb.normalizedQrContentIds)
        assertEquals(SlideshowGroup.POS_BOTTOM_RIGHT, sb.resolvedQrCardPosition)

        val fs = group.extrasFor(isFullscreen = true)
        assertEquals(listOf("ov-2"), fs.resolveActiveOverlays(overlays).map { it.id })
        assertEquals(SlideshowGroup.POS_TOP_RIGHT, fs.normalizedOverlayPosition)
        assertEquals(listOf(SlideshowOverlaySettings.QR_CONTENT_FINANCE), fs.normalizedQrContentIds)
        assertEquals(SlideshowGroup.POS_BOTTOM_LEFT, fs.resolvedQrCardPosition)

        assertEquals(SlideshowGroup.HUD_HEADER_TOP_REVERSED, group.normalizedHudHeaderPosition)
        assertEquals(SlideshowGroup.HUD_CAROUSEL_LEFT, group.normalizedHudCarouselPosition)
        assertEquals(SlideshowGroup.POS_TOP_LEFT, group.normalizedNextPrayerPosition)
        assertEquals(3, group.activeHudCount)
    }

    @Test
    fun `target state and per-place toggles determine Area Slideshow vs Fullscreen visibility and slide lists`() {
        val slideBox = SlideItem(id = "s-box", title = "Box Only", type = "text", duration = 10, enabled = true)
        val slideFs = SlideItem(id = "s-fs", title = "FS Only", type = "text", duration = 20, enabled = true)
        val library = SlideItem.defaultSystemSlides() + slideBox + slideFs

        val standbyOnly = SlideshowGroup(
            id = "g-sb",
            targetStates = listOf(SlideshowTargetState.STANDBY.key),
            showInStandbyBox = true,
            showInFullscreenArea = false,
            standbySlideIds = listOf(slideBox.id),
            fullscreenSlideIds = listOf(slideFs.id)
        )
        assertTrue(standbyOnly.hasStandbyTargetState)
        assertEquals(false, standbyOnly.hasFullscreenTargetState)
        assertEquals(SlideshowDisplayArea.SLIDESHOW_BOX, standbyOnly.derivedDisplayArea())

        val fullscreenOnly = SlideshowGroup(
            id = "g-fs",
            targetStates = listOf(SlideshowTargetState.STANDBY.key, SlideshowTargetState.TARTIL.key),
            showInStandbyBox = false,
            showInFullscreenArea = true,
            standbySlideIds = listOf(slideBox.id),
            fullscreenSlideIds = listOf(slideFs.id)
        )
        assertEquals(false, fullscreenOnly.hasStandbyTargetState)
        assertTrue(fullscreenOnly.hasFullscreenTargetState)
        assertEquals(SlideshowDisplayArea.FULLSCREEN, fullscreenOnly.derivedDisplayArea())

        val dualGroup = SlideshowGroup(
            id = "g-dual-slides",
            targetStates = listOf(SlideshowTargetState.STANDBY.key),
            showInStandbyBox = true,
            showInFullscreenArea = true,
            standbySlideIds = listOf(slideBox.id),
            fullscreenSlideIds = listOf(slideFs.id)
        )
        val settings = AppStateSettings(slides = library, slideGroups = listOf(dualGroup))
        assertEquals(listOf(slideBox.id), dualGroup.activeSlidesFor(settings, SlideshowDisplayArea.SLIDESHOW_BOX).map { it.id })
        assertEquals(listOf(slideFs.id), dualGroup.activeSlidesFor(settings, SlideshowDisplayArea.FULLSCREEN).map { it.id })
        assertEquals(10, dualGroup.totalDurationSecondsFor(settings, SlideshowDisplayArea.SLIDESHOW_BOX))
        assertEquals(20, dualGroup.totalDurationSecondsFor(settings, SlideshowDisplayArea.FULLSCREEN))
    }

    @Test
    fun `deleting a slide from Library automatically removes it from every SlideshowGroup`() {
        val customA = SlideItem(id = "custom-a", title = "Poster A", type = "image", source = SlideItem.SOURCE_UPLOAD, duration = 12)
        val customB = SlideItem(id = "custom-b", title = "Pengumuman B", type = "text", source = SlideItem.SOURCE_CUSTOM_TEXT, duration = 15)
        val library = SlideItem.defaultSystemSlides() + customA + customB

        val g1 = SlideshowGroup(
            id = "g1",
            slideIds = listOf(SlideItem.DEFAULT_WELCOME_ID, customA.id, customB.id),
            slides = listOf(SlideItem.defaultSystemSlides().first(), customA, customB)
        )
        val g2 = SlideshowGroup(
            id = "g2",
            slideIds = listOf(customA.id, SlideItem.DEFAULT_ANALOG_CLOCK_ID),
            slides = listOf(customA, SlideItem.defaultSystemSlides().last())
        )
        val settings = AppStateSettings(slides = library, slideGroups = listOf(g1, g2))

        val afterDelete = settings.deleteSlideFromLibrary(customA.id)

        assertEquals(false, afterDelete.slides.any { it.id == customA.id })
        assertEquals(listOf(SlideItem.DEFAULT_WELCOME_ID, customB.id), afterDelete.slideGroups[0].slideIds)
        assertEquals(listOf(SlideItem.DEFAULT_WELCOME_ID, customB.id), afterDelete.slideGroups[0].slides.map { it.id })
        assertEquals(listOf(SlideItem.DEFAULT_ANALOG_CLOCK_ID), afterDelete.slideGroups[1].slideIds)
        assertEquals(listOf(SlideItem.DEFAULT_ANALOG_CLOCK_ID), afterDelete.slideGroups[1].slides.map { it.id })

        // Protected default system slide cannot be removed
        val afterProtectedAttempt = afterDelete.deleteSlideFromLibrary(SlideItem.DEFAULT_WELCOME_ID)
        assertTrue(afterProtectedAttempt.slides.any { it.id == SlideItem.DEFAULT_WELCOME_ID })
    }
}
