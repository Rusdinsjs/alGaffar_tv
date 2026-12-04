package id.algaffar.jwstv.ui.components.clock

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.algaffar.jwstv.ui.theme.JwsThemePalette
import id.algaffar.jwstv.ui.theme.LocalJwsTheme
import id.algaffar.jwstv.ui.theme.LocalPerformanceMode
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ClockVariant {
    HEADER,
    HEADER_CARD,
    MAIN
}

private fun tightClockTextStyle(
    tabular: Boolean = true,
    brush: Brush? = null,
    shadow: Shadow? = null
): TextStyle = TextStyle(
    fontFeatureSettings = if (tabular) "tnum" else null,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    brush = brush,
    shadow = shadow
)

/**
 * 8 Artistic Clock styles (`classic`, `golden`, `glass`, `wood`, `neon`, `segmented`, `emerald`, `monochrome`)
 * faithfully matching `jws-algaffar` (`ClassicStyles.tsx`, `SpecialtyStyles.tsx`, `SevenSegment.tsx`)
 * across `HEADER`, `HEADER_CARD` (480x180 card), and `MAIN` size variants.
 */
@Composable
fun ArtisticClock(
    now: ZonedDateTime,
    style: String,
    variant: ClockVariant = ClockVariant.HEADER,
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    val isPerformanceMode = LocalPerformanceMode.current

    val hh = remember(now.hour) { now.hour.toString().padStart(2, '0') }
    val mm = remember(now.minute) { now.minute.toString().padStart(2, '0') }
    val ss = remember(now.second) { now.second.toString().padStart(2, '0') }

    when (style.lowercase().trim()) {
        "golden" -> GoldenClock(hh, mm, ss, variant, isPerformanceMode, modifier)
        "glass" -> GlassClock(hh, mm, ss, variant, isPerformanceMode, modifier)
        "wood" -> WoodClock(hh, mm, ss, variant, isPerformanceMode, modifier)
        "neon" -> NeonClock(hh, mm, ss, variant, palette, isPerformanceMode, modifier)
        "segmented" -> SegmentedClock(hh, mm, ss, variant, modifier)
        "emerald" -> EmeraldClock(hh, mm, ss, variant, isPerformanceMode, modifier)
        "monochrome" -> MonochromeClock(hh, mm, ss, variant, modifier)
        else -> ClassicClock(hh, mm, ss, variant, palette, isPerformanceMode, modifier)
    }
}

private fun headerMainSize(variant: ClockVariant, normal: TextUnit, card: TextUnit): TextUnit =
    if (variant == ClockVariant.HEADER_CARD) card else normal

@Composable
private fun ClassicClock(
    hh: String,
    mm: String,
    ss: String,
    variant: ClockVariant,
    palette: JwsThemePalette,
    isPerformanceMode: Boolean,
    modifier: Modifier = Modifier
) {
    val accentContent = if (palette.accent.luminance() > 0.45f) Color(0xFF0F172A) else Color.White

    if (variant == ClockVariant.MAIN) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$hh:$mm",
                color = palette.accent,
                fontSize = 116.sp,
                lineHeight = 116.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-2).sp,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(
                    shadow = if (isPerformanceMode) null else Shadow(Color.Black.copy(alpha = 0.4f), Offset(0f, 4f), 12f)
                )
            )
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.accent)
                    .padding(horizontal = 28.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "$ss DETIK",
                    color = accentContent,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
            }
        }
        return
    }

    val shape = RoundedCornerShape(
        topStart = 10.dp,
        topEnd = 10.dp,
        bottomStart = if (variant == ClockVariant.HEADER_CARD) 44.dp else 26.dp,
        bottomEnd = if (variant == ClockVariant.HEADER_CARD) 44.dp else 26.dp
    )
    val hmSize = headerMainSize(variant, 48.sp, 118.sp)
    val ssSize = headerMainSize(variant, 28.sp, 68.sp)
    val padH = if (variant == ClockVariant.HEADER_CARD) 20.dp else 18.dp
    val padV = if (variant == ClockVariant.HEADER_CARD) 8.dp else 8.dp

    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.accent)
            .border(1.dp, Color.White.copy(alpha = 0.22f), shape)
            .padding(horizontal = padH, vertical = padV),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (variant == ClockVariant.HEADER_CARD) 14.dp else 8.dp)
        ) {
            Text(
                text = "$hh:$mm",
                color = accentContent,
                fontSize = hmSize,
                lineHeight = hmSize,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.5).sp,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(
                    shadow = if (isPerformanceMode) null else Shadow(Color.Black.copy(alpha = 0.2f), Offset(0f, 3f), 6f)
                )
            )
            Text(
                text = ss,
                color = accentContent,
                fontSize = ssSize,
                lineHeight = ssSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle()
            )
        }
    }
}

