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
import id.algaffar.jwstv.domain.model.OverlayRenderArea
import id.algaffar.jwstv.domain.model.SlideItem
import id.algaffar.jwstv.domain.model.SlideTextStyle
import id.algaffar.jwstv.domain.model.SlideshowGroup
import id.algaffar.jwstv.domain.model.SlideshowOverlaySettings
import id.algaffar.jwstv.domain.model.SlideshowTargetState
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
 * Presents two clean sub-entries below Slideshow Info:
 * 1. `Library Slide` (first, includes Pengaturan Umum Slideshow + slide CRUD)
 * 2. `Group Slideshow` (second, picks slides from Library & configures State Tampil + Tambahan Tampil tabs)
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
    val groups = settings.slideGroups

    var activeDrawer by remember { mutableStateOf<String?>(null) } // "library" | "groups"
    var libraryFilter by remember { mutableStateOf("all") } // "all" | "system" | "upload" | "custom_text"
    var expandedGroupId by remember { mutableStateOf<String?>(groups.firstOrNull()?.id) }
    var expandedLibrarySlideId by remember { mutableStateOf<String?>(null) }

    val confirmDelete = rememberDeleteConfirm(actions)

    fun saveLibraryAndGroups(updatedLibrary: List<SlideItem>, updatedGroups: List<SlideshowGroup>) {
        actions.onUpdateSettings { prev ->
            prev.withLibraryAndGroups(updatedLibrary, updatedGroups)
        }
    }

    fun saveGroups(updatedGroups: List<SlideshowGroup>) {
        saveLibraryAndGroups(slideLibrary, updatedGroups)
    }

    fun saveLibrary(updatedLibrary: List<SlideItem>) {
        saveLibraryAndGroups(updatedLibrary, groups)
    }

    fun deleteLibrarySlide(slideId: String) {
        val target = slideLibrary.firstOrNull { it.id == slideId } ?: return
        if (target.isProtectedSystemSlide()) return
        val slideName = resolveSlideDisplayName(target)
        confirmDelete.request(
            ConfirmRequest(
                title = "Hapus Slide dari Library?",
                message = "Yakin ingin menghapus \"$slideName\" dari Library Slide? Slide ini akan otomatis terhapus dari list slide di semua Group Slideshow.",
                confirmLabel = "Ya, Hapus",
                successMessage = "🗑️ Slide \"$slideName\" dihapus dari Library & semua Group.",
                onConfirm = {
                    if (expandedLibrarySlideId == slideId) expandedLibrarySlideId = null
                    actions.onUpdateSettings { prev ->
                        prev.deleteSlideFromLibrary(slideId)
                    }
                }
            )
        )
    }

    fun updateGroupAt(index: Int, updated: SlideshowGroup) {
        if (index !in groups.indices) return
        val list = groups.toMutableList()
        list[index] = updated
        saveGroups(list)
    }

    fun createSlideItem(type: String): SlideItem {
        val meta = slideMetaFor(type)
        val newId = "slide_${System.currentTimeMillis()}_$type"
        val source = when (type) {
            "text" -> SlideItem.SOURCE_CUSTOM_TEXT
            "image", "video" -> SlideItem.SOURCE_UPLOAD
            else -> SlideItem.SOURCE_SYSTEM
        }
        return SlideItem(
            id = newId,
            title = meta.label,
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
        actions.onPostStatusMessage("✅ Slide '${resolveSlideDisplayName(newSlide)}' berhasil ditambahkan ke Library.")
    }

    fun addNewGroup() {
        val nextName = SlideshowGroup.nextDefaultGroupName(groups)
        val newId = "group_${System.currentTimeMillis()}"
        val defaultIds = SlideItem.defaultSystemSlides().map { it.id }
        val defaultExtras = SlideshowOverlaySettings(
            overlayIds = emptyList(),
            overlayPosition = SlideshowGroup.POS_BOTTOM_LEFT,
            qrContentIds = SlideshowOverlaySettings.ALL_QR_CONTENTS,
            qrPositionMode = SlideshowGroup.QR_POS_AUTO_OPPOSITE
        )
        val newGroup = SlideshowGroup(
            id = newId,
            name = nextName,
            enabled = true,
            slideIds = defaultIds,
            slides = defaultIds.mapNotNull { id -> slideLibrary.find { it.id == id } },
            targetStates = listOf(
                SlideshowTargetState.STANDBY.key,
                SlideshowTargetState.STANDBY_SLIDESHOW.key
            ),
            standbyExtras = defaultExtras,
            fullscreenExtras = defaultExtras,
            overlayIds = emptyList(),
            overlayRenderArea = OverlayRenderArea.SLIDESHOW_BOX.key,
            overlayPosition = SlideshowGroup.POS_BOTTOM_LEFT,
            qrRenderArea = OverlayRenderArea.SLIDESHOW_BOX.key,
            qrPositionMode = SlideshowGroup.QR_POS_AUTO_OPPOSITE,
            showQrCard = true,
            showInMain = true,
            showInSlideshow = true
        )
        saveGroups(groups + newGroup)
        expandedGroupId = newId
        actions.onPostStatusMessage("✅ Group '$nextName' berhasil ditambahkan.")
    }

    // ==================== MAIN SUB-MENU ENTRY (UNDER "SLIDESHOW INFO") ====================
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HybridSectionCard(
            title = "Struktur Pengelolaan Slideshow",
            subtitle = "Siapkan konten terlebih dahulu di Library Slide, lalu susun Group Slideshow & pengaturan tampilnya"
        ) {
            HybridNavigationRow(
                label = "1. Library Slide",
                description = "Pengaturan umum slideshow (Auto-Play, Durasi Default, Resolusi Video) serta kelola semua konten slide System, Gambar, Video & Text",
                valueSummary = "${slideLibrary.size} Slide",
                icon = Icons.Default.Collections,
                accentBadgeColor = Color(0xFFC084FC),
                onClick = { activeDrawer = "library" }
            )
            HybridNavigationRow(
                label = "2. Group Slideshow",
                description = "Pilih slide dari Library, atur State Tampil (Standby / Fullscreen) serta Tambahan Tampil (Text Overlay, QR Code & HUD Widget)",
                valueSummary = "${groups.size} Group",
                icon = Icons.Default.Layers,
                accentBadgeColor = Color(0xFFC084FC),
                onClick = { activeDrawer = "groups" }
            )
        }

        HybridInfoBanner(
            text = "Alur simpel: (1) Buat/upload dan beri nama konten di Library Slide terlebih dahulu (menghapus slide di Library otomatis menghapusnya dari semua group). (2) Masuk ke Group Slideshow untuk memilih slide, menentukan State Tampil, dan mengatur Tambahan Tampil.",
            accentColor = Color(0xFF38BDF8)
        )
    }

    // ==================== LEVEL-3 SIDE DRAWERS ====================
    when (activeDrawer) {
        "library" -> {
            HybridSideDrawer(
                title = "Library Slide",
                subtitle = "${slideLibrary.size} slide tersimpan • Pengaturan umum & gudang seluruh konten slide",
                accentColor = Color(0xFFC084FC),
                onDismiss = { activeDrawer = null }
            ) {
                LibrarySlideDrawerContent(
                    settings = settings,
                    slideLibrary = slideLibrary,
                    libraryFilter = libraryFilter,
                    expandedLibrarySlideId = expandedLibrarySlideId,
                    actions = actions,
                    onFilterChange = { libraryFilter = it },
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
                                message = "Semua Library Slide kustom dan Group Slideshow akan dikembalikan ke bawaan (Welcome & Jam Analog).",
                                confirmLabel = "Ya, Reset",
                                successMessage = "🔄 Pengaturan Library & Group Slideshow dikembalikan ke default.",
                                onConfirm = {
                                    val defaultsLib = SlideItem.defaultSystemSlides()
                                    val defaultsGrp = SlideshowGroup.defaultGroups()
                                    expandedGroupId = defaultsGrp.firstOrNull()?.id
                                    expandedLibrarySlideId = null
                                    saveLibraryAndGroups(defaultsLib, defaultsGrp)
                                }
                            )
                        )
                    }
                )
            }
        }

        "groups" -> {
            HybridSideDrawer(
                title = "Group Slideshow",
                subtitle = "${groups.size} group aktif • Pilih slide dari Library, atur State Tampil & Tambahan Tampil",
                accentColor = Color(0xFFC084FC),
                onDismiss = { activeDrawer = null },
                headerAction = {
                    HybridButton(
                        label = "+ Tambah Group",
                        icon = Icons.Default.Add,
                        isPrimary = true,
                        onClick = { addNewGroup() }
                    )
                }
            ) {
                GroupSlideshowDrawerContent(
                    settings = settings,
                    groups = groups,
                    slideLibrary = slideLibrary,
                    expandedGroupId = expandedGroupId,
                    actions = actions,
                    onToggleExpandGroup = { id ->
                        expandedGroupId = if (expandedGroupId == id) null else id
                    },
                    onMoveGroup = { idx, delta ->
                        val target = idx + delta
                        if (target in groups.indices) {
                            val list = groups.toMutableList()
                            val moved = list.removeAt(idx)
                            list.add(target, moved)
                            saveGroups(list)
                        }
                    },
                    onUpdateGroup = ::updateGroupAt,
                    onDeleteGroup = { idx, groupId ->
                        val grpName = groups.getOrNull(idx)?.name?.ifBlank { "Group ${idx + 1}" } ?: "Group"
                        confirmDelete(
                            itemLabel = "group slideshow",
                            detail = grpName
                        ) {
                            if (expandedGroupId == groupId) expandedGroupId = null
                            saveGroups(groups.filterIndexed { i, _ -> i != idx })
                        }
                    }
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
    expandedLibrarySlideId: String?,
    actions: SettingsActions,
    onFilterChange: (String) -> Unit,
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

        // Filter by source
        HybridSegmentedRow(
            options = listOf(
                "all" to "Semua",
                SlideItem.SOURCE_SYSTEM to "System",
                SlideItem.SOURCE_UPLOAD to "Media",
                SlideItem.SOURCE_CUSTOM_TEXT to "Text Slide"
            ),
            selectedId = libraryFilter,
            onSelect = onFilterChange
        )

        val filteredSlides = remember(slideLibrary, libraryFilter) {
            if (libraryFilter == "all") slideLibrary
            else slideLibrary.filter { it.resolvedSource() == libraryFilter }
        }

        filteredSlides.forEach { slide ->
            val realIdx = slideLibrary.indexOfFirst { it.id == slide.id }
            val isSlideExpanded = expandedLibrarySlideId == slide.id
            SlideAccordionItem(
                index = realIdx.coerceAtLeast(0),
                totalCount = slideLibrary.size,
                slide = slide,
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
                        list[realIdx] = updated
                        onSaveLibrary(list)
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

@Composable
private fun GroupSlideshowDrawerContent(
    settings: AppStateSettings,
    groups: List<SlideshowGroup>,
    slideLibrary: List<SlideItem>,
    expandedGroupId: String?,
    actions: SettingsActions,
    onToggleExpandGroup: (String) -> Unit,
    onMoveGroup: (Int, Int) -> Unit,
    onUpdateGroup: (Int, SlideshowGroup) -> Unit,
    onDeleteGroup: (Int, String) -> Unit
) {
    if (groups.isEmpty()) {
        HybridInfoBanner(
            text = "Belum ada Group Slideshow. Tekan '+ Tambah Group' di pojok kanan atas. Jika kosong, semua state otomatis memutar Welcome & Jam Analog.",
            accentColor = Color(0xFF38BDF8)
        )
    } else {
        groups.forEachIndexed { idx, group ->
            val isExpanded = expandedGroupId == group.id
            SlideshowGroupAccordionCard(
                groupIndex = idx,
                totalGroups = groups.size,
                group = group,
                slideLibrary = slideLibrary,
                allOverlays = settings.floatingOverlays,
                masjidQrEnabled = settings.masjidQr.enabled,
                onlineFinanceEnabled = settings.onlineFinance.enabled,
                isExpanded = isExpanded,
                actions = actions,
                onToggleExpand = { onToggleExpandGroup(group.id) },
                onMoveGroup = { delta -> onMoveGroup(idx, delta) },
                onUpdateGroup = { updated -> onUpdateGroup(idx, updated) },
                onDeleteGroup = { onDeleteGroup(idx, group.id) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SlideshowGroupAccordionCard(
    groupIndex: Int,
    totalGroups: Int,
    group: SlideshowGroup,
    slideLibrary: List<SlideItem>,
    allOverlays: List<FloatingOverlayItem>,
    masjidQrEnabled: Boolean,
    onlineFinanceEnabled: Boolean,
    isExpanded: Boolean,
    actions: SettingsActions,
    onToggleExpand: () -> Unit,
    onMoveGroup: (Int) -> Unit,
    onUpdateGroup: (SlideshowGroup) -> Unit,
    onDeleteGroup: () -> Unit
) {
    val palette = LocalJwsTheme.current
    val confirmDelete = rememberDeleteConfirm(actions)

    // Main tab inside group card: "state" (State Tampil) | "extras" (Tambahan Tampil)
    var activeGroupTab by remember(group.id) { mutableStateOf("state") }
    // Sub-tab inside Tambahan Tampil: "area_slideshow" (Saat Area Slideshow) | "fullscreen" (Saat Fullscreen)
    var activeExtrasSubTab by remember(group.id) { mutableStateOf("area_slideshow") }

    val groupSlides = remember(group, slideLibrary) {
        group.resolvedSlides(slideLibrary)
    }
    val currentSlideIds = remember(group, slideLibrary) {
        val libIds = slideLibrary.map { it.id }.toSet()
        group.resolvedSlideIds().filter { it in libIds }
    }
    val activeGroupSlides = remember(groupSlides) {
        groupSlides.filter { it.enabled }
    }
    val totalDurationSec = remember(activeGroupSlides) {
        activeGroupSlides.sumOf { it.duration.coerceIn(4, 120) }
    }

    val targetStatesSet = remember(group) { group.resolvedTargetStates() }
    val hasStandbyState = remember(targetStatesSet) { targetStatesSet.any { it.isStandbyContext } }
    val hasFullscreenState = remember(targetStatesSet) { targetStatesSet.any { it.isFullscreenContext } }

    val standbyExtras = remember(group) { group.resolvedStandbyExtras() }
    val fullscreenExtras = remember(group) { group.resolvedFullscreenExtras() }

    val standbyActiveOverlays = remember(standbyExtras.overlayIds, allOverlays) {
        standbyExtras.resolveActiveOverlays(allOverlays)
    }
    val fullscreenActiveOverlays = remember(fullscreenExtras.overlayIds, allOverlays) {
        fullscreenExtras.resolveActiveOverlays(allOverlays)
    }

    fun setGroupSlideIds(ids: List<String>) {
        val byId = slideLibrary.associateBy { it.id }
        val cleanIds = ids.filter { byId.containsKey(it) }
        onUpdateGroup(
            group.copy(
                slideIds = cleanIds,
                slides = cleanIds.mapNotNull { byId[it] }
            )
        )
    }

    fun toggleTargetState(state: SlideshowTargetState) {
        val current = targetStatesSet.toMutableSet()
        if (state in current) current.remove(state) else current.add(state)
        val keys = SlideshowTargetState.entries.filter { it in current }.map { it.key }
        onUpdateGroup(
            group.copy(
                targetStates = keys,
                displayArea = group.derivedDisplayArea(current).key,
                showInMain = SlideshowTargetState.STANDBY in current,
                showInSlideshow = SlideshowTargetState.STANDBY_SLIDESHOW in current,
                showInJumat = SlideshowTargetState.WAKTU_JUMAT in current,
                showInRamadhan = SlideshowTargetState.TARAWIH in current,
                showInIdulFitri = SlideshowTargetState.IDUL_FITRI in current,
                showInIdulAdha = SlideshowTargetState.IDUL_ADHA in current
            )
        )
    }

    fun updateStandbyExtras(updated: SlideshowOverlaySettings) {
        val fs = group.resolvedFullscreenExtras()
        val legacyOverlayIds = updated.overlayIds.ifEmpty { fs.overlayIds }
        val legacyShowQr = updated.hasAnyQr || fs.hasAnyQr
        onUpdateGroup(
            group.copy(
                standbyExtras = updated,
                fullscreenExtras = fs,
                overlayIds = legacyOverlayIds,
                overlayPosition = updated.normalizedOverlayPosition,
                qrPositionMode = updated.qrPositionMode,
                showQrCard = legacyShowQr
            )
        )
    }

    fun updateFullscreenExtras(updated: SlideshowOverlaySettings) {
        val sb = group.resolvedStandbyExtras()
        val legacyOverlayIds = sb.overlayIds.ifEmpty { updated.overlayIds }
        val legacyShowQr = sb.hasAnyQr || updated.hasAnyQr
        onUpdateGroup(
            group.copy(
                standbyExtras = sb,
                fullscreenExtras = updated,
                overlayIds = legacyOverlayIds,
                showQrCard = legacyShowQr
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (isExpanded) TvSurfacePane else TvSurfacePane.copy(alpha = 0.84f))
            .border(
                width = if (isExpanded) 2.dp else 1.2.dp,
                color = if (isExpanded) TvFocusCyan.copy(alpha = 0.85f) else TvSurfaceBorder,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        // ==================== GROUP SUMMARY HEADER ====================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.accent.copy(alpha = 0.18f))
                    .border(1.5.dp, palette.accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Layers,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "#${groupIndex + 1}",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = group.name.ifBlank { "Group ${groupIndex + 1}" },
                        color = if (group.enabled) Color(0xFFF8FAFC) else Color(0xFF64748B),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF10B981).copy(alpha = 0.20f))
                            .border(1.dp, Color(0xFF10B981).copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Total: $totalDurationSec dtk",
                            color = Color(0xFF6EE7B7),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                val extrasSummaryParts = buildList {
                    add("${groupSlides.size} Slide")
                    if (hasStandbyState) {
                        add("Area Slideshow: Ov ${standbyActiveOverlays.size}, QR ${standbyExtras.normalizedQrContentIds.size}")
                    }
                    if (hasFullscreenState) {
                        add("Fullscreen: Ov ${fullscreenActiveOverlays.size}, QR ${fullscreenExtras.normalizedQrContentIds.size}, HUD ${group.activeHudCount}")
                    }
                }
                val stateSummary = if (targetStatesSet.isEmpty()) {
                    "Belum ada state"
                } else {
                    targetStatesSet.joinToString(", ") { it.label }
                }

                Text(
                    text = extrasSummaryParts.joinToString("  •  "),
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "State: $stateSummary",
                    color = TvFocusCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (groupIndex > 0) {
                    HybridButton(label = "", icon = Icons.Default.ArrowUpward, onClick = { onMoveGroup(-1) })
                }
                if (groupIndex < totalGroups - 1) {
                    HybridButton(label = "", icon = Icons.Default.ArrowDownward, onClick = { onMoveGroup(1) })
                }
                HybridButton(
                    label = if (group.enabled) "ON" else "OFF",
                    isPrimary = group.enabled,
                    onClick = { onUpdateGroup(group.copy(enabled = !group.enabled)) }
                )
                HybridButton(
                    label = if (isExpanded) "Tutup" else "Edit",
                    icon = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.Edit,
                    isPrimary = isExpanded,
                    onClick = onToggleExpand
                )
                HybridButton(
                    label = "",
                    icon = Icons.Default.Delete,
                    isDanger = true,
                    onClick = onDeleteGroup
                )
            }
        }

        // ==================== GROUP EXPANDED EDITOR ====================
        if (isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TvSurfaceCanvas.copy(alpha = 0.72f))
                    .border(1.dp, TvSurfaceBorder.copy(alpha = 0.8f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // --- 1. NAMA GROUP SLIDESHOW & BADGE TOTAL DURASI ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    HybridTextInput(
                        label = "Nama Group Slideshow",
                        value = group.name,
                        placeholder = "Group ${groupIndex + 1}",
                        onValueChange = { onUpdateGroup(group.copy(name = it)) },
                        modifier = Modifier.weight(1.35f)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF064E3B).copy(alpha = 0.55f))
                            .border(1.5.dp, Color(0xFF10B981).copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "TOTAL DURASI SLIDE AKTIF",
                            color = Color(0xFFA7F3D0),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "$totalDurationSec Detik (${activeGroupSlides.size}/${groupSlides.size} Slide ON)",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // --- 2. CARD PILIH SLIDE (DARI LIBRARY — TINGGAL DI-KLIK) + LIST SLIDE RINGKAS ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(TvSurfacePane)
                        .border(1.dp, TvSurfaceBorder, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Collections,
                                contentDescription = null,
                                tint = TvFocusCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "PILIH SLIDE DARI LIBRARY",
                                color = TvFocusCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(TvFocusCyan.copy(alpha = 0.16f))
                                .border(1.dp, TvFocusCyan.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${groupSlides.size} Dipilih",
                                color = TvFocusCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Clickable chips sourced directly from Library Slide (by ID & Name)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        slideLibrary.forEach { libSlide ->
                            val selectedIdx = currentSlideIds.indexOf(libSlide.id)
                            val isSelected = selectedIdx >= 0
                            val meta = slideMetaFor(libSlide.type)
                            val displayName = resolveSlideDisplayName(libSlide)
                            LibrarySlidePickChip(
                                orderNumber = if (isSelected) selectedIdx + 1 else null,
                                slideName = displayName,
                                durationSec = libSlide.duration,
                                badge = meta.shortBadge,
                                accent = meta.accent,
                                isDisabledInLibrary = !libSlide.enabled,
                                onToggle = {
                                    val nextIds = if (isSelected) {
                                        currentSlideIds.filterNot { it == libSlide.id }
                                    } else {
                                        currentSlideIds + libSlide.id
                                    }
                                    setGroupSlideIds(nextIds)
                                }
                            )
                        }
                    }

                    // Compact Selected Slide List: ONLY Name + Duration, ONLY Move Up / Move Down / Delete
                    if (groupSlides.isEmpty()) {
                        HybridInfoBanner(
                            text = "Belum ada slide dipilih. Klik slide dari Library di atas (jika kosong otomatis memakai Welcome & Jam Analog).",
                            accentColor = Color(0xFFF59E0B)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(TvSurfaceBorder.copy(alpha = 0.7f))
                        )
                        Text(
                            text = "LIST SLIDE GROUP (${groupSlides.size} SLIDE • URUTAN PUTAR)",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            groupSlides.forEachIndexed { slideIdx, slide ->
                                GroupSlideSimpleRow(
                                    index = slideIdx,
                                    totalCount = groupSlides.size,
                                    slideName = resolveSlideDisplayName(slide),
                                    durationSec = slide.duration,
                                    onMoveUp = {
                                        if (slideIdx > 0 && slideIdx in currentSlideIds.indices) {
                                            val list = currentSlideIds.toMutableList()
                                            val moved = list.removeAt(slideIdx)
                                            list.add(slideIdx - 1, moved)
                                            setGroupSlideIds(list)
                                        }
                                    },
                                    onMoveDown = {
                                        if (slideIdx < currentSlideIds.lastIndex && slideIdx in currentSlideIds.indices) {
                                            val list = currentSlideIds.toMutableList()
                                            val moved = list.removeAt(slideIdx)
                                            list.add(slideIdx + 1, moved)
                                            setGroupSlideIds(list)
                                        }
                                    },
                                    onDelete = {
                                        val slideName = resolveSlideDisplayName(slide)
                                        confirmDelete(
                                            itemLabel = "slide dari group",
                                            detail = slideName,
                                            title = "Keluarkan Slide dari Group?",
                                            message = "Yakin ingin menghapus \"$slideName\" dari group \"${group.name.ifBlank { "Group ${groupIndex + 1}" }}\"? Slide tetap tersimpan di Library Slide.",
                                            confirmLabel = "Ya, Keluarkan",
                                            successMessage = "🗑️ Slide \"$slideName\" dikeluarkan dari group."
                                        ) {
                                            setGroupSlideIds(currentSlideIds.filterIndexed { i, _ -> i != slideIdx })
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // --- 3. TABBED PANEL: STATE TAMPIL & TAMBAHAN TAMPIL ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(TvSurfacePane)
                        .border(1.dp, TvSurfaceBorder, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val extrasModeCount = (if (hasStandbyState) 1 else 0) + (if (hasFullscreenState) 1 else 0)
                    GroupTabBar(
                        tabs = listOf(
                            GroupTabSpec(
                                id = "state",
                                label = "State Tampil (${targetStatesSet.size})",
                                icon = Icons.Default.Slideshow
                            ),
                            GroupTabSpec(
                                id = "extras",
                                label = if (extrasModeCount > 0) "Tambahan Tampil ($extrasModeCount Mode)" else "Tambahan Tampil",
                                icon = Icons.Default.Tune
                            )
                        ),
                        selectedId = activeGroupTab,
                        onSelect = { activeGroupTab = it }
                    )

                    if (activeGroupTab == "state") {
                        // ===== TAB 1: STATE TAMPIL (AREA TAMPIL DIHILANGKAN) =====
                        val standbyColors = listOf(Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFFF97316))
                        val fullscreenColors = listOf(
                            Color(0xFFC084FC),
                            Color(0xFFF59E0B),
                            Color(0xFFFBBF24),
                            Color(0xFF22D3EE),
                            Color(0xFF10B981),
                            Color(0xFF818CF8),
                            Color(0xFFFB923C),
                            Color(0xFF34D399)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(TvSurfaceCanvas.copy(alpha = 0.65f))
                                .border(1.dp, TvSurfaceBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "STANDBY (AREA SLIDESHOW)",
                                color = Color(0xFF38BDF8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SlideshowTargetState.standbyEntries.forEachIndexed { idx, st ->
                                    val chipLabel = if (st == SlideshowTargetState.STANDBY) {
                                        "Standby (Area Slideshow)"
                                    } else {
                                        st.label
                                    }
                                    SlideModeToggleChip(
                                        label = chipLabel,
                                        checked = st in targetStatesSet,
                                        accent = standbyColors[idx % standbyColors.size],
                                        onToggle = { toggleTargetState(st) }
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(TvSurfaceCanvas.copy(alpha = 0.65f))
                                .border(1.dp, TvSurfaceBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "FULLSCREEN",
                                color = Color(0xFFC084FC),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SlideshowTargetState.fullscreenEntries.forEachIndexed { idx, st ->
                                    SlideModeToggleChip(
                                        label = st.label,
                                        checked = st in targetStatesSet,
                                        accent = fullscreenColors[idx % fullscreenColors.size],
                                        onToggle = { toggleTargetState(st) }
                                    )
                                }
                            }
                        }

                        val activeModesText = buildList {
                            if (hasStandbyState) add("Saat Area Slideshow")
                            if (hasFullscreenState) add("Saat Fullscreen")
                        }
                        if (activeModesText.isEmpty()) {
                            HybridInfoBanner(
                                text = "Belum ada State Tampil yang dicentang. Centang minimal 1 state agar group ini tampil & mengaktifkan Tab Tambahan Tampil.",
                                accentColor = Color(0xFFF59E0B)
                            )
                        } else {
                            HybridInfoBanner(
                                text = "Tab Tambahan Tampil aktif untuk: ${activeModesText.joinToString(" & ")}.",
                                accentColor = Color(0xFF10B981)
                            )
                        }
                    } else {
                        // ===== TAB 2: TAMBAHAN TAMPIL (2 SUB-TAB DINAMIS) =====
                        val availableSubTabs = buildList {
                            if (hasStandbyState) {
                                add(
                                    GroupTabSpec(
                                        id = "area_slideshow",
                                        label = "Saat Area Slideshow",
                                        icon = Icons.Default.Dashboard
                                    )
                                )
                            }
                            if (hasFullscreenState) {
                                add(
                                    GroupTabSpec(
                                        id = "fullscreen",
                                        label = "Saat Fullscreen",
                                        icon = Icons.Default.Monitor
                                    )
                                )
                            }
                        }

                        if (availableSubTabs.isEmpty()) {
                            HybridInfoBanner(
                                text = "Belum ada State Tampil yang dicentang. Centang Standby (Area Slideshow) atau state Fullscreen pada tab State Tampil terlebih dahulu.",
                                accentColor = Color(0xFFF59E0B)
                            )
                        } else {
                            val effectiveSubTab = if (availableSubTabs.any { it.id == activeExtrasSubTab }) {
                                activeExtrasSubTab
                            } else {
                                availableSubTabs.first().id
                            }

                            GroupTabBar(
                                tabs = availableSubTabs,
                                selectedId = effectiveSubTab,
                                isSubLevel = true,
                                onSelect = { activeExtrasSubTab = it }
                            )

                            if (effectiveSubTab == "area_slideshow") {
                                // Sub-tab 1: Saat Area Slideshow (Text Overlay + QR Code; TANPA Area Tampil)
                                OverlayAndQrExtrasEditor(
                                    extras = standbyExtras,
                                    allOverlays = allOverlays,
                                    totalDurationSec = totalDurationSec,
                                    masjidQrEnabled = masjidQrEnabled,
                                    onlineFinanceEnabled = onlineFinanceEnabled,
                                    onUpdate = ::updateStandbyExtras
                                )
                            } else {
                                // Sub-tab 2: Saat Fullscreen (Text Overlay + QR Code + HUD Widget; TANPA Area Tampil)
                                OverlayAndQrExtrasEditor(
                                    extras = fullscreenExtras,
                                    allOverlays = allOverlays,
                                    totalDurationSec = totalDurationSec,
                                    masjidQrEnabled = masjidQrEnabled,
                                    onlineFinanceEnabled = onlineFinanceEnabled,
                                    onUpdate = ::updateFullscreenExtras
                                )

                                FullscreenHudExtrasEditor(
                                    group = group,
                                    onUpdateGroup = onUpdateGroup
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact selected slide row inside Group Slideshow:
 * Displays ONLY slide name & duration, and ONLY Move Up, Move Down, and Delete actions.
 */
@Composable
private fun GroupSlideSimpleRow(
    index: Int,
    totalCount: Int,
    slideName: String,
    durationSec: Int,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(TvSurfaceRow)
            .border(1.dp, TvSurfaceBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#${index + 1}",
            color = TvFocusCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = slideName,
            color = Color(0xFFF8FAFC),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF10B981).copy(alpha = 0.16f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = "$durationSec dtk",
                color = Color(0xFF6EE7B7),
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (index > 0) {
                HybridButton(label = "", icon = Icons.Default.ArrowUpward, onClick = onMoveUp)
            }
            if (index < totalCount - 1) {
                HybridButton(label = "", icon = Icons.Default.ArrowDownward, onClick = onMoveDown)
            }
            HybridButton(
                label = "",
                icon = Icons.Default.Delete,
                isDanger = true,
                onClick = onDelete
            )
        }
    }
}

/**
 * Shared Content + Position editor for Text Overlay & QR Code (Area Tampil removed).
 * Reused independently for both "Saat Area Slideshow" and "Saat Fullscreen" sub-tabs.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverlayAndQrExtrasEditor(
    extras: SlideshowOverlaySettings,
    allOverlays: List<FloatingOverlayItem>,
    totalDurationSec: Int,
    masjidQrEnabled: Boolean,
    onlineFinanceEnabled: Boolean,
    onUpdate: (SlideshowOverlaySettings) -> Unit
) {
    val activeOverlays = remember(extras.overlayIds, allOverlays) {
        extras.resolveActiveOverlays(allOverlays)
    }
    val overlayPosLabel = SlideshowGroup.cornerPositionLabel(extras.normalizedOverlayPosition)
    val qrPosLabel = SlideshowGroup.cornerPositionLabel(extras.resolvedQrCardPosition)
    val selectedQrIds = extras.normalizedQrContentIds

    // 1. TEXT OVERLAY (Konten + Posisi)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TvSurfaceCanvas.copy(alpha = 0.65f))
            .border(1.dp, TvSurfaceBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "TEXT OVERLAY",
                    color = Color(0xFF38BDF8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp
                )
            }
            Text(
                text = if (activeOverlays.isEmpty()) "Tidak Tampil" else "${activeOverlays.size} Dipilih • $overlayPosLabel",
                color = if (activeOverlays.isEmpty()) Color(0xFF64748B) else Color(0xFF6EE7B7),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "KONTEN TEXT OVERLAY (KLIK UNTUK PILIH / NONAKTIFKAN)",
            color = Color(0xFF94A3B8),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        if (allOverlays.isEmpty()) {
            HybridInfoBanner(
                text = "Belum ada data Floating Overlay. Tambahkan di menu Tampilan → Overlay & Info/PHBI.",
                accentColor = Color(0xFFF59E0B)
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allOverlays.forEachIndexed { ovIdx, ov ->
                    val isSelected = ov.id in extras.overlayIds
                    val orderNum = if (isSelected) extras.overlayIds.indexOf(ov.id) + 1 else null
                    val chipLabel = buildString {
                        if (orderNum != null) append("#$orderNum ")
                        append(ov.title.ifBlank { "Overlay ${ovIdx + 1}" })
                    }
                    SlideModeToggleChip(
                        label = chipLabel,
                        checked = isSelected,
                        accent = Color(0xFF38BDF8),
                        onToggle = {
                            val nextIds = if (isSelected) {
                                extras.overlayIds.filterNot { it == ov.id }
                            } else {
                                extras.overlayIds + ov.id
                            }
                            onUpdate(extras.copy(overlayIds = nextIds))
                        }
                    )
                }
            }
        }

        if (activeOverlays.isNotEmpty()) {
            Text(
                text = "POSISI TEXT OVERLAY",
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            HybridSegmentedRow(
                options = listOf(
                    SlideshowGroup.POS_TOP_LEFT to "Kiri Atas",
                    SlideshowGroup.POS_BOTTOM_LEFT to "Kiri Bawah",
                    SlideshowGroup.POS_TOP_RIGHT to "Kanan Atas",
                    SlideshowGroup.POS_BOTTOM_RIGHT to "Kanan Bawah"
                ),
                selectedId = extras.normalizedOverlayPosition,
                onSelect = { pos -> onUpdate(extras.copy(overlayPosition = pos)) }
            )
            if (totalDurationSec > 0) {
                val perOverlayMs = (totalDurationSec.coerceAtLeast(1) * 1000L / activeOverlays.size).coerceAtLeast(1000L)
                Text(
                    text = "Durasi per overlay: ${formatDurationSeconds(perOverlayMs)} ($totalDurationSec dtk ÷ ${activeOverlays.size})",
                    color = Color(0xFF6EE7B7),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    // 2. QR CODE (Konten + Posisi)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TvSurfaceCanvas.copy(alpha = 0.65f))
            .border(1.dp, TvSurfaceBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = null,
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "QR CODE",
                    color = Color(0xFF10B981),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp
                )
            }
            Text(
                text = if (selectedQrIds.isEmpty()) "Tidak Tampil" else "${selectedQrIds.size} Dipilih • $qrPosLabel",
                color = if (selectedQrIds.isEmpty()) Color(0xFF64748B) else Color(0xFF6EE7B7),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "KONTEN QR CODE (KLIK UNTUK PILIH / NONAKTIFKAN)",
            color = Color(0xFF94A3B8),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val infaqSelected = SlideshowOverlaySettings.QR_CONTENT_INFAQ in selectedQrIds
            val financeSelected = SlideshowOverlaySettings.QR_CONTENT_FINANCE in selectedQrIds

            SlideModeToggleChip(
                label = if (masjidQrEnabled) "QR Infaq Masjid" else "QR Infaq Masjid (Belum Aktif di Menu Masjid)",
                checked = infaqSelected,
                accent = Color(0xFF10B981),
                onToggle = {
                    val next = if (infaqSelected) {
                        selectedQrIds.filterNot { it == SlideshowOverlaySettings.QR_CONTENT_INFAQ }
                    } else {
                        selectedQrIds + SlideshowOverlaySettings.QR_CONTENT_INFAQ
                    }
                    onUpdate(extras.copy(qrContentIds = next))
                }
            )
            SlideModeToggleChip(
                label = if (onlineFinanceEnabled) "QR Kas Online" else "QR Kas Online (Belum Aktif di Menu Masjid)",
                checked = financeSelected,
                accent = Color(0xFF60A5FA),
                onToggle = {
                    val next = if (financeSelected) {
                        selectedQrIds.filterNot { it == SlideshowOverlaySettings.QR_CONTENT_FINANCE }
                    } else {
                        selectedQrIds + SlideshowOverlaySettings.QR_CONTENT_FINANCE
                    }
                    onUpdate(extras.copy(qrContentIds = next))
                }
            )
        }

        if (selectedQrIds.isNotEmpty()) {
            Text(
                text = "POSISI QR CODE (EFEKTIF: $qrPosLabel)",
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            HybridSegmentedRow(
                options = listOf(
                    SlideshowGroup.QR_POS_AUTO_OPPOSITE to "Otomatis Berlawanan",
                    SlideshowGroup.POS_TOP_LEFT to "Kiri Atas",
                    SlideshowGroup.POS_BOTTOM_LEFT to "Kiri Bawah",
                    SlideshowGroup.POS_TOP_RIGHT to "Kanan Atas",
                    SlideshowGroup.POS_BOTTOM_RIGHT to "Kanan Bawah"
                ),
                selectedId = extras.qrPositionMode,
                onSelect = { posMode -> onUpdate(extras.copy(qrPositionMode = posMode)) }
            )
        }
    }
}

/**
 * Fullscreen-only HUD Widget editor (Konten + Posisi; Area Tampil removed).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FullscreenHudExtrasEditor(
    group: SlideshowGroup,
    onUpdateGroup: (SlideshowGroup) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TvSurfaceCanvas.copy(alpha = 0.65f))
            .border(1.dp, TvSurfaceBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Monitor,
                    contentDescription = null,
                    tint = Color(0xFFC084FC),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "HUD WIDGET (KHUSUS FULLSCREEN)",
                    color = Color(0xFFC084FC),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp
                )
            }
            Text(
                text = if (group.activeHudCount == 0) "Tidak Tampil" else "${group.activeHudCount} Widget Aktif",
                color = if (group.activeHudCount == 0) Color(0xFF64748B) else Color(0xFFD8B4FE),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "KONTEN HUD WIDGET",
            color = Color(0xFF94A3B8),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SlideModeToggleChip(
                label = "Identitas Simple (Logo+Nama)",
                checked = group.showIdentitySimple,
                accent = Color(0xFF38BDF8),
                onToggle = { onUpdateGroup(group.copy(showIdentitySimple = !group.showIdentitySimple)) }
            )
            SlideModeToggleChip(
                label = "Card Tanggal",
                checked = group.showDateCard,
                accent = Color(0xFF818CF8),
                onToggle = { onUpdateGroup(group.copy(showDateCard = !group.showDateCard)) }
            )
            SlideModeToggleChip(
                label = "Jam Card",
                checked = group.showClockCard,
                accent = Color(0xFFFBBF24),
                onToggle = { onUpdateGroup(group.copy(showClockCard = !group.showClockCard)) }
            )
            SlideModeToggleChip(
                label = "Carousel PrayerTime",
                checked = group.showPrayerCarousel,
                accent = Color(0xFF10B981),
                onToggle = { onUpdateGroup(group.copy(showPrayerCarousel = !group.showPrayerCarousel)) }
            )
            SlideModeToggleChip(
                label = "Card Next Prayer",
                checked = group.showNextPrayerCard,
                accent = Color(0xFFC084FC),
                onToggle = { onUpdateGroup(group.copy(showNextPrayerCard = !group.showNextPrayerCard)) }
            )
        }

        // Contextual Position Controls for enabled HUD Widgets
        if (group.hasAnyHeaderHud) {
            Text(
                text = "POSISI HEADER (IDENTITAS / TANGGAL / JAM)",
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            HybridSegmentedRow(
                options = listOf(
                    SlideshowGroup.HUD_HEADER_TOP to "Atas (Normal: Identitas Kiri, Jam Kanan)",
                    SlideshowGroup.HUD_HEADER_TOP_REVERSED to "Atas (Terbalik: Jam Kiri, Identitas Kanan)"
                ),
                selectedId = group.normalizedHudHeaderPosition,
                onSelect = { pos -> onUpdateGroup(group.copy(hudHeaderPosition = pos)) }
            )
        }

        if (group.showPrayerCarousel) {
            Text(
                text = "POSISI CAROUSEL PRAYERTIME",
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            HybridSegmentedRow(
                options = listOf(
                    SlideshowGroup.HUD_CAROUSEL_BOTTOM to "Bawah (Horizontal)",
                    SlideshowGroup.HUD_CAROUSEL_LEFT to "Kiri (Vertikal)",
                    SlideshowGroup.HUD_CAROUSEL_RIGHT to "Kanan (Vertikal)"
                ),
                selectedId = group.normalizedHudCarouselPosition,
                onSelect = { pos -> onUpdateGroup(group.copy(hudCarouselPosition = pos)) }
            )
        }

        if (group.showNextPrayerCard) {
            Text(
                text = "POSISI CARD NEXT PRAYER",
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            HybridSegmentedRow(
                options = listOf(
                    SlideshowGroup.POS_TOP_LEFT to "Kiri Atas",
                    SlideshowGroup.POS_BOTTOM_LEFT to "Kiri Bawah",
                    SlideshowGroup.POS_TOP_RIGHT to "Kanan Atas",
                    SlideshowGroup.POS_BOTTOM_RIGHT to "Kanan Bawah"
                ),
                selectedId = group.normalizedNextPrayerPosition,
                onSelect = { pos -> onUpdateGroup(group.copy(nextPrayerPosition = pos)) }
            )
        }

        HybridInfoBanner(
            text = "Overlay & QR otomatis bergeser menghindari Header, Carousel, dan Card Tartil/Tarhim, serta otomatis disembunyikan jika berada di sudut yang sama dengan Card Next Prayer.",
            accentColor = Color(0xFF38BDF8)
        )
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

@Composable
private fun SlideModeToggleChip(
    label: String,
    checked: Boolean,
    accent: Color,
    onToggle: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (checked) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.05f)
            )
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = when {
                    isFocused -> TvFocusCyan
                    checked -> accent
                    else -> Color(0xFF475569)
                },
                shape = RoundedCornerShape(10.dp)
            )
            .focusRequester(focusRequester)
            .syncHoverToFocus(focusRequester)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onToggle() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = label,
            color = if (checked) Color.White else Color(0xFF94A3B8),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
