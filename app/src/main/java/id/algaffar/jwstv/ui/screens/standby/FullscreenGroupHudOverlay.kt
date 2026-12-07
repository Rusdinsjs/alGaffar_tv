package id.algaffar.jwstv.ui.screens.standby

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import id.algaffar.jwstv.domain.model.BrandSettings
import id.algaffar.jwstv.domain.model.FloatingOverlayItem
import id.algaffar.jwstv.domain.model.HudItemConfig
import id.algaffar.jwstv.domain.model.HudWidgetType
import id.algaffar.jwstv.domain.model.MasjidQrSettings
import id.algaffar.jwstv.domain.model.OnlineFinanceSettings
import id.algaffar.jwstv.domain.model.SlideshowGroup
import id.algaffar.jwstv.domain.model.StateSlideshowConfig
import id.algaffar.jwstv.ui.JwsRuntimeSnapshot
import id.algaffar.jwstv.ui.settings.ResolvedMediaPreview
import id.algaffar.jwstv.ui.settings.resolveMediaPreview
import id.algaffar.jwstv.ui.theme.LocalJwsTheme
import id.algaffar.jwstv.ui.theme.LocalPerformanceMode
import kotlinx.coroutines.delay
import java.io.File
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FULLSCREEN_DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale("id", "ID"))

/**
 * Resolves the corner where `NextPrayerCountdownCard` is rendered in Fullscreen.
 * Uses the group's configured `nextPrayerPosition` when `group.showNextPrayerCard` is enabled,
 * and defaults to `POS_BOTTOM_RIGHT` when triggered solely by the near-Adzan threshold.
 */
fun effectiveNextPrayerPosition(group: SlideshowGroup?): String =
    if (group != null && group.showNextPrayerCard) {
        group.normalizedNextPrayerPosition
    } else {
        SlideshowGroup.POS_BOTTOM_RIGHT
    }

/**
 * Returns the set of corner keys (`top-left`, `bottom-left`, `top-right`, `bottom-right`)
 * whose Overlay / QR cards must be hidden immediately because the Next Prayer Card occupies
 * that corner (for example, `bottom-right` when approaching Adzan within the threshold).
 */
fun computeFullscreenHiddenCorners(
    group: SlideshowGroup?,
    forceShowNextPrayer: Boolean = false,
    isTartilOrTarhim: Boolean = false
): Set<String> {
    if (group == null || isTartilOrTarhim) return emptySet()
    val showNextPrayer = group.showNextPrayerCard || forceShowNextPrayer
    if (!showNextPrayer) return emptySet()
    return setOf(effectiveNextPrayerPosition(group))
}

/**
 * Computes [SlideshowSafeAreaInsets] for Fullscreen states so 4-corner Overlay & QR Cards
 * automatically shift away from active HUD bars (Top Header/Clock/Date, Prayer Carousel,
 * or Tartil/Tarhim Status Card). Corner items sharing the Next Prayer Card's corner are hidden
 * via [computeFullscreenHiddenCorners] instead of stacked.
 */
fun computeFullscreenSafeAreaInsets(
    group: SlideshowGroup?,
    forceShowNextPrayer: Boolean = false,
    isTartilOrTarhim: Boolean = false,
    isTarhim: Boolean = false
): SlideshowSafeAreaInsets {
    if (group == null) return SlideshowSafeAreaInsets()
    val hasTopBar = group.hasAnyHeaderHud
    val topInset = if (hasTopBar) 144.dp else 0.dp

    val carouselPos = group.normalizedHudCarouselPosition
    val bottomCarouselInset = if (group.showPrayerCarousel && carouselPos == SlideshowGroup.HUD_CAROUSEL_BOTTOM) 225.dp else 0.dp
    val startCarouselInset = if (group.showPrayerCarousel && carouselPos == SlideshowGroup.HUD_CAROUSEL_LEFT) 480.dp else 0.dp
    val endCarouselInset = if (group.showPrayerCarousel && carouselPos == SlideshowGroup.HUD_CAROUSEL_RIGHT) 480.dp else 0.dp

    val bottomLeftExtra = if (isTartilOrTarhim && !isTarhim) 150.dp else 0.dp
    val bottomRightExtra = if (isTartilOrTarhim && isTarhim) 150.dp else 0.dp

    return SlideshowSafeAreaInsets(
        top = topInset,
        topLeft = topInset,
        topRight = topInset,
        bottomLeft = bottomCarouselInset + bottomLeftExtra,
        bottomRight = bottomCarouselInset + bottomRightExtra,
        start = startCarouselInset,
        end = endCarouselInset
    )
}

/**
 * Compact Identity Card showing only Mosque Logo + Mosque Name with a smaller font size
 * so even long mosque names remain completely visible without truncation.
 */