@Composable
private fun NeonClock(
    hh: String,
    mm: String,
    ss: String,
    variant: ClockVariant,
    palette: JwsThemePalette,
    isPerformanceMode: Boolean,
    modifier: Modifier = Modifier
) {
    val glowShadow = if (isPerformanceMode) null else Shadow(
        color = palette.accent,
        offset = Offset.Zero,
        blurRadius = 20f
    )
    val secGlow = if (isPerformanceMode) null else Shadow(
        color = palette.accent,
        offset = Offset.Zero,
        blurRadius = 12f
    )

    if (variant == ClockVariant.MAIN) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = hh,
                color = Color.White,
                fontSize = 104.sp,
                lineHeight = 104.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 3.sp,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(shadow = glowShadow)
            )
            Text(
                text = ":",
                color = palette.accent.copy(alpha = 0.75f),
                fontSize = 96.sp,
                lineHeight = 96.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 6.dp),
                style = tightClockTextStyle()
            )
            Text(
                text = mm,
                color = Color.White,
                fontSize = 104.sp,
                lineHeight = 104.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 3.sp,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(shadow = glowShadow)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = ss,
                color = palette.accent.copy(alpha = 0.9f),
                fontSize = 44.sp,
                lineHeight = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(bottom = 12.dp),
                style = tightClockTextStyle(shadow = secGlow)
            )
        }
        return
    }

    val shape = RoundedCornerShape(if (variant == ClockVariant.HEADER_CARD) 28.dp else 18.dp)
    val hmSize = headerMainSize(variant, 44.sp, 108.sp)
    val ssSize = headerMainSize(variant, 24.sp, 54.sp)
    val padH = if (variant == ClockVariant.HEADER_CARD) 22.dp else 16.dp
    val padV = if (variant == ClockVariant.HEADER_CARD) 10.dp else 8.dp

    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.50f))
            .border(2.dp, palette.accent.copy(alpha = 0.38f), shape)
            .padding(horizontal = padH, vertical = padV),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(if (variant == ClockVariant.HEADER_CARD) 6.dp else 4.dp)
        ) {
            Text(
                text = hh,
                color = Color.White,
                fontSize = hmSize,
                lineHeight = hmSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(shadow = glowShadow)
            )
            Text(
                text = ":",
                color = palette.accent.copy(alpha = 0.72f),
                fontSize = hmSize * 0.9f,
                lineHeight = hmSize * 0.9f,
                fontWeight = FontWeight.ExtraBold,
                style = tightClockTextStyle()
            )
            Text(
                text = mm,
                color = Color.White,
                fontSize = hmSize,
                lineHeight = hmSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(shadow = glowShadow)
            )
            Spacer(modifier = Modifier.width(if (variant == ClockVariant.HEADER_CARD) 10.dp else 6.dp))
            Text(
                text = ss,
                color = palette.accent.copy(alpha = 0.9f),
                fontSize = ssSize,
                lineHeight = ssSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(bottom = if (variant == ClockVariant.HEADER_CARD) 10.dp else 4.dp),
                style = tightClockTextStyle(shadow = secGlow)
            )
        }
    }
}

@Composable
private fun GoldenClock(
    hh: String,
    mm: String,
    ss: String,
    variant: ClockVariant,
    isPerformanceMode: Boolean,
    modifier: Modifier = Modifier
) {
    val goldGradient = remember {
        Brush.verticalGradient(listOf(Color(0xFFFFF5C3), Color(0xFFFDB931), Color(0xFFC9971C)))
    }
    val headerBg = remember {
        Brush.linearGradient(listOf(Color(0xFF2D2411), Color(0xFF1A150A)))
    }

    if (variant == ClockVariant.MAIN) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = hh,
                    fontSize = 118.sp,
                    lineHeight = 118.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle(brush = goldGradient)
                )
                Text(
                    text = ":",
                    color = Color(0xFFFDB931).copy(alpha = 0.7f),
                    fontSize = 90.sp,
                    lineHeight = 90.sp,
                    fontFamily = FontFamily.Serif,
                    modifier = Modifier.padding(bottom = 12.dp),
                    style = tightClockTextStyle()
                )
                Text(
                    text = mm,
                    fontSize = 118.sp,
                    lineHeight = 118.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle(brush = goldGradient)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = ss,
                    color = Color(0xFFFDB931).copy(alpha = 0.88f),
                    fontSize = 44.sp,
                    lineHeight = 44.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(bottom = 14.dp),
                    style = tightClockTextStyle()
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .width(220.dp)
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color(0xFFFDB931), Color.Transparent)
                        )
                    )
            )
        }
        return
    }

    val shape = CircleShape
    val hmSize = headerMainSize(variant, 44.sp, 106.sp)
    val ssSize = headerMainSize(variant, 24.sp, 58.sp)
    val padH = if (variant == ClockVariant.HEADER_CARD) 28.dp else 20.dp
    val padV = if (variant == ClockVariant.HEADER_CARD) 10.dp else 8.dp

    Box(
        modifier = modifier
            .clip(shape)
            .background(headerBg)
            .border(2.dp, Color(0xFFD4AF37).copy(alpha = 0.55f), shape)
            .padding(horizontal = padH, vertical = padV),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (variant == ClockVariant.HEADER_CARD) 16.dp else 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = hh,
                    fontSize = hmSize,
                    lineHeight = hmSize,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle(brush = goldGradient)
                )
                Text(
                    text = ":",
                    color = Color(0xFFFDB931).copy(alpha = 0.65f),
                    fontSize = hmSize * 0.65f,
                    lineHeight = hmSize * 0.65f,
                    fontFamily = FontFamily.Serif,
                    modifier = Modifier.padding(bottom = if (variant == ClockVariant.HEADER_CARD) 14.dp else 6.dp),
                    style = tightClockTextStyle()
                )
                Text(
                    text = mm,
                    fontSize = hmSize,
                    lineHeight = hmSize,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle(brush = goldGradient)
                )
            }
            Text(
                text = ss,
                color = Color(0xFFFDB931),
                fontSize = ssSize,
                lineHeight = ssSize,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(
                    shadow = if (isPerformanceMode) null else Shadow(Color.Black.copy(alpha = 0.5f), Offset(0f, 2f), 4f)
                )
            )
        }
    }
}

