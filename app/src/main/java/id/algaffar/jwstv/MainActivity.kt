package id.algaffar.jwstv

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import id.algaffar.jwstv.data.hardware.SwitchController
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlin.math.abs
import id.algaffar.jwstv.data.server.KtorRemoteServer
import id.algaffar.jwstv.domain.model.AppState
import id.algaffar.jwstv.domain.model.LayoutPosition
import id.algaffar.jwstv.domain.model.UserAccount
import id.algaffar.jwstv.service.JwsDeviceAdminReceiver
import id.algaffar.jwstv.service.JwsForegroundService
import id.algaffar.jwstv.ui.MainViewModel
import id.algaffar.jwstv.ui.components.Responsive1080pCanvas
import id.algaffar.jwstv.ui.onboarding.FirstRunOnboardingWizard
import id.algaffar.jwstv.ui.screens.fullscreen.FullScreenRouter
import id.algaffar.jwstv.ui.screens.standby.LogoQuickMenuCard
import id.algaffar.jwstv.ui.screens.standby.QuickAccessHostScreen
import id.algaffar.jwstv.ui.settings.LocalVirtualKeyboardPolicy
import id.algaffar.jwstv.ui.settings.SettingsActions
import id.algaffar.jwstv.ui.settings.SettingsModal
import id.algaffar.jwstv.ui.settings.TvFilePickerDialog
import id.algaffar.jwstv.ui.settings.TvFilePickerRequest
import id.algaffar.jwstv.ui.settings.VirtualKeyboardPolicy
import id.algaffar.jwstv.ui.settings.rememberPhysicalKeyboardNames
import id.algaffar.jwstv.ui.theme.IslamicAmbientBackground
import id.algaffar.jwstv.ui.theme.LocalJwsTheme
import id.algaffar.jwstv.ui.theme.LocalPerformanceMode
import id.algaffar.jwstv.ui.theme.ThemeEngine
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.factory((application as JwsApplication).container)
    }

    private var isLogoMenuOpen by mutableStateOf(false)
    private var isQuickAccessOpen by mutableStateOf(false)
    private var isSplashFinished by mutableStateOf(false)
    private var quickMenuAuthenticatedUser by mutableStateOf<UserAccount?>(null)
    private var pendingSettingsPreAuthUser by mutableStateOf<UserAccount?>(null)
    private var isDebugModalOpen by mutableStateOf(false)
    private var isSettingsModalOpen by mutableStateOf(false)
    private var activeFilePickerRequest by mutableStateOf<TvFilePickerRequest?>(null)

    private fun closeQuickAccess() {
        isQuickAccessOpen = false
        quickMenuAuthenticatedUser = null
    }
    private var hasStoragePermission by mutableStateOf(false)
    private var isKioskMaintenanceUnlocked by mutableStateOf(false)
    private var livePhysicalKeyboardDetected by mutableStateOf(false)
    private var consumeNextDpadUpRelease = false
    private var isMouseCursorHidden by mutableStateOf(true)
    private var lastMouseX = Float.NaN
    private var lastMouseY = Float.NaN

    private val mainHandler = Handler(Looper.getMainLooper())
    private val hideMouseCursorRunnable = Runnable {
        if (!isMouseCursorHidden) {
            isMouseCursorHidden = true
        }
    }

    private companion object {
        const val MOUSE_IDLE_TIMEOUT_MS = 3000L
    }

    private fun handlePotentialMouseMotion(ev: MotionEvent) {
        val isMouse = ev.isFromSource(InputDevice.SOURCE_MOUSE) ||
            (ev.pointerCount > 0 && ev.getToolType(0) == MotionEvent.TOOL_TYPE_MOUSE)
        if (!isMouse) return

        val action = ev.actionMasked
        if (action == MotionEvent.ACTION_HOVER_EXIT) return

        if (action == MotionEvent.ACTION_HOVER_MOVE) {
            if (!lastMouseX.isNaN() && !lastMouseY.isNaN() &&
                abs(ev.x - lastMouseX) <= 1f && abs(ev.y - lastMouseY) <= 1f
            ) {
                return
            }
        }
        lastMouseX = ev.x
        lastMouseY = ev.y

        if (isMouseCursorHidden) {
            isMouseCursorHidden = false
        }
        mainHandler.removeCallbacks(hideMouseCursorRunnable)
        mainHandler.postDelayed(hideMouseCursorRunnable, MOUSE_IDLE_TIMEOUT_MS)
    }

    private fun applyWindowPointerIcon(hidden: Boolean) {
        val icon = if (hidden) {
            android.view.PointerIcon.getSystemIcon(this, android.view.PointerIcon.TYPE_NULL)
        } else {
            null
        }
        window.decorView.pointerIcon = icon
        val contentView = findViewById<ViewGroup>(android.R.id.content)
        contentView?.pointerIcon = icon
        for (i in 0 until (contentView?.childCount ?: 0)) {
            contentView?.getChildAt(i)?.pointerIcon = icon
        }
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent): Boolean {
        handlePotentialMouseMotion(ev)
        return super.dispatchGenericMotionEvent(ev)
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        handlePotentialMouseMotion(ev)
        return super.dispatchTouchEvent(ev)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val dev = event.device
            if (dev != null && !dev.isVirtual && dev.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC) {
                livePhysicalKeyboardDetected = true
            }
        }
        if (event.keyCode == KeyEvent.KEYCODE_DPAD_UP) {
            if (event.action == KeyEvent.ACTION_DOWN &&
                event.repeatCount == 0 &&
                isSplashFinished &&
                viewModel.settingsFlow.value.onboardingCompleted &&
                !isSettingsModalOpen &&
                !isDebugModalOpen &&
                !isQuickAccessOpen &&
                !isLogoMenuOpen &&
                activeFilePickerRequest == null
            ) {
                isLogoMenuOpen = true
                consumeNextDpadUpRelease = true
                return true
            }
            if (event.action == KeyEvent.ACTION_UP && consumeNextDpadUpRelease) {
                consumeNextDpadUpRelease = false
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasStoragePermission = checkStorageReadPermission()
    }

    private fun requiredStoragePermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.READ_MEDIA_VIDEO
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    private fun checkStorageReadPermission(): Boolean {
        return requiredStoragePermissions().any { perm ->
            ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestStoragePermissionsSafely() {
        runCatching {
            storagePermissionLauncher.launch(requiredStoragePermissions())
        }
    }

    private fun canHandleOpenDocument(mimeTypes: Array<String>): Boolean {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = if (mimeTypes.size == 1) mimeTypes[0] else "*/*"
            if (mimeTypes.size > 1) putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
        }
        return intent.resolveActivity(packageManager) != null
    }

    private fun canHandleCreateDocument(mimeType: String): Boolean {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = mimeType
        }
        return intent.resolveActivity(packageManager) != null
    }

    private fun saveDirectToDownloads(fileName: String, writer: (FileOutputStream) -> Unit) {
        val result = runCatching {
            val publicDl = runCatching {
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            }.getOrNull()
            val targetDir = when {
                publicDl != null && (publicDl.exists() || publicDl.mkdirs()) && publicDl.canWrite() -> publicDl
                else -> (getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: filesDir).apply { mkdirs() }
            }
            val targetFile = File(targetDir, fileName)
            FileOutputStream(targetFile).use { out -> writer(out) }
            targetFile.absolutePath
        }
        result.onSuccess { path ->
            viewModel.postStatusMessage("File berhasil disimpan langsung ke: $path")
        }.onFailure { err ->
            viewModel.postStatusMessage("Gagal menyimpan file ekspor: ${err.message}")
        }
    }

    private val exportTakjilExcelLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val out = contentResolver.openOutputStream(uri)
                    ?: error("Tidak dapat membuka lokasi penyimpanan Excel.")
                viewModel.exportTakjilExcelTemplate(out)
            }.onFailure { err ->
                viewModel.postStatusMessage("❌ Gagal mengekspor template Excel: ${err.message}")
            }
        }
    }

    private val importTakjilExcelLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val input = contentResolver.openInputStream(uri)
                    ?: error("Tidak dapat membaca file Excel.")
                viewModel.parseTakjilExcelPreview(input)
            }.onFailure { err ->
                viewModel.postStatusMessage("❌ Gagal membaca file Excel: ${err.message}")
            }
        }
    }

    private val exportBackupZipLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val out = contentResolver.openOutputStream(uri)
                    ?: error("Tidak dapat membuka lokasi penyimpanan Backup ZIP.")
                viewModel.exportFullBackupZip(out)
            }.onFailure { err ->
                viewModel.postStatusMessage("❌ Gagal mengekspor Backup (.zip): ${err.message}")
            }
        }
    }

    private val importBackupZipLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val input = contentResolver.openInputStream(uri)
                    ?: error("Tidak dapat membaca file Backup ZIP.")
                viewModel.importFullBackupZip(input)
            }.onFailure { err ->
                viewModel.postStatusMessage("❌ Gagal membuka Backup (.zip): ${err.message}")
            }
        }
    }

    private var pendingImageSubFolder: String = "media"
    private var pendingImageCallback: ((String) -> Unit)? = null
    private val pickImageAssetLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        val cb = pendingImageCallback
        if (uri != null && cb != null) {
            val fileName = resolveFileName(uri) ?: "image_${System.currentTimeMillis()}.png"
            runCatching {
                val input = contentResolver.openInputStream(uri)
                    ?: error("Tidak dapat membaca file gambar.")
                viewModel.importImageAsset(pendingImageSubFolder, fileName, input, cb)
            }.onFailure { err ->
                viewModel.postStatusMessage("❌ Gagal mengimpor gambar: ${err.message}")
            }
        }
        pendingImageCallback = null
    }

    private var pendingAudioCategory: String = "tartil"
    private var pendingAudioSlot: String = "fajr"
    private val pickPrayerAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val input = contentResolver.openInputStream(uri)
                    ?: error("Tidak dapat membaca file audio.")
                viewModel.importPrayerAudioSlot(pendingAudioCategory, pendingAudioSlot, input)
            }.onFailure { err ->
                viewModel.postStatusMessage("❌ Gagal mengimpor audio: ${err.message}")
            }
        }
    }

    private val pickCustomAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val fileName = resolveFileName(uri) ?: "custom_${System.currentTimeMillis()}.mp3"
            runCatching {
                val input = contentResolver.openInputStream(uri)
                    ?: error("Tidak dapat membaca file audio kustom.")
                viewModel.importCustomAudioFile(fileName, input)
            }.onFailure { err ->
                viewModel.postStatusMessage("❌ Gagal mengimpor audio kustom: ${err.message}")
            }
        }
    }

    private var pendingVideoCallback: ((String, String) -> Unit)? = null
    private val pickVideoAssetLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        val cb = pendingVideoCallback
        if (uri != null && cb != null) {
            val fileName = resolveFileName(uri) ?: "video_${System.currentTimeMillis()}.mp4"
            runCatching {
                val input = contentResolver.openInputStream(uri)
                    ?: error("Tidak dapat membaca file video.")
                viewModel.importVideoAsset(fileName, input, cb)
            }.onFailure { err ->
                viewModel.postStatusMessage("❌ Gagal mengimpor video: ${err.message}")
            }
        }
        pendingVideoCallback = null
    }

    private fun openInAppOrSystemFilePicker(
        title: String,
        subtitle: String,
        allowedExtensions: Set<String>,
        mimeTypes: Array<String>,
        onFileSelected: (File) -> Unit,
        systemLauncherInvoke: () -> Unit
    ) {
        hasStoragePermission = checkStorageReadPermission()
        if (!hasStoragePermission) {
            requestStoragePermissionsSafely()
        }
        val systemOption: (() -> Unit)? = if (canHandleOpenDocument(mimeTypes)) {
            {
                activeFilePickerRequest = null
                runCatching { systemLauncherInvoke() }.onFailure {
                    viewModel.postStatusMessage("Picker sistem tidak tersedia di perangkat TV ini. Gunakan File Explorer bawaan.")
                }
            }
        } else {
            null
        }
        activeFilePickerRequest = TvFilePickerRequest(
            title = title,
            subtitle = subtitle,
            allowedExtensions = allowedExtensions,
            mimeTypes = mimeTypes,
            onFileSelected = onFileSelected,
            onOpenSystemPicker = systemOption
        )
    }

    private fun resolveFileName(uri: Uri): String? {
        return runCatching {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }

    private fun applyImmersiveKioskMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private var isTempUnlockedForInstaller: Boolean = false

    override fun onResume() {
        super.onResume()
        applyImmersiveKioskMode()
        if (isTempUnlockedForInstaller) {
            isTempUnlockedForInstaller = false
        }
        if (!isKioskMaintenanceUnlocked) {
            JwsDeviceAdminReceiver.startKioskLockTaskIfDeviceOwner(this)
        }
    }

    private val usbPermissionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != SwitchController.ACTION_USB_PERMISSION) return
            val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
            @Suppress("DEPRECATION")
            val device: UsbDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
            } else {
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
            }
            viewModel.handleUsbPermissionBroadcast(granted, device?.deviceName)
        }
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(usbPermissionReceiver) }
        mainHandler.removeCallbacks(hideMouseCursorRunnable)
        viewModel.setOnBeforeLaunchExternalInstaller(null)
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveKioskMode()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ContextCompat.registerReceiver(
            this,
            usbPermissionReceiver,
            IntentFilter(SwitchController.ACTION_USB_PERMISSION),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        // Always keep TV screen awake and wake over lockscreen after power restore (24/7 signage)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        applyImmersiveKioskMode()
        hasStoragePermission = checkStorageReadPermission()
        JwsForegroundService.startServiceSafely(this)
        viewModel.setOnBeforeLaunchExternalInstaller {
            isTempUnlockedForInstaller = true
            JwsDeviceAdminReceiver.stopKioskLockTask(this)
        }

        setContent {
            MaterialTheme {
                // Root subscribes ONLY to low-frequency flows (settings edits, hourly rotation, IP/token changes)
                // so 1Hz clock ticks NEVER recompose root, SettingsModal, or TvFilePickerDialog.
                val settings by viewModel.settingsFlow.collectAsState()
                val currentHour by viewModel.currentHourFlow.collectAsState()
                val remoteUiInfo by viewModel.remoteUiInfoFlow.collectAsState()
                val openSettingsReq by viewModel.openSettingsRequestCount.collectAsState()

                val activePalette = remember(settings.themeSettings, currentHour) {
                    ThemeEngine.resolveActivePalette(
                        themeSettings = settings.themeSettings,
                        now = viewModel.snapshotFlow.value.now
                    )
                }

                val effectiveLayout = remember(
                    settings.layoutSettings.position,
                    settings.layoutSettings.autoRotateLayout,
                    currentHour
                ) {
                    if (settings.layoutSettings.autoRotateLayout) {
                        val block = (currentHour / 4) % 3
                        LayoutPosition.entries[block]
                    } else {
                        settings.layoutSettings.position
                    }
                }
                val isVerticalLeft = (effectiveLayout == LayoutPosition.VERTICAL_LEFT)

                LaunchedEffect(openSettingsReq) {
                    if (openSettingsReq > 0) {
                        isLogoMenuOpen = false
                        closeQuickAccess()
                        pendingSettingsPreAuthUser = null
                        isSettingsModalOpen = true
                    }
                }

                // Dispatch Remote Control PWA virtual D-Pad keys directly into Activity key pipeline
                LaunchedEffect(Unit) {
                    viewModel.remoteNavKeyEvents.collect { keyCode ->
                        if (keyCode == KeyEvent.KEYCODE_BACK) {
                            onBackPressedDispatcher.onBackPressed()
                        } else {
                            dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
                            dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
                        }
                    }
                }

                // Prevent TV remote Back button from exiting the Home Launcher activity
                BackHandler(enabled = true) {
                    when {
                        activeFilePickerRequest != null -> activeFilePickerRequest = null
                        isQuickAccessOpen -> closeQuickAccess()
                        isLogoMenuOpen -> isLogoMenuOpen = false
                        isDebugModalOpen -> isDebugModalOpen = false
                        isSettingsModalOpen && viewModel.takjilPreviewFlow.value != null -> viewModel.dismissTakjilImport()
                        isSettingsModalOpen -> {
                            viewModel.stopAudioPreview()
                            pendingSettingsPreAuthUser = null
                            isSettingsModalOpen = false
                        }
                        viewModel.isManualOverrideNow() -> viewModel.clearSimulation()
                    }
                }

                val detectedKeyboards = rememberPhysicalKeyboardNames(livePhysicalKeyboardDetected)
                val virtualKeyboardPolicy = remember(settings.virtualKeyboardMode, detectedKeyboards) {
                    VirtualKeyboardPolicy(
                        mode = settings.virtualKeyboardMode,
                        hasPhysicalKeyboard = detectedKeyboards.isNotEmpty(),
                        detectedKeyboardNames = detectedKeyboards
                    )
                }

                LaunchedEffect(virtualKeyboardPolicy.allowVirtualKeyboard) {
                    if (!virtualKeyboardPolicy.allowVirtualKeyboard) {
                        window.setSoftInputMode(
                            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN or
                                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
                        )
                        WindowCompat.getInsetsController(window, window.decorView)
                            .hide(WindowInsetsCompat.Type.ime())
                        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
                        imm?.hideSoftInputFromWindow(window.decorView.windowToken, 0)
                    } else {
                        window.setSoftInputMode(
                            WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN or
                                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
                        )
                    }
                }

                val context = LocalContext.current
                val hiddenPointerIcon = remember(context) {
                    PointerIcon(
                        android.view.PointerIcon.getSystemIcon(
                            context,
                            android.view.PointerIcon.TYPE_NULL
                        )
                    )
                }

                LaunchedEffect(isMouseCursorHidden) {
                    applyWindowPointerIcon(isMouseCursorHidden)
                }

                CompositionLocalProvider(
                    LocalJwsTheme provides activePalette,
                    LocalPerformanceMode provides settings.performanceMode,
                    LocalVirtualKeyboardPolicy provides virtualKeyboardPolicy
                ) {
                    Responsive1080pCanvas(
                        scaleMode = settings.layoutSettings.scaleMode,
                        modifier = if (isMouseCursorHidden) {
                            Modifier.pointerHoverIcon(hiddenPointerIcon, overrideDescendants = true)
                        } else {
                            Modifier
                        }
                    ) {
                        IslamicAmbientBackground(palette = activePalette) {
                            when {
                                !settings.onboardingCompleted -> {
                                    val onboardingSnapshot by viewModel.snapshotFlow.collectAsState()
                                    val onboardingOta by viewModel.otaCheckResultFlow.collectAsState()
                                    val onboardingBanner by viewModel.statusBanner.collectAsState()
                                    FirstRunOnboardingWizard(
                                        snapshot = onboardingSnapshot,
                                        statusBannerMessage = onboardingBanner.message,
                                        otaCheckResult = onboardingOta,
                                        onTestBeep = { viewModel.testPlayBeep1500Hz() },
                                        onCheckOtaUpdate = { viewModel.checkOtaUpdate() },
                                        onDownloadStandardBundle = { viewModel.downloadStandardMediaBundle() },
                                        onDownloadAudioPack = { packId -> viewModel.downloadAudioPack(packId) },
                                        onDownloadImagePack = { packId -> viewModel.downloadImagePack(packId) },
                                        onCompleteOnboarding = { transform -> viewModel.updateSettings(transform) }
                                    )
                                }

                                isSettingsModalOpen -> {
                                    // Do NOT compose or draw FullScreenRouter behind the opaque SettingsModal:
                                    // eliminates 100% of background 1080p GPU overdraw & 1Hz recompositions on Mali-450.
                                    SettingsModalHost(
                                        settings = settings,
                                        remoteUiInfo = remoteUiInfo
                                    )
                                }

                                else -> {
                                    LiveDisplayHost(
                                        isVerticalLeft = isVerticalLeft
                                    )
                                }
                            }

                            if (isDebugModalOpen) {
                                DebugModalHost(
                                    activePaletteName = activePalette.name,
                                    currentLayoutName = settings.layoutSettings.position.serialName,
                                    currentClockStyle = settings.brand.clockStyle
                                )
                            }

                            // Built-in Android TV / USB File Picker Overlay (eliminates "Tidak ada aplikasi yang dapat menangani tindakan ini")
                            val pickerReq = activeFilePickerRequest
                            if (pickerReq != null) {
                                TvFilePickerDialog(
                                    request = pickerReq,
                                    assetsRootDir = viewModel.assetsRootDir,
                                    remoteServerUrl = remoteUiInfo.remoteServerUrl,
                                    hasStoragePermission = hasStoragePermission,
                                    onRequestStoragePermission = { requestStoragePermissionsSafely() },
                                    onDismiss = { activeFilePickerRequest = null }
                                )
                            }

                            if (!isSplashFinished) {
                                id.algaffar.jwstv.ui.components.JwsSplashScreen(
                                    onFinish = { isSplashFinished = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun LiveDisplayHost(
        isVerticalLeft: Boolean
    ) {
        val snapshot by viewModel.snapshotFlow.collectAsState()

        Box(modifier = Modifier.fillMaxSize()) {
            FullScreenRouter(
                snapshot = snapshot,
                assetsRootDir = viewModel.assetsRootDir,
                isLogoMenuOpen = isLogoMenuOpen,
                onToggleLogoMenu = { isLogoMenuOpen = !isLogoMenuOpen },
                onOpenDebugModal = { isDebugModalOpen = true },
                onExitManualSimulation = { viewModel.clearSimulation() }
            )

            // No-RTC STB Clock Integrity Warning Banner
            if (snapshot.isClockSuspect) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF991B1B).copy(alpha = 0.94f))
                        .border(2.dp, Color(0xFFFBBF24), RoundedCornerShape(14.dp))
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "⚠ JAM STB BELUM SINKRON (TANPA BATERAI RTC) — Sambungkan WiFi atau buka Remote HP (${snapshot.remoteServerUrl}) untuk menyamakan jam!",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // Floating Quick Action Menu (triggered by clicking the Mosque Logo OR pressing D-Pad UP)
            if (isLogoMenuOpen && !isQuickAccessOpen && !isDebugModalOpen && activeFilePickerRequest == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { isLogoMenuOpen = false }
                )

                LogoQuickMenuCard(
                    onCycleTheme = { viewModel.cycleTheme() },
                    onCycleLayout = { viewModel.cycleLayout() },
                    onCycleClockStyle = { viewModel.cycleClockStyle() },
                    onOpenQuickAccess = {
                        quickMenuAuthenticatedUser = null
                        isQuickAccessOpen = true
                    },
                    onOpenDebugModal = { isDebugModalOpen = true },
                    onOpenSettingsModal = { isSettingsModalOpen = true },
                    onDismiss = { isLogoMenuOpen = false },
                    modifier = Modifier
                        .align(if (isVerticalLeft) Alignment.TopEnd else Alignment.TopStart)
                        .padding(
                            top = 182.dp,
                            start = if (isVerticalLeft) 0.dp else 18.dp,
                            end = if (isVerticalLeft) 18.dp else 0.dp
                        )
                )
            }

            // Full-Screen 1-Screen Quick Access Shortcut Hub (opened from Akses Cepat, gated by PinLoginGuardScreen)
            if (isQuickAccessOpen && !isDebugModalOpen && activeFilePickerRequest == null) {
                val quickStatusBanner by viewModel.statusBanner.collectAsState()
                val quickRelayStates by viewModel.relayPinStatesFlow.collectAsState()

                QuickAccessHostScreen(
                    snapshot = snapshot,
                    authenticatedUser = quickMenuAuthenticatedUser,
                    statusBanner = quickStatusBanner,
                    relayPinStates = quickRelayStates,
                    onAuthenticated = { user -> quickMenuAuthenticatedUser = user },
                    onLogout = { quickMenuAuthenticatedUser = null },
                    onUpgradeUserPinHash = { id, pin -> viewModel.upgradeUserPinHash(id, pin) },
                    onResetSuperadminPin = { newPin -> viewModel.resetSuperadminPin(newPin) },
                    onStopAllToStandby = { viewModel.stopAllAndReturnToStandby() },
                    onToggleQuickState = { state, dur -> viewModel.toggleQuickAppState(state, dur) },
                    onToggleDirectLive = { src -> viewModel.toggleDirectLivePreset(src) },
                    onToggleCustomAudio = { viewModel.toggleCustomAudioLive() },
                    onToggleMuteAudio = { viewModel.toggleMuteAudio() },
                    onToggleManualRelay = { pin, turnOn -> viewModel.toggleManualRelay(pin, turnOn) },
                    onOpenDebugModal = { isDebugModalOpen = true },
                    onOpenSettingsWithUser = { user ->
                        pendingSettingsPreAuthUser = user
                        closeQuickAccess()
                        isSettingsModalOpen = true
                    },
                    onPostStatusMessage = { msg, kind -> viewModel.postStatusMessage(msg, kind) },
                    onDismiss = { closeQuickAccess() }
                )
            }
        }
    }

    @Composable
    private fun SettingsModalHost(
        settings: id.algaffar.jwstv.domain.model.AppStateSettings,
        remoteUiInfo: id.algaffar.jwstv.ui.RemoteUiInfo
    ) {
        val statusBanner by viewModel.statusBanner.collectAsState()
        val takjilPreview by viewModel.takjilPreviewFlow.collectAsState()
        val relayPinStates by viewModel.relayPinStatesFlow.collectAsState()
        val onlineFinanceTestResult by viewModel.onlineFinanceTestResult.collectAsState()
        val audioInventoryTick by viewModel.audioInventoryTick.collectAsState()
        val previewingAudioKey by viewModel.previewingAudioKey.collectAsState()
        val storageHealth by viewModel.storageHealthFlow.collectAsState()
        val activeAppState by viewModel.activeAppStateFlow.collectAsState()
        val isLiveActiveNow = activeAppState == AppState.LIVE
        val isDeviceOwner = remember { JwsDeviceAdminReceiver.isDeviceOwner(this@MainActivity) }

        val actions = remember(
            storageHealth,
            remoteUiInfo,
            relayPinStates,
            onlineFinanceTestResult,
            audioInventoryTick,
            previewingAudioKey,
            isLiveActiveNow,
            isDeviceOwner,
            isKioskMaintenanceUnlocked
        ) {
            SettingsActions(
                onUpdateSettings = { viewModel.updateSettingsFromUi(it) },
                onExportTakjilTemplate = {
                    val slug = KtorRemoteServer.sanitizeFileSlug(viewModel.settingsFlow.value.brand.name)
                    val fileName = "Template_Takjil_Ramadhan_$slug.xlsx"
                    val mime = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                    if (canHandleCreateDocument(mime)) {
                        runCatching { exportTakjilExcelLauncher.launch(fileName) }.onFailure {
                            saveDirectToDownloads(fileName) { out -> viewModel.exportTakjilExcelTemplate(out) }
                        }
                    } else {
                        saveDirectToDownloads(fileName) { out -> viewModel.exportTakjilExcelTemplate(out) }
                    }
                },
                onImportTakjilExcel = {
                    val mimes = arrayOf(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                        "application/vnd.ms-excel"
                    )
                    openInAppOrSystemFilePicker(
                        title = "Pilih File Excel Jadwal Ta'jil (.xlsx)",
                        subtitle = "Pilih file Excel dari Memori Internal atau Flashdisk USB OTG",
                        allowedExtensions = setOf("xlsx", "xls"),
                        mimeTypes = mimes,
                        onFileSelected = { file ->
                            runCatching {
                                FileInputStream(file).use { input ->
                                    viewModel.parseTakjilExcelPreview(input)
                                }
                            }.onFailure { err ->
                                viewModel.postStatusMessage("Gagal membaca Excel: ${err.message}")
                            }
                        },
                        systemLauncherInvoke = { importTakjilExcelLauncher.launch(mimes) }
                    )
                },
                onExportBackupZip = {
                    val slug = KtorRemoteServer.sanitizeFileSlug(viewModel.settingsFlow.value.brand.name)
                    val fileName = "Backup_AlGaffarTV_$slug.zip"
                    val mime = "application/zip"
                    if (canHandleCreateDocument(mime)) {
                        runCatching { exportBackupZipLauncher.launch(fileName) }.onFailure {
                            saveDirectToDownloads(fileName) { out -> viewModel.exportFullBackupZip(out) }
                        }
                    } else {
                        saveDirectToDownloads(fileName) { out -> viewModel.exportFullBackupZip(out) }
                    }
                },
                onImportBackupZip = {
                    val mimes = arrayOf("application/zip", "application/octet-stream")
                    openInAppOrSystemFilePicker(
                        title = "Pilih File Backup JWS (.zip)",
                        subtitle = "Restore pengaturan & aset dari file backup ZIP di Memori TV / USB",
                        allowedExtensions = setOf("zip"),
                        mimeTypes = mimes,
                        onFileSelected = { file ->
                            runCatching {
                                viewModel.importFullBackupZip(FileInputStream(file))
                            }.onFailure { err ->
                                viewModel.postStatusMessage("Gagal membuka ZIP: ${err.message}")
                            }
                        },
                        systemLauncherInvoke = { importBackupZipLauncher.launch(mimes) }
                    )
                },
                onSyncUsbFolder = {
                    hasStoragePermission = checkStorageReadPermission()
                    if (!hasStoragePermission) {
                        requestStoragePermissionsSafely()
                    }
                    activeFilePickerRequest = TvFilePickerRequest(
                        title = "Sync Massal 1 Folder dari Flashdisk USB",
                        subtitle = "Buka folder berisi gambar, video (.mp4), atau audio MP3 lalu tekan 'Sinkronkan Folder Ini ✓'",
                        allowedExtensions = setOf(
                            "png", "jpg", "jpeg", "webp", "bmp",
                            "mp3", "wav", "ogg", "m4a", "aac",
                            "mp4", "mkv", "webm", "mov", "m4v"
                        ),
                        mimeTypes = arrayOf("*/*"),
                        pickDirectoryMode = true,
                        onDirectorySelected = { dir ->
                            viewModel.syncMediaFromExternalFolder(dir)
                        }
                    )
                },
                onRefreshStorageHealth = {
                    viewModel.refreshStorageHealth()
                    viewModel.postStatusMessage("Statistik penyimpanan internal diperbarui.")
                },
                onCleanOrphanMedia = {
                    viewModel.cleanOrphanMedia()
                },
                onOpenDebugSimulator = {
                    isSettingsModalOpen = false
                    isDebugModalOpen = true
                },
                onToggleManualRelay = { pin, turnOn ->
                    viewModel.toggleManualRelay(pin, turnOn)
                },
                onTestOnlineFinance = {
                    viewModel.testOnlineFinanceConnection()
                },
                onStartDirectLive = { src, customId, mins ->
                    viewModel.startDirectLive(src, customId, mins)
                    isSettingsModalOpen = false
                },
                onStopDirectLive = {
                    viewModel.stopDirectLive()
                },
                onPickImageAsset = { subFolder, onSaved ->
                    pendingImageSubFolder = subFolder
                    pendingImageCallback = onSaved
                    val mimes = arrayOf("image/*")
                    openInAppOrSystemFilePicker(
                        title = if (subFolder == "logo") "Pilih Logo Masjid (PNG / JPG)" else "Pilih Gambar / Poster ($subFolder)",
                        subtitle = "Pilih gambar dari Memori TV, Flashdisk USB, atau unggah langsung lewat Remote PWA",
                        allowedExtensions = setOf("png", "jpg", "jpeg", "webp", "bmp"),
                        mimeTypes = mimes,
                        onFileSelected = { file ->
                            runCatching {
                                viewModel.importImageAsset(subFolder, file.name, FileInputStream(file), onSaved)
                            }.onFailure { err ->
                                viewModel.postStatusMessage("Gagal mengimpor gambar: ${err.message}")
                            }
                            pendingImageCallback = null
                        },
                        systemLauncherInvoke = { pickImageAssetLauncher.launch(mimes) }
                    )
                },
                onPickVideoAsset = { onSaved ->
                    pendingVideoCallback = onSaved
                    val mimes = arrayOf("video/*")
                    openInAppOrSystemFilePicker(
                        title = "Pilih Video Slide Masjid (.mp4 / .webm / .mkv)",
                        subtitle = "Video akan disalin ke memori internal TV (maks 250 MB) dan diputar otomatis tanpa suara",
                        allowedExtensions = setOf("mp4", "mkv", "webm", "mov", "m4v"),
                        mimeTypes = mimes,
                        onFileSelected = { file ->
                            runCatching {
                                viewModel.importVideoAsset(file.name, FileInputStream(file), onSaved)
                            }.onFailure { err ->
                                viewModel.postStatusMessage("Gagal mengimpor video: ${err.message}")
                            }
                            pendingVideoCallback = null
                        },
                        systemLauncherInvoke = { pickVideoAssetLauncher.launch(mimes) }
                    )
                },
                onPickPrayerAudio = { category, slotName ->
                    pendingAudioCategory = category
                    pendingAudioSlot = slotName
                    val mimes = arrayOf("audio/*", "application/octet-stream")
                    openInAppOrSystemFilePicker(
                        title = "Pilih Audio ${category.uppercase()} (${slotName.uppercase()})",
                        subtitle = "Pilih file MP3 / WAV / M4A / OGG dari Memori TV / USB atau unggah lewat Remote PWA",
                        allowedExtensions = setOf("mp3", "wav", "ogg", "m4a", "aac"),
                        mimeTypes = mimes,
                        onFileSelected = { file ->
                            runCatching {
                                viewModel.importPrayerAudioSlot(category, slotName, FileInputStream(file))
                            }.onFailure { err ->
                                viewModel.postStatusMessage("Gagal mengimpor audio: ${err.message}")
                            }
                        },
                        systemLauncherInvoke = { pickPrayerAudioLauncher.launch(mimes) }
                    )
                },
                onDeletePrayerAudio = { category, slotName ->
                    viewModel.deletePrayerAudioSlot(category, slotName)
                },
                onTogglePreviewPrayerAudio = { category, slotName ->
                    viewModel.togglePreviewPrayerAudio(category, slotName)
                },
                onPickCustomAudio = {
                    val mimes = arrayOf("audio/*", "application/octet-stream")
                    openInAppOrSystemFilePicker(
                        title = "Pilih File Audio Kustom / Murottal",
                        subtitle = "Pilih file MP3 / WAV / M4A / OGG dari Memori TV atau Flashdisk USB OTG",
                        allowedExtensions = setOf("mp3", "wav", "ogg", "m4a", "aac"),
                        mimeTypes = mimes,
                        onFileSelected = { file ->
                            runCatching {
                                viewModel.importCustomAudioFile(file.name, FileInputStream(file))
                            }.onFailure { err ->
                                viewModel.postStatusMessage("Gagal mengimpor audio kustom: ${err.message}")
                            }
                        },
                        systemLauncherInvoke = { pickCustomAudioLauncher.launch(mimes) }
                    )
                },
                onDeleteCustomAudio = { fileName ->
                    viewModel.deleteCustomAudioFile(fileName)
                },
                onTogglePreviewCustomAudio = { fileName ->
                    viewModel.togglePreviewCustomAudio(fileName)
                },
                onFindPrayerAudioSlot = { category, slotName ->
                    viewModel.findPrayerAudioSlot(category, slotName)
                },
                onListCustomAudioFiles = {
                    viewModel.listCustomAudioFilesWithDurations()
                },
                assetsRootDir = viewModel.assetsRootDir,
                storageHealth = storageHealth,
                remoteServerUrl = remoteUiInfo.remoteServerUrl,
                remoteQrPairingUrl = remoteUiInfo.remoteQrPairingUrl,
                remoteAuthToken = remoteUiInfo.remoteAuthToken,
                deviceCode = remoteUiInfo.deviceCode,
                relayPinStates = relayPinStates,
                onlineFinanceTestResult = onlineFinanceTestResult,
                audioInventoryTick = audioInventoryTick,
                previewingAudioKey = previewingAudioKey,
                isLiveActiveNow = isLiveActiveNow,
                onRegenerateRemoteToken = { viewModel.regenerateRemoteToken() },
                onResetSuperadminPin = { viewModel.resetSuperadminPin(it) },
                onUpgradeUserPinHash = { id, pin -> viewModel.upgradeUserPinHash(id, pin) },
                onRequestUsbPermission = { viewModel.requestUsbRelayPermission() },
                onListUsbDevices = { viewModel.listDetectedUsbDevices() },
                onProvisionRelayWifiConfig = { viewModel.provisionRelayWifiConfig() },
                onReopenOnboarding = {
                    isSettingsModalOpen = false
                    viewModel.updateSettings { it.copy(onboardingCompleted = false) }
                },
                onCheckOtaUpdate = { viewModel.checkOtaUpdate() },
                onInstallOtaApkFromUsb = {
                    openInAppOrSystemFilePicker(
                        title = "Pilih File Pembaruan Al-Gaffar TV (.apk)",
                        subtitle = "Pilih file .apk dari Flashdisk USB OTG atau Memori Internal STB",
                        allowedExtensions = setOf("apk"),
                        mimeTypes = arrayOf("application/vnd.android.package-archive", "application/octet-stream"),
                        onFileSelected = { file ->
                            runCatching {
                                viewModel.installOfflineApk(FileInputStream(file))
                            }.onFailure { err ->
                                viewModel.postStatusMessage("Gagal membuka file APK: ${err.message}")
                            }
                        },
                        systemLauncherInvoke = {}
                    )
                },
                onDownloadAudioPack = { packId -> viewModel.downloadAudioPack(packId) },
                onDownloadImagePack = { packId -> viewModel.downloadImagePack(packId) },
                isDeviceOwner = isDeviceOwner,
                isKioskMaintenanceUnlocked = isKioskMaintenanceUnlocked,
                onToggleKioskMaintenance = {
                    if (isKioskMaintenanceUnlocked) {
                        isKioskMaintenanceUnlocked = false
                        JwsDeviceAdminReceiver.startKioskLockTaskIfDeviceOwner(this@MainActivity)
                        viewModel.postStatusMessage("Mode Kiosk kembali dikunci penuh.")
                    } else {
                        isKioskMaintenanceUnlocked = true
                        JwsDeviceAdminReceiver.stopKioskLockTask(this@MainActivity)
                        viewModel.postStatusMessage("Mode Kiosk dibuka sementara untuk maintenance. Tekan 'Kunci Kembali' setelah selesai.")
                    }
                },
                onOpenAndroidSettings = {
                    isKioskMaintenanceUnlocked = true
                    JwsDeviceAdminReceiver.stopKioskLockTask(this@MainActivity)
                    val sysIntent = Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { startActivity(sysIntent) }.onFailure { err ->
                        viewModel.postStatusMessage("Gagal membuka Setelan TV Box: ${err.message}")
                    }
                },
                onOpenWifiSettings = {
                    isKioskMaintenanceUnlocked = true
                    JwsDeviceAdminReceiver.stopKioskLockTask(this@MainActivity)
                    val wifiIntent = Intent(android.provider.Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    val sysIntent = Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { startActivity(wifiIntent) }.onFailure {
                        runCatching { startActivity(sysIntent) }.onFailure { err ->
                            viewModel.postStatusMessage("Gagal membuka Pengaturan Wi-Fi: ${err.message}")
                        }
                    }
                },
                onTriggerAppRestartNow = { viewModel.triggerAppRestartNow() },
                onTriggerDeviceRebootNow = { viewModel.triggerDeviceRebootNow() },
                onPostStatusMessage = { msg -> viewModel.postStatusMessage(msg) }
            )
        }

        SettingsModal(
            settings = settings,
            statusBanner = statusBanner,
            takjilImportPreview = takjilPreview,
            onConfirmTakjilImport = { viewModel.confirmTakjilImport() },
            onDismissTakjilImport = { viewModel.dismissTakjilImport() },
            actions = actions,
            initialAuthenticatedUser = pendingSettingsPreAuthUser,
            onClose = {
                viewModel.stopAudioPreview()
                pendingSettingsPreAuthUser = null
                isSettingsModalOpen = false
            }
        )
    }

    @Composable
    private fun DebugModalHost(
        activePaletteName: String,
        currentLayoutName: String,
        currentClockStyle: String
    ) {
        val activeState by viewModel.activeAppStateFlow.collectAsState()
        QuickDebugModalOverlay(
            activeState = activeState,
            isManualOverride = viewModel.isManualOverrideNow(),
            currentThemeName = activePaletteName,
            currentLayoutName = currentLayoutName,
            currentClockStyle = currentClockStyle,
            onSimulateState = { state ->
                viewModel.simulateState(state, 180L)
                isDebugModalOpen = false
            },
            onClearSimulation = {
                viewModel.clearSimulation()
                isDebugModalOpen = false
            },
            onTestBeep = { viewModel.testPlayBeep1500Hz() },
            onTestSirine = { viewModel.testPlayRamadhanSirine() },
            onCycleTheme = { viewModel.cycleTheme() },
            onCycleLayout = { viewModel.cycleLayout() },
            onCycleClock = { viewModel.cycleClockStyle() },
            onDismiss = { isDebugModalOpen = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun QuickDebugModalOverlay(
    activeState: AppState,
    isManualOverride: Boolean,
    currentThemeName: String,
    currentLayoutName: String,
    currentClockStyle: String,
    onSimulateState: (AppState) -> Unit,
    onClearSimulation: () -> Unit,
    onTestBeep: () -> Unit,
    onTestSirine: () -> Unit,
    onCycleTheme: () -> Unit,
    onCycleLayout: () -> Unit,
    onCycleClock: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalJwsTheme.current
    val initialFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { initialFocusRequester.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .pointerInput(Unit) { detectTapGestures { onDismiss() } },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(0.90f)
                .clip(RoundedCornerShape(24.dp))
                .background(palette.bgPrimary)
                .border(2.dp, palette.accent, RoundedCornerShape(24.dp))
                .pointerInput(Unit) { detectTapGestures { } }
                .focusProperties { exit = { FocusRequester.Cancel } }
                .focusGroup()
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Panel Simulasi 31-State & Uji Audio (D-Pad / Touch)",
                        color = palette.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Tema: $currentThemeName  •  Layout: $currentLayoutName  •  Jam: $currentClockStyle",
                        color = palette.accent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                HybridActionChip(label = "Tutup [X]", isActive = false, onClick = onDismiss)
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HybridActionChip(
                    label = "Uji Beep 1500Hz",
                    isActive = false,
                    focusRequester = initialFocusRequester,
                    onClick = onTestBeep
                )
                HybridActionChip(label = "Uji Sirine", isActive = false, onClick = onTestSirine)
                HybridActionChip(label = "Ganti Tema", isActive = false, onClick = onCycleTheme)
                HybridActionChip(label = "Ganti Layout", isActive = false, onClick = onCycleLayout)
                HybridActionChip(label = "Ganti Jam", isActive = false, onClick = onCycleClock)
                HybridActionChip(
                    label = "Mode Otomatis",
                    isActive = !isManualOverride,
                    onClick = onClearSimulation
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.border.copy(alpha = 0.6f))
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppState.entries.forEach { state ->
                        HybridActionChip(
                            label = "${state.serialName} (${state.displayLabel})",
                            isActive = activeState == state,
                            onClick = { onSimulateState(state) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HybridActionChip(
    label: String,
    isActive: Boolean,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    val palette = LocalJwsTheme.current
    var isFocused by remember { mutableStateOf(false) }
    val bgColor = when {
        isActive && isFocused -> palette.accent
        isActive -> palette.accent.copy(alpha = 0.88f)
        isFocused -> palette.accent.copy(alpha = 0.35f)
        else -> palette.bgSecondary
    }
    val borderColor = if (isFocused) palette.accentSecondary else palette.border

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(if (isFocused) 3.dp else 1.dp, borderColor, RoundedCornerShape(10.dp))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { isFocused = it.isFocused }
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            color = if (isActive) palette.bgPrimary else palette.textPrimary,
            fontSize = 13.sp,
            fontWeight = if (isActive || isFocused) FontWeight.ExtraBold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
