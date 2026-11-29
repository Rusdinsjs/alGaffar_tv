package id.algaffar.jwstv.ui.screens.standby

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.algaffar.jwstv.data.auth.AuthManager
import id.algaffar.jwstv.data.auth.UserRole
import id.algaffar.jwstv.domain.model.AppState
import id.algaffar.jwstv.domain.model.LayoutPosition
import id.algaffar.jwstv.domain.model.UserAccount
import id.algaffar.jwstv.runtime.StatusBannerEvent
import id.algaffar.jwstv.runtime.StatusBannerKind
import id.algaffar.jwstv.ui.JwsRuntimeSnapshot
import id.algaffar.jwstv.ui.settings.PinLoginGuardScreen
import id.algaffar.jwstv.ui.theme.LocalJwsTheme
import id.algaffar.jwstv.ui.theme.ThemeEngine
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private enum class QuickAccessSubOverlay {
    NONE,
    REMOTE_QR,
    RELAY_CONTROL
}

private data class QuickShortcutSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val isActive: Boolean = false,
    val badgeText: String? = null,
    val isLocked: Boolean = false,
    val onClick: () -> Unit
)

/**
 * Full-screen 1080p Quick Access Hub gated by [PinLoginGuardScreen].
 * Displays a uniform 4x3 grid (12 cards) of equal-sized shortcut cards with icons,
 * full TV D-Pad (▲▼◀▶/OK/Back) + Touch support, and in-place sub-overlays
 * for Remote Pairing QR and 8-channel Manual Relay Control.
 */
