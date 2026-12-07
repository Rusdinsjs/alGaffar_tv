package id.algaffar.jwstv.ui.components.hud

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.algaffar.jwstv.ui.theme.LocalJwsTheme
import java.util.Locale
import kotlin.math.abs

/**
 * Formats seconds into standard `MM:SS` string.
 */
fun formatCountdownMMSS(seconds: Long): String {
    val total = abs(seconds)
    val mins = total / 60L
    val secs = total % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

/**
 * Canonical reusable Countdown Card (`StateCountdownCard.tsx` parity) shared across ALL fullscreen states
 * (`Adzan`, `Do'a Setelah Adzan`, `Pelaksanaan Sholat`, `Khutbah`, `Waktu Jum'at`, `Tarawih`,
 * `Idul Fitri`, `Idul Adha`, `Info Qurban`, etc.).
 *
 * Guarantees 100% identical size, proportions, high-contrast themed surface,
 * and active JWS theme (`LocalJwsTheme.current`) across every state without code duplication.
 */
@Composable
fun StateCountdownCard(
    valueText: String,
    label: String = "SISA WAKTU",
    icon: ImageVector = Icons.Default.AccessTime,
    isMonospaceValue: Boolean = true,
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    val resolvedLabel = label.trim().ifBlank { "SISA WAKTU" }.uppercase()
    val shape = RoundedCornerShape(26.dp)
    val cardBgBrush = Brush.linearGradient(
        colors = listOf(
            lerp(palette.bgSecondary, palette.accent, 0.26f).copy(alpha = 0.92f),
            lerp(palette.bgPrimary, palette.accent, 0.16f).copy(alpha = 0.92f)
        )
    )

    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 280.dp)
            .clip(shape)
            .background(cardBgBrush)
            .border(2.dp, palette.accent.copy(alpha = 0.55f), shape)
            .padding(horizontal = 28.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(palette.accent.copy(alpha = 0.16f))
                .border(1.dp, palette.accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(34.dp)
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = resolvedLabel,
                color = palette.textSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
            )
            Text(
                text = valueText,
                color = palette.textPrimary,
                fontSize = 48.sp,
                lineHeight = 50.sp,
                fontFamily = if (isMonospaceValue) FontFamily.Monospace else FontFamily.SansSerif,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(
                    fontFeatureSettings = "tnum",
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
        }
    }
}

/**
 * Overload accepting raw `countdownSeconds` directly.
 */
@Composable
fun StateCountdownCard(
    countdownSeconds: Long,
    label: String = "SISA WAKTU",
    icon: ImageVector = Icons.Default.AccessTime,
    modifier: Modifier = Modifier
) {
    StateCountdownCard(
        valueText = formatCountdownMMSS(countdownSeconds.coerceAtLeast(0L)),
        label = label,
        icon = icon,
        isMonospaceValue = true,
        modifier = modifier
    )
}

/**
 * Shared bottom row for Event Slideshow Fullscreens (`WaktuJumat`, `Tarawih`, `HolidayAndQurban`):
 * Left = canonical [StateCountdownCard], Right = italic quoted reminder text.
 */
@Composable
fun EventFooterCountdownBar(
    label: String,
    valueText: String,
    icon: ImageVector = Icons.Default.AccessTime,
    isMonospaceValue: Boolean = true,
    reminderText: String = "",
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    val cleanReminder = reminderText.trim()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(28.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StateCountdownCard(
            valueText = valueText,
            label = label,
            icon = icon,
            isMonospaceValue = isMonospaceValue
        )

        if (cleanReminder.isNotEmpty()) {
            Text(
                text = "“$cleanReminder”",
                color = palette.textSecondary,
                fontSize = 40.sp,
                lineHeight = 48.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
