package id.algaffar.jwstv.ui.components.hud

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.algaffar.jwstv.ui.theme.LocalJwsTheme
import id.algaffar.jwstv.ui.theme.LocalPerformanceMode
import kotlin.math.roundToInt

private val GravityEaseIn = CubicBezierEasing(0.55f, 0.055f, 0.675f, 0.19f)
private val MechanicalEaseOut = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)

internal data class FlipFacePlacement(
    val fullHeightPx: Int,
    val visibleHeightPx: Int,
    val yOffsetPx: Int
)

/**
 * Computes full-height measurement and vertical offset for a split-flap half face so that:
 * - The full digit container is always measured at `2 * halfHeightPx` (ignoring the parent's half-height clamp)
 * - The reported layout height matches `halfHeightPx` (preventing Compose parent auto-centering)
 * - Top half places full face at `y = 0` (`[0, halfHeightPx)`) and bottom half at `y = -halfHeightPx` (`[halfHeightPx, 2 * halfHeightPx)`).
 */
internal fun computeFlipFacePlacement(
    halfHeightPx: Int,
    isTopHalf: Boolean
): FlipFacePlacement {
    val safeHalf = halfHeightPx.coerceAtLeast(1)
    return FlipFacePlacement(
        fullHeightPx = safeHalf * 2,
        visibleHeightPx = safeHalf,
        yOffsetPx = if (isTopHalf) 0 else -safeHalf
    )
}

/**
 * Single 3D Mechanical Split-Flap (Flip-Flop / Plif-Plof) digit card (`1.3x` scaled for 1920x1080 TV: `340 x 444 dp`).
 * - Only animates when [digit] actually changes.
 * - Automatically skips 3D flap animation when `LocalPerformanceMode.current` is enabled for Mali-450 stability.
 */