@Composable
fun QuickAccessHostScreen(
    snapshot: JwsRuntimeSnapshot,
    authenticatedUser: UserAccount?,
    statusBanner: StatusBannerEvent,
    relayPinStates: Map<Int, Boolean>,
    onAuthenticated: (UserAccount) -> Unit,
    onLogout: () -> Unit,
    onUpgradeUserPinHash: (userId: String, rawPin: String) -> Unit,
    onResetSuperadminPin: (newPin: String) -> Unit,
    onStopAllToStandby: () -> Unit,
    onToggleQuickState: (AppState, Long) -> Unit,
    onToggleDirectLive: (String) -> Unit,
    onToggleCustomAudio: () -> Unit,
    onToggleMuteAudio: () -> Unit,
    onToggleManualRelay: (pin: Int, turnOn: Boolean) -> Unit,
    onOpenDebugModal: () -> Unit,
    onOpenSettingsWithUser: (UserAccount) -> Unit,
    onPostStatusMessage: (String, StatusBannerKind) -> Unit,
    onDismiss: () -> Unit
) {
    val currentUser = authenticatedUser
    if (currentUser == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.86f))
        ) {
            PinLoginGuardScreen(
                users = snapshot.settings.users,
                deviceCode = snapshot.deviceCode,
                onAuthenticated = onAuthenticated,
                onUpgradePinHash = onUpgradeUserPinHash,
                onResetSuperadminPin = onResetSuperadminPin,
                onCancel = onDismiss
            )
        }
        return
    }

    QuickAccessShortcutGridScreen(
        snapshot = snapshot,
        currentUser = currentUser,
        statusBanner = statusBanner,
        relayPinStates = relayPinStates,
        onLogout = onLogout,
        onStopAllToStandby = onStopAllToStandby,
        onToggleQuickState = onToggleQuickState,
        onToggleDirectLive = onToggleDirectLive,
        onToggleCustomAudio = onToggleCustomAudio,
        onToggleMuteAudio = onToggleMuteAudio,
        onToggleManualRelay = onToggleManualRelay,
        onOpenDebugModal = onOpenDebugModal,
        onOpenSettingsWithUser = { onOpenSettingsWithUser(currentUser) },
        onPostStatusMessage = onPostStatusMessage,
        onDismiss = onDismiss
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun QuickAccessShortcutGridScreen(
    snapshot: JwsRuntimeSnapshot,
    currentUser: UserAccount,
    statusBanner: StatusBannerEvent,
    relayPinStates: Map<Int, Boolean>,
    onLogout: () -> Unit,
    onStopAllToStandby: () -> Unit,
    onToggleQuickState: (AppState, Long) -> Unit,
    onToggleDirectLive: (String) -> Unit,
    onToggleCustomAudio: () -> Unit,
    onToggleMuteAudio: () -> Unit,
    onToggleManualRelay: (pin: Int, turnOn: Boolean) -> Unit,
    onOpenDebugModal: () -> Unit,
    onOpenSettingsWithUser: () -> Unit,
    onPostStatusMessage: (String, StatusBannerKind) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalJwsTheme.current
    val activeRole = remember(currentUser.role) { UserRole.fromId(currentUser.role) }
    var activeSubOverlay by remember { mutableStateOf(QuickAccessSubOverlay.NONE) }
    val firstCardFocus = remember { FocusRequester() }

    // Transient floating feedback inside Quick Access
    var showBanner by remember { mutableStateOf(false) }
    LaunchedEffect(statusBanner.seq, statusBanner.message) {
        if (statusBanner.message.isNotBlank()) {
            showBanner = true
            delay(3200L)
            showBanner = false
        } else {
            showBanner = false
        }
    }

    LaunchedEffect(activeSubOverlay) {
        if (activeSubOverlay == QuickAccessSubOverlay.NONE) {
            delay(40L)
            runCatching { firstCardFocus.requestFocus() }
        }
    }

    BackHandler(enabled = activeSubOverlay != QuickAccessSubOverlay.NONE) {
        activeSubOverlay = QuickAccessSubOverlay.NONE
    }

    val settings = snapshot.settings
    val tick = snapshot.tickResult
    val activeState = tick.state
    val isOverride = tick.isManualOverride || settings.customAudio.isPlayingLive || settings.live.directLiveEnabled
    val isMuted = settings.globalVolume <= 0.001f
    val volumePct = (settings.globalVolume * 100f).roundToInt().coerceIn(0, 100)

    val isLiveMakkah = activeState == AppState.LIVE && settings.live.source.equals("makkah", ignoreCase = true)
    val isLiveMadinah = activeState == AppState.LIVE && settings.live.source.equals("madinah", ignoreCase = true)
    val canCustomAudio = AuthManager.canAccessTab(activeRole, "customAudio")
    val canSwitches = AuthManager.canAccessTab(activeRole, "switches")
    val canNetwork = AuthManager.canAccessTab(activeRole, "network")
    val canDebug = AuthManager.canAccessTab(activeRole, "logsDevice")

    val currentThemeName = remember(settings.themeSettings, snapshot.now.hour) {
        ThemeEngine.resolveActivePalette(settings.themeSettings, snapshot.now).name
    }
    val currentLayoutLabel = remember(settings.layoutSettings.position, settings.layoutSettings.autoRotateLayout) {
        if (settings.layoutSettings.autoRotateLayout) {
            "Otomatis (4 Jam)"
        } else {
            when (settings.layoutSettings.position) {
                LayoutPosition.HORIZONTAL -> "Horizontal"
                LayoutPosition.VERTICAL_LEFT -> "Vertikal Kiri"
                LayoutPosition.VERTICAL_RIGHT -> "Vertikal Kanan"
            }
        }
    }

    val activeRelayCount = remember(settings.switchSettings.switches, relayPinStates) {
        val enabledPins = settings.switchSettings.switches.filter { it.enabled }.map { it.pin }.toSet()
        relayPinStates.count { (pin, on) -> on && (enabledPins.isEmpty() || pin in enabledPins) }
    }

    fun notifyLocked(featureName: String) {
        onPostStatusMessage(
            "Akses '$featureName' khusus Admin / Superadmin.",
            StatusBannerKind.WARNING
        )
    }

    val shortcuts = listOf(
        // ROW 1: Operasional & Layar Cepat
        QuickShortcutSpec(
            id = "standby",
            title = "Standby Otomatis",
            subtitle = if (isOverride) "Override aktif • Ketuk reset" else "Jadwal sholat normal",
            icon = Icons.Default.Home,
            accentColor = if (isOverride) Color(0xFFF59E0B) else Color(0xFF10B981),
            isActive = activeState == AppState.STANDBY && !isOverride,
            badgeText = if (isOverride) "RESET" else null,
            onClick = {
                onStopAllToStandby()
                onDismiss()
            }
        ),
        QuickShortcutSpec(
            id = "masjid_qr",
            title = "QR Infaq Masjid",
            subtitle = if (activeState == AppState.MASJID_QR) "Sedang ditampilkan" else "Tampilkan QRIS penuh",
            icon = Icons.Default.QrCode2,
            accentColor = Color(0xFF38BDF8),
            isActive = activeState == AppState.MASJID_QR,
            badgeText = if (activeState == AppState.MASJID_QR) "AKTIF" else null,
            onClick = {
                onToggleQuickState(AppState.MASJID_QR, 300L)
                onDismiss()
            }
        ),
        QuickShortcutSpec(
            id = "online_finance",
            title = "Keuangan Online",
            subtitle = if (activeState == AppState.ONLINE_FINANCE) "Sedang ditampilkan" else "Laporan kas Google Sheets",
            icon = Icons.Default.AccountBalanceWallet,
            accentColor = Color(0xFF2DD4BF),
            isActive = activeState == AppState.ONLINE_FINANCE,
            badgeText = if (activeState == AppState.ONLINE_FINANCE) "AKTIF" else null,
            onClick = {
                onToggleQuickState(AppState.ONLINE_FINANCE, 300L)
                onDismiss()
            }
        ),
        QuickShortcutSpec(
            id = "slideshow",
            title = "Slideshow Penuh",
            subtitle = if (activeState == AppState.STANDBY_SLIDESHOW) "Sedang diputar" else "Poster & video informasi",
            icon = Icons.Default.Slideshow,
            accentColor = Color(0xFFC084FC),
            isActive = activeState == AppState.STANDBY_SLIDESHOW,
            badgeText = if (activeState == AppState.STANDBY_SLIDESHOW) "AKTIF" else null,
            onClick = {
                onToggleQuickState(AppState.STANDBY_SLIDESHOW, 600L)
                onDismiss()
            }
        ),

        // ROW 2: Live & Audio Darurat
        QuickShortcutSpec(
            id = "live_makkah",
            title = "Live Makkah",
            subtitle = if (isLiveMakkah) "Sedang siaran • Ketuk stop" else "Masjidil Haram",
            icon = Icons.Default.LiveTv,
            accentColor = Color(0xFF10B981),
            isActive = isLiveMakkah,
            badgeText = if (isLiveMakkah) "LIVE" else null,
            onClick = {
                onToggleDirectLive("makkah")
                onDismiss()
            }
        ),
        QuickShortcutSpec(
            id = "live_madinah",
            title = "Live Madinah",
            subtitle = if (isLiveMadinah) "Sedang siaran • Ketuk stop" else "Masjid Nabawi",
            icon = Icons.Default.Tv,
            accentColor = Color(0xFF34D399),
            isActive = isLiveMadinah,
            badgeText = if (isLiveMadinah) "LIVE" else null,
            onClick = {
                onToggleDirectLive("madinah")
                onDismiss()
            }
        ),
        QuickShortcutSpec(
            id = "custom_audio",
            title = "Audio Kustom",
            subtitle = when {
                !canCustomAudio -> "Khusus Admin"
                settings.customAudio.isPlayingLive -> "Diputar: ${settings.customAudio.liveAudioFile.substringAfterLast('/')}"
                settings.customAudio.liveAudioFile.isNotBlank() -> settings.customAudio.liveAudioFile.substringAfterLast('/')
                else -> "Putar murottal / kajian"
            },
            icon = Icons.Default.GraphicEq,
            accentColor = Color(0xFF818CF8),
            isActive = settings.customAudio.isPlayingLive,
            badgeText = if (settings.customAudio.isPlayingLive) "PLAYING" else null,
            isLocked = !canCustomAudio,
            onClick = {
                if (!canCustomAudio) notifyLocked("Audio Kustom") else onToggleCustomAudio()
            }
        ),
        QuickShortcutSpec(
            id = "mute_audio",
            title = if (isMuted) "Aktifkan Audio" else "Bisukan Audio",
            subtitle = if (isMuted) "Audio sedang Mute (0%)" else "Volume master $volumePct%",
            icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            accentColor = if (isMuted) Color(0xFFEF4444) else Color(0xFF38BDF8),
            isActive = isMuted,
            badgeText = if (isMuted) "MUTE" else "$volumePct%",
            onClick = onToggleMuteAudio
        ),

        // ROW 3: Perangkat, Mode Malam & Remote
        QuickShortcutSpec(
            id = "screensaver",
            title = "Screen Saver",
            subtitle = if (activeState == AppState.SCREENSAVER) "Mode malam aktif" else "Redupkan layar TV",
            icon = Icons.Default.NightsStay,
            accentColor = Color(0xFF6366F1),
            isActive = activeState == AppState.SCREENSAVER,
            badgeText = if (activeState == AppState.SCREENSAVER) "AKTIF" else null,
            onClick = {
                onToggleQuickState(AppState.SCREENSAVER, 3600L)
                onDismiss()
            }
        ),
        QuickShortcutSpec(
            id = "relay",
            title = "Saklar Relay",
            subtitle = when {
                !canSwitches -> "Khusus Admin"
                !settings.switchSettings.enabled -> "Kontrol manual 8-channel"
                activeRelayCount > 0 -> "$activeRelayCount channel sedang ON"
                else -> "Semua channel OFF"
            },
            icon = Icons.Default.PowerSettingsNew,
            accentColor = Color(0xFFFB923C),
            isActive = activeRelayCount > 0,
            badgeText = if (activeRelayCount > 0) "$activeRelayCount ON" else null,
            isLocked = !canSwitches,
            onClick = {
                if (!canSwitches) notifyLocked("Saklar Relay") else activeSubOverlay = QuickAccessSubOverlay.RELAY_CONTROL
            }
        ),
        QuickShortcutSpec(
            id = "remote_qr",
            title = "QR Remote HP",
            subtitle = if (!canNetwork) "Khusus Admin" else snapshot.remoteServerUrl.removePrefix("http://"),
            icon = Icons.Default.PhoneAndroid,
            accentColor = Color(0xFF22D3EE),
            isLocked = !canNetwork,
            onClick = {
                if (!canNetwork) notifyLocked("QR Remote HP") else activeSubOverlay = QuickAccessSubOverlay.REMOTE_QR
            }
        ),
        QuickShortcutSpec(
            id = "debug",
            title = "Simulasi & Uji",
            subtitle = if (!canDebug) "Khusus Admin" else "Uji adzan, beep & state",
            icon = Icons.Default.Terminal,
            accentColor = Color(0xFFFBBF24),
            isLocked = !canDebug,
            onClick = {
                if (!canDebug) {
                    notifyLocked("Simulasi & Uji")
                } else {
                    onDismiss()
                    onOpenDebugModal()
                }
            }
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060911).copy(alpha = 0.94f))
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 56.dp, vertical = 32.dp)
                .focusProperties { exit = { FocusRequester.Cancel } }
                .focusGroup(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ==================== TOP BAR ====================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.accent.copy(alpha = 0.2f))
                            .border(1.5.dp, palette.accent, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "AKSES CEPAT JWS",
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            StatusPillChip(
                                text = if (isOverride) "${activeState.displayLabel} (Manual)" else activeState.displayLabel,
                                bgColor = if (isOverride) Color(0xFFF59E0B).copy(alpha = 0.22f) else palette.accent.copy(alpha = 0.20f),
                                borderColor = if (isOverride) Color(0xFFF59E0B) else palette.accent,
                                textColor = if (isOverride) Color(0xFFFCD34D) else palette.accent
                            )
                            StatusPillChip(
                                text = "${currentUser.username} • ${activeRole.displayLabel}",
                                bgColor = Color(0xFF1E293B),
                                borderColor = Color(0xFF475569),
                                textColor = Color(0xFFE2E8F0)
                            )
                        }
                        Text(
                            text = snapshot.settings.brand.name.ifBlank { "MASJID AL-GAFFAR" },
                            color = Color(0xFF94A3B8),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = snapshot.now.format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                        color = palette.accent,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                    QuickHeaderActionChip(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        label = "Kunci",
                        accent = Color(0xFFF59E0B),
                        onClick = onLogout
                    )
                    QuickHeaderActionChip(
                        icon = Icons.Default.Close,
                        label = "Tutup [Back]",
                        accent = Color(0xFFEF4444),
                        onClick = onDismiss
                    )
                }
            }

            // ==================== UNIFORM 4 x 4 SHORTCUT GRID ====================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val rows = shortcuts.chunked(4)
                rows.forEachIndexed { rowIdx, rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        rowItems.forEachIndexed { colIdx, item ->
                            val isFirst = rowIdx == 0 && colIdx == 0
                            QuickShortcutCard(
                                spec = item,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .then(if (isFirst) Modifier.focusRequester(firstCardFocus) else Modifier)
                            )
                        }
                    }
                }
            }

            // ==================== FOOTER HINTS ====================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F172A).copy(alpha = 0.9f))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "D-Pad ▲▼◀▶ Pilih Shortcut  •  OK / Sentuh Jalankan  •  BACK Tutup Akses Cepat",
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Tema: $currentThemeName  •  Layout: $currentLayoutLabel",
                    color = palette.accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Floating Status Banner
        AnimatedVisibility(
            visible = showBanner && statusBanner.message.isNotBlank(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp)
        ) {
            val bannerBg = when (statusBanner.kind) {
                StatusBannerKind.SUCCESS -> Color(0xFF065F46)
                StatusBannerKind.ERROR -> Color(0xFF991B1B)
                StatusBannerKind.WARNING -> Color(0xFF92400E)
                StatusBannerKind.INFO -> Color(0xFF1E3A8A)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(bannerBg.copy(alpha = 0.96f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = statusBanner.message,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Sub-Overlays inside Quick Access
        when (activeSubOverlay) {
            QuickAccessSubOverlay.REMOTE_QR -> {
                QuickRemoteQrOverlay(
                    remoteServerUrl = snapshot.remoteServerUrl,
                    remoteQrPairingUrl = snapshot.remoteQrPairingUrl,
                    deviceCode = snapshot.deviceCode,
                    onClose = { activeSubOverlay = QuickAccessSubOverlay.NONE }
                )
            }

            QuickAccessSubOverlay.RELAY_CONTROL -> {
                QuickRelayControlOverlay(
                    snapshot = snapshot,
                    relayPinStates = relayPinStates,
                    onToggleManualRelay = onToggleManualRelay,
                    onOpenFullRelaySettings = {
                        activeSubOverlay = QuickAccessSubOverlay.NONE
                        onOpenSettingsWithUser()
                    },
                    onClose = { activeSubOverlay = QuickAccessSubOverlay.NONE }
                )
            }

            QuickAccessSubOverlay.NONE -> Unit
        }
    }
}

@Composable
private fun QuickShortcutCard(
    spec: QuickShortcutSpec,
    modifier: Modifier = Modifier
) {
    val palette = LocalJwsTheme.current
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.03f else 1f, label = "quick_card_scale")

    val bgColor = when {
        spec.isLocked && isFocused -> Color(0xFF1E293B)
        spec.isLocked -> Color(0xFF0F172A).copy(alpha = 0.72f)
        isFocused && spec.isActive -> spec.accentColor.copy(alpha = 0.34f)
        isFocused -> Color(0xFF1E293B)
        spec.isActive -> spec.accentColor.copy(alpha = 0.18f)
        else -> palette.bgSecondary.copy(alpha = 0.92f)
    }
    val borderColor = when {
        isFocused -> Color(0xFF38BDF8)
        spec.isActive -> spec.accentColor.copy(alpha = 0.85f)
        else -> Color(0xFF334155).copy(alpha = 0.8f)
    }
    val borderWidth = if (isFocused) 3.5.dp else if (spec.isActive) 2.dp else 1.2.dp
    val effectiveAccent = if (spec.isLocked) Color(0xFF64748B) else spec.accentColor

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(borderWidth, borderColor, RoundedCornerShape(20.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { spec.onClick() }
            .padding(horizontal = 22.dp, vertical = 18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Uniform Icon Badge + Optional Status Badge / Lock Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(effectiveAccent.copy(alpha = 0.18f))
                        .border(1.5.dp, effectiveAccent.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = spec.icon,
                        contentDescription = spec.title,
                        tint = effectiveAccent,
                        modifier = Modifier.size(32.dp)
                    )
                }

                when {
                    spec.isLocked -> {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color(0xFF1E293B))
                                .border(1.dp, Color(0xFF475569), RoundedCornerShape(99.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Terkunci",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "ADMIN",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    !spec.badgeText.isNullOrBlank() -> {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(effectiveAccent.copy(alpha = 0.25f))
                                .border(1.dp, effectiveAccent, RoundedCornerShape(99.dp))
                                .padding(horizontal = 11.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = spec.badgeText,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                }
            }

            // Bottom Block: Title + 1-line Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = spec.title,
                    color = if (spec.isLocked) Color(0xFF94A3B8) else Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = spec.subtitle,
                    color = if (isFocused && !spec.isLocked) Color(0xFFE2E8F0) else Color(0xFF94A3B8),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickHeaderActionChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) accent else Color(0xFF151E2E))
            .border(if (isFocused) 2.5.dp else 1.dp, if (isFocused) Color.White else accent.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isFocused) Color(0xFF0B0F17) else accent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            color = if (isFocused) Color(0xFF0B0F17) else Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun StatusPillChip(
    text: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(99.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun QuickRemoteQrOverlay(
    remoteServerUrl: String,
    remoteQrPairingUrl: String,
    deviceCode: String,
    onClose: () -> Unit
) {
    val qrBitmap = remember(remoteQrPairingUrl) {
        if (remoteQrPairingUrl.isNotBlank()) generateQrBitmap(remoteQrPairingUrl, 380) else null
    }
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(40L)
        runCatching { closeFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .pointerInput(Unit) { detectTapGestures { onClose() } },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0F172A))
                .border(2.dp, Color(0xFF22D3EE), RoundedCornerShape(24.dp))
                .pointerInput(Unit) { detectTapGestures { } }
                .focusProperties { exit = { FocusRequester.Cancel } }
                .focusGroup()
                .padding(36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "PAIRING REMOTE HP PENGURUS",
                color = Color(0xFF22D3EE),
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            Text(
                text = "Scan QR Code di bawah dari kamera HP (Wi-Fi yang sama dengan TV) untuk membuka Remote PWA:",
                color = Color(0xFFCBD5E1),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            Box(
                modifier = Modifier
                    .size(320.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR Pairing Remote HP",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "QR belum siap",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = remoteServerUrl,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Kode Perangkat: $deviceCode",
                    color = Color(0xFF94A3B8),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Box(modifier = Modifier.focusRequester(closeFocus)) {
                QuickHeaderActionChip(
                    icon = Icons.Default.Close,
                    label = "Kembali ke Akses Cepat [Back]",
                    accent = Color(0xFF22D3EE),
                    onClick = onClose
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun QuickRelayControlOverlay(
    snapshot: JwsRuntimeSnapshot,
    relayPinStates: Map<Int, Boolean>,
    onToggleManualRelay: (pin: Int, turnOn: Boolean) -> Unit,
    onOpenFullRelaySettings: () -> Unit,
    onClose: () -> Unit
) {
    val sw = snapshot.settings.switchSettings
    val maxPins = sw.maxRelayPins()
    val channelsByPin = sw.switches.associateBy { it.pin }
    val firstPinFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(40L)
        runCatching { firstPinFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .pointerInput(Unit) { detectTapGestures { onClose() } },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .widthIn(max = 1360.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0F172A))
                .border(2.dp, Color(0xFFFB923C), RoundedCornerShape(24.dp))
                .pointerInput(Unit) { detectTapGestures { } }
                .focusProperties { exit = { FocusRequester.Cancel } }
                .focusGroup()
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "KONTROL CEPAT SAKLAR RELAY",
                        color = Color(0xFFFB923C),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Mode: ${sw.connectionType.uppercase()}  •  Status Otomasi: ${if (sw.enabled) "AKTIF" else "NONAKTIF"}",
                        color = Color(0xFFCBD5E1),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickHeaderActionChip(
                        icon = Icons.Default.Settings,
                        label = "Setelan Relay",
                        accent = Color(0xFF38BDF8),
                        onClick = onOpenFullRelaySettings
                    )
                    QuickHeaderActionChip(
                        icon = Icons.Default.Close,
                        label = "Kembali [Back]",
                        accent = Color(0xFFFB923C),
                        onClick = onClose
                    )
                }
            }

            // Uniform 4x2 grid for pins 1..maxPins (up to 8 pins)
            val pins = (1..maxPins).toList()
            val pinRows = pins.chunked(4)
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                pinRows.forEachIndexed { rIdx, rowPins ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        rowPins.forEachIndexed { cIdx, pin ->
                            val channel = channelsByPin[pin]
                            val isOn = relayPinStates[pin] == true
                            val label = channel?.name?.takeIf { it.isNotBlank() } ?: "Channel $pin"
                            val sub = when {
                                channel == null -> "Pin $pin • Belum dinamai"
                                !channel.enabled -> "Pin $pin • Nonaktif"
                                else -> "Pin $pin • ${if (isOn) "MENYALA" else "MATI"}"
                            }
                            QuickShortcutCard(
                                spec = QuickShortcutSpec(
                                    id = "relay_pin_$pin",
                                    title = label,
                                    subtitle = sub,
                                    icon = Icons.Default.PowerSettingsNew,
                                    accentColor = if (isOn) Color(0xFF10B981) else Color(0xFFFB923C),
                                    isActive = isOn,
                                    badgeText = if (isOn) "ON" else "OFF",
                                    onClick = { onToggleManualRelay(pin, !isOn) }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(175.dp)
                                    .then(if (rIdx == 0 && cIdx == 0) Modifier.focusRequester(firstPinFocus) else Modifier)
                            )
                        }
                        repeat(4 - rowPins.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