@Composable
private fun GlassClock(
    hh: String,
    mm: String,
    ss: String,
    variant: ClockVariant,
    isPerformanceMode: Boolean,
    modifier: Modifier = Modifier
) {
    if (variant == ClockVariant.MAIN) {
        val shape = RoundedCornerShape(44.dp)
        Column(
            modifier = modifier
                .clip(shape)
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.5.dp, Color.White.copy(alpha = 0.20f), shape)
                .padding(horizontal = 36.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = hh,
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 112.sp,
                    lineHeight = 112.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFF22D3EE)))
                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFF22D3EE)))
                }
                Text(
                    text = mm,
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 112.sp,
                    lineHeight = 112.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF06B6D4).copy(alpha = 0.20f))
                    .border(1.dp, Color(0xFF22D3EE).copy(alpha = 0.35f), CircleShape)
                    .padding(horizontal = 34.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "$ss SEC",
                    color = Color(0xFF67E8F9),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 5.sp,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
            }
        }
        return
    }

    val outerRadius = if (variant == ClockVariant.HEADER_CARD) 38.dp else 24.dp
    val innerRadius = if (variant == ClockVariant.HEADER_CARD) 32.dp else 18.dp
    val outerShape = RoundedCornerShape(outerRadius)
    val leftCellShape = RoundedCornerShape(topStart = innerRadius, bottomStart = innerRadius)
    val rightCellShape = RoundedCornerShape(topEnd = innerRadius, bottomEnd = innerRadius)
    val hmSize = headerMainSize(variant, 42.sp, 102.sp)
    val ssSize = headerMainSize(variant, 26.sp, 68.sp)
    val cellPadH = if (variant == ClockVariant.HEADER_CARD) 18.dp else 10.dp
    val cellPadV = if (variant == ClockVariant.HEADER_CARD) 10.dp else 6.dp

    Row(
        modifier = modifier
            .clip(outerShape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.5.dp, Color.White.copy(alpha = 0.20f), outerShape)
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(
                modifier = Modifier
                    .clip(leftCellShape)
                    .background(Color.White.copy(alpha = 0.11f))
                    .padding(horizontal = cellPadH, vertical = cellPadV),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = hh,
                    color = Color.White,
                    fontSize = hmSize,
                    lineHeight = hmSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
            }
            Box(
                modifier = Modifier
                    .clip(rightCellShape)
                    .background(Color.White.copy(alpha = 0.11f))
                    .padding(horizontal = cellPadH, vertical = cellPadV),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mm,
                    color = Color.White,
                    fontSize = hmSize,
                    lineHeight = hmSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
            }
        }
        Box(
            modifier = Modifier.padding(horizontal = if (variant == ClockVariant.HEADER_CARD) 18.dp else 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = ss,
                color = Color(0xFFA5F3FC),
                fontSize = ssSize,
                lineHeight = ssSize,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(
                    shadow = if (isPerformanceMode) null else Shadow(Color(0xFF22D3EE).copy(alpha = 0.35f), Offset.Zero, 10f)
                )
            )
        }
    }
}

