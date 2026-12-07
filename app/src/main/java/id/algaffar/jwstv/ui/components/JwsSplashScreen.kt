package id.algaffar.jwstv.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import id.algaffar.jwstv.BuildConfig
import id.algaffar.jwstv.R
import id.algaffar.jwstv.ui.theme.LocalPerformanceMode
import kotlinx.coroutines.delay

const val DEFAULT_SPLASH_DURATION_MS: Long = 10_000L
const val SPLASH_EXIT_ANIMATION_MS: Int = 800
const val SPLASH_PERMANENT_CREDIT: String = "by @roesch-alGaffar"

/**
 * Luxury Islamic Splash Screen (`1920 x 1080 dp` canvas) mirroring `SplashScreen.tsx`:
 * - Default duration: 10 seconds (`10_000 ms`)
 * - Top-Center: Bismillah calligraphy
 * - Center: Royal Islamic Medallion + alGaffar Logo + Gold Title + Tagline
 * - Bottom-Center: Permanent hardcoded credit `"by @roesch-alGaffar"` proportionally sized
 */
@Composable
fun JwsSplashScreen(
    onFinish: () -> Unit,
    onStartExit: () -> Unit = {},
    durationMs: Long = DEFAULT_SPLASH_DURATION_MS,
    appVersion: String = BuildConfig.VERSION_NAME,
    modifier: Modifier = Modifier
) {
    var isVisible by remember { mutableStateOf(true) }
    val currentOnFinish by rememberUpdatedState(onFinish)
    val currentOnStartExit by rememberUpdatedState(onStartExit)
    val isPerformanceMode = LocalPerformanceMode.current
    val context = LocalContext.current

    LaunchedEffect(durationMs) {
        delay(durationMs.coerceAtLeast(500L))
        currentOnStartExit()
        isVisible = false
        delay(SPLASH_EXIT_ANIMATION_MS.toLong())
        currentOnFinish()
    }

    val logoRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.algaffar_logo)
            .size(384)
            .crossfade(false)
            .build()
    }

    val rotationDeg: Float = if (isPerformanceMode) {
        0f
    } else {
        val infinite = rememberInfiniteTransition(label = "SplashOctagramRotation")
        val deg by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 36_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "SplashDeg"
        )
        deg
    }

    AnimatedVisibility(
        visible = isVisible,
        exit = fadeOut(tween(SPLASH_EXIT_ANIMATION_MS)) +
            scaleOut(targetScale = 1.03f, animationSpec = tween(SPLASH_EXIT_ANIMATION_MS))
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF030807))
                .padding(horizontal = 48.dp, vertical = 44.dp)
        ) {
            // 1. Ambient Deep Emerald, Obsidian & Warm Gold Radial Backdrop
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0A211C),
                            Color(0xFF051411),
                            Color(0xFF020706),
                            Color(0xFF010403)
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.42f),
                        radius = size.width * 0.68f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFD97706).copy(alpha = 0.16f),
                            Color(0xFF10B981).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.48f),
                        radius = size.height * 0.48f
                    ),
                    radius = size.height * 0.48f,
                    center = Offset(size.width * 0.5f, size.height * 0.48f)
                )
            }

            // 2. Top-Center: Bismillah Calligraphy
            Text(
                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                color = Color(0xFFFDE68A),
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
            )

            // 3. Centerpiece: Royal Islamic Medallion + Title + Tagline
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(248.dp)
                ) {
                    // Rotating 8-point geometric star frames
                    Box(
                        modifier = Modifier
                            .size(226.dp)
                            .graphicsLayer { rotationZ = rotationDeg }
                            .border(1.5.dp, Color(0xFFFBBF24).copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                    )
                    Box(
                        modifier = Modifier
                            .size(226.dp)
                            .graphicsLayer { rotationZ = 45f - rotationDeg * 0.8f }
                            .border(1.5.dp, Color(0xFF34D399).copy(alpha = 0.20f), RoundedCornerShape(28.dp))
                    )

                    // Outer Gold Ring
                    Box(
                        modifier = Modifier
                            .size(204.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFE5C07B).copy(alpha = 0.42f),
                                        Color(0xFF132C25).copy(alpha = 0.85f),
                                        Color(0xFF996515).copy(alpha = 0.42f)
                                    )
                                )
                            )
                            .border(2.dp, Color(0xFFFCD34D).copy(alpha = 0.38f), CircleShape)
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF061814), Color(0xFF030C0A), Color(0xFF010605))
                                    )
                                )
                                .border(1.5.dp, Color(0xFFFBBF24).copy(alpha = 0.22f), CircleShape)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = logoRequest,
                                contentDescription = "alGaffar Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "alGaffar",
                    style = TextStyle(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFF6D6),
                                Color(0xFFF3DF9B),
                                Color(0xFFB89547)
                            )
                        ),
                        fontSize = 84.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 14.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Gold Ornamental Filigree Divider
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(160.dp)
                            .height(1.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Color(0xFFFBBF24).copy(alpha = 0.65f), Color(0xFFFCD34D))
                                )
                            )
                    )
                    Text(
                        text = "۞",
                        color = Color(0xFFFCD34D),
                        fontSize = 18.sp
                    )
                    Box(
                        modifier = Modifier
                            .width(160.dp)
                            .height(1.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFFCD34D), Color(0xFFFBBF24).copy(alpha = 0.65f), Color.Transparent)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "SISTEM INFORMASI & JADWAL WAKTU SHOLAT",
                    color = Color(0xFFA7F3D0).copy(alpha = 0.90f),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 6.sp,
                    textAlign = TextAlign.Center
                )

                val formattedVersion = "v${appVersion.trim().removePrefix("v").removePrefix("V")}"
                if (formattedVersion.length > 1) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = formattedVersion,
                        color = Color(0xFFA7F3D0).copy(alpha = 0.78f),
                        fontSize = 45.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 4.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 4. Bottom-Center Permanent Hardcoded Credit: "by @roesch-alGaffar"
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color(0xFFFCD34D).copy(alpha = 0.42f))
                            )
                        )
                )
                Text(
                    text = SPLASH_PERMANENT_CREDIT,
                    color = Color(0xFFFDE68A).copy(alpha = 0.78f),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.2.sp,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFFCD34D).copy(alpha = 0.42f), Color.Transparent)
                            )
                        )
                )
            }
        }
    }
}
