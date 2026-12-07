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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.algaffar.jwstv.ui.theme.LocalPerformanceMode

private val GravityEaseIn = CubicBezierEasing(0.55f, 0.055f, 0.675f, 0.19f)
private val MechanicalEaseOut = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)

/**
 * Single 3D Mechanical Split-Flap (Flip-Flop / Plif-Plof) digit card (`1.3x` scaled for 1920x1080 TV: `340 x 445 dp`).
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
    val cardHeight = 445.dp
    val halfHeight = 222.5.dp
    val outerShape = RoundedCornerShape(40.dp)
    val innerShape = RoundedCornerShape(37.dp)

    val borderColor = if (isWarning) {
        Color(0xFFEF4444).copy(alpha = 0.72f)
    } else {
        Color.White.copy(alpha = 0.16f)
    }

    val digitColor = if (isWarning) Color(0xFFFEF2F2) else Color.White
    val activeGlow = if (isWarning) Color(0xFFEF4444).copy(alpha = 0.55f) else glowColor

    val topFlapBrush = remember {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF1E293B), Color(0xFF131C2E), Color(0xFF0D1424))
        )
    }
    val bottomFlapBrush = remember {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF090E1A), Color(0xFF11192B), Color(0xFF172236))
        )
    }

    @Composable
    fun DigitFace(char: Char, isTopHalf: Boolean) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .graphicsLayer {
                    translationY = if (isTopHalf) 0f else -halfHeight.toPx()
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = char.toString(),
                color = digitColor,
                fontSize = 312.sp,
                lineHeight = 312.sp,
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
                fontSize = 312.sp,
                lineHeight = 312.sp,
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

    Box(
        modifier = modifier
            .size(width = cardWidth, height = cardHeight)
            .clip(outerShape)
            .background(Color(0xFF0A0F1C))
            .border(2.5.dp, borderColor, outerShape)
            .padding(2.dp)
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
            val hingeBrush = remember(isWarning) {
                if (isWarning) {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF87171), Color(0xFF991B1B), Color(0xFF0F172A))
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF94A3B8), Color(0xFF334155), Color(0xFF0F172A))
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 6.dp)
                    .size(width = 12.dp, height = 40.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(hingeBrush)
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(4.dp))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp)
                    .size(width = 12.dp, height = 40.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(hingeBrush)
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(4.dp))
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

    val dotColor = if (isWarning) Color(0xFFF87171) else Color.White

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
