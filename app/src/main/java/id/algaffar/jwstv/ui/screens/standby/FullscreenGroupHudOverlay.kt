package id.algaffar.jwstv.ui.screens.standby

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import id.algaffar.jwstv.domain.model.BrandSettings
import id.algaffar.jwstv.domain.model.SlideshowGroup
import id.algaffar.jwstv.ui.JwsRuntimeSnapshot
import id.algaffar.jwstv.ui.theme.LocalJwsTheme
import java.io.File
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
 * `waktu_jumat`, `tarawih`, `idul_fitri`, `idul_adha`, `info_qurban`).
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