@Composable
fun FlipDigitCard(
    digit: Char,
    isWarning: Boolean = false,
    glowColor: Color = Color.White.copy(alpha = 0.25f),
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    val isPerformanceMode = LocalPerformanceMode.current

    var displayedCurrent by remember { mutableStateOf(digit) }
    var displayedPrev by remember { mutableStateOf(digit) }
    var isFlipping by remember { mutableStateOf(false) }
    val flipProgress = remember { Animatable(1f) }

    LaunchedEffect(digit, isPerformanceMode) {
        if (digit == displayedCurrent) return@LaunchedEffect
        if (isPerformanceMode) {
            displayedPrev = digit
            displayedCurrent = digit
            isFlipping = false
            flipProgress.snapTo(1f)
            return@LaunchedEffect
        }

        displayedPrev = displayedCurrent
        displayedCurrent = digit
        isFlipping = true
        flipProgress.snapTo(0f)
        flipProgress.animateTo(
            targetValue = 0.5f,
            animationSpec = tween(durationMillis = 250, easing = GravityEaseIn)
        )
        flipProgress.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 270, easing = MechanicalEaseOut)
        )
        displayedPrev = digit
        isFlipping = false
    }

    val cardWidth = 340.dp
    val cardPadding = 2.dp
    val cardHeight = 444.dp
    val innerHeight = cardHeight - (cardPadding * 2) // 440.dp exact
    val halfHeight = innerHeight / 2                 // 220.dp exact (0px seam mismatch)
    val outerShape = RoundedCornerShape(40.dp)
    val innerShape = RoundedCornerShape(37.dp)

    val borderColor = if (isWarning) {
        Color(0xFFEF4444).copy(alpha = 0.72f)
    } else {
        palette.accent.copy(alpha = 0.45f)
    }

    val digitColor = if (isWarning) Color(0xFFFEF2F2) else palette.textPrimary
    val activeGlow = if (isWarning) Color(0xFFEF4444).copy(alpha = 0.55f) else palette.accent.copy(alpha = 0.45f)

    val topFlapBrush = remember(palette.bgSecondary, palette.bgPrimary, palette.accent) {
        Brush.verticalGradient(
            colors = listOf(
                lerp(palette.bgSecondary, palette.accent, 0.22f),
                lerp(palette.bgPrimary, palette.accent, 0.12f)
            )
        )
    }
    val bottomFlapBrush = remember(palette.bgPrimary, palette.bgSecondary, palette.accent) {
        Brush.verticalGradient(
            colors = listOf(
                lerp(palette.bgPrimary, palette.accent, 0.12f),
                lerp(palette.bgSecondary, palette.accent, 0.22f)
            )
        )
    }

    @Composable
    fun DigitFace(char: Char, isTopHalf: Boolean) {
        val digitFontSize = 312.sp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layout { measurable, constraints ->
                    val placement = computeFlipFacePlacement(
                        halfHeightPx = constraints.maxHeight,
                        isTopHalf = isTopHalf
                    )
                    val fullConstraints = constraints.copy(
                        minHeight = placement.fullHeightPx,
                        maxHeight = placement.fullHeightPx
                    )
                    val placeable = measurable.measure(fullConstraints)
                    layout(placeable.width, placement.visibleHeightPx) {
                        placeable.placeRelative(0, placement.yOffsetPx)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Trim empty font-metric padding above cap-height and below baseline so digits sit
            // dead-center across the mechanical horizontal split line (50% top / 50% bottom).
            Box(
                modifier = Modifier.layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val baseline = placeable[FirstBaseline]
                    if (baseline == AlignmentLine.Unspecified) {
                        layout(placeable.width, placeable.height) {
                            placeable.placeRelative(0, 0)
                        }
                    } else {
                        val fontSizePx = digitFontSize.toPx()
                        val visualTop = (baseline - fontSizePx * 0.73f).roundToInt().coerceAtLeast(0)
                        val visualBottom = (baseline + fontSizePx * 0.02f).roundToInt().coerceAtMost(placeable.height)
                        val tightHeight = (visualBottom - visualTop).coerceAtLeast(1)
                        layout(placeable.width, tightHeight) {
                            placeable.placeRelative(0, -visualTop)
                        }
                    }
                }
            ) {
                Text(
                    text = char.toString(),
                    color = digitColor,
                    fontSize = digitFontSize,
                    lineHeight = digitFontSize,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    softWrap = false,
                    style = TextStyle(
                        fontFeatureSettings = "tnum",
                        drawStyle = Stroke(
                            width = 8f,
                            join = StrokeJoin.Round
                        ),
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                )
                Text(
                    text = char.toString(),
                    color = digitColor,
                    fontSize = digitFontSize,
                    lineHeight = digitFontSize,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    softWrap = false,
                    style = TextStyle(
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                        shadow = if (isPerformanceMode) null else Shadow(
                            color = activeGlow,
                            offset = Offset(0f, 4f),
                            blurRadius = 26f
                        )
                    )
                )
            }
        }
    }

    Box(
        modifier = modifier
            .size(width = cardWidth, height = cardHeight)
            .clip(outerShape)
            .background(palette.bgPrimary)
            .border(2.5.dp, borderColor, outerShape)
            .padding(cardPadding)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(innerShape)
        ) {
            // 1. Static Top Half (shows NEW digit underneath falling top flap)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(halfHeight)
                    .clipToBounds()
                    .background(topFlapBrush)
            ) {
                DigitFace(char = displayedCurrent, isTopHalf = true)
            }

            // 2. Static Bottom Half (holds OLD digit while flip is in progress)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(halfHeight)
                    .clipToBounds()
                    .background(bottomFlapBrush)
            ) {
                DigitFace(
                    char = if (isFlipping && flipProgress.value < 0.99f) displayedPrev else displayedCurrent,
                    isTopHalf = false
                )
            }

            val p = flipProgress.value

            // 3. Animated Top Flap (0.0 -> 0.5: rotates 0 deg -> -90 deg around bottom edge)
            if (isFlipping && p < 0.5f) {
                val localT = (p / 0.5f).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(halfHeight)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.5f, 1.0f)
                            rotationX = -90f * localT
                            cameraDistance = 18f * density
                            clip = true
                        }
                        .clipToBounds()
                        .background(topFlapBrush)
                ) {
                    DigitFace(char = displayedPrev, isTopHalf = true)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f * localT))
                    )
                }
            }

            // 4. Animated Bottom Flap (0.5 -> 1.0: rotates +90 deg -> 0 deg around top edge)
            if (isFlipping && p >= 0.5f) {
                val localT = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(halfHeight)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.5f, 0.0f)
                            rotationX = 90f * (1f - localT)
                            cameraDistance = 18f * density
                            clip = true
                        }
                        .clipToBounds()
                        .background(bottomFlapBrush)
                ) {
                    DigitFace(char = displayedCurrent, isTopHalf = false)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.40f * (1f - localT)))
                    )
                }
            }

            // Mechanical Center Split Slit (5.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Color.Black.copy(alpha = 0.94f))
            )

            // Left & Right Brushed Metallic Hinge Pins
            val hingeBrush = remember(isWarning, palette.accent, palette.bgSecondary, palette.bgPrimary) {
                if (isWarning) {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF87171), Color(0xFF991B1B), Color(0xFF0F172A))
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(palette.accent.copy(alpha = 0.65f), palette.bgSecondary, palette.bgPrimary)
                    )
                }
            }
            val hingeBorderColor = if (isWarning) {
                Color.White.copy(alpha = 0.22f)
            } else {
                palette.accent.copy(alpha = 0.35f)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 6.dp)
                    .size(width = 12.dp, height = 40.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(hingeBrush)
                    .border(1.dp, hingeBorderColor, RoundedCornerShape(4.dp))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp)
                    .size(width = 12.dp, height = 40.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(hingeBrush)
                    .border(1.dp, hingeBorderColor, RoundedCornerShape(4.dp))
            )
        }
    }
}