@Composable
private fun WoodClock(
    hh: String,
    mm: String,
    ss: String,
    variant: ClockVariant,
    isPerformanceMode: Boolean,
    modifier: Modifier = Modifier
) {
    if (variant == ClockVariant.MAIN) {
        val frameShape = RoundedCornerShape(40.dp)
        val tileShape = RoundedCornerShape(18.dp)
        Column(
            modifier = modifier
                .clip(frameShape)
                .background(Color(0xFF3D2B1F))
                .border(6.dp, Color(0xFF2A1D15), frameShape)
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                listOf(hh, mm).forEach { part ->
                    Box(
                        modifier = Modifier
                            .clip(tileShape)
                            .background(Color(0xFF4D3627))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), tileShape)
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = part,
                            color = Color(0xFFE6CCB2),
                            fontSize = 104.sp,
                            lineHeight = 104.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            maxLines = 1,
                            softWrap = false,
                            style = tightClockTextStyle()
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = ss,
                color = Color(0xFFC89F7B),
                fontSize = 48.sp,
                lineHeight = 48.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(
                    shadow = if (isPerformanceMode) null else Shadow(Color.Black.copy(alpha = 0.45f), Offset(0f, 2f), 4f)
                )
            )
        }
        return
    }

    val shape = RoundedCornerShape(
        topStart = 8.dp,
        topEnd = 8.dp,
        bottomStart = if (variant == ClockVariant.HEADER_CARD) 44.dp else 26.dp,
        bottomEnd = if (variant == ClockVariant.HEADER_CARD) 44.dp else 26.dp
    )
    val woodBrush = remember {
        Brush.linearGradient(listOf(Color(0xFF4D3627), Color(0xFF2A1D15)))
    }
    val hmSize = headerMainSize(variant, 44.sp, 110.sp)
    val ssSize = headerMainSize(variant, 26.sp, 68.sp)
    val padH = if (variant == ClockVariant.HEADER_CARD) 22.dp else 16.dp
    val padV = if (variant == ClockVariant.HEADER_CARD) 10.dp else 8.dp

    Box(
        modifier = modifier
            .clip(shape)
            .background(woodBrush)
            .border(2.dp, Color(0xFF6B4F3B), shape)
            .padding(horizontal = padH, vertical = padV),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (variant == ClockVariant.HEADER_CARD) 14.dp else 8.dp)
        ) {
            Text(
                text = "$hh:$mm",
                color = Color(0xFFE6CCB2),
                fontSize = hmSize,
                lineHeight = hmSize,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(
                    shadow = if (isPerformanceMode) null else Shadow(Color(0xFF1A120B), Offset(3f, 3f), 0f)
                )
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(if (variant == ClockVariant.HEADER_CARD) 80.dp else 32.dp)
                    .background(Color(0xFFD2B48C).copy(alpha = 0.18f))
            )
            Text(
                text = ss,
                color = Color(0xFFC89F7B),
                fontSize = ssSize,
                lineHeight = ssSize,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(
                    shadow = if (isPerformanceMode) null else Shadow(Color.Black.copy(alpha = 0.45f), Offset(2f, 2f), 0f)
                )
            )
        }
    }
}

private val SEVEN_SEG_MAP: Map<Char, BooleanArray> = mapOf(
    '0' to booleanArrayOf(true, true, true, true, true, true, false),
    '1' to booleanArrayOf(false, true, true, false, false, false, false),
    '2' to booleanArrayOf(true, true, false, true, true, false, true),
    '3' to booleanArrayOf(true, true, true, true, false, false, true),
    '4' to booleanArrayOf(false, true, true, false, false, true, true),
    '5' to booleanArrayOf(true, false, true, true, false, true, true),
    '6' to booleanArrayOf(true, false, true, true, true, true, true),
    '7' to booleanArrayOf(true, true, true, false, false, false, false),
    '8' to booleanArrayOf(true, true, true, true, true, true, true),
    '9' to booleanArrayOf(true, true, true, true, false, true, true)
)

private val SEVEN_SEG_POLYGONS: Array<FloatArray> = arrayOf(
    floatArrayOf(11f, 5f, 49f, 5f, 42f, 13f, 18f, 13f),
    floatArrayOf(51f, 7f, 55f, 11f, 55f, 46f, 50f, 49f, 45f, 44f, 45f, 15f),
    floatArrayOf(50f, 51f, 55f, 54f, 55f, 89f, 51f, 93f, 45f, 85f, 45f, 56f),
    floatArrayOf(18f, 87f, 42f, 87f, 49f, 95f, 11f, 95f),
    floatArrayOf(10f, 51f, 15f, 56f, 15f, 85f, 9f, 93f, 5f, 89f, 5f, 54f),
    floatArrayOf(9f, 7f, 15f, 15f, 15f, 44f, 10f, 49f, 5f, 46f, 5f, 11f),
    floatArrayOf(12f, 50f, 17f, 45f, 43f, 45f, 48f, 50f, 43f, 55f, 17f, 55f)
)

@Composable
private fun SevenSegmentDigit(
    digit: Char,
    height: Dp,
    activeColor: Color = Color(0xFFFF2A2A),
    ghostColor: Color = Color(0xFFFF2A2A).copy(alpha = 0.11f)
) {
    val active = SEVEN_SEG_MAP[digit] ?: SEVEN_SEG_MAP.getValue('0')
    val width = height * 0.64f
    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val sx = size.width / 66f
        val sy = size.height / 100f
        val skew = -0.0875f // ~ -5 deg slant like SevenSegment.tsx
        SEVEN_SEG_POLYGONS.forEachIndexed { idx, pts ->
            val path = Path()
            var i = 0
            while (i < pts.size) {
                val px = pts[i] + 5f + (pts[i + 1] - 50f) * skew
                val py = pts[i + 1]
                if (i == 0) path.moveTo(px * sx, py * sy)
                else path.lineTo(px * sx, py * sy)
                i += 2
            }
            path.close()
            drawPath(path = path, color = if (active[idx]) activeColor else ghostColor)
        }
    }
}

@Composable
private fun SevenSegmentColon(
    height: Dp,
    color: Color = Color(0xFFFF2A2A)
) {
    val width = height * 0.22f
    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val sx = size.width / 22f
        val sy = size.height / 100f
        drawCircle(color = color, radius = 5.5f * sx, center = Offset(12f * sx, 31f * sy))
        drawCircle(color = color, radius = 5.5f * sx, center = Offset(9f * sx, 69f * sy))
    }
}

