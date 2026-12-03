package id.algaffar.jwstv.ui.components.hud

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import id.algaffar.jwstv.domain.engine.PrayerTimeItem
import id.algaffar.jwstv.ui.screens.standby.PrayerTimeCard
import id.algaffar.jwstv.ui.screens.standby.contrastTextColor
import id.algaffar.jwstv.ui.screens.standby.generateQrBitmap
import id.algaffar.jwstv.ui.settings.ResolvedMediaPreview
import id.algaffar.jwstv.ui.settings.resolveMediaPreview
import id.algaffar.jwstv.ui.theme.LocalJwsTheme
import id.algaffar.jwstv.ui.theme.LocalPerformanceMode
import kotlinx.coroutines.delay
import java.io.File
import java.time.ZonedDateTime
import java.util.Locale

private val SmoothOneSlideEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Reusable compact floating QR code card shared by `SingleQrHudCard` (`FullscreenGroupHudOverlay`)
 * and `FloatingRotatingQrCard` (`OverlayRunningText`), eliminating duplicate QR card layout & bitmap logic.
 */
@Composable
fun FloatingQrHudBadge(
    label: String,
    payload: String,
    customQrImagePath: String = "",
    isFinance: Boolean = false,
    assetsRootDir: File? = null,
    isFullscreen: Boolean = true,
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    val isPerformanceMode = LocalPerformanceMode.current
    val resolvedCustomQr = remember(customQrImagePath, assetsRootDir) {
        if (customQrImagePath.isBlank()) null else resolveMediaPreview(customQrImagePath, assetsRootDir)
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
 * Reusable `OneSlidePrayerTime` HUD widget (`OneSlidePrayerTime.tsx` parity):
 * Smoothly rotates 1 prayer time card at a time from bottom-to-top using the canonical [PrayerTimeCard].
 */
@Composable
fun OneSlidePrayerTimeHud(
    items: List<PrayerTimeItem>,
    scrollIntervalSeconds: Int = 3,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val isPerformanceMode = LocalPerformanceMode.current
    var activeIndex by remember(items.size) { mutableIntStateOf(0) }
    val intervalMs = (scrollIntervalSeconds.coerceIn(2, 30) * 1000L)

    LaunchedEffect(items.size, intervalMs) {
        if (items.size <= 1) return@LaunchedEffect
        while (true) {
            delay(intervalMs)
            activeIndex = (activeIndex + 1) % items.size
        }
    }

    val safeItem = items[activeIndex % items.size]

    AnimatedContent(
        targetState = safeItem,
        transitionSpec = {
            if (isPerformanceMode) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                (slideInVertically(tween(800, easing = SmoothOneSlideEasing)) { it } + fadeIn(tween(500))) togetherWith
                    (slideOutVertically(tween(800, easing = SmoothOneSlideEasing)) { -it } + fadeOut(tween(500)))
            }
        },
        label = "OneSlidePrayerTimeTransition",
        modifier = modifier
    ) { item ->
        PrayerTimeCard(item = item)
    }
}

/**
 * Reusable Top-Right Curved Accent Clock (`SmallClock.tsx` parity) for `Adzan`, `DoaAdzan`, and `Iqomah` fullscreens.
 */
@Composable
fun SmallCornerClockHud(
    now: ZonedDateTime,
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    val hm = remember(now.hour, now.minute) {
        String.format(Locale.US, "%02d:%02d", now.hour, now.minute)
    }
    val ss = remember(now.second) {
        String.format(Locale.US, "%02d", now.second)
    }
    val shape = RoundedCornerShape(bottomStart = 56.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(palette.accent)
            .border(1.dp, Color.White.copy(alpha = 0.15f), shape)
            .padding(start = 42.dp, end = 36.dp, top = 18.dp, bottom = 14.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = hm,
            color = palette.bgPrimary,
            fontSize = 54.sp,
            lineHeight = 54.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black,
            style = TextStyle(
                fontFeatureSettings = "tnum",
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
        Text(
            text = ss,
            color = palette.bgPrimary.copy(alpha = 0.82f),
            fontSize = 30.sp,
            lineHeight = 32.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 5.dp),
            style = TextStyle(
                fontFeatureSettings = "tnum",
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
    }
}