@Composable
fun SimpleMosqueIdentityCard(
    brand: BrandSettings,
    assetsRootDir: File?,
    isLogoMenuOpen: Boolean = false,
    onLogoClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(palette.bgCard.copy(alpha = 0.92f))
            .border(1.5.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        MosqueLogoBadge(
            logoPath = brand.logo,
            assetsRootDir = assetsRootDir,
            isMenuOpen = isLogoMenuOpen,
            onClick = { onLogoClick?.invoke() }
        )

        Text(
            text = brand.name.ifBlank { "Masjid Al-Gaffar" },
            color = palette.textPrimary,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

/**
 * Modular HUD overlay for Fullscreen Slideshow states (`standby_slideshow`, `tartil`, `tarhim`,
 * `waktu_jumat`, `tarawih`, `idul_fitri`, `idul_adha`).
 * Renders only the HUD widgets enabled on the active [SlideshowGroup], honoring their chosen positions.
 */
@Composable
fun BoxScope.FullscreenGroupHudOverlay(
    group: SlideshowGroup?,
    snapshot: JwsRuntimeSnapshot,
    assetsRootDir: File?,
    forceShowNextPrayer: Boolean = false,
    isTartilOrTarhim: Boolean = false,
    isLogoMenuOpen: Boolean = false,
    onLogoClick: (() -> Unit)? = null
) {
    if (group == null) return
    val palette = LocalJwsTheme.current
    val settings = snapshot.settings
    val hasTopBar = group.hasAnyHeaderHud
    val isHeaderReversed = group.normalizedHudHeaderPosition == SlideshowGroup.HUD_HEADER_TOP_REVERSED

    if (hasTopBar) {
        val hijriText = snapshot.hijriDate.formatted

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isHeaderReversed) {
                if (group.showClockCard) {
                    HeaderClockCard(
                        now = snapshot.now,
                        clockStyle = settings.brand.clockStyle,
                        modifier = Modifier.size(width = 360.dp, height = 112.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (group.showDateCard) {
                    DateHudCard(
                        now = snapshot.now,
                        hijriFormatted = hijriText,
                        horizontalAlignment = Alignment.End
                    )
                }

                if (group.showIdentitySimple) {
                    SimpleMosqueIdentityCard(
                        brand = settings.brand,
                        assetsRootDir = assetsRootDir,
                        isLogoMenuOpen = isLogoMenuOpen,
                        onLogoClick = onLogoClick
                    )
                }
            } else {
                if (group.showIdentitySimple) {
                    SimpleMosqueIdentityCard(
                        brand = settings.brand,
                        assetsRootDir = assetsRootDir,
                        isLogoMenuOpen = isLogoMenuOpen,
                        onLogoClick = onLogoClick
                    )
                }

                if (group.showDateCard) {
                    DateHudCard(
                        now = snapshot.now,
                        hijriFormatted = hijriText,
                        horizontalAlignment = Alignment.Start
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (group.showClockCard) {
                    HeaderClockCard(
                        now = snapshot.now,
                        clockStyle = settings.brand.clockStyle,
                        modifier = Modifier.size(width = 360.dp, height = 112.dp)
                    )
                }
            }
        }
    }

    val carouselPos = group.normalizedHudCarouselPosition
    val bottomCarouselInset = if (group.showPrayerCarousel && carouselPos == SlideshowGroup.HUD_CAROUSEL_BOTTOM) 225.dp else 0.dp
    val startCarouselInset = if (group.showPrayerCarousel && carouselPos == SlideshowGroup.HUD_CAROUSEL_LEFT) 480.dp else 0.dp
    val endCarouselInset = if (group.showPrayerCarousel && carouselPos == SlideshowGroup.HUD_CAROUSEL_RIGHT) 480.dp else 0.dp

    if (group.showPrayerCarousel) {
        when (carouselPos) {
            SlideshowGroup.HUD_CAROUSEL_LEFT -> {
                PrayerTimesCarousel(
                    schedule = snapshot.schedule,
                    scrollIntervalSeconds = settings.prayerSettings.prayerTimeScrollInterval,
                    isVertical = true,
                    modifier = Modifier
                        .align(if (hasTopBar) Alignment.BottomStart else Alignment.CenterStart)
                        .size(width = 480.dp, height = 900.dp)
                )
            }
            SlideshowGroup.HUD_CAROUSEL_RIGHT -> {
                PrayerTimesCarousel(
                    schedule = snapshot.schedule,
                    scrollIntervalSeconds = settings.prayerSettings.prayerTimeScrollInterval,
                    isVertical = true,
                    modifier = Modifier
                        .align(if (hasTopBar) Alignment.BottomEnd else Alignment.CenterEnd)
                        .size(width = 480.dp, height = 900.dp)
                )
            }
            else -> {
                PrayerTimesCarousel(
                    schedule = snapshot.schedule,
                    scrollIntervalSeconds = settings.prayerSettings.prayerTimeScrollInterval,
                    isVertical = false,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .size(width = 1920.dp, height = 225.dp)
                )
            }
        }
    }

    val showNextPrayer = (group.showNextPrayerCard || forceShowNextPrayer) && !isTartilOrTarhim
    if (showNextPrayer) {
        val topInset = if (hasTopBar) 144.dp else 0.dp
        val nextPos = effectiveNextPrayerPosition(group)
        val align = cornerAlignmentOf(nextPos)
        val padModifier = when (nextPos) {
            SlideshowGroup.POS_TOP_LEFT -> Modifier.padding(
                top = topInset + 16.dp,
                start = startCarouselInset + 24.dp
            )
            SlideshowGroup.POS_TOP_RIGHT -> Modifier.padding(
                top = topInset + 16.dp,
                end = endCarouselInset + 24.dp
            )
            SlideshowGroup.POS_BOTTOM_LEFT -> Modifier.padding(
                bottom = bottomCarouselInset + 16.dp,
                start = startCarouselInset + 24.dp
            )
            else -> Modifier.padding(
                bottom = bottomCarouselInset + 16.dp,
                end = endCarouselInset + 24.dp
            )
        }
        NextPrayerCountdownCard(
            schedule = snapshot.schedule,
            modifier = Modifier
                .align(align)
                .then(padModifier)
                .size(width = 440.dp, height = 180.dp)
        )
    }
}

// =========================================================================================
// NEW STATE-BASED HUD ENGINE (9 Modular Widgets, 4 Corners, Priority Collision Avoidance)
// =========================================================================================

data class ResolvedHudCornerEntry(
    val widget: HudWidgetType,
    val config: HudItemConfig,
    val slotIndex: Int, // 0 = exact corner anchor; >0 = shifted away from higher-priority HUD
    val isShifted: Boolean
)

data class HudLayoutPlan(
    val topLeft: List<ResolvedHudCornerEntry> = emptyList(),
    val topCenter: List<ResolvedHudCornerEntry> = emptyList(),
    val topRight: List<ResolvedHudCornerEntry> = emptyList(),
    val bottomLeft: List<ResolvedHudCornerEntry> = emptyList(),
    val bottomCenter: List<ResolvedHudCornerEntry> = emptyList(),
    val bottomRight: List<ResolvedHudCornerEntry> = emptyList(),
    val showCarousel: Boolean = false,
    val carouselAtTop: Boolean = false,
    val topEdgeInsetDp: Int = 0,
    val bottomEdgeInsetDp: Int = 0,
    val tartilBottomLeftInsetDp: Int = 0,
    val tarhimBottomRightInsetDp: Int = 0
) {
    fun entriesFor(corner: String): List<ResolvedHudCornerEntry> = when (SlideshowGroup.normalizeCornerPosition(corner)) {
        SlideshowGroup.POS_TOP_LEFT -> topLeft
        SlideshowGroup.POS_TOP_CENTER -> topCenter
        SlideshowGroup.POS_TOP_RIGHT -> topRight
        SlideshowGroup.POS_BOTTOM_LEFT -> bottomLeft
        SlideshowGroup.POS_BOTTOM_CENTER -> bottomCenter
        else -> bottomRight
    }
}

/**
 * Resolves visible HUD items into 6 slots (`top-left`, `top-center`, `top-right`,
 * `bottom-left`, `bottom-center`, `bottom-right`) with priority-based collision avoidance.
 *
 * `CAROUSEL_PRAYER_HORIZONTAL` spans the full width at the top or bottom edge depending on its
 * configured position (`top-*` -> Top edge; `bottom-*` -> Bottom edge) and shifts HUDs away.
 */
fun resolveHudLayoutPlan(
    stateConfig: StateSlideshowConfig,
    availableWidgets: Set<HudWidgetType> = HudWidgetType.entries.toSet(),
    forceShowNextPrayer: Boolean = false,
    isTartilOrTarhim: Boolean = false,
    isTarhim: Boolean = false
): HudLayoutPlan {
    val normalized = stateConfig.normalizedHudItems()
    val visibleItems = normalized.filter { item ->
        val widget = item.widgetType ?: return@filter false
        if (widget !in availableWidgets) return@filter false
        if (widget == HudWidgetType.CARD_NEXT_PRAYER && forceShowNextPrayer && !isTartilOrTarhim) {
            return@filter true
        }
        if (widget == HudWidgetType.CARD_NEXT_PRAYER && isTartilOrTarhim && !item.visible) {
            return@filter false
        }
        item.visible
    }

    val carouselItem = visibleItems.firstOrNull { it.widgetType == HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL }
    val showCarousel = carouselItem != null
    val carouselAtTop = carouselItem != null && carouselItem.normalizedPosition.startsWith("top")

    val forceBottomRightNextPrayer =
        forceShowNextPrayer &&
            !isTartilOrTarhim &&
            HudWidgetType.CARD_NEXT_PRAYER in availableWidgets

    val cornerItems = visibleItems
        .asSequence()
        .filter { it.widgetType != HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL }
        .map { item ->
            if (forceBottomRightNextPrayer && item.widgetType == HudWidgetType.CARD_NEXT_PRAYER) {
                item.copy(
                    visible = true,
                    position = SlideshowGroup.POS_BOTTOM_RIGHT,
                    priority = 1
                )
            } else {
                item
            }
        }
        .filter { item ->
            !(forceBottomRightNextPrayer &&
                item.widgetType != HudWidgetType.CARD_NEXT_PRAYER &&
                item.normalizedPosition == SlideshowGroup.POS_BOTTOM_RIGHT)
        }
        .sortedWith(
            compareBy<HudItemConfig> { it.normalizedPriority }
                .thenBy { it.widgetType?.ordinal ?: Int.MAX_VALUE }
        )
        .toList()

    fun buildCornerList(cornerKey: String): List<ResolvedHudCornerEntry> {
        val matching = cornerItems.filter { it.normalizedPosition == cornerKey }
        return matching.mapIndexed { idx, item ->
            ResolvedHudCornerEntry(
                widget = item.widgetType!!,
                config = item,
                slotIndex = idx,
                isShifted = idx > 0
            )
        }
    }

    return HudLayoutPlan(
        topLeft = buildCornerList(SlideshowGroup.POS_TOP_LEFT),
        topCenter = buildCornerList(SlideshowGroup.POS_TOP_CENTER),
        topRight = buildCornerList(SlideshowGroup.POS_TOP_RIGHT),
        bottomLeft = buildCornerList(SlideshowGroup.POS_BOTTOM_LEFT),
        bottomCenter = buildCornerList(SlideshowGroup.POS_BOTTOM_CENTER),
        bottomRight = buildCornerList(SlideshowGroup.POS_BOTTOM_RIGHT),
        showCarousel = showCarousel,
        carouselAtTop = carouselAtTop,
        topEdgeInsetDp = if (showCarousel && carouselAtTop) 225 else 0,
        bottomEdgeInsetDp = if (showCarousel && !carouselAtTop) 225 else 0,
        tartilBottomLeftInsetDp = if (isTartilOrTarhim && !isTarhim) 150 else 0,
        tarhimBottomRightInsetDp = if (isTartilOrTarhim && isTarhim) 150 else 0
    )
}

/**
 * Computes [SlideshowSafeAreaInsets] for the underlying slide content so system slides
 * pad away from active HUD bars and corner widgets.
 */
fun computeStateHudSafeAreaInsets(
    plan: HudLayoutPlan
): SlideshowSafeAreaInsets {
    fun cornerHeightEstimate(entries: List<ResolvedHudCornerEntry>): Dp {
        if (entries.isEmpty()) return 0.dp
        val maxH = entries.maxOf { entry ->
            when (entry.widget) {
                HudWidgetType.CARD_NEXT_PRAYER, HudWidgetType.ONE_SLIDE_PRAYER_TIME -> 225
                HudWidgetType.BRAND, HudWidgetType.CARD_JAM -> 180
                HudWidgetType.QR_INFAQ, HudWidgetType.QR_FINANCE -> 144
                HudWidgetType.CARD_TANGGAL -> 140
                HudWidgetType.LIST_OVERLAY -> 100
                HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL -> 0
            }
        }
        return maxH.dp
    }

    val topLeftInset = plan.topEdgeInsetDp.dp + maxOf(cornerHeightEstimate(plan.topLeft), cornerHeightEstimate(plan.topCenter))
    val topRightInset = plan.topEdgeInsetDp.dp + maxOf(cornerHeightEstimate(plan.topRight), cornerHeightEstimate(plan.topCenter))
    val bottomLeftInset = plan.bottomEdgeInsetDp.dp + plan.tartilBottomLeftInsetDp.dp + maxOf(cornerHeightEstimate(plan.bottomLeft), cornerHeightEstimate(plan.bottomCenter))
    val bottomRightInset = plan.bottomEdgeInsetDp.dp + plan.tarhimBottomRightInsetDp.dp + maxOf(cornerHeightEstimate(plan.bottomRight), cornerHeightEstimate(plan.bottomCenter))

    return SlideshowSafeAreaInsets(
        top = maxOf(topLeftInset, topRightInset),
        topLeft = topLeftInset,
        topRight = topRightInset,
        bottomLeft = bottomLeftInset,
        bottomRight = bottomRightInset
    )
}

@Composable
fun DateHudCard(
    now: ZonedDateTime,
    hijriFormatted: String,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    showHijri: Boolean = true,
    subtle: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    val masehiText = remember(now.toLocalDate()) {
        now.format(FULLSCREEN_DATE_FORMATTER)
    }
    if (subtle) {
        Column(
            modifier = modifier,
            horizontalAlignment = horizontalAlignment,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = masehiText,
                color = Color.White.copy(alpha = 0.50f),
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            if (showHijri && hijriFormatted.isNotBlank()) {
                Text(
                    text = hijriFormatted,
                    color = Color.White.copy(alpha = 0.36f),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
        return
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.bgCard.copy(alpha = 0.90f))
            .border(1.5.dp, palette.border, RoundedCornerShape(18.dp))
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = masehiText,
            color = palette.textPrimary,
            fontSize = 40.sp,
            lineHeight = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
        if (showHijri && hijriFormatted.isNotBlank()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.accent.copy(alpha = 0.18f))
                    .border(1.5.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = hijriFormatted,
                    color = palette.accent,
                    fontSize = 38.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun MiniClockHudCard(
    now: ZonedDateTime,
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    val hm = remember(now.hour, now.minute) {
        String.format(Locale.US, "%02d:%02d", now.hour, now.minute)
    }
    val sec = remember(now.second) {
        String.format(Locale.US, ":%02d", now.second)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.bgCard.copy(alpha = 0.92f))
            .border(1.5.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Default.AccessTime,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(26.dp)
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = hm,
                color = palette.textPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = sec,
                color = palette.accent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
    }
}

@Composable
fun SingleQrHudCard(
    isFinance: Boolean,
    masjidQr: MasjidQrSettings,
    onlineFinance: OnlineFinanceSettings,
    brandName: String,
    assetsRootDir: File?,
    isFullscreen: Boolean = true,
    modifier: Modifier = Modifier
) {
    val label = if (isFinance) {
        onlineFinance.qrLabel.ifBlank { "Laporan Keuangan Online" }
    } else {
        masjidQr.label.ifBlank { "Infaq & Sedekah Digital" }
    }
    val payload = if (isFinance) {
        onlineFinance.reportUrl.ifBlank { onlineFinance.sheetUrl }
            .ifBlank { masjidQr.link }
            .ifBlank { "https://masjidalgaffar.id/keuangan" }
    } else {
        masjidQr.link.ifBlank { "https://masjidalgaffar.id/infaq" }
    }
    val customQrPath = if (isFinance) "" else masjidQr.customQrImage

    id.algaffar.jwstv.ui.components.hud.FloatingQrHudBadge(
        label = label,
        payload = payload,
        customQrImagePath = customQrPath,
        isFinance = isFinance,
        assetsRootDir = assetsRootDir,
        isFullscreen = isFullscreen,
        modifier = modifier
    )
}

private val CLOCK_SUPPRESSED_SLIDE_TYPES = setOf("analog_clock")
private val QR_SUPPRESSED_SLIDE_TYPES = setOf("qr_infaq", "qr_finance", "qr_jumat", "online_finance", "live")

fun isClockSuppressedBySlide(activeSlideType: String?): Boolean =
    activeSlideType != null && activeSlideType.lowercase().trim() in CLOCK_SUPPRESSED_SLIDE_TYPES

fun isQrSuppressedBySlide(activeSlideType: String?): Boolean =
    activeSlideType != null && activeSlideType.lowercase().trim() in QR_SUPPRESSED_SLIDE_TYPES

/**
 * Renders all enabled HUD widgets for a [StateSlideshowConfig] across the 4 corners,
 * automatically resolving collisions by shifting lower-priority HUDs horizontally or vertically.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BoxScope.StateHudOverlay(
    stateConfig: StateSlideshowConfig,
    snapshot: JwsRuntimeSnapshot,
    assetsRootDir: File?,
    currentOverlay: FloatingOverlayItem?,
    activeSlideType: String? = null,
    forceShowNextPrayer: Boolean = false,
    isTartilOrTarhim: Boolean = false,
    isTarhim: Boolean = false,
    isLogoMenuOpen: Boolean = false,
    onLogoClick: (() -> Unit)? = null,
    isCompactContainer: Boolean = false
) {
    val settings = snapshot.settings
    val isPerformanceMode = LocalPerformanceMode.current
    val normalizedHuds = remember(stateConfig) { stateConfig.normalizedHudItems() }
    val hideClockDueToSlide = isClockSuppressedBySlide(activeSlideType)
    val hideQrDueToSlide = isQrSuppressedBySlide(activeSlideType)
    val visibleQrWidgets = remember(
        normalizedHuds,
        settings.masjidQr.enabled,
        settings.onlineFinance.enabled,
        hideQrDueToSlide
    ) {
        if (hideQrDueToSlide) {
            emptyList()
        } else {
            normalizedHuds
                .filter { item ->
                    item.visible && (
                        (item.widgetType == HudWidgetType.QR_INFAQ && settings.masjidQr.enabled) ||
                            (item.widgetType == HudWidgetType.QR_FINANCE && settings.onlineFinance.enabled)
                        )
                }
                .sortedWith(
                    compareBy<HudItemConfig> { it.normalizedPriority }
                        .thenBy { it.widgetType?.ordinal ?: Int.MAX_VALUE }
                )
                .mapNotNull { it.widgetType }
                .distinct()
        }
    }
    val primaryQrSlot = visibleQrWidgets.firstOrNull()

    var activeQrIdx by remember(visibleQrWidgets) { mutableIntStateOf(0) }
    LaunchedEffect(visibleQrWidgets) {
        activeQrIdx = 0
        if (visibleQrWidgets.size <= 1) return@LaunchedEffect
        while (true) {
            delay(8_000L)
            activeQrIdx = (activeQrIdx + 1) % visibleQrWidgets.size
        }
    }
    val activeQrWidget = visibleQrWidgets.getOrNull(activeQrIdx % visibleQrWidgets.size.coerceAtLeast(1))

    val availableWidgets = remember(
        primaryQrSlot,
        currentOverlay,
        isCompactContainer,
        hideClockDueToSlide
    ) {
        buildSet {
            if (!isCompactContainer) {
                add(HudWidgetType.BRAND)
                add(HudWidgetType.CARD_TANGGAL)
                if (!hideClockDueToSlide) {
                    add(HudWidgetType.CARD_JAM)
                }
                add(HudWidgetType.CARD_NEXT_PRAYER)
                add(HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL)
                add(HudWidgetType.ONE_SLIDE_PRAYER_TIME)
            }
            if (primaryQrSlot != null) add(primaryQrSlot)
            if (currentOverlay != null) add(HudWidgetType.LIST_OVERLAY)
        }
    }

    val plan = remember(
        stateConfig,
        availableWidgets,
        forceShowNextPrayer,
        isTartilOrTarhim,
        isTarhim
    ) {
        resolveHudLayoutPlan(
            stateConfig = stateConfig,
            availableWidgets = availableWidgets,
            forceShowNextPrayer = forceShowNextPrayer,
            isTartilOrTarhim = isTartilOrTarhim,
            isTarhim = isTarhim
        )
    }

    // 1. Optional Full-Width Horizontal Prayer Times Carousel (transparent background floating over full-bleed slide)
    if (plan.showCarousel) {
        PrayerTimesCarousel(
            schedule = snapshot.schedule,
            scrollIntervalSeconds = settings.prayerSettings.prayerTimeScrollInterval,
            isVertical = false,
            modifier = Modifier
                .align(if (plan.carouselAtTop) Alignment.TopCenter else Alignment.BottomCenter)
                .fillMaxWidth()
                .height(225.dp)
        )
    }

    val hPad = if (isCompactContainer) 14.dp else 24.dp
    val vPad = if (isCompactContainer) 12.dp else 16.dp
    val palette = LocalJwsTheme.current

    @Composable
    fun RenderWidget(entry: ResolvedHudCornerEntry) {
        when (entry.widget) {
            HudWidgetType.BRAND -> Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.bgCard.copy(alpha = 0.92f))
                    .border(1.5.dp, palette.border, RoundedCornerShape(20.dp))
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                MosqueIdentityBlock(
                    brand = settings.brand,
                    assetsRootDir = assetsRootDir,
                    isReversed = entry.config.normalizedPosition.endsWith("right"),
                    isMenuOpen = isLogoMenuOpen,
                    onLogoClick = onLogoClick ?: {},
                    showAddress = true
                )
            }
            HudWidgetType.CARD_TANGGAL -> DateHudCard(
                now = snapshot.now,
                hijriFormatted = snapshot.hijriDate.formatted
            )
            HudWidgetType.CARD_JAM -> HeaderClockCard(
                now = snapshot.now,
                clockStyle = settings.brand.clockStyle,
                modifier = Modifier.size(width = 480.dp, height = 180.dp)
            )
            HudWidgetType.CARD_NEXT_PRAYER -> NextPrayerCountdownCard(
                schedule = snapshot.schedule,
                modifier = Modifier.size(
                    width = if (isCompactContainer) 360.dp else 480.dp,
                    height = if (isCompactContainer) 150.dp else 225.dp
                )
            )
            HudWidgetType.ONE_SLIDE_PRAYER_TIME -> OneSlidePrayerTime(
                schedule = snapshot.schedule,
                scrollIntervalSeconds = settings.prayerSettings.prayerTimeScrollInterval
            )
            HudWidgetType.QR_INFAQ, HudWidgetType.QR_FINANCE -> {
                val displayQr = activeQrWidget ?: entry.widget
                AnimatedContent(
                    targetState = displayQr,
                    transitionSpec = {
                        if (isPerformanceMode) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            fadeIn(tween(380)) togetherWith fadeOut(tween(280))
                        }
                    },
                    label = "StateHudRotatingQrTransition"
                ) { qrWidget ->
                    SingleQrHudCard(
                        isFinance = qrWidget == HudWidgetType.QR_FINANCE,
                        masjidQr = settings.masjidQr,
                        onlineFinance = settings.onlineFinance,
                        brandName = settings.brand.name,
                        assetsRootDir = assetsRootDir,
                        isFullscreen = !isCompactContainer
                    )
                }
            }
            HudWidgetType.LIST_OVERLAY -> {
                if (currentOverlay != null) {
                    StaticFloatingOverlayBanner(
                        overlay = currentOverlay,
                        position = entry.config.normalizedPosition,
                        isFullscreen = !isCompactContainer,
                        visibleSeconds = settings.overlayVisibleDuration,
                        hiddenSeconds = settings.overlayHiddenDuration
                    )
                }
            }
            HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL -> Unit
        }
    }

    // 2. Render Top & Bottom bands with adaptive center shifting so Brand and Card Jam never overlap
    if (plan.topLeft.isNotEmpty() || plan.topCenter.isNotEmpty() || plan.topRight.isNotEmpty()) {
        HudHorizontalBandRow(
            alignBottom = false,
            minGap = 20.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(
                    top = plan.topEdgeInsetDp.dp + vPad,
                    start = hPad,
                    end = hPad
                ),
            leftContent = {
                if (plan.topLeft.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        plan.topLeft.forEach { entry -> RenderWidget(entry) }
                    }
                }
            },
            centerContent = {
                if (plan.topCenter.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        plan.topCenter.forEach { entry -> RenderWidget(entry) }
                    }
                }
            },
            rightContent = {
                if (plan.topRight.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        plan.topRight.asReversed().forEach { entry -> RenderWidget(entry) }
                    }
                }
            }
        )
    }

    if (plan.bottomLeft.isNotEmpty() || plan.bottomCenter.isNotEmpty() || plan.bottomRight.isNotEmpty()) {
        HudHorizontalBandRow(
            alignBottom = true,
            minGap = 20.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    bottom = plan.bottomEdgeInsetDp.dp,
                    start = hPad,
                    end = hPad
                ),
            leftContent = {
                if (plan.bottomLeft.isNotEmpty()) {
                    val isOnlyOverlay = plan.bottomLeft.size == 1 && plan.bottomLeft[0].widget == HudWidgetType.LIST_OVERLAY
                    val bottomPad = plan.tartilBottomLeftInsetDp.dp + if (isOnlyOverlay) 0.dp else vPad
                    FlowRow(
                        modifier = Modifier.padding(bottom = bottomPad),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        plan.bottomLeft.forEach { entry -> RenderWidget(entry) }
                    }
                }
            },
            centerContent = {
                if (plan.bottomCenter.isNotEmpty()) {
                    val isOnlyOverlay = plan.bottomCenter.size == 1 && plan.bottomCenter[0].widget == HudWidgetType.LIST_OVERLAY
                    val bottomPad = if (isOnlyOverlay) 0.dp else vPad
                    FlowRow(
                        modifier = Modifier.padding(bottom = bottomPad),
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        plan.bottomCenter.forEach { entry -> RenderWidget(entry) }
                    }
                }
            },
            rightContent = {
                if (plan.bottomRight.isNotEmpty()) {
                    val isOnlyOverlay = plan.bottomRight.size == 1 && plan.bottomRight[0].widget == HudWidgetType.LIST_OVERLAY
                    val bottomPad = plan.tarhimBottomRightInsetDp.dp + if (isOnlyOverlay) 0.dp else vPad
                    FlowRow(
                        modifier = Modifier.padding(bottom = bottomPad),
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        plan.bottomRight.asReversed().forEach { entry -> RenderWidget(entry) }
                    }
                }
            }
        )
    }
}

/**
 * Synchronous 3-slot horizontal HUD band (`left`, `center`, `right`) that keeps `center`
 * centered by default, shifts `center` away from `left`/`right` when one side widens
 * (preventing Card Jam from overlapping Brand), and clamps overflowing side slots if needed.
 */
@Composable
private fun HudHorizontalBandRow(
    alignBottom: Boolean,
    minGap: Dp = 20.dp,
    modifier: Modifier = Modifier,
    leftContent: @Composable () -> Unit,
    centerContent: @Composable () -> Unit,
    rightContent: @Composable () -> Unit
) {
    SubcomposeLayout(modifier = modifier.fillMaxWidth()) { constraints ->
        val totalWidth = constraints.maxWidth
        val gapPx = minGap.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)

        val centerPlaceables = subcompose("center", centerContent).map { it.measure(loose) }
        var leftPlaceables = subcompose("left", leftContent).map { it.measure(loose) }
        var rightPlaceables = subcompose("right", rightContent).map { it.measure(loose) }

        val centerW = centerPlaceables.maxOfOrNull { it.width } ?: 0
        var leftW = leftPlaceables.maxOfOrNull { it.width } ?: 0
        var rightW = rightPlaceables.maxOfOrNull { it.width } ?: 0

        val centerX: Int
        if (centerW <= 0) {
            if (leftW > 0 && rightW > 0 && leftW + rightW + gapPx > totalWidth) {
                val avail = (totalWidth - gapPx).coerceAtLeast(0)
                val half = avail / 2
                val newLeftMax = if (leftW <= half) leftW else maxOf(half, avail - rightW)
                val newRightMax = if (rightW <= half) rightW else maxOf(half, avail - newLeftMax)
                if (leftW > newLeftMax) {
                    leftPlaceables = subcompose("left_clamped", leftContent)
                        .map { it.measure(loose.copy(maxWidth = newLeftMax)) }
                    leftW = leftPlaceables.maxOfOrNull { it.width } ?: 0
                }
                if (rightW > newRightMax) {
                    rightPlaceables = subcompose("right_clamped", rightContent)
                        .map { it.measure(loose.copy(maxWidth = newRightMax)) }
                    rightW = rightPlaceables.maxOfOrNull { it.width } ?: 0
                }
            }
            centerX = totalWidth / 2
        } else {
            val idealCenterX = (totalWidth - centerW) / 2
            val minCenterX = if (leftW > 0) leftW + gapPx else 0
            val maxCenterX = if (rightW > 0) totalWidth - rightW - gapPx - centerW else totalWidth - centerW

            if (minCenterX <= maxCenterX) {
                centerX = idealCenterX.coerceIn(minCenterX, maxCenterX)
            } else {
                val remaining = (totalWidth - centerW - (if (leftW > 0) gapPx else 0) - (if (rightW > 0) gapPx else 0))
                    .coerceAtLeast(0)
                if (leftW > 0 && rightW > 0) {
                    val half = remaining / 2
                    val targetLeft = if (leftW <= half) leftW else maxOf(half, remaining - rightW)
                    val targetRight = if (rightW <= half) rightW else maxOf(half, remaining - targetLeft)
                    if (leftW > targetLeft) {
                        leftPlaceables = subcompose("left_clamped", leftContent)
                            .map { it.measure(loose.copy(maxWidth = targetLeft)) }
                        leftW = leftPlaceables.maxOfOrNull { it.width } ?: 0
                    }
                    if (rightW > targetRight) {
                        rightPlaceables = subcompose("right_clamped", rightContent)
                            .map { it.measure(loose.copy(maxWidth = targetRight)) }
                        rightW = rightPlaceables.maxOfOrNull { it.width } ?: 0
                    }
                    centerX = leftW + gapPx
                } else if (leftW > 0) {
                    if (leftW > remaining) {
                        leftPlaceables = subcompose("left_clamped", leftContent)
                            .map { it.measure(loose.copy(maxWidth = remaining)) }
                        leftW = leftPlaceables.maxOfOrNull { it.width } ?: 0
                    }
                    centerX = leftW + gapPx
                } else if (rightW > 0) {
                    if (rightW > remaining) {
                        rightPlaceables = subcompose("right_clamped", rightContent)
                            .map { it.measure(loose.copy(maxWidth = remaining)) }
                        rightW = rightPlaceables.maxOfOrNull { it.width } ?: 0
                    }
                    centerX = 0
                } else {
                    centerX = idealCenterX.coerceAtLeast(0)
                }
            }
        }

        val maxH = maxOf(
            leftPlaceables.maxOfOrNull { it.height } ?: 0,
            centerPlaceables.maxOfOrNull { it.height } ?: 0,
            rightPlaceables.maxOfOrNull { it.height } ?: 0
        )

        layout(totalWidth, maxH) {
            leftPlaceables.forEach { p ->
                val y = if (alignBottom) maxH - p.height else 0
                p.placeRelative(x = 0, y = y)
            }
            centerPlaceables.forEach { p ->
                val y = if (alignBottom) maxH - p.height else 0
                p.placeRelative(x = centerX, y = y)
            }
            rightPlaceables.forEach { p ->
                val y = if (alignBottom) maxH - p.height else 0
                p.placeRelative(x = totalWidth - p.width, y = y)
            }
        }
    }
}