@Composable
private fun SegmentedClock(
    hh: String,
    mm: String,
    ss: String,
    variant: ClockVariant,
    modifier: Modifier = Modifier
) {
    if (variant == ClockVariant.MAIN) {
        val shape = RoundedCornerShape(36.dp)
        Column(
            modifier = modifier
                .clip(shape)
                .background(Color(0xFF08090D))
                .border(3.dp, Color(0xFF1F293D), shape)
                .padding(horizontal = 36.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SevenSegmentDigit(hh[0], 112.dp)
                SevenSegmentDigit(hh[1], 112.dp)
                SevenSegmentColon(112.dp)
                SevenSegmentDigit(mm[0], 112.dp)
                SevenSegmentDigit(mm[1], 112.dp)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF180505))
                    .border(1.5.dp, Color(0xFFDC2626).copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "DETIK",
                    color = Color(0xFFF87171).copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    style = tightClockTextStyle()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SevenSegmentDigit(ss[0], 38.dp, activeColor = Color(0xFFFF4747))
                    SevenSegmentDigit(ss[1], 38.dp, activeColor = Color(0xFFFF4747))
                }
            }
        }
        return
    }

    val shape = RoundedCornerShape(if (variant == ClockVariant.HEADER_CARD) 24.dp else 16.dp)
    val mainSegH = if (variant == ClockVariant.HEADER_CARD) 104.dp else 44.dp
    val secSegH = if (variant == ClockVariant.HEADER_CARD) 56.dp else 24.dp
    val padH = if (variant == ClockVariant.HEADER_CARD) 20.dp else 14.dp
    val padV = if (variant == ClockVariant.HEADER_CARD) 14.dp else 8.dp

    Row(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF08090D))
            .border(2.dp, Color(0xFF232F46), shape)
            .padding(horizontal = padH, vertical = padV),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (variant == ClockVariant.HEADER_CARD) 14.dp else 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (variant == ClockVariant.HEADER_CARD) 6.dp else 3.dp)
        ) {
            SevenSegmentDigit(hh[0], mainSegH)
            SevenSegmentDigit(hh[1], mainSegH)
            SevenSegmentColon(mainSegH)
            SevenSegmentDigit(mm[0], mainSegH)
            SevenSegmentDigit(mm[1], mainSegH)
        }
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(if (variant == ClockVariant.HEADER_CARD) 72.dp else 30.dp)
                .background(Color(0xFF450A0A).copy(alpha = 0.85f))
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (variant == ClockVariant.HEADER_CARD) 6.dp else 3.dp)
        ) {
            Text(
                text = "SEC",
                color = Color(0xFFEF4444).copy(alpha = 0.78f),
                fontSize = if (variant == ClockVariant.HEADER_CARD) 11.sp else 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                style = tightClockTextStyle()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(if (variant == ClockVariant.HEADER_CARD) 5.dp else 2.dp)) {
                SevenSegmentDigit(ss[0], secSegH, activeColor = Color(0xFFFF3B3B))
                SevenSegmentDigit(ss[1], secSegH, activeColor = Color(0xFFFF3B3B))
            }
        }
    }
}

@Composable
private fun EmeraldClock(
    hh: String,
    mm: String,
    ss: String,
    variant: ClockVariant,
    isPerformanceMode: Boolean,
    modifier: Modifier = Modifier
) {
    if (variant == ClockVariant.MAIN) {
        val shape = RoundedCornerShape(44.dp)
        val bg = remember {
            Brush.verticalGradient(listOf(Color(0xFF064E3B), Color(0xFF033B29), Color(0xFF022218)))
        }
        Column(
            modifier = modifier
                .clip(shape)
                .background(bg)
                .border(2.dp, Color(0xFF10B981).copy(alpha = 0.40f), shape)
                .padding(horizontal = 36.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = hh,
                    color = Color(0xFFECFDF5),
                    fontSize = 114.sp,
                    lineHeight = 114.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
                Text(
                    text = ":",
                    color = Color(0xFF34D399).copy(alpha = 0.85f),
                    fontSize = 90.sp,
                    lineHeight = 90.sp,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier.padding(bottom = 12.dp),
                    style = tightClockTextStyle()
                )
                Text(
                    text = mm,
                    color = Color(0xFFECFDF5),
                    fontSize = 114.sp,
                    lineHeight = 114.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF022C22).copy(alpha = 0.90f))
                    .border(1.dp, Color(0xFF10B981).copy(alpha = 0.50f), CircleShape)
                    .padding(horizontal = 30.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "$ss DETIK",
                    color = Color(0xFF6EE7B7),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
            }
        }
        return
    }

    val shape = RoundedCornerShape(
        topStart = 10.dp,
        topEnd = 10.dp,
        bottomStart = if (variant == ClockVariant.HEADER_CARD) 44.dp else 26.dp,
        bottomEnd = if (variant == ClockVariant.HEADER_CARD) 44.dp else 26.dp
    )
    val bg = remember {
        Brush.horizontalGradient(listOf(Color(0xFF022C22), Color(0xFF064E3B), Color(0xFF022C22)))
    }
    val hmSize = headerMainSize(variant, 46.sp, 114.sp)
    val ssSize = headerMainSize(variant, 26.sp, 68.sp)
    val padH = if (variant == ClockVariant.HEADER_CARD) 22.dp else 18.dp
    val padV = if (variant == ClockVariant.HEADER_CARD) 10.dp else 8.dp

    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(2.dp, Color(0xFF10B981).copy(alpha = 0.50f), shape)
            .padding(horizontal = padH, vertical = padV),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (variant == ClockVariant.HEADER_CARD) 16.dp else 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = hh,
                    color = Color(0xFFECFDF5),
                    fontSize = hmSize,
                    lineHeight = hmSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle(
                        shadow = if (isPerformanceMode) null else Shadow(Color.Black.copy(alpha = 0.45f), Offset(0f, 3f), 8f)
                    )
                )
                Text(
                    text = ":",
                    color = Color(0xFF34D399).copy(alpha = 0.85f),
                    fontSize = hmSize * 0.65f,
                    lineHeight = hmSize * 0.65f,
                    modifier = Modifier.padding(bottom = if (variant == ClockVariant.HEADER_CARD) 14.dp else 6.dp),
                    style = tightClockTextStyle()
                )
                Text(
                    text = mm,
                    color = Color(0xFFECFDF5),
                    fontSize = hmSize,
                    lineHeight = hmSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle(
                        shadow = if (isPerformanceMode) null else Shadow(Color.Black.copy(alpha = 0.45f), Offset(0f, 3f), 8f)
                    )
                )
            }
            Text(
                text = ss,
                color = Color(0xFF34D399),
                fontSize = ssSize,
                lineHeight = ssSize,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle(
                    shadow = if (isPerformanceMode) null else Shadow(Color(0xFF34D399).copy(alpha = 0.45f), Offset.Zero, 10f)
                )
            )
        }
    }
}

