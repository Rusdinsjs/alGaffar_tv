package id.algaffar.jwstv.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Monitor
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.algaffar.jwstv.domain.model.AppStateSettings
import id.algaffar.jwstv.domain.model.FloatingOverlayItem
import id.algaffar.jwstv.domain.model.HudItemConfig
import id.algaffar.jwstv.domain.model.HudWidgetType
import id.algaffar.jwstv.domain.model.OverlayRenderArea
import id.algaffar.jwstv.domain.model.SlideItem
import id.algaffar.jwstv.domain.model.SlideTextStyle
import id.algaffar.jwstv.domain.model.SlideshowDisplayArea
import id.algaffar.jwstv.domain.model.SlideshowGroup
import id.algaffar.jwstv.domain.model.SlideshowOverlaySettings
import id.algaffar.jwstv.domain.model.SlideshowTargetState
import id.algaffar.jwstv.domain.model.StateSlideshowConfig
import id.algaffar.jwstv.ui.screens.standby.resolveHudLayoutPlan
import id.algaffar.jwstv.ui.theme.LocalJwsTheme
import java.io.File
import java.util.Locale

private data class SlideTypeMeta(
    val type: String,
    val label: String,
    val shortBadge: String,
    val accent: Color,
    val icon: ImageVector,
    val systemInfoText: String = ""
)

private val SLIDE_TYPE_CATALOG: List<SlideTypeMeta> = listOf(
    SlideTypeMeta("text", "Slide Teks", "TEKS", Color(0xFF38BDF8), Icons.Default.TextFields),
    SlideTypeMeta("image", "Slide Gambar", "GAMBAR", Color(0xFF10B981), Icons.Default.Image),
    SlideTypeMeta("video", "Slide Video", "VIDEO", Color(0xFFC084FC), Icons.Default.Videocam),
    SlideTypeMeta(
        "welcome", "Sambutan Masjid", "GREETING", Color(0xFFFACC15), Icons.Default.AutoAwesome
    ),
    SlideTypeMeta(
        "analog_clock", "Jam Analog", "JAM ANALOG", Color(0xFFF59E0B), Icons.Default.AccessTime,
        "Menampilkan Jam Analog Besar berornamen emas & hijau zamrud secara real-time."
    ),
    SlideTypeMeta(
        "jumat_petugas", "Petugas Jum'at", "JUM'AT", Color(0xFF22D3EE), Icons.Default.Groups,
        "Otomatis mengambil jadwal Khotib, Imam, dan Muadzin dari menu Acara → Jum'at."
    ),
    SlideTypeMeta(
        "jumat_keuangan", "Kas Infaq Jum'at", "KAS JUM'AT", Color(0xFF22D3EE), Icons.Default.AccountBalanceWallet,
        "Otomatis menampilkan laporan pemasukan, pengeluaran, dan saldo kas dari menu Acara → Jum'at."
    ),
    SlideTypeMeta(
        "ramadhan_petugas", "Petugas Ramadhan", "RAMADHAN", Color(0xFF10B981), Icons.Default.Groups,
        "Otomatis menampilkan Penceramah, Imam Tarawih & Imam Witir malam aktif dari menu Acara → Ramadhan."
    ),
    SlideTypeMeta(
        "ramadhan_keuangan", "Keuangan Ramadhan", "KAS RAMADHAN", Color(0xFF10B981), Icons.Default.AccountBalanceWallet,
        "Otomatis menampilkan penerimaan infaq jamaah pria/wanita dan saldo kas dari menu Acara → Ramadhan."
    ),
    SlideTypeMeta(
        "ramadhan_takjil", "Daftar Ta'jil", "TA'JIL", Color(0xFF10B981), Icons.Default.Restaurant,
        "Otomatis menampilkan daftar penyumbang Ta'jil buka puasa hari aktif dari menu Acara → Ramadhan."
    ),
    SlideTypeMeta(
        "ramadhan_jadwal", "Jadwal Ramadhan", "JADWAL RM", Color(0xFF10B981), Icons.Default.AccessTime,
        "Otomatis menampilkan jadwal Imsak, Subuh, dan Maghrib berbuka puasa hari ini."
    ),
    SlideTypeMeta(
        "ramadhan_laporan_akhir", "Laporan Akhir Ramadhan", "LAP. AKHIR", Color(0xFF10B981), Icons.Default.AccountBalanceWallet,
        "Otomatis menampilkan rekapitulasi akhir kas Ramadhan dari menu Acara → Ramadhan."
    ),
    SlideTypeMeta(
        "idulfitri_petugas", "Petugas Idul Fitri", "IDUL FITRI", Color(0xFF818CF8), Icons.Default.Groups,
        "Otomatis menampilkan Khotib, Imam, dan Bilal dari menu Acara → Idul Fitri."
    ),
    SlideTypeMeta(
        "iduladha_petugas", "Petugas Idul Adha", "IDUL ADHA", Color(0xFFFBBF24), Icons.Default.Groups,
        "Otomatis menampilkan Khotib, Imam, dan Bilal dari menu Acara → Idul Adha & Qurban."
    ),
    SlideTypeMeta(
        "iduladha_qurban", "Daftar Qurban", "QURBAN", Color(0xFFFBBF24), Icons.Default.Book,
        "Otomatis menampilkan kelompok & peserta hewan Qurban dari menu Acara → Idul Adha & Qurban."
    ),
    SlideTypeMeta(
        "online_finance", "Kas Umum (Online)", "KAS ONLINE", Color(0xFF34D399), Icons.AutoMirrored.Filled.TrendingUp,
        "Otomatis menyinkronkan ringkasan kas masjid dari Google Sheets pada menu Masjid → Keuangan Online."
    ),
    SlideTypeMeta(
        "qr_infaq", "QR Code Infaq", "QR INFAQ", Color(0xFF60A5FA), Icons.Default.QrCode2,
        "Menampilkan QRIS / tautan Infaq Digital dari menu Masjid → QR Infaq Digital."
    ),
    SlideTypeMeta(
        "qr_finance", "QR Kas Online", "QR KAS", Color(0xFF60A5FA), Icons.Default.QrCode2,
        "Menampilkan QR Code tautan laporan detail keuangan dari menu Masjid → Keuangan Online."
    )
)

private fun slideMetaFor(type: String): SlideTypeMeta =
    SLIDE_TYPE_CATALOG.firstOrNull { it.type == type }
        ?: SlideTypeMeta(type, type.replace('_', ' '), type.uppercase(), Color(0xFF94A3B8), Icons.Default.TextFields)

private val TEXT_COLOR_PRESETS: List<Pair<String, Color>> = listOf(
    "#FFFFFF" to Color(0xFFFFFFFF),
    "#FDE047" to Color(0xFFFDE047),
    "#34D399" to Color(0xFF34D399),
    "#38BDF8" to Color(0xFF38BDF8),
    "#F472B6" to Color(0xFFF472B6),
    "#FB923C" to Color(0xFFFB923C)
)

private val FONT_SIZE_PRESETS: List<Pair<String, String>> = listOf(
    "lg" to "Kecil",
    "2xl" to "Sedang",
    "3xl" to "Besar",
    "5xl" to "Jumbo"
)

internal fun parseHexColorSafe(hex: String, fallback: Color = Color.White): Color {
    return runCatching {
        val clean = hex.trim().removePrefix("#")
        val parsed = clean.toLong(16)
        when (clean.length) {
            6 -> Color((0xFF000000L or parsed).toInt())
            8 -> Color(parsed.toInt())
            else -> fallback
        }
    }.getOrDefault(fallback)
}

internal fun slideFontSizeToSp(sizeKey: String, isSmallPreview: Boolean = false): TextUnit {
    val baseSp = when (sizeKey.lowercase()) {
        "base" -> 22f
        "lg" -> 26f
        "xl" -> 30f
        "2xl" -> 34f
        "3xl" -> 40f
        "4xl" -> 48f
        "5xl" -> 56f
        "6xl" -> 64f
        else -> 36f
    }
    return (if (isSmallPreview) baseSp * 0.55f else baseSp).sp
}

internal fun slideTextAlignOf(align: String): TextAlign = when (align.lowercase()) {
    "left" -> TextAlign.Left
    "right" -> TextAlign.Right
    else -> TextAlign.Center
}

private fun formatDurationSeconds(ms: Long): String {
    val sec = ms / 1000.0
    return if (ms % 1000L == 0L) {
        "${ms / 1000L} dtk"
    } else {
        String.format(Locale.US, "%.1f dtk", sec)
    }
}

private fun resolveSlideDisplayName(slide: SlideItem): String {
    val meta = slideMetaFor(slide.type)
    return when {
        slide.title.isNotBlank() -> slide.title
        slide.type == "text" -> slide.content.lineSequence().firstOrNull()?.take(48)?.ifBlank { "Slide Teks" } ?: "Slide Teks"
        else -> meta.label
    }
}