/**
 * 4-digit `MM : SS` (or 6-digit `HH : MM : SS` when [hoursText] is provided) 3D Mechanical Split-Flap
 * (`FlipCountdown.tsx` parity) for `IqomahFullscreen`:
 * - Scaled `1.3x` for maximum mosque legibility
 * - No `"MENIT"` / `"DETIK"` labels (clean vertically centered pulsing colon dots)
 * - Crimson warning highlight when [isWarning] is active (`<= 120s`)
 */
@Composable
fun FlipCountdown(
    minutesText: String,
    secondsText: String,
    isWarning: Boolean = false,
    glowColor: Color = Color.White.copy(alpha = 0.25f),
    modifier: Modifier = Modifier,
    hoursText: String? = null
) {
    val palette = LocalJwsTheme.current
    val isPerformanceMode = LocalPerformanceMode.current
    val hours = hoursText?.padStart(2, '0')?.takeLast(2)
    val mins = minutesText.padStart(2, '0').takeLast(2)
    val secs = secondsText.padStart(2, '0').takeLast(2)

    val colonAlpha: Float = if (isPerformanceMode) {
        0.92f
    } else {
        val infinite = rememberInfiniteTransition(label = "FlipColonPulse")
        val a by infinite.animateFloat(
            initialValue = 0.96f,
            targetValue = if (isWarning) 0.25f else 0.52f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isWarning) 450 else 800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ColonAlpha"
        )
        a
    }

    val dotColor = if (isWarning) Color(0xFFF87171) else palette.accent

    @Composable
    fun ColonDots() {
        Column(
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .graphicsLayer { alpha = colonAlpha },
            verticalArrangement = Arrangement.spacedBy(52.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        // Optional Hours Pair
        if (hours != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                FlipDigitCard(digit = hours[0], isWarning = isWarning, glowColor = glowColor)
                FlipDigitCard(digit = hours[1], isWarning = isWarning, glowColor = glowColor)
            }
            ColonDots()
        }

        // Minutes Pair
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            FlipDigitCard(digit = mins[0], isWarning = isWarning, glowColor = glowColor)
            FlipDigitCard(digit = mins[1], isWarning = isWarning, glowColor = glowColor)
        }

        ColonDots()

        // Seconds Pair
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            FlipDigitCard(digit = secs[0], isWarning = isWarning, glowColor = glowColor)
            FlipDigitCard(digit = secs[1], isWarning = isWarning, glowColor = glowColor)
        }
    }
}