@Composable
private fun MonochromeClock(
    hh: String,
    mm: String,
    ss: String,
    variant: ClockVariant,
    modifier: Modifier = Modifier
) {
    if (variant == ClockVariant.MAIN) {
        val shape = RoundedCornerShape(38.dp)
        Column(
            modifier = modifier
                .clip(shape)
                .background(Color.Black)
                .border(2.dp, Color(0xFF404040), shape)
                .padding(horizontal = 36.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = hh,
                    color = Color.White,
                    fontSize = 108.sp,
                    lineHeight = 108.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
                Text(
                    text = ":",
                    color = Color(0xFFA3A3A3),
                    fontSize = 84.sp,
                    lineHeight = 84.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = tightClockTextStyle()
                )
                Text(
                    text = mm,
                    color = Color.White,
                    fontSize = 108.sp,
                    lineHeight = 108.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF59E0B))
                    .padding(horizontal = 32.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "$ss DETIK",
                    color = Color.Black,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp,
                    maxLines = 1,
                    softWrap = false,
                    style = tightClockTextStyle()
                )
            }
        }
        return
    }

    val shape = RoundedCornerShape(if (variant == ClockVariant.HEADER_CARD) 18.dp else 14.dp)
    val hmSize = headerMainSize(variant, 44.sp, 108.sp)
    val ssSize = headerMainSize(variant, 24.sp, 54.sp)
    val padH = if (variant == ClockVariant.HEADER_CARD) 22.dp else 14.dp
    val padV = if (variant == ClockVariant.HEADER_CARD) 10.dp else 8.dp

    Row(
        modifier = modifier
            .clip(shape)
            .background(Color.Black)
            .border(2.dp, Color(0xFF404040), shape)
            .padding(horizontal = padH, vertical = padV),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (variant == ClockVariant.HEADER_CARD) 14.dp else 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = hh,
                color = Color.White,
                fontSize = hmSize,
                lineHeight = hmSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle()
            )
            Text(
                text = ":",
                color = Color(0xFFA3A3A3),
                fontSize = hmSize * 0.65f,
                lineHeight = hmSize * 0.65f,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(bottom = if (variant == ClockVariant.HEADER_CARD) 14.dp else 6.dp),
                style = tightClockTextStyle()
            )
            Text(
                text = mm,
                color = Color.White,
                fontSize = hmSize,
                lineHeight = hmSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle()
            )
        }
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(if (variant == ClockVariant.HEADER_CARD) 72.dp else 28.dp)
                .background(Color(0xFF262626))
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF59E0B))
                .padding(
                    horizontal = if (variant == ClockVariant.HEADER_CARD) 14.dp else 8.dp,
                    vertical = if (variant == ClockVariant.HEADER_CARD) 8.dp else 4.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = ss,
                color = Color.Black,
                fontSize = ssSize,
                lineHeight = ssSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                style = tightClockTextStyle()
            )
        }
    }
}

/**
 * Luxury Gold-Bezel Big Analog Clock for Slide (`analog_clock`) & Standby Fullscreen.
 * Mirrors `jws-android-algaffar/src/components/Screens/Shared/BigAnalogClock.tsx`
 * across all 10 SVG layers (scaled cleanly from the 500x500 reference coordinate space).
 */
