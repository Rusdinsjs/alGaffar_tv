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
        val masehiText = remember(snapshot.now.toLocalDate()) {
            snapshot.now.format(FULLSCREEN_DATE_FORMATTER)
        }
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
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.bgCard.copy(alpha = 0.88f))
                            .border(1.5.dp, palette.border, RoundedCornerShape(16.dp))
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = masehiText,
                            color = palette.textPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = hijriText,
                            color = palette.accent,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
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
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.bgCard.copy(alpha = 0.88f))
                            .border(1.5.dp, palette.border, RoundedCornerShape(16.dp))
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = masehiText,
                            color = palette.textPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = hijriText,
                            color = palette.accent,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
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
    val topRight: List<ResolvedHudCornerEntry> = emptyList(),
    val bottomLeft: List<ResolvedHudCornerEntry> = emptyList(),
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
        SlideshowGroup.POS_TOP_RIGHT -> topRight
        SlideshowGroup.POS_BOTTOM_LEFT -> bottomLeft
        else -> bottomRight
    }
}

/**
 * Resolves visible HUD items into 4 corners with priority-based collision avoidance.
 * Higher priority (`priority` smaller, e.g. 1 before 2) stays anchored at the corner;
 * lower-priority HUDs sharing the same corner are automatically shifted horizontally/vertically
 * so widgets never overlap.
 *
 * `CAROUSEL_PRAYER_HORIZONTAL` spans the full width at the top or bottom edge depending on its
 * configured corner (`top-*` -> Top edge; `bottom-*` -> Bottom edge) and shifts corner HUDs away.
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
    val carouselAtTop = carouselItem != null && (
        carouselItem.normalizedPosition == SlideshowGroup.POS_TOP_LEFT ||
            carouselItem.normalizedPosition == SlideshowGroup.POS_TOP_RIGHT
        )

    val cornerItems = visibleItems
        .filter { it.widgetType != HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL }
        .sortedWith(
            compareBy<HudItemConfig> { it.normalizedPriority }
                .thenBy { it.widgetType?.ordinal ?: Int.MAX_VALUE }
        )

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
        topRight = buildCornerList(SlideshowGroup.POS_TOP_RIGHT),
        bottomLeft = buildCornerList(SlideshowGroup.POS_BOTTOM_LEFT),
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
                HudWidgetType.CARD_NEXT_PRAYER -> 188
                HudWidgetType.CARD_JAM -> 124
                HudWidgetType.QR_INFAQ, HudWidgetType.QR_FINANCE -> 144
                HudWidgetType.LIST_OVERLAY -> 120
                HudWidgetType.BRAND_SIMPLE -> 112
                HudWidgetType.CARD_TANGGAL -> 96
                HudWidgetType.CARD_JAM_MINI -> 76
                HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL -> 0
            }
        }
        return maxH.dp
    }

    val topLeftInset = plan.topEdgeInsetDp.dp + cornerHeightEstimate(plan.topLeft)
    val topRightInset = plan.topEdgeInsetDp.dp + cornerHeightEstimate(plan.topRight)
    val bottomLeftInset = plan.bottomEdgeInsetDp.dp + plan.tartilBottomLeftInsetDp.dp + cornerHeightEstimate(plan.bottomLeft)
    val bottomRightInset = plan.bottomEdgeInsetDp.dp + plan.tarhimBottomRightInsetDp.dp + cornerHeightEstimate(plan.bottomRight)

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
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    val masehiText = remember(now.toLocalDate()) {
        now.format(FULLSCREEN_DATE_FORMATTER)
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.bgCard.copy(alpha = 0.90f))
            .border(1.5.dp, palette.border, RoundedCornerShape(16.dp))
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(
            text = masehiText,
            color = palette.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = hijriFormatted,
            color = palette.accent,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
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
    val palette = LocalJwsTheme.current
    val isPerformanceMode = LocalPerformanceMode.current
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
    val resolvedCustomQr = remember(customQrPath, assetsRootDir) {
        if (customQrPath.isBlank()) null else resolveMediaPreview(customQrPath, assetsRootDir)
    }
    val qrBitmap = remember(payload, resolvedCustomQr) {
        if (resolvedCustomQr != null) null else generateQrBitmap(payload, 240)
    }
    val accentColor = if (isFinance) palette.accent else palette.accentSecondary
    val qrBoxSize = if (isFullscreen) 104.dp else 88.dp

    Column(
        modifier = modifier
            .width(if (isFullscreen) 168.dp else 144.dp)
            .then(
                if (isPerformanceMode) Modifier
                else Modifier.shadow(elevation = 14.dp, shape = RoundedCornerShape(18.dp))
            )
            .clip(RoundedCornerShape(18.dp))
            .background(palette.bgPrimary.copy(alpha = 0.93f))
            .border(2.dp, accentColor, RoundedCornerShape(18.dp))
            .padding(if (isFullscreen) 14.dp else 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isFullscreen) 10.dp else 8.dp)
    ) {
        // Baris 1: QR
        Box(
            modifier = Modifier
                .size(qrBoxSize)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            when (resolvedCustomQr) {
                is ResolvedMediaPreview.CoilModel -> AsyncImage(
                    model = resolvedCustomQr.model,
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(qrBoxSize)
                )
                is ResolvedMediaPreview.DecodedBitmap -> Image(
                    bitmap = resolvedCustomQr.bitmap,
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(qrBoxSize)
                )
                null -> {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(qrBoxSize)
                        )
                    } else {
                        Icon(
                            imageVector = if (isFinance) Icons.Default.AccountBalanceWallet else Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }
            }
        }

        // Baris 2: Label
        val cardTextColor = contrastTextColor(
            background = palette.bgPrimary,
            preferred = palette.textPrimary,
            fallbackAlt = palette.accent
        )
        Text(
            text = label,
            color = cardTextColor,
            fontSize = if (isFullscreen) 15.sp else 13.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = if (isFullscreen) 19.sp else 17.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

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
    val visibleQrWidgets = remember(
        normalizedHuds,
        settings.masjidQr.enabled,
        settings.onlineFinance.enabled
    ) {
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
        currentOverlay
    ) {
        buildSet {
            add(HudWidgetType.BRAND_SIMPLE)
            add(HudWidgetType.CARD_TANGGAL)
            add(HudWidgetType.CARD_JAM_MINI)
            add(HudWidgetType.CARD_JAM)
            add(HudWidgetType.CARD_NEXT_PRAYER)
            add(HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL)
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

    // 1. Optional Full-Width Horizontal Prayer Times Carousel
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

    @Composable
    fun RenderWidget(entry: ResolvedHudCornerEntry) {
        when (entry.widget) {
            HudWidgetType.BRAND_SIMPLE -> SimpleMosqueIdentityCard(
                brand = settings.brand,
                assetsRootDir = assetsRootDir,
                isLogoMenuOpen = isLogoMenuOpen,
                onLogoClick = onLogoClick
            )
            HudWidgetType.CARD_TANGGAL -> DateHudCard(
                now = snapshot.now,
                hijriFormatted = snapshot.hijriDate.formatted
            )
            HudWidgetType.CARD_JAM_MINI -> MiniClockHudCard(now = snapshot.now)
            HudWidgetType.CARD_JAM -> HeaderClockCard(
                now = snapshot.now,
                clockStyle = settings.brand.clockStyle,
                modifier = Modifier.size(width = 360.dp, height = 112.dp)
            )
            HudWidgetType.CARD_NEXT_PRAYER -> NextPrayerCountdownCard(
                schedule = snapshot.schedule,
                modifier = Modifier.size(
                    width = if (isCompactContainer) 360.dp else 440.dp,
                    height = if (isCompactContainer) 150.dp else 180.dp
                )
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
                        isFullscreen = !isCompactContainer
                    )
                }
            }
            HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL -> Unit
        }
    }

    // 2. Render each of the 4 corners with FlowRow collision-avoidance
    // Top-Left: priority 1 at left edge, lower priority shifts right (or down on wrap)
    if (plan.topLeft.isNotEmpty()) {
        FlowRow(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(
                    top = plan.topEdgeInsetDp.dp + vPad,
                    start = hPad,
                    end = hPad
                ),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            plan.topLeft.forEach { entry ->
                RenderWidget(entry)
            }
        }
    }

    // Top-Right: priority 1 at right edge, lower priority shifts left (or down on wrap)
    if (plan.topRight.isNotEmpty()) {
        FlowRow(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(
                    top = plan.topEdgeInsetDp.dp + vPad,
                    start = hPad,
                    end = hPad
                ),
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            plan.topRight.asReversed().forEach { entry ->
                RenderWidget(entry)
            }
        }
    }

    // Bottom-Left: priority 1 at left edge, lower priority shifts right (or up above carousel/tartil)
    if (plan.bottomLeft.isNotEmpty()) {
        FlowRow(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(
                    bottom = plan.bottomEdgeInsetDp.dp + plan.tartilBottomLeftInsetDp.dp + vPad,
                    start = hPad,
                    end = hPad
                ),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            plan.bottomLeft.forEach { entry ->
                RenderWidget(entry)
            }
        }
    }

    // Bottom-Right: priority 1 at right edge, lower priority shifts left (or up above carousel/tarhim)
    if (plan.bottomRight.isNotEmpty()) {
        FlowRow(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    bottom = plan.bottomEdgeInsetDp.dp + plan.tarhimBottomRightInsetDp.dp + vPad,
                    start = hPad,
                    end = hPad
                ),
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            plan.bottomRight.asReversed().forEach { entry ->
                RenderWidget(entry)
            }
        }
    }
}