/**
 * Modular Sub-Tab 3.3: Slideshow Info (`slides`).
 * Presents clean sub-entries below Slideshow Info:
 * 1. `Library Slide` (Pengaturan Umum Slideshow + slide CRUD)
 * 2. `State & Mode Tayang Slideshow` (per-state multi-checklist slides + 9 modular HUDs)
 * 3. `Pergantian / Rolling Tampilan`
 */
@Composable
fun SlideSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val slideConfig = settings.slideConfig
    val slideLibrary = remember(settings.slides) {
        val byId = LinkedHashMap<String, SlideItem>()
        for (sys in SlideItem.defaultSystemSlides()) {
            byId[sys.id] = sys
        }
        for (item in settings.slides) {
            if (item.id.isNotBlank()) {
                byId[item.id] = item
            }
        }
        byId.values.toList()
    }

    var activeDrawer by remember { mutableStateOf<String?>(null) } // "library" | "groups" | "states"
    var libraryFilter by remember { mutableStateOf("all") } // "all" | "system" | "custom"
    var customTypeFilter by remember { mutableStateOf("all") } // "all" | "text" | "image" | "video"
    var expandedStateKey by remember { mutableStateOf<String?>(SlideshowTargetState.STANDBY.key) }
    var expandedLibrarySlideId by remember { mutableStateOf<String?>(null) }

    val confirmDelete = rememberDeleteConfirm(actions)

    fun saveLibrary(updatedLibrary: List<SlideItem>) {
        actions.onUpdateSettings { prev ->
            prev.withLibraryAndStates(updatedLibrary)
        }
    }

    fun updateStateConfig(state: SlideshowTargetState, updated: StateSlideshowConfig) {
        actions.onUpdateSettings { prev ->
            val nextMap = prev.stateSlideshows.toMutableMap()
            nextMap[state.key] = updated
            prev.copy(stateSlideshows = nextMap)
        }
    }

    fun deleteLibrarySlide(slideId: String) {
        val target = slideLibrary.firstOrNull { it.id == slideId } ?: return
        if (target.isProtectedSystemSlide()) return
        val slideName = resolveSlideDisplayName(target)
        confirmDelete.request(
            ConfirmRequest(
                title = "Hapus Slide dari Library?",
                message = "Yakin ingin menghapus \"$slideName\" dari Library Slide? Slide ini akan otomatis terhapus dari list slide di semua Mode Tayang.",
                confirmLabel = "Ya, Hapus",
                successMessage = "🗑️ Slide \"$slideName\" dihapus dari Library & semua Mode Tayang.",
                onConfirm = {
                    if (expandedLibrarySlideId == slideId) expandedLibrarySlideId = null
                    actions.onUpdateSettings { prev ->
                        prev.deleteSlideFromLibrary(slideId)
                    }
                }
            )
        )
    }

    fun createSlideItem(type: String): SlideItem {
        val meta = slideMetaFor(type)
        val newId = "slide_${System.currentTimeMillis()}_$type"
        val existingTitles = slideLibrary.map { resolveSlideDisplayName(it).trim().lowercase() }.toSet()
        val autoTitle = if (meta.label.lowercase() !in existingTitles) {
            meta.label
        } else {
            var counter = 2
            while ("${meta.label} #$counter".lowercase() in existingTitles) {
                counter++
            }
            "${meta.label} #$counter"
        }
        val source = when (type) {
            "text" -> SlideItem.SOURCE_CUSTOM_TEXT
            "image", "video" -> SlideItem.SOURCE_UPLOAD
            else -> SlideItem.SOURCE_SYSTEM
        }
        return SlideItem(
            id = newId,
            title = autoTitle,
            content = when (type) {
                "welcome" -> SlideItem.DEFAULT_WELCOME_TEMPLATE
                "analog_clock" -> "Jam Analog Besar"
                "text" -> "Tulis informasi atau pengumuman masjid di sini."
                else -> ""
            },
            type = type,
            source = source,
            duration = if (type == "analog_clock") 20 else slideConfig.defaultDuration.coerceIn(4, 120),
            enabled = true,
            textStyle = SlideTextStyle()
        )
    }

    fun addSlideToLibrary(newSlide: SlideItem) {
        saveLibrary(slideLibrary + newSlide)
        val isNewCustom = newSlide.type in setOf("text", "image", "video")
        if (isNewCustom && libraryFilter == "system") {
            libraryFilter = "custom"
            customTypeFilter = newSlide.type
        } else if (isNewCustom && libraryFilter == "custom" && customTypeFilter != "all" && customTypeFilter != newSlide.type) {
            customTypeFilter = newSlide.type
        } else if (!isNewCustom && libraryFilter == "custom") {
            libraryFilter = "system"
        }
        actions.onPostStatusMessage("✅ Slide '${resolveSlideDisplayName(newSlide)}' berhasil ditambahkan ke Library.")
    }

    // ==================== MAIN SUB-MENU ENTRY (UNDER "SLIDESHOW INFO") ====================
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HybridSectionCard(
            title = "Struktur Pengelolaan Slideshow",
            subtitle = "1. Siapkan Library Slide → 2. Kelola Group Slide + Konten HUD → 3. Hubungkan ke State Slideshow"
        ) {
            HybridNavigationRow(
                label = "1. Library Slide",
                description = "Pengaturan umum slideshow serta kelola semua konten System dan Custom (Text, Image & Video)",
                valueSummary = "${slideLibrary.size} Slide",
                icon = Icons.Default.Collections,
                accentBadgeColor = Color(0xFFC084FC),
                onClick = { activeDrawer = "library" }
            )
            HybridNavigationRow(
                label = "2. Group Slide + Konten HUD",
                description = "Atur Group tampilan Layar Utama (Area Slide) dan Fullscreen beserta posisi 4 sudut & prioritas Konten HUD",
                valueSummary = "${settings.slideGroups.size} Group",
                icon = Icons.Default.Dashboard,
                accentBadgeColor = Color(0xFF38BDF8),
                onClick = { activeDrawer = "groups" }
            )
            HybridNavigationRow(
                label = "3. State Slideshow",
                description = "Panggil Nama Group untuk setiap state tayang serta atur pergantian (rolling) Layar Utama ↔ Fullscreen",
                valueSummary = "${SlideshowTargetState.entries.size} State",
                icon = Icons.Default.Layers,
                accentBadgeColor = Color(0xFF34D399),
                onClick = { activeDrawer = "states" }
            )
        }

        HybridInfoBanner(
            text = "Alur simpel: (1) Kelola konten System & Custom (Text, Image, Video) di Library Slide. (2) Buat Group Slide + Konten HUD untuk Layar Utama & Fullscreen. (3) Panggil Group tersebut di State Slideshow.",
            accentColor = Color(0xFF38BDF8)
        )
    }

    // ==================== LEVEL-3 SIDE DRAWERS ====================
    when (activeDrawer) {
        "library" -> {
            HybridSideDrawer(
                title = "1. Library Slide",
                subtitle = "${slideLibrary.size} slide tersimpan • Filter All, System & Custom (Text, Image, Video)",
                accentColor = Color(0xFFC084FC),
                onDismiss = { activeDrawer = null }
            ) {
                LibrarySlideDrawerContent(
                    settings = settings,
                    slideLibrary = slideLibrary,
                    libraryFilter = libraryFilter,
                    customTypeFilter = customTypeFilter,
                    expandedLibrarySlideId = expandedLibrarySlideId,
                    actions = actions,
                    onFilterChange = { nextFilter ->
                        libraryFilter = nextFilter
                        if (nextFilter != "custom") customTypeFilter = "all"
                    },
                    onCustomTypeFilterChange = { customTypeFilter = it },
                    onToggleExpandSlide = { id ->
                        expandedLibrarySlideId = if (expandedLibrarySlideId == id) null else id
                    },
                    onCreateSlideItem = ::createSlideItem,
                    onAddSlideToLibrary = { slide ->
                        addSlideToLibrary(slide)
                        expandedLibrarySlideId = slide.id
                    },
                    onSaveLibrary = ::saveLibrary,
                    onDeleteSlide = ::deleteLibrarySlide,
                    onResetDefault = {
                        confirmDelete.request(
                            ConfirmRequest(
                                title = "Reset Default Slideshow?",
                                message = "Semua Library Slide kustom dan pengaturan State Slideshow akan dikembalikan ke bawaan (Welcome & Jam Analog).",
                                confirmLabel = "Ya, Reset",
                                successMessage = "🔄 Pengaturan Library & State Slideshow dikembalikan ke default.",
                                onConfirm = {
                                    val defaultsLib = SlideItem.defaultSystemSlides()
                                    val defaultsStates = StateSlideshowConfig.defaultMap()
                                    expandedStateKey = SlideshowTargetState.STANDBY.key
                                    expandedLibrarySlideId = null
                                    actions.onUpdateSettings { prev ->
                                        prev.withLibraryAndStates(defaultsLib, defaultsStates)
                                    }
                                }
                            )
                        )
                    }
                )
            }
        }

        "groups" -> {
            HybridSideDrawer(
                title = "2. Group Slide + Konten HUD",
                subtitle = "${settings.slideGroups.size} group tersimpan • Layar Utama (Area Slide) & Fullscreen",
                accentColor = Color(0xFF38BDF8),
                onDismiss = { activeDrawer = null }
            ) {
                LibraryGroupManagerSection(
                    settings = settings,
                    slideLibrary = slideLibrary,
                    actions = actions
                )
            }
        }

        "states" -> {
            HybridSideDrawer(
                title = "3. State Slideshow",
                subtitle = "${SlideshowTargetState.entries.size} state tayang • Panggil Nama Group & atur Rolling",
                accentColor = Color(0xFF34D399),
                onDismiss = { activeDrawer = null }
            ) {
                StateSlideshowDrawerContent(
                    settings = settings,
                    slideLibrary = slideLibrary,
                    expandedStateKey = expandedStateKey,
                    actions = actions,
                    onToggleExpandState = { key ->
                        expandedStateKey = if (expandedStateKey == key) null else key
                    },
                    onUpdateStateConfig = ::updateStateConfig,
                    onOpenLibraryGroups = {
                        activeDrawer = "groups"
                    }
                )
                RollingSlideshowDrawerContent(
                    settings = settings,
                    actions = actions
                )
            }
        }
    }
}

