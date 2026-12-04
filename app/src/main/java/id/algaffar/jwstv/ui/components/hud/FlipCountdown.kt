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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.algaffar.jwstv.ui.theme.LocalPerformanceMode

private val RollEaseNatural = CubicBezierEasing(0.32f, 0.0f, 0.15f, 1.0f)

/**
 * Single Rolling Drum (Bottom-to-Top) digit card (`340 x 445 dp` for 1920x1080 TV).
 * - Rolls upward from bottom to top (`+cardHeight -> 0` for new digit, `0 -> -cardHeight` for old digit) when [digit] changes.
 * - Automatically skips animation when `LocalPerformanceMode.current` is enabled for Mali-450 stability.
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
    var isRolling by remember { mutableStateOf(false) }
    val rollProgress = remember { Animatable(1f) }

    LaunchedEffect(digit) {
        if (digit == displayedCurrent) return@LaunchedEffect

        displayedPrev = displayedCurrent
        displayedCurrent = digit
        isRolling = true
        rollProgress.snapTo(0f)
        rollProgress.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 480, easing = RollEaseNatural)
        )
        displayedPrev = digit
        isRolling = false
    }

    val cardWidth = 340.dp
    val cardHeight = 445.dp
    val outerShape = RoundedCornerShape(40.dp)
    val innerShape = RoundedCornerShape(37.dp)

    val borderColor = if (isWarning) {
        Color(0xFFEF4444).copy(alpha = 0.72f)
    } else {
        Color.White.copy(alpha = 0.16f)
    }

    val digitColor = if (isWarning) Color(0xFFFEF2F2) else Color.White
    val activeGlow = if (isWarning) Color(0xFFEF4444).copy(alpha = 0.55f) else glowColor

    val cardBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1E293B),
                Color(0xFF131C2E),
                Color(0xFF0D1424),
                Color(0xFF11192B),
                Color(0xFF172236)
            )
        )
    }

    val drumShadeBrush = remember {
        Brush.verticalGradient(
            0.0f to Color.Black.copy(alpha = 0.55f),
            0.18f to Color.Transparent,
            0.82f to Color.Transparent,
            1.0f to Color.Black.copy(alpha = 0.55f)
        )
    }

    @Composable
    fun DigitFace(char: Char, modifier: Modifier = Modifier) {
        Box(
            modifier = modifier.fillMaxSize(),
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
                .clipToBounds()
                .background(cardBrush)
        ) {
            if (isRolling) {
                // Outgoing old digit rolls upward & curves away toward top of drum
                DigitFace(
                    char = displayedPrev,
                    modifier = Modifier.graphicsLayer {
                        val p = rollProgress.value
                        val travel = size.height * 0.74f
                        translationY = -travel * p
                        scaleX = 1f - (0.08f * p)
                        scaleY = 1f - (0.16f * p)
                        alpha = (1f - (p * 0.85f)).coerceIn(0f, 1f)
                    }
                )
                // Incoming new digit rolls upward from bottom into center of drum
                DigitFace(
                    char = displayedCurrent,
                    modifier = Modifier.graphicsLayer {
                        val p = rollProgress.value
                        val travel = size.height * 0.74f
                        translationY = travel * (1f - p)
                        scaleX = 0.92f + (0.08f * p)
                        scaleY = 0.84f + (0.16f * p)
                        alpha = (0.15f + (p * 0.85f)).coerceIn(0f, 1f)
                    }
                )
            } else {
                DigitFace(char = displayedCurrent)
            }

            // Cylindrical drum top/bottom shading overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(drumShadeBrush)
            )

            // Subtle horizontal center hairline
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color.Black.copy(alpha = 0.35f))
            )
        }
    }
}

/**
 * 4-digit `MM : SS` (or 6-digit `HH : MM : SS` when [hoursText] is provided) Bottom-to-Top Rolling Drum countdown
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