@Composable
fun BigAnalogClock(
    now: ZonedDateTime,
    isSmall: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    val hours = now.hour % 12
    val minutes = now.minute
    val seconds = now.second

    val secondDeg = seconds * 6f
    val minuteDeg = minutes * 6f + seconds * 0.1f
    val hourDeg = hours * 30f + minutes * 0.5f

    val bgOuter = remember(palette) {
        lerp(
            palette.bgPrimary,
            if (palette.isLight) palette.bgSecondary else Color.Black,
            if (palette.isLight) 0.25f else 0.45f
        )
    }
    val bezelOuter = palette.accentSecondary
    val bezelGroove = remember(palette) {
        lerp(palette.bgPrimary, Color.Black, if (palette.isLight) 0.18f else 0.50f)
    }
    val bezelMid = remember(palette) { lerp(palette.accentSecondary, palette.accent, 0.45f) }
    val bezelHighlight = remember(palette) { lerp(palette.accentSecondary, Color.White, 0.35f) }
    val bezelInnerRim = palette.bgSecondary
    val dialFaceColor = remember(palette) {
        if (palette.isLight) palette.bgCard.copy(alpha = 1f)
        else lerp(palette.bgPrimary, Color.Black, 0.28f)
    }
    val dialBorderColor = remember(palette) { palette.accent.copy(alpha = 0.35f) }
    val arabesqueColor = remember(palette) {
        palette.accentSecondary.copy(alpha = if (palette.isLight) 0.14f else 0.12f)
    }
    val hourTickColor = palette.accentSecondary
    val minuteTickColor = remember(palette) { palette.accent.copy(alpha = 0.78f) }
    val numberColor = remember(palette) {
        if (palette.isLight) palette.textPrimary
        else lerp(palette.textPrimary, palette.accentSecondary, 0.50f)
    }
    val domeColor = remember(palette) { palette.accentSecondary.copy(alpha = 0.78f) }
    val domeFinialColor = remember(palette) { lerp(palette.accentSecondary, palette.textPrimary, 0.4f) }
    val hourHandBase = remember(palette) { lerp(palette.accentSecondary, palette.accent, 0.35f) }
    val hourHandFacet = remember(palette) {
        if (palette.isLight) lerp(palette.accentSecondary, Color.White, 0.35f)
        else palette.textPrimary.copy(alpha = 0.90f)
    }
    val minuteHandBase = palette.accentSecondary
    val minuteHandFacet = remember(palette) {
        if (palette.isLight) Color.White.copy(alpha = 0.85f)
        else palette.textPrimary
    }
    val secondHandColor = remember(palette) { lerp(Color(0xFFEF4444), palette.accent, 0.22f) }

    val numberPaint = remember(numberColor) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = numberColor.toArgb()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(palette.bgSecondary, palette.bgPrimary, bgOuter)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxHeight(if (isSmall) 0.94f else 0.95f)
                .aspectRatio(1f)
        ) {
            val s = size.minDimension / 500f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val center = Offset(cx, cy)

            fun pt(x: Float, y: Float): Offset = Offset(cx + (x - 250f) * s, cy + (y - 250f) * s)

            // Layer 1: Outer Metallic Bezel (5 concentric rings harmonized with theme)
            drawCircle(color = bezelOuter, radius = 246f * s, center = center)
            drawCircle(color = bezelGroove, radius = 238f * s, center = center)
            drawCircle(color = bezelMid, radius = 232f * s, center = center)
            drawCircle(color = bezelHighlight, radius = 228f * s, center = center)
            drawCircle(color = bezelInnerRim, radius = 225f * s, center = center)

            // Layer 2: Dial Face
            drawCircle(color = dialFaceColor, radius = 222f * s, center = center)
            drawCircle(
                color = dialBorderColor,
                radius = 222f * s,
                center = center,
                style = Stroke(width = 2f * s)
            )

            // Layer 3: Inner Arabesque Motif (Subtle Luxury Watermark)
            val arabesqueStroke = Stroke(width = 1.5f * s)
            val squareTopLeft = pt(170f, 170f)
            val squareSize = Size(160f * s, 160f * s)
            val squareCorner = CornerRadius(8f * s, 8f * s)
            drawRoundRect(
                color = arabesqueColor,
                topLeft = squareTopLeft,
                size = squareSize,
                cornerRadius = squareCorner,
                style = arabesqueStroke
            )
            rotate(degrees = 45f, pivot = center) {
                drawRoundRect(
                    color = arabesqueColor,
                    topLeft = squareTopLeft,
                    size = squareSize,
                    cornerRadius = squareCorner,
                    style = arabesqueStroke
                )
            }
            drawCircle(color = arabesqueColor, radius = 105f * s, center = center, style = arabesqueStroke)
            drawCircle(color = arabesqueColor, radius = 145f * s, center = center, style = arabesqueStroke)

            // Layer 4: 60 Ticks (12 Hour Ticks + 48 Minute Ticks)
            for (i in 0 until 60) {
                val isHour = i % 5 == 0
                val rad = (i * 6.0) * PI / 180.0
                val r1 = (if (isHour) 194f else 204f) * s
                val r2 = 214f * s
                val x1 = cx + (r1 * sin(rad)).toFloat()
                val y1 = cy - (r1 * cos(rad)).toFloat()
                val x2 = cx + (r2 * sin(rad)).toFloat()
                val y2 = cy - (r2 * cos(rad)).toFloat()
                drawLine(
                    color = if (isHour) hourTickColor else minuteTickColor,
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = (if (isHour) 4.5f else 1.8f) * s,
                    cap = StrokeCap.Round
                )
            }

            // Layer 5: Numbers (1 - 12)
            numberPaint.textSize = 36f * s
            val fm = numberPaint.fontMetrics
            val baselineShift = -(fm.ascent + fm.descent) / 2f
            for (n in 1..12) {
                val angleDeg = (n % 12) * 30.0
                val rad = angleDeg * PI / 180.0
                val r = 166f * s
                val x = cx + (r * sin(rad)).toFloat()
                val y = cy - (r * cos(rad)).toFloat()
                drawContext.canvas.nativeCanvas.drawText(
                    n.toString(),
                    x,
                    y + baselineShift,
                    numberPaint
                )
            }

            // Layer 6: Mosque Dome Emblem in Upper Dial (centered at 250, 142, scale 0.9)
            val domeCx = cx
            val domeCy = cy + (142f - 250f) * s
            val ds = 0.9f * s
            val domePath = Path().apply {
                moveTo(domeCx, domeCy - 24f * ds)
                cubicTo(
                    domeCx - 9f * ds, domeCy - 17f * ds,
                    domeCx - 15f * ds, domeCy - 6f * ds,
                    domeCx - 15f * ds, domeCy + 7f * ds
                )
                lineTo(domeCx + 15f * ds, domeCy + 7f * ds)
                cubicTo(
                    domeCx + 15f * ds, domeCy - 6f * ds,
                    domeCx + 9f * ds, domeCy - 17f * ds,
                    domeCx, domeCy - 24f * ds
                )
                close()
            }
            drawPath(path = domePath, color = domeColor)
            drawCircle(
                color = domeFinialColor,
                radius = 3f * ds,
                center = Offset(domeCx, domeCy - 28f * ds)
            )
        }

        // Moving Hands Layer (only this lightweight Canvas redraws on 1Hz ticks)
        Canvas(
            modifier = Modifier
                .fillMaxHeight(if (isSmall) 0.94f else 0.95f)
                .aspectRatio(1f)
        ) {
            val s = size.minDimension / 500f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val center = Offset(cx, cy)

            fun pt(x: Float, y: Float): Offset = Offset(cx + (x - 250f) * s, cy + (y - 250f) * s)

            // Layer 7: Hour Hand (Theme Sword)
            rotate(degrees = hourDeg, pivot = center) {
                val hourBase = Path().apply {
                    val p0 = pt(243f, 265f)
                    val p1 = pt(257f, 265f)
                    val p2 = pt(254f, 130f)
                    val p3 = pt(250f, 110f)
                    val p4 = pt(246f, 130f)
                    moveTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                    lineTo(p4.x, p4.y)
                    close()
                }
                drawPath(hourBase, color = hourHandBase)

                val hourFacet = Path().apply {
                    val p0 = pt(250f, 260f)
                    val p1 = pt(254f, 260f)
                    val p2 = pt(252f, 135f)
                    val p3 = pt(250f, 115f)
                    moveTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                    close()
                }
                drawPath(hourFacet, color = hourHandFacet)
            }

            // Layer 8: Minute Hand (Long Theme Sword)
            rotate(degrees = minuteDeg, pivot = center) {
                val minBase = Path().apply {
                    val p0 = pt(244f, 275f)
                    val p1 = pt(256f, 275f)
                    val p2 = pt(253f, 65f)
                    val p3 = pt(250f, 45f)
                    val p4 = pt(247f, 65f)
                    moveTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                    lineTo(p4.x, p4.y)
                    close()
                }
                drawPath(minBase, color = minuteHandBase)

                val minFacet = Path().apply {
                    val p0 = pt(250f, 270f)
                    val p1 = pt(253f, 270f)
                    val p2 = pt(252f, 70f)
                    val p3 = pt(250f, 50f)
                    moveTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                    close()
                }
                drawPath(minFacet, color = minuteHandFacet)
            }

            // Layer 9: Second Hand (Contrasting Needle harmonized with theme)
            rotate(degrees = secondDeg, pivot = center) {
                drawCircle(color = secondHandColor, radius = 7f * s, center = pt(250f, 285f))
                drawLine(
                    color = secondHandColor,
                    start = pt(250f, 295f),
                    end = pt(250f, 35f),
                    strokeWidth = 3f * s,
                    cap = StrokeCap.Round
                )
                val arrowTip = Path().apply {
                    val p0 = pt(246f, 45f)
                    val p1 = pt(254f, 45f)
                    val p2 = pt(250f, 25f)
                    moveTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    close()
                }
                drawPath(arrowTip, color = secondHandColor)
            }

            // Layer 10: Center Hub Nut
            drawCircle(color = hourHandBase, radius = 14f * s, center = center)
            drawCircle(
                color = domeFinialColor,
                radius = 14f * s,
                center = center,
                style = Stroke(width = 2f * s)
            )
            drawCircle(color = secondHandColor, radius = 7f * s, center = center)
        }
    }
}