@Composable
private fun RollingSlideshowDrawerContent(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val standby = settings.standbySlideshow
    val fitri = settings.idulFitri
    val adha = settings.idulAdha

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        HybridSectionCard(
            title = "1. Rolling State Standby",
            subtitle = "Bergantian otomatis antara Layar Utama (Area Slide) dan Slideshow Fullscreen"
        ) {
            HybridToggleRow(
                label = "Aktifkan Rolling Standby (Layar Utama ↔ Fullscreen)",
                description = "Menampilkan slide Fullscreen secara bergantian dengan tampilan Layar Utama",
                checked = standby.enabled,
                onCheckedChange = { v ->
                    actions.onUpdateSettings { it.copy(standbySlideshow = it.standbySlideshow.copy(enabled = v)) }
                }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridNumberStepper(
                    label = "Durasi Layar Utama",
                    value = standby.resolvedDurationMainMinutes(),
                    min = 1,
                    max = 30,
                    step = 1,
                    unit = "menit",
                    enabled = standby.enabled,
                    onValueChange = { v ->
                        actions.onUpdateSettings {
                            it.copy(
                                standbySlideshow = it.standbySlideshow.copy(
                                    durationMainMinutes = v,
                                    durationMain = v * 60
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                HybridNumberStepper(
                    label = "Jumlah Putaran Fullscreen",
                    value = standby.resolvedRepeatCount(),
                    min = 1,
                    max = 10,
                    unit = "putaran",
                    enabled = standby.enabled,
                    onValueChange = { v ->
                        actions.onUpdateSettings { it.copy(standbySlideshow = it.standbySlideshow.copy(repeatCount = v)) }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            HybridToggleRow(
                label = "Tampilkan Card Next Prayer Saat Mendekati Adzan",
                checked = standby.showNextPrayerCard,
                onCheckedChange = { v ->
                    actions.onUpdateSettings { it.copy(standbySlideshow = it.standbySlideshow.copy(showNextPrayerCard = v)) }
                }
            )
            HybridNumberStepper(
                label = "Batas Waktu Muncul Sebelum Adzan",
                value = standby.nextPrayerThresholdMinutes,
                min = 5,
                max = 120,
                step = 5,
                unit = "menit",
                enabled = standby.showNextPrayerCard,
                onValueChange = { v ->
                    actions.onUpdateSettings { it.copy(standbySlideshow = it.standbySlideshow.copy(nextPrayerThresholdMinutes = v)) }
                }
            )
        }

        HybridSectionCard(
            title = "2. Rolling State Idul Fitri",
            subtitle = "Bergantian otomatis antara Layar Utama (menit) dan Fullscreen (putaran slide) selama slot jam Idul Fitri aktif (${if (fitri.enabled) "Mode Aktif" else "Mode Nonaktif"})"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridNumberStepper(
                    label = "Durasi Layar Utama",
                    value = fitri.resolvedStandbyDurationMinutes(),
                    min = 1,
                    max = 30,
                    step = 1,
                    unit = "menit",
                    onValueChange = { v ->
                        actions.onUpdateSettings { prev ->
                            prev.copy(
                                idulFitri = prev.idulFitri.copy(
                                    standbyDurationMinutes = v,
                                    standbyDuration = v * 60
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                HybridNumberStepper(
                    label = "Jumlah Putaran Fullscreen",
                    value = fitri.resolvedRepeatCount(),
                    min = 1,
                    max = 10,
                    unit = "putaran",
                    onValueChange = { v ->
                        actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(repeatCount = v)) }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        HybridSectionCard(
            title = "3. Rolling State Idul Adha",
            subtitle = "Bergantian otomatis antara Layar Utama (menit) dan Fullscreen (putaran slide) selama slot jam Idul Adha aktif (${if (adha.enabled) "Mode Aktif" else "Mode Nonaktif"})"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridNumberStepper(
                    label = "Durasi Layar Utama",
                    value = adha.resolvedStandbyDurationMinutes(),
                    min = 1,
                    max = 30,
                    step = 1,
                    unit = "menit",
                    onValueChange = { v ->
                        actions.onUpdateSettings { prev ->
                            prev.copy(
                                idulAdha = prev.idulAdha.copy(
                                    standbyDurationMinutes = v,
                                    standbyDuration = v * 60
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                HybridNumberStepper(
                    label = "Jumlah Putaran Fullscreen",
                    value = adha.resolvedRepeatCount(),
                    min = 1,
                    max = 10,
                    unit = "putaran",
                    onValueChange = { v ->
                        actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(repeatCount = v)) }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LibrarySlideDrawerContent(
    settings: AppStateSettings,
    slideLibrary: List<SlideItem>,
    libraryFilter: String,
    customTypeFilter: String,
    expandedLibrarySlideId: String?,
    actions: SettingsActions,
    onFilterChange: (String) -> Unit,
    onCustomTypeFilterChange: (String) -> Unit,
    onToggleExpandSlide: (String) -> Unit,
    onCreateSlideItem: (String) -> SlideItem,
    onAddSlideToLibrary: (SlideItem) -> Unit,
    onSaveLibrary: (List<SlideItem>) -> Unit,
    onDeleteSlide: (String) -> Unit,
    onResetDefault: () -> Unit
) {
    val palette = LocalJwsTheme.current
    val slideConfig = settings.slideConfig

    // ==================== 1. PENGATURAN UMUM SLIDESHOW (INSIDE LIBRARY SLIDE) ====================
    HybridSectionCard(
        title = "Pengaturan Umum Slideshow",
        subtitle = "Auto-play, durasi default slide baru, batas resolusi video & reset default",
        headerAction = {
            HybridButton(
                label = "Reset Default",
                icon = Icons.Default.Refresh,
                onClick = onResetDefault
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HybridToggleRow(
                label = "Auto-Play Slideshow",
                description = "Putar group & slide bergantian otomatis sesuai durasi",
                checked = slideConfig.autoPlay,
                onCheckedChange = { v ->
                    actions.onUpdateSettings { it.copy(slideConfig = it.slideConfig.copy(autoPlay = v)) }
                },
                modifier = Modifier.weight(1f)
            )
            HybridNumberStepper(
                label = "Durasi Default Slide",
                value = slideConfig.defaultDuration,
                min = 4,
                max = 120,
                unit = "dtk",
                onValueChange = { v ->
                    actions.onUpdateSettings { it.copy(slideConfig = it.slideConfig.copy(defaultDuration = v)) }
                },
                modifier = Modifier.weight(1f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "BATAS RESOLUSI VIDEO SLIDE",
                color = palette.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            HybridSegmentedRow(
                options = listOf(
                    "720p" to "HD (720p)",
                    "1080p" to "Full HD (1080p)",
                    "4k" to "Ultra HD (4K)",
                    "unlimited" to "Tanpa Batas"
                ),
                selectedId = slideConfig.maxVideoResolution,
                onSelect = { res ->
                    actions.onUpdateSettings { it.copy(slideConfig = it.slideConfig.copy(maxVideoResolution = res)) }
                }
            )
        }
    }

    // ==================== 2. KELOLA LIBRARY SLIDE ====================
    HybridSectionCard(
        title = "Daftar Library Slide (${slideLibrary.size} Slide)",
        subtitle = "Semua slide System, Upload Media (Foto/Video), dan Text Slide dikelola di sini. Menghapus slide di sini otomatis menghapusnya dari semua Group."
    ) {
        // Quick Create / Upload to Library (ONLY in Library Slide)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HybridButton(
                label = "+ Buat Text Slide",
                icon = Icons.Default.TextFields,
                isPrimary = true,
                onClick = { onAddSlideToLibrary(onCreateSlideItem("text")) },
                modifier = Modifier.weight(1f)
            )
            HybridButton(
                label = "+ Upload Gambar",
                icon = Icons.Default.Image,
                isPrimary = true,
                onClick = {
                    actions.onPickImageAsset("slides") { path ->
                        val newId = "slide_img_${System.currentTimeMillis()}"
                        val fileNameTitle = path.substringAfterLast('/')
                            .substringAfter('_')
                            .substringBeforeLast('.')
                            .replace('_', ' ')
                            .ifBlank { "Poster Informasi" }
                        onAddSlideToLibrary(
                            SlideItem(
                                id = newId,
                                title = fileNameTitle,
                                type = "image",
                                source = SlideItem.SOURCE_UPLOAD,
                                imageUrl = path,
                                duration = slideConfig.defaultDuration.coerceIn(4, 120),
                                enabled = true
                            )
                        )
                    }
                },
                modifier = Modifier.weight(1f)
            )
            HybridButton(
                label = "+ Upload Video",
                icon = Icons.Default.Videocam,
                isPrimary = true,
                onClick = {
                    actions.onPickVideoAsset { path, title ->
                        val newId = "slide_vid_${System.currentTimeMillis()}"
                        onAddSlideToLibrary(
                            SlideItem(
                                id = newId,
                                title = title.ifBlank { "Video Informasi" },
                                type = "video",
                                source = SlideItem.SOURCE_UPLOAD,
                                videoUrl = path,
                                duration = 30,
                                enabled = true
                            )
                        )
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }

        // Quick-add System slides
        val systemTypes = SLIDE_TYPE_CATALOG.filter { it.type !in setOf("text", "image", "video") }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            systemTypes.forEach { meta ->
                SlideQuickAddChip(
                    meta = meta,
                    onClick = { onAddSlideToLibrary(onCreateSlideItem(meta.type)) }
                )
            }
        }

        // Filter: All | System | Custom (Text, Image & Video)
        val systemCount = remember(slideLibrary) { slideLibrary.count { it.type !in setOf("text", "image", "video") } }
        val customList = remember(slideLibrary) { slideLibrary.filter { it.type in setOf("text", "image", "video") } }
        val customTextCount = remember(customList) { customList.count { it.type == "text" } }
        val customImageCount = remember(customList) { customList.count { it.type == "image" } }
        val customVideoCount = remember(customList) { customList.count { it.type == "video" } }

        HybridSegmentedRow(
            options = listOf(
                "all" to "All (${slideLibrary.size})",
                "system" to "System ($systemCount)",
                "custom" to "Custom (${customList.size})"
            ),
            selectedId = libraryFilter,
            onSelect = onFilterChange
        )

        if (libraryFilter == "custom") {
            HybridSegmentedRow(
                options = listOf(
                    "all" to "Semua (${customList.size})",
                    "text" to "Text ($customTextCount)",
                    "image" to "Image ($customImageCount)",
                    "video" to "Video ($customVideoCount)"
                ),
                selectedId = customTypeFilter,
                onSelect = onCustomTypeFilterChange
            )
        }

        val filteredSlides = remember(slideLibrary, libraryFilter, customTypeFilter) {
            when (libraryFilter) {
                "system" -> slideLibrary.filter { it.type !in setOf("text", "image", "video") }
                "custom" -> slideLibrary.filter { s ->
                    s.type in setOf("text", "image", "video") &&
                        (customTypeFilter == "all" || s.type == customTypeFilter)
                }
                else -> slideLibrary
            }
        }

        filteredSlides.forEach { slide ->
            val realIdx = slideLibrary.indexOfFirst { it.id == slide.id }
            val isSlideExpanded = expandedLibrarySlideId == slide.id
            SlideAccordionItem(
                index = realIdx.coerceAtLeast(0),
                totalCount = slideLibrary.size,
                slide = slide,
                existingSlideIds = slideLibrary.map { it.id },
                isExpanded = isSlideExpanded,
                assetsRootDir = actions.assetsRootDir,
                onToggleExpand = { onToggleExpandSlide(slide.id) },
                onMove = { delta ->
                    val target = realIdx + delta
                    if (realIdx in slideLibrary.indices && target in slideLibrary.indices) {
                        val list = slideLibrary.toMutableList()
                        val moved = list.removeAt(realIdx)
                        list.add(target, moved)
                        onSaveLibrary(list)
                    }
                },
                onUpdate = { updated ->
                    if (realIdx in slideLibrary.indices) {
                        val list = slideLibrary.toMutableList()
                        val oldId = slideLibrary[realIdx].id
                        list[realIdx] = updated
                        if (oldId != updated.id) {
                            actions.onUpdateSettings { prev ->
                                val remappedGroups = prev.slideGroups.map { grp ->
                                    if (oldId in grp.slideIds) {
                                        grp.copy(slideIds = grp.slideIds.map { if (it == oldId) updated.id else it })
                                    } else {
                                        grp
                                    }
                                }
                                val remappedStates = prev.stateSlideshows.mapValues { (_, st) ->
                                    if (oldId in st.slideIds) {
                                        st.copy(slideIds = st.slideIds.map { if (it == oldId) updated.id else it })
                                    } else {
                                        st
                                    }
                                }
                                prev.copy(
                                    slideGroups = remappedGroups,
                                    stateSlideshows = remappedStates
                                ).withLibraryAndStates(list)
                            }
                            onToggleExpandSlide(updated.id)
                        } else {
                            onSaveLibrary(list)
                        }
                    }
                },
                onDelete = {
                    if (!slide.isProtectedSystemSlide()) {
                        onDeleteSlide(slide.id)
                    }
                },
                onReplaceImage = {
                    actions.onPickImageAsset("slides") { path ->
                        if (realIdx in slideLibrary.indices) {
                            val list = slideLibrary.toMutableList()
                            list[realIdx] = slide.copy(imageUrl = path, source = SlideItem.SOURCE_UPLOAD)
                            onSaveLibrary(list)
                        }
                    }
                },
                onReplaceVideo = {
                    actions.onPickVideoAsset { path, title ->
                        if (realIdx in slideLibrary.indices) {
                            val list = slideLibrary.toMutableList()
                            list[realIdx] = slide.copy(
                                videoUrl = path,
                                source = SlideItem.SOURCE_UPLOAD,
                                title = slide.title.ifBlank { title }
                            )
                            onSaveLibrary(list)
                        }
                    }
                }
            )
        }
    }
}

private fun isAreaDisplayGroup(group: SlideshowGroup): Boolean =
    group.isAreaDisplaySurface()

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LibraryGroupManagerSection(
    settings: AppStateSettings,
    slideLibrary: List<SlideItem>,
    actions: SettingsActions
) {
    val groups = settings.slideGroups
    var displayModeTab by remember { mutableStateOf("area") } // "area" | "fullscreen"
    val isFullscreenTab = displayModeTab == "fullscreen"

    val areaGroups = remember(groups) { groups.filter { isAreaDisplayGroup(it) } }
    val fullscreenGroups = remember(groups) { groups.filter { !isAreaDisplayGroup(it) } }
    val filteredGroups = if (isFullscreenTab) fullscreenGroups else areaGroups

    var selectedGroupId by remember(filteredGroups) {
        mutableStateOf(filteredGroups.firstOrNull()?.id)
    }
    LaunchedEffect(filteredGroups) {
        if (filteredGroups.isEmpty()) {
            selectedGroupId = null
        } else if (selectedGroupId == null || filteredGroups.none { it.id == selectedGroupId }) {
            selectedGroupId = filteredGroups.first().id
        }
    }

    val selectedGroup = remember(filteredGroups, selectedGroupId) {
        filteredGroups.firstOrNull { it.id == selectedGroupId }
    }

    fun updateGroup(updated: SlideshowGroup) {
        actions.onUpdateSettings { prev ->
            prev.withLibraryAndGroups(
                updatedLibrary = slideLibrary,
                updatedGroups = prev.slideGroups.map { if (it.id == updated.id) updated else it }
            )
        }
    }

    GroupTabBar(
        tabs = listOf(
            GroupTabSpec("area", "1. Group Tampilan Layar Utama (Area Slide) (${areaGroups.size})", Icons.Default.Monitor),
            GroupTabSpec("fullscreen", "2. Group Tampilan Fullscreen (${fullscreenGroups.size})", Icons.Default.Layers)
        ),
        selectedId = displayModeTab,
        onSelect = { displayModeTab = it }
    )

    HybridInfoBanner(
        text = if (isFullscreenTab) {
            "Kelola Nama Group, List Slide, dan seluruh Konten HUD untuk tampilan Fullscreen."
        } else {
            "Kelola Nama Group, List Slide, dan Konten HUD khusus untuk tampilan Layar Utama (Area Slide)."
        },
        accentColor = Color(0xFF38BDF8)
    )

    HybridSectionCard(
        title = if (isFullscreenTab) {
            "Daftar Group Tampilan Fullscreen (${filteredGroups.size})"
        } else {
            "Daftar Group Tampilan Layar Utama / Area Slide (${filteredGroups.size})"
        },
        subtitle = "Setiap group memiliki Nama Group, List Slide (centang), dan Konten HUD",
        headerAction = {
            HybridButton(
                label = "Tambah Group",
                icon = Icons.Default.Add,
                isPrimary = true,
                onClick = {
                    val newId = "group_${System.currentTimeMillis()}"
                    val newName = if (isFullscreenTab) {
                        "Group Fullscreen ${filteredGroups.size + 1}"
                    } else {
                        "Group Layar Utama ${filteredGroups.size + 1}"
                    }
                    val defaultSlides = slideLibrary.filter { it.showInSlideshow }.map { it.id }
                    val newGroup = SlideshowGroup(
                        id = newId,
                        name = newName,
                        enabled = true,
                        slideIds = defaultSlides,
                        slides = slideLibrary.filter { it.id in defaultSlides },
                        displayArea = if (isFullscreenTab) SlideshowDisplayArea.FULLSCREEN.key else SlideshowDisplayArea.SLIDESHOW_BOX.key,
                        targetStates = emptyList(),
                        hudItems = StateSlideshowConfig.defaultHudItemsForState(
                            if (isFullscreenTab) "standby_slideshow" else SlideshowTargetState.STANDBY.key
                        )
                    )
                    actions.onUpdateSettings { prev ->
                        prev.withLibraryAndGroups(slideLibrary, prev.slideGroups + newGroup)
                    }
                    selectedGroupId = newId
                }
            )
        }
    ) {
        if (filteredGroups.isEmpty()) {
            Text(
                text = if (isFullscreenTab) {
                    "Belum ada Group Tampilan Fullscreen. Klik \"Tambah Group\" untuk membuat group baru."
                } else {
                    "Belum ada Group Tampilan Layar Utama (Area Slide). Klik \"Tambah Group\" untuk membuat group baru."
                },
                color = Color(0xFF94A3B8),
                fontSize = 13.sp
            )
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredGroups.forEach { grp ->
                    val isSelected = grp.id == selectedGroup?.id
                    HybridButton(
                        label = "${grp.name.ifBlank { "Group Tanpa Nama" }} (${grp.resolvedSlideIds().size} slide)",
                        isPrimary = isSelected,
                        onClick = { selectedGroupId = grp.id }
                    )
                }
            }
        }
    }

    if (selectedGroup != null) {
        val groupConfig = remember(selectedGroup) {
            StateSlideshowConfig(
                stateKey = selectedGroup.id,
                enabled = selectedGroup.enabled,
                groupId = selectedGroup.id,
                slideIds = selectedGroup.resolvedSlideIds(),
                overlayIds = selectedGroup.overlayIds,
                hudItems = selectedGroup.hudItems.ifEmpty {
                    StateSlideshowConfig.defaultHudItemsForState("standby_slideshow")
                }
            )
        }
        val resolvedSlides = remember(groupConfig.slideIds, slideLibrary) {
            groupConfig.resolvedSlides(slideLibrary)
        }

        HybridSectionCard(
            title = "Pengaturan Group: ${selectedGroup.name.ifBlank { "Group Tanpa Nama" }}",
            subtitle = "Nama group, daftar slide, dan seluruh Tambahan Konten HUD",
            headerAction = {
                HybridButton(
                    label = "Hapus Group",
                    icon = Icons.Default.Delete,
                    onClick = {
                        actions.onUpdateSettings { prev ->
                            val remaining = prev.slideGroups.filterNot { it.id == selectedGroup.id }
                            val clearedStates = prev.stateSlideshows.mapValues { (_, cfg) ->
                                val nextGroupIds = cfg.groupIds.filterNot { it == selectedGroup.id }
                                val nextAreaIds = cfg.areaGroupIds.filterNot { it == selectedGroup.id }
                                cfg.copy(
                                    groupId = if (cfg.groupId == selectedGroup.id) nextGroupIds.firstOrNull() else cfg.groupId,
                                    areaGroupId = if (cfg.areaGroupId == selectedGroup.id) nextAreaIds.firstOrNull() else cfg.areaGroupId,
                                    groupIds = nextGroupIds,
                                    areaGroupIds = nextAreaIds
                                )
                            }
                            prev.copy(slideGroups = remaining, stateSlideshows = clearedStates)
                        }
                    }
                )
            }
        ) {
            HybridTextInput(
                label = "Nama Group Slideshow",
                value = selectedGroup.name,
                onValueChange = { newName ->
                    updateGroup(selectedGroup.copy(name = newName))
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar Slide Group (${resolvedSlides.size} dipilih):",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                HybridButton(
                    label = "Pilih Semua",
                    onClick = {
                        val allIds = slideLibrary.map { it.id }
                        updateGroup(selectedGroup.copy(slideIds = allIds, slides = slideLibrary))
                    }
                )
                HybridButton(
                    label = "Kosongkan",
                    onClick = {
                        updateGroup(selectedGroup.copy(slideIds = emptyList(), slides = emptyList()))
                    }
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                slideLibrary.forEach { slide ->
                    val selected = slide.id in groupConfig.slideIds
                    HybridButton(
                        label = "${if (selected) "✓ " else ""}${resolveSlideDisplayName(slide)} (${slide.id})",
                        isPrimary = selected,
                        onClick = {
                            val nextIds = if (selected) {
                                groupConfig.slideIds.filterNot { it == slide.id }
                            } else {
                                groupConfig.slideIds + slide.id
                            }
                            updateGroup(
                                selectedGroup.copy(
                                    slideIds = nextIds,
                                    slides = slideLibrary.filter { it.id in nextIds }
                                )
                            )
                        }
                    )
                }
            }

            StateHudEditor(
                config = groupConfig,
                floatingOverlays = settings.floatingOverlays,
                isAreaMode = !isFullscreenTab,
                onUpdateConfig = { nextCfg ->
                    updateGroup(
                        selectedGroup.copy(
                            slideIds = nextCfg.slideIds,
                            overlayIds = nextCfg.overlayIds,
                            hudItems = nextCfg.hudItems
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun StateSlideshowDrawerContent(
    settings: AppStateSettings,
    slideLibrary: List<SlideItem>,
    expandedStateKey: String?,
    actions: SettingsActions,
    onToggleExpandState: (String) -> Unit,
    onUpdateStateConfig: (SlideshowTargetState, StateSlideshowConfig) -> Unit,
    onOpenLibraryGroups: () -> Unit
) {
    HybridInfoBanner(
        text = "Pilih dan panggil Nama Group yang sudah dikelola di 2. Group Slide + Konten HUD. Pengaturan slide & Konten HUD tidak perlu diatur ulang di sini.",
        accentColor = Color(0xFF38BDF8)
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        HybridButton(
            label = "Kelola Group Slide + Konten HUD",
            icon = Icons.Default.Dashboard,
            isPrimary = true,
            onClick = onOpenLibraryGroups
        )
    }
    SlideshowTargetState.entries.forEach { targetState ->
        val config = remember(settings, targetState) {
            settings.resolveStateSlideshow(targetState)
        }
        StateSlideshowAccordionCard(
            targetState = targetState,
            config = config,
            settings = settings,
            slideLibrary = slideLibrary,
            isExpanded = expandedStateKey == targetState.key,
            onToggleExpand = { onToggleExpandState(targetState.key) },
            onUpdateConfig = { updated -> onUpdateStateConfig(targetState, updated) },
            onToggleGroup = { groupId, isAreaSlide ->
                actions.onUpdateSettings { prev ->
                    val resolved = prev.resolveStateSlideshow(targetState, isAreaSlide = isAreaSlide)
                    val currentIds = resolved.resolvedGroupIds(isAreaSlide = isAreaSlide)
                    val nextIds = if (groupId in currentIds) {
                        currentIds.filterNot { it == groupId }
                    } else {
                        currentIds + groupId
                    }
                    prev.assignGroupsToState(targetState.key, nextIds, isAreaSlide = isAreaSlide)
                }
            },
            onSelectDefault = { isAreaSlide ->
                actions.onUpdateSettings { prev ->
                    prev.assignGroupsToState(targetState.key, emptyList(), isAreaSlide = isAreaSlide)
                }
            },
            onOpenLibraryGroups = onOpenLibraryGroups
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StateSlideshowAccordionCard(
    targetState: SlideshowTargetState,
    config: StateSlideshowConfig,
    settings: AppStateSettings,
    slideLibrary: List<SlideItem>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onUpdateConfig: (StateSlideshowConfig) -> Unit,
    onToggleGroup: (String, Boolean) -> Unit,
    onSelectDefault: (Boolean) -> Unit,
    onOpenLibraryGroups: () -> Unit
) {
    val palette = LocalJwsTheme.current
    var activeSurface by remember(targetState.key) {
        mutableStateOf(if (targetState.supportsDualPresentation) "area" else "fullscreen")
    }
    val isAreaSurface = targetState.supportsDualPresentation && activeSurface == "area"
    val surfaceConfig = remember(settings, targetState, isAreaSurface) {
        settings.resolveStateSlideshow(targetState, isAreaSlide = isAreaSurface)
    }
    val resolvedSlides = remember(surfaceConfig.slideIds, slideLibrary) {
        surfaceConfig.resolvedSlides(slideLibrary)
    }
    val selectedGroupIds = remember(surfaceConfig, isAreaSurface) {
        surfaceConfig.resolvedGroupIds(isAreaSlide = isAreaSurface)
    }
    val selectedGroups = remember(settings.slideGroups, selectedGroupIds) {
        selectedGroupIds.mapNotNull { gid -> settings.slideGroups.firstOrNull { it.id == gid } }
    }
    val isDefault = selectedGroups.isEmpty()
    val groupBadgeLabel = when {
        isDefault -> "Default (Semua Group)"
        selectedGroups.size == 1 -> selectedGroups[0].name.ifBlank { "Group" }
        else -> "${selectedGroups.size} Group"
    }
    val activeHudCount = remember(config.hudItems, targetState.supportsHud) {
        if (!targetState.supportsHud) 0 else config.normalizedHudItems().count { it.visible }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TvSurfaceRow)
            .border(
                width = if (isExpanded) 1.5.dp else 1.dp,
                color = if (isExpanded) Color(0xFFC084FC).copy(alpha = 0.65f) else TvSurfaceBorder,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleExpand() }
                .focusable()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (config.enabled) Color(0xFFC084FC).copy(alpha = 0.16f) else TvSurfaceBorder.copy(alpha = 0.25f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Slideshow,
                    contentDescription = null,
                    tint = if (config.enabled) Color(0xFFC084FC) else Color(0xFF64748B),
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = targetState.label,
                        color = if (config.enabled) Color.White else Color(0xFF64748B),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFC084FC).copy(alpha = 0.16f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = groupBadgeLabel,
                            color = Color(0xFFC084FC),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF38BDF8).copy(alpha = 0.14f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${resolvedSlides.size} Slide",
                            color = Color(0xFF38BDF8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (targetState.supportsHud) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.14f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$activeHudCount HUD",
                                color = Color(0xFF10B981),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = if (config.enabled) {
                        "Group: $groupBadgeLabel • ${surfaceConfig.totalDurationSecondsFor(settings)} dtk total siklus"
                    } else {
                        "State dinonaktifkan"
                    },
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.Tune,
                contentDescription = null,
                tint = if (isExpanded) palette.accent else Color(0xFF94A3B8),
                modifier = Modifier.size(22.dp)
            )
        }

        if (isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TvSurfaceCanvas.copy(alpha = 0.45f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HybridToggleRow(
                    label = "Aktifkan Slideshow pada State ${targetState.label}",
                    description = "Jika nonaktif pada state khusus (Jum'at/Tarawih/Hari Raya), sistem menampilkan tampilan bawaan state tersebut",
                    checked = config.enabled,
                    onCheckedChange = { enabled ->
                        onUpdateConfig(config.copy(enabled = enabled))
                    }
                )

                if (targetState.supportsDualPresentation) {
                    GroupTabBar(
                        tabs = listOf(
                            GroupTabSpec("area", "1. Layar Utama (Area Slide)", Icons.Default.Monitor),
                            GroupTabSpec("fullscreen", "2. Slide Fullscreen", Icons.Default.Layers)
                        ),
                        selectedId = activeSurface,
                        onSelect = { activeSurface = it }
                    )
                }

                if (!targetState.supportsHud) {
                    HybridInfoBanner(
                        text = "State ${targetState.label} hanya memutar daftar slide dari Group yang dipanggil tanpa Tambahan Konten HUD.",
                        accentColor = Color(0xFFFBBF24)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAreaSurface) {
                            "Panggil Group Tampilan Layar Utama (Area Slide):"
                        } else {
                            "Panggil Group Tampilan Fullscreen:"
                        },
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    HybridButton(
                        label = "Kelola Group di Library",
                        icon = Icons.Default.Dashboard,
                        onClick = onOpenLibraryGroups
                    )
                }

                val matchingGroups = settings.slideGroups.filter { grp ->
                    if (isAreaSurface) isAreaDisplayGroup(grp) else !isAreaDisplayGroup(grp)
                }
                val activeMatchingCount = matchingGroups.count { it.enabled }
                val effectiveGroups = if (isDefault) matchingGroups.filter { it.enabled } else selectedGroups
                val effectiveSlideCount = effectiveGroups.flatMap { it.resolvedSlideIds() }.distinct().size
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HybridButton(
                        label = (if (isDefault) "✓ " else "") + "Default (Semua Group • $activeMatchingCount aktif)",
                        isPrimary = isDefault,
                        onClick = { onSelectDefault(isAreaSurface) }
                    )
                    matchingGroups.forEach { grp ->
                        val isSelected = selectedGroups.any { it.id == grp.id }
                        HybridButton(
                            label = (if (isSelected) "☑ " else "☐ ") + "${grp.name.ifBlank { "Group" }} (${grp.resolvedSlideIds().size} slide)",
                            isPrimary = isSelected,
                            onClick = { onToggleGroup(grp.id, isAreaSurface) }
                        )
                    }
                }
                if (effectiveGroups.isNotEmpty()) {
                    val summaryText = if (isDefault) {
                        "Ringkasan Default — Semua Group (${effectiveGroups.size}): ${effectiveGroups.joinToString(", ") { it.name.ifBlank { "Group" } }} • $effectiveSlideCount slide"
                    } else {
                        "Ringkasan ${effectiveGroups.size} Group Dipanggil: ${effectiveGroups.joinToString(", ") { it.name.ifBlank { "Group" } }} • $effectiveSlideCount slide"
                    }
                    HybridInfoBanner(
                        text = summaryText,
                        accentColor = Color(0xFFC084FC)
                    )
                }
                if (matchingGroups.isEmpty()) {
                    Text(
                        text = if (isAreaSurface) {
                            "Belum ada Group Tampilan Layar Utama (Area Slide) di Library."
                        } else {
                            "Belum ada Group Tampilan Fullscreen di Library."
                        },
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StateHudEditor(
    config: StateSlideshowConfig,
    floatingOverlays: List<FloatingOverlayItem>,
    isAreaMode: Boolean = false,
    onUpdateConfig: (StateSlideshowConfig) -> Unit
) {
    val normalizedHuds = remember(config.hudItems) { config.normalizedHudItems() }
    val visibleHudDefs = remember(normalizedHuds, isAreaMode) {
        if (isAreaMode) {
            normalizedHuds.filter { it.widgetType in HudWidgetType.AREA_HUD_WIDGET_TYPES }
        } else {
            normalizedHuds
        }
    }
    val hudPlan = remember(config) { resolveHudLayoutPlan(config) }

    fun updateHudItem(type: HudWidgetType, transform: (HudItemConfig) -> HudItemConfig) {
        val nextList = normalizedHuds.map { item ->
            if (item.type == type.key) transform(item) else item
        }
        onUpdateConfig(config.copy(hudItems = nextList))
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HybridInfoBanner(
            text = if (isAreaMode) {
                "Konten HUD khusus Layar Utama (Area Slide): QR Infaq, QR Keuangan, dan List Overlay."
            } else {
                "Atur Tampil/Hide, Posisi 6 Slot, dan Prioritas (1 = tertinggi). Jika 2+ HUD berada di posisi yang sama, HUD berprioritas lebih rendah otomatis digeser agar tidak saling menimpa."
            },
            accentColor = Color(0xFF10B981)
        )

        visibleHudDefs.forEach { hud ->
            val widget = hud.widgetType ?: return@forEach
            val cornerEntries = hudPlan.entriesFor(hud.normalizedPosition)
            val resolvedEntry = cornerEntries.firstOrNull { it.widget == widget }
            val higherOwner = if (resolvedEntry?.isShifted == true) {
                cornerEntries.firstOrNull()?.widget?.label
            } else null

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TvSurfaceRow)
                    .border(
                        width = 1.dp,
                        color = if (hud.visible) Color(0xFF10B981).copy(alpha = 0.55f) else TvSurfaceBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = widget.label,
                            color = if (hud.visible) Color.White else Color(0xFF94A3B8),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        val statusText = when {
                            !hud.visible -> "Disembunyikan (Hide)"
                            widget == HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL -> {
                                val edge = if (hud.normalizedPosition.startsWith("top")) {
                                    "Tepi Atas (Full Width)"
                                } else {
                                    "Tepi Bawah (Full Width)"
                                }
                                "Tampil • $edge • Prioritas #${hud.normalizedPriority}"
                            }
                            higherOwner != null ->
                                "Tampil • ${SlideshowGroup.cornerPositionLabel(hud.normalizedPosition)} • Prioritas #${hud.normalizedPriority} (Digeser dari $higherOwner)"
                            else ->
                                "Tampil • ${SlideshowGroup.cornerPositionLabel(hud.normalizedPosition)} • Prioritas #${hud.normalizedPriority}"
                        }
                        Text(
                            text = statusText,
                            color = if (higherOwner != null) Color(0xFFFBBF24) else Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }

                    HybridButton(
                        label = if (hud.visible) "Tampil" else "Hide",
                        isPrimary = hud.visible,
                        onClick = {
                            updateHudItem(widget) { it.copy(visible = !it.visible) }
                        }
                    )
                }

                if (hud.visible) {
                    Text(
                        text = "POSISI HUD",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    HybridSegmentedRow(
                        options = listOf(
                            SlideshowGroup.POS_TOP_LEFT to "Kiri Atas",
                            SlideshowGroup.POS_TOP_CENTER to "Tengah Atas",
                            SlideshowGroup.POS_TOP_RIGHT to "Kanan Atas",
                            SlideshowGroup.POS_BOTTOM_LEFT to "Kiri Bawah",
                            SlideshowGroup.POS_BOTTOM_CENTER to "Tengah Bawah",
                            SlideshowGroup.POS_BOTTOM_RIGHT to "Kanan Bawah"
                        ),
                        selectedId = hud.normalizedPosition,
                        onSelect = { pos ->
                            updateHudItem(widget) { it.copy(position = pos) }
                        }
                    )

                    HybridNumberStepper(
                        label = "Prioritas Posisi (1 = Utama / Tidak Digeser)",
                        value = hud.normalizedPriority,
                        min = 1,
                        max = 9,
                        unit = "",
                        onValueChange = { p ->
                            updateHudItem(widget) { it.copy(priority = p) }
                        }
                    )

                    if (widget == HudWidgetType.LIST_OVERLAY) {
                        Text(
                            text = "Pilih Item Overlay yang Tampil (${config.overlayIds.size} dipilih):",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (floatingOverlays.isEmpty()) {
                            Text(
                                text = "Belum ada item Floating Overlay. Tambahkan di menu Tampilan → Floating Overlay.",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp
                            )
                        } else {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                floatingOverlays.forEach { item ->
                                    val selected = item.id in config.overlayIds
                                    HybridButton(
                                        label = (if (selected) "✓ " else "") + item.title.ifBlank { item.message.take(24) },
                                        isPrimary = selected,
                                        onClick = {
                                            val nextIds = if (selected) {
                                                config.overlayIds.filterNot { it == item.id }
                                            } else {
                                                config.overlayIds + item.id
                                            }
                                            onUpdateConfig(config.copy(overlayIds = nextIds))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class GroupTabSpec(
    val id: String,
    val label: String,
    val icon: ImageVector
)

@Composable
private fun GroupTabBar(
    tabs: List<GroupTabSpec>,
    selectedId: String,
    isSubLevel: Boolean = false,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSubLevel) TvSurfaceCanvas else TvSurfaceRow.copy(alpha = 0.7f))
            .border(1.dp, TvSurfaceBorder, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tabs.forEach { tab ->
            val isSelected = tab.id == selectedId
            val focusRequester = remember { FocusRequester() }
            var isFocused by remember { mutableStateOf(false) }

            val activeAccent = if (isSubLevel) Color(0xFFC084FC) else TvFocusCyan
            val bgColor = when {
                isSelected && isFocused -> activeAccent.copy(alpha = 0.30f)
                isSelected -> activeAccent.copy(alpha = 0.20f)
                isFocused -> TvSurfaceRowFocused
                else -> Color.Transparent
            }
            val borderColor = when {
                isFocused -> TvFocusCyan
                isSelected -> activeAccent.copy(alpha = 0.85f)
                else -> Color.Transparent
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bgColor)
                    .border(
                        width = if (isFocused) 2.5.dp else if (isSelected) 1.5.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(9.dp)
                    )
                    .focusRequester(focusRequester)
                    .syncHoverToFocus(focusRequester)
                    .onFocusChanged { isFocused = it.isFocused }
                    .focusable()
                    .clickable { onSelect(tab.id) }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = null,
                    tint = if (isSelected || isFocused) activeAccent else Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = tab.label,
                    color = if (isSelected || isFocused) Color(0xFFF8FAFC) else Color(0xFF94A3B8),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LibrarySlidePickChip(
    orderNumber: Int?,
    slideName: String,
    durationSec: Int,
    badge: String,
    accent: Color,
    isDisabledInLibrary: Boolean,
    onToggle: () -> Unit
) {
    val isSelected = orderNumber != null
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isSelected) accent.copy(alpha = 0.22f) else TvSurfaceRow.copy(alpha = 0.85f)
            )
            .border(
                width = if (isFocused) 2.5.dp else if (isSelected) 1.5.dp else 1.dp,
                color = when {
                    isFocused -> TvFocusCyan
                    isSelected -> accent
                    else -> TvSurfaceBorder
                },
                shape = RoundedCornerShape(10.dp)
            )
            .focusRequester(focusRequester)
            .syncHoverToFocus(focusRequester)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onToggle() }
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (orderNumber != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "#$orderNumber",
                    color = Color(0xFF04111E),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(accent.copy(alpha = 0.16f))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = badge,
                color = accent,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black
            )
        }
        Text(
            text = if (isDisabledInLibrary) "$slideName (OFF)" else slideName,
            color = if (isSelected) Color.White else Color(0xFFCBD5E1),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${durationSec}d",
            color = if (isSelected) Color(0xFF6EE7B7) else Color(0xFF64748B),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun SlideQuickAddChip(
    meta: SlideTypeMeta,
    onClick: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isFocused) meta.accent.copy(alpha = 0.30f) else meta.accent.copy(alpha = 0.12f)
            )
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) TvFocusCyan else meta.accent.copy(alpha = 0.38f),
                shape = RoundedCornerShape(10.dp)
            )
            .focusRequester(focusRequester)
            .syncHoverToFocus(focusRequester)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = meta.icon,
            contentDescription = null,
            tint = meta.accent,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = "+ ${meta.label}",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SlideAccordionItem(
    index: Int,
    totalCount: Int,
    slide: SlideItem,
    existingSlideIds: List<String> = emptyList(),
    isExpanded: Boolean,
    assetsRootDir: File?,
    onToggleExpand: () -> Unit,
    onMove: (Int) -> Unit,
    onUpdate: (SlideItem) -> Unit,
    onDelete: () -> Unit,
    onReplaceImage: () -> Unit,
    onReplaceVideo: () -> Unit
) {
    val palette = LocalJwsTheme.current
    val meta = slideMetaFor(slide.type)
    val displayTitle = remember(slide.title, slide.content, slide.type) {
        resolveSlideDisplayName(slide)
    }
    var idDraft by remember(slide.id) { mutableStateOf(slide.id) }
    var idError by remember(slide.id) { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isExpanded) TvSurfacePane else TvSurfaceRow.copy(alpha = 0.82f))
            .border(
                width = if (isExpanded) 2.dp else 1.dp,
                color = if (isExpanded) meta.accent.copy(alpha = 0.8f) else TvSurfaceBorder,
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        // Compact Summary Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (slide.type == "image" && slide.imageUrl.isNotBlank()) {
                MediaPreviewImageBox(
                    rawPath = slide.imageUrl,
                    assetsRootDir = assetsRootDir,
                    contentDescription = displayTitle,
                    emptyLabel = "IMG",
                    modifier = Modifier
                        .width(72.dp)
                        .height(42.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(meta.accent.copy(alpha = 0.18f))
                        .border(1.dp, meta.accent.copy(alpha = 0.45f), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = meta.icon,
                        contentDescription = null,
                        tint = meta.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "#${index + 1}",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(meta.accent.copy(alpha = 0.18f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = meta.shortBadge,
                            color = meta.accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Text(
                        text = displayTitle,
                        color = if (slide.enabled) Color(0xFFF8FAFC) else Color(0xFF64748B),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Text(
                    text = "Durasi: ${slide.duration} dtk • ${if (slide.enabled) "Aktif" else "Nonaktif"} • ID: ${slide.id}",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (index > 0) {
                    HybridButton(label = "", icon = Icons.Default.ArrowUpward, onClick = { onMove(-1) })
                }
                if (index < totalCount - 1) {
                    HybridButton(label = "", icon = Icons.Default.ArrowDownward, onClick = { onMove(1) })
                }
                HybridButton(
                    label = if (slide.enabled) "ON" else "OFF",
                    isPrimary = slide.enabled,
                    onClick = { onUpdate(slide.copy(enabled = !slide.enabled)) }
                )
                HybridButton(
                    label = if (isExpanded) "Tutup" else "Edit",
                    icon = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.Edit,
                    isPrimary = isExpanded,
                    onClick = onToggleExpand
                )
                if (!slide.isProtectedSystemSlide()) {
                    HybridButton(label = "", icon = Icons.Default.Delete, isDanger = true, onClick = onDelete)
                }
            }
        }

        // Expanded Slide Editor
        if (isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TvSurfaceCanvas.copy(alpha = 0.65f))
                    .border(1.dp, TvSurfaceBorder.copy(alpha = 0.7f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    HybridTextInput(
                        label = "Nama / Judul Slide",
                        value = slide.title,
                        placeholder = meta.label,
                        onValueChange = { onUpdate(slide.copy(title = it)) },
                        modifier = Modifier.weight(1.3f)
                    )
                    HybridNumberStepper(
                        label = "Durasi Tampil",
                        value = slide.duration,
                        min = 4,
                        max = 120,
                        unit = "dtk",
                        onValueChange = { onUpdate(slide.copy(duration = it)) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // ID Slide Editor (untuk identifikasi unik saat memilih slide di Group Slide)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    HybridTextInput(
                        label = "ID Slide (Huruf, angka, _ atau -)",
                        value = idDraft,
                        placeholder = "contoh: promo_ramadhan",
                        onValueChange = {
                            idDraft = it
                            idError = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (idDraft.trim() != slide.id) {
                        HybridButton(
                            label = "Terapkan ID",
                            isPrimary = true,
                            onClick = {
                                val sanitized = idDraft.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_")
                                when {
                                    sanitized.isBlank() -> {
                                        idError = "ID slide tidak boleh kosong."
                                        idDraft = slide.id
                                    }
                                    sanitized != slide.id && sanitized in existingSlideIds -> {
                                        idError = "ID \"$sanitized\" sudah dipakai slide lain."
                                    }
                                    else -> {
                                        idError = null
                                        idDraft = sanitized
                                        if (sanitized != slide.id) {
                                            onUpdate(slide.copy(id = sanitized))
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
                if (idError != null) {
                    Text(
                        text = idError!!,
                        color = Color(0xFFF87171),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                when (slide.type) {
                    "welcome" -> {
                        HybridTextInput(
                            label = "Teks Sambutan (5 baris • dukung {{Nama Masjid}} & {{Alamat Masjid}})",
                            value = slide.content,
                            placeholder = SlideItem.DEFAULT_WELCOME_TEMPLATE,
                            singleLine = false,
                            onValueChange = { onUpdate(slide.copy(content = it)) }
                        )
                        HybridInfoBanner(
                            text = "Tips: Baris 1 = Sapaan, Baris 2 = {{Nama Masjid}}, Baris 3 = {{Alamat Masjid}}, Baris 4 & 5 = Pesan ketertiban masjid.",
                            accentColor = Color(0xFF10B981)
                        )
                    }

                    "text" -> {
                        TextSlideContentEditor(
                            slide = slide,
                            onUpdate = onUpdate
                        )
                    }

                    "image" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MediaPreviewImageBox(
                                rawPath = slide.imageUrl,
                                assetsRootDir = assetsRootDir,
                                contentDescription = displayTitle,
                                modifier = Modifier
                                    .width(240.dp)
                                    .height(135.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (slide.imageUrl.isNotBlank()) {
                                        "File aktif: ${slide.imageUrl.substringAfterLast('/')}"
                                    } else {
                                        "Belum ada file gambar dipilih."
                                    },
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                HybridButton(
                                    label = if (slide.imageUrl.isBlank()) "Pilih Gambar" else "Ganti Gambar",
                                    icon = Icons.Default.Upload,
                                    isPrimary = true,
                                    onClick = onReplaceImage
                                )
                            }
                        }
                    }

                    "video" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HybridInfoBanner(
                                text = "Video Aktif: ${slide.videoUrl.substringAfterLast('/').ifBlank { "(Belum dipilih)" }} — diputar otomatis tanpa suara (loop).",
                                accentColor = Color(0xFFC084FC),
                                modifier = Modifier.weight(1f)
                            )
                            HybridButton(
                                label = "Ganti Video",
                                icon = Icons.Default.Upload,
                                isPrimary = true,
                                onClick = onReplaceVideo
                            )
                        }
                        HybridTextInput(
                            label = "Keterangan Bawah Video (Opsional)",
                            value = slide.content,
                            onValueChange = { onUpdate(slide.copy(content = it)) }
                        )
                    }

                    else -> {
                        HybridInfoBanner(
                            text = meta.systemInfoText.ifBlank {
                                "Slide sistem otomatis ini menampilkan data langsung dari pengaturan terkait."
                            },
                            accentColor = meta.accent
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TextSlideContentEditor(
    slide: SlideItem,
    onUpdate: (SlideItem) -> Unit
) {
    val palette = LocalJwsTheme.current
    val style = slide.textStyle

    fun updateStyle(transform: (SlideTextStyle) -> SlideTextStyle) {
        onUpdate(slide.copy(textStyle = transform(style)))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HybridTextInput(
            label = "Isi Teks Pengumuman",
            value = slide.content,
            placeholder = "Tulis teks slide pengumuman di sini...",
            singleLine = false,
            onValueChange = { onUpdate(slide.copy(content = it)) }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(TvSurfacePane)
                .border(1.dp, TvSurfaceBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "FORMAT & GAYA TEKS",
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HybridButton(
                    label = "Bold",
                    icon = Icons.Default.FormatBold,
                    isPrimary = style.bold,
                    onClick = { updateStyle { it.copy(bold = !it.bold) } }
                )
                HybridButton(
                    label = "Italic",
                    icon = Icons.Default.FormatItalic,
                    isPrimary = style.italic,
                    onClick = { updateStyle { it.copy(italic = !it.italic) } }
                )
                HybridButton(
                    label = "Kiri",
                    icon = Icons.AutoMirrored.Filled.FormatAlignLeft,
                    isPrimary = style.textAlign == "left",
                    onClick = { updateStyle { it.copy(textAlign = "left") } }
                )
                HybridButton(
                    label = "Tengah",
                    icon = Icons.Default.FormatAlignCenter,
                    isPrimary = style.textAlign == "center",
                    onClick = { updateStyle { it.copy(textAlign = "center") } }
                )
                HybridButton(
                    label = "Kanan",
                    icon = Icons.AutoMirrored.Filled.FormatAlignRight,
                    isPrimary = style.textAlign == "right",
                    onClick = { updateStyle { it.copy(textAlign = "right") } }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ukuran:", color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    FONT_SIZE_PRESETS.forEach { (key, lbl) ->
                        HybridButton(
                            label = lbl,
                            isPrimary = style.fontSize == key,
                            onClick = { updateStyle { it.copy(fontSize = key) } }
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Warna:", color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    TEXT_COLOR_PRESETS.forEach { (hex, color) ->
                        val isPicked = style.fontColor.equals(hex, ignoreCase = true)
                        val focusRequester = remember { FocusRequester() }
                        var focused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (focused) 3.dp else if (isPicked) 2.5.dp else 1.dp,
                                    color = if (focused) TvFocusCyan else if (isPicked) Color.White else Color.Black.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .focusRequester(focusRequester)
                                .syncHoverToFocus(focusRequester)
                                .onFocusChanged { focused = it.isFocused }
                                .focusable()
                                .clickable { updateStyle { it.copy(fontColor = hex) } },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPicked) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF060D1C))
                .border(1.dp, TvSurfaceBorder, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "PRATINJAU TAMPILAN SLIDE",
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
            if (slide.title.isNotBlank()) {
                Text(
                    text = slide.title,
                    color = palette.accentSecondary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = slideTextAlignOf(style.textAlign),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = slide.content.ifBlank { "Teks pratinjau slide..." },
                color = parseHexColorSafe(style.fontColor, palette.textPrimary),
                fontSize = slideFontSizeToSp(style.fontSize, isSmallPreview = true),
                fontWeight = if (style.bold) FontWeight.ExtraBold else FontWeight.Medium,
                fontStyle = if (style.italic) FontStyle.Italic else FontStyle.Normal,
                textAlign = slideTextAlignOf(style.textAlign),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
