package id.algaffar.jwstv.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Complete configuration schema of JWS TV Masjid Al-Gaffar.
 * Designed for 1:1 JSON compatibility with the legacy Tauri/React `AppStateSettings`
 * (`src/types/appState.ts`, `prayerSettings.ts`, `switchSettings.ts`, `layout.ts`, `themes.ts`).
 */

@Serializable
data class PrayerCorrections(
    val imsak: Int = 0,
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuha: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    fun forPrayer(prayerId: PrayerId): Int = when (prayerId) {
        PrayerId.IMSAK -> imsak
        PrayerId.FAJR -> fajr
        PrayerId.SUNRISE -> sunrise
        PrayerId.DHUHA -> dhuha
        PrayerId.DHUHR -> dhuhr
        PrayerId.ASR -> asr
        PrayerId.MAGHRIB -> maghrib
        PrayerId.ISHA -> isha
    }
}

@Serializable
data class PrayerSettings(
    val provinceName: String = "",
    val cityName: String = "",
    val latitude: Double = -1.2379,
    val longitude: Double = 116.8529,
    val timezone: String = "Asia/Makassar",
    val calculationMethod: String = "Singapore",
    val madhab: String = "Shafi",
    val corrections: PrayerCorrections = PrayerCorrections(),
    val ihtiyati: Int = 2,
    val hijriAdjustment: Int = 0,
    val prayerTimeScrollInterval: Int = 3,
    val useManualCoordinates: Boolean = false
)

@Serializable
data class BrandSettings(
    val name: String = "MASJID ANDA",
    val address: String = "Atur Alamat Masjid melalui Pengaturan atau Wizard",
    val phone: String = "",
    val logo: String = "",
    val titleFontSize: Int = 36,
    val addressFontSize: Int = 18,
    val clockStyle: String = "classic",
    val fullscreenClockStyle: String = "golden",
    val showHijriDate: Boolean = true,
    val showMasehiDate: Boolean = true
)

@Serializable
data class PrayerStageConfig(
    val tartilDuration: Int = 20,     // minutes before Adzan (not added on top of tarhimDuration)
    val tarhimDuration: Int = 5,      // minutes before Adzan (auto-synced with audio/video length if available)
    val adzanDuration: Int = 5,       // minutes (auto-synced with audio length if isAdzan == true)
    val iqomahDuration: Int = 10,     // minutes countdown before sholat
    val sholatDuration: Int = 10,     // minutes quiet sholat screen
    val isTartil: Boolean = false,    // enable tartil stage before prayer
    val isTarhim: Boolean = false,    // enable tarhim stage before adzan
    val isAdzan: Boolean = false,     // play adzan audio or visual-only
    val imam: String = "",
    val muadzin: String = "",
    val sholatMessage: String = "Rapatkan Shaf dan Matikan Gadget",
    val adzanTagline: String = "Panggilan Suci",
    val adzanMessage: String = ""
)

@Serializable
data class FivePrayerConfigs(
    val fajr: PrayerStageConfig = PrayerStageConfig(
        tartilDuration = 20,
        tarhimDuration = 5,
        adzanDuration = 5,
        iqomahDuration = 10,
        sholatDuration = 15,
        adzanMessage = "Fajar Menyingsing, Saatnya Bersujud"
    ),
    val dhuhr: PrayerStageConfig = PrayerStageConfig(
        tartilDuration = 20,
        tarhimDuration = 5,
        adzanDuration = 5,
        iqomahDuration = 10,
        sholatDuration = 10,
        adzanMessage = "Cahaya Terang, Hati Tenang Dalam Shalat"
    ),
    val asr: PrayerStageConfig = PrayerStageConfig(
        tartilDuration = 20,
        tarhimDuration = 5,
        adzanDuration = 5,
        iqomahDuration = 10,
        sholatDuration = 10,
        adzanMessage = "Sore Berkah, Langkah Menuju Kemenangan"
    ),
    val maghrib: PrayerStageConfig = PrayerStageConfig(
        tartilDuration = 15,
        tarhimDuration = 5,
        adzanDuration = 5,
        iqomahDuration = 5,
        sholatDuration = 10,
        adzanMessage = "Tenggelam Mentari, Terbitlah Kedamaian Hati"
    ),
    val isha: PrayerStageConfig = PrayerStageConfig(
        tartilDuration = 20,
        tarhimDuration = 5,
        adzanDuration = 5,
        iqomahDuration = 10,
        sholatDuration = 15,
        adzanMessage = "Malam Menjemput, Mengadu Di Depan Sang Pencipta"
    )
) {
    fun forPrayer(prayerId: PrayerId): PrayerStageConfig = when (prayerId) {
        PrayerId.FAJR -> fajr
        PrayerId.DHUHR -> dhuhr
        PrayerId.ASR -> asr
        PrayerId.MAGHRIB -> maghrib
        PrayerId.ISHA -> isha
        else -> dhuhr
    }
}

// ==================== JUM'AT SETTINGS ====================

@Serializable
data class JumatPetugasRecord(
    val khotib: String = "-",
    val imam: String = "-",
    val muadzin: String = "-"
)

@Serializable
data class JumatPetugasSettings(
    val selectedDate: String = "",
    val records: Map<String, JumatPetugasRecord> = emptyMap()
)

@Serializable
data class JumatJournalEntry(
    val id: String = "",
    val description: String = "",
    val amount: Long = 0L,
    val type: String = "in" // "in" | "out"
)

@Serializable
data class JumatKeuanganRecord(
    val saldoKasLalu: Long = 0L,
    val pemasukan: Long = 0L,
    val pengeluaran: Long = 0L,
    val entries: List<JumatJournalEntry> = emptyList()
) {
    val saldoAkhir: Long
        get() = saldoKasLalu + pemasukan - pengeluaran
}

@Serializable
data class JumatKeuanganSettings(
    val selectedDate: String = "",
    val saldoKasLalu: Long = 0L,
    val records: Map<String, JumatKeuanganRecord> = emptyMap(),
    val source: String = "manual", // "manual" | "online"
    val customTitle: String = "Laporan Infaq Kas Jum'at"
)

@Serializable
data class JumatSlideshowSettings(
    val showPetugas: Boolean = false,
    val showKeuangan: Boolean = false,
    val slideDuration: Int = 10 // seconds per slide
)

@Serializable
data class JumatSettings(
    val enabled: Boolean = true,
    val waktuJumatDuration: Int = 12,     // minutes before khutbah
    val khutbahDuration: Int = 30,        // minutes
    val sholatJumatDuration: Int = 20,    // minutes
    val khutbahMessage: String = "Harap Tenang dan Menyimak Khutbah",
    val sholatMessage: String = "Rapatkan Shaf dan Matikan Gadget",
    val petugas: JumatPetugasSettings = JumatPetugasSettings(),
    val keuangan: JumatKeuanganSettings = JumatKeuanganSettings(),
    val slideshow: JumatSlideshowSettings = JumatSlideshowSettings()
)

// ==================== RAMADHAN SETTINGS ====================

@Serializable
data class RamadhanPetugasItem(
    val malamKe: Int = 1,
    val penceramah: String = "-",
    val imamTarawih: String = "-",
    val imamWitir: String = "-"
)

@Serializable
data class RamadhanKeuanganItem(
    val malamKe: Int = 1,
    val saldoAwal: Long = 0L,
    val penerimaanPria: Long = 0L,
    val penerimaanWanita: Long = 0L,
    val pengeluaran: Long = 0L
) {
    val totalPenerimaan: Long
        get() = penerimaanPria + penerimaanWanita

    val saldoAkhir: Long
        get() = saldoAwal + totalPenerimaan - pengeluaran
}

@Serializable
data class RamadhanLaporanAkhir(
    val enabled: Boolean = false,
    val totalPenerimaan: Long = 0L,
    val totalPengeluaran: Long = 0L,
    val saldoAkhir: Long = 0L,
    val catatan: String = ""
)

@Serializable
data class RamadhanJadwalItem(
    val id: String = "",
    val label: String = "",
    val sourceType: String = "prayer", // "prayer" (otomatis hisab) | "custom" (jam manual HH:mm)
    val prayerId: String = "imsak",    // "imsak" | "fajr" | "sunrise" | "dhuha" | "dhuhr" | "asr" | "maghrib" | "isha"
    val customTime: String = "",       // "HH:mm" when sourceType == "custom"
    val highlighted: Boolean = false,
    val enabled: Boolean = true
) {
    companion object {
        fun defaultImsakiyahItems(): List<RamadhanJadwalItem> = listOf(
            RamadhanJadwalItem("im-imsak", "IMSAK", "prayer", "imsak", "", highlighted = true, enabled = true),
            RamadhanJadwalItem("im-fajr", "SUBUH", "prayer", "fajr", "", highlighted = false, enabled = true),
            RamadhanJadwalItem("im-sunrise", "SYURUQ", "prayer", "sunrise", "", highlighted = false, enabled = false),
            RamadhanJadwalItem("im-dhuha", "DHUHA", "prayer", "dhuha", "", highlighted = false, enabled = false),
            RamadhanJadwalItem("im-dhuhr", "DZUHUR", "prayer", "dhuhr", "", highlighted = false, enabled = true),
            RamadhanJadwalItem("im-asr", "ASHAR", "prayer", "asr", "", highlighted = false, enabled = true),
            RamadhanJadwalItem("im-maghrib", "MAGHRIB (BERBUKA)", "prayer", "maghrib", "", highlighted = true, enabled = true),
            RamadhanJadwalItem("im-isha", "ISYA & TARAWIH", "prayer", "isha", "", highlighted = false, enabled = true)
        )
    }
}

@Serializable
data class RamadhanSlideshowConfig(
    val showPetugas: Boolean = true,
    val showKeuangan: Boolean = true,
    val showJadwal: Boolean = true,
    val showTakjil: Boolean = true,
    val slideDuration: Int = 10
)

@Serializable
data class SirineSettings(
    val enabled: Boolean = false,
    val audioFile: String = "",
    val repeatCount: Int = 1,
    val playAtMaghrib: Boolean = true,
    val playAtSahur: Boolean = false,
    val sahurTime: String = "03:00",
    val playAtImsak: Boolean = true
)

@Serializable
data class RamadhanSettings(
    val isRamadhan: Boolean = false,
    val currentNight: Int = 1,
    val autoSyncNightFromHijri: Boolean = true,
    val hijriYear: String = "1447",
    val tarawihDuration: Int = 15,        // minutes for kultum/info before sholat tarawih
    val ceramahDuration: Int = 0,         // optional dedicated ceramah tarawih phase (minutes)
    val sholatTarawihDuration: Int = 45,  // minutes
    val ceramahMessage: String = "Harap Tenang dan Menyimak Ceramah",
    val sholatMessage: String = "Khusyuk dalam Melaksanakan Sholat",
    val petugas: List<RamadhanPetugasItem> = (1..30).map { RamadhanPetugasItem(malamKe = it) },
    val keuangan: List<RamadhanKeuanganItem> = (1..30).map { RamadhanKeuanganItem(malamKe = it) },
    val takjil: Map<String, List<String>> = emptyMap(), // key: "1".."30", value: list of donor names
    val jadwalTitle: String = "JADWAL IMSAKIYAH & BERBUKA RAMADHAN",
    val jadwalImsakiyah: List<RamadhanJadwalItem> = RamadhanJadwalItem.defaultImsakiyahItems(),
    val laporanAkhir: RamadhanLaporanAkhir = RamadhanLaporanAkhir(),
    val slideshow: RamadhanSlideshowConfig = RamadhanSlideshowConfig(),
    val sirine: SirineSettings = SirineSettings()
)

// ==================== HOLIDAY & QURBAN SETTINGS ====================

@Serializable
data class TimeSlot(
    val id: String = "",
    val startTime: String = "06:00", // HH:mm
    val endTime: String = "07:00",   // HH:mm
    val enabled: Boolean = true
)

@Serializable
data class EidPetugas(
    val khotib: String = "-",
    val imam: String = "-",
    val bilal: String = "-"
)

@Serializable
data class EidKeuangan(
    val saldoAwal: Long = 0L,
    val pemasukan: Long = 0L,
    val pengeluaran: Long = 0L
) {
    val saldoAkhir: Long
        get() = saldoAwal + pemasukan - pengeluaran
}

@Serializable
data class IdulFitriSettings(
    val enabled: Boolean = false,
    val timeSlots: List<TimeSlot> = listOf(TimeSlot(id = "1", startTime = "06:00", endTime = "09:00", enabled = true)),
    val fullscreenDuration: Int = 30, // legacy field kept for JSON compatibility
    val standbyDuration: Int = 60,    // legacy seconds field kept synced with standbyDurationMinutes
    val standbyDurationMinutes: Int? = null, // minutes in idul_fitri_standby before entering idul_fitri fullscreen
    val repeatCount: Int = 1,         // number of full slide cycles in idul_fitri fullscreen before returning
    val sholatDuration: Int = 45,     // minutes
    val khutbahDuration: Int = 30,    // minutes
    val date: String = "",
    val hijriYear: String = "1447",
    val sholatMessage: String = "Gema Idul Fitri - Raih Kemenangan",
    val khutbahMessage: String = "Menyimak Khutbah Idul Fitri",
    val petugas: EidPetugas = EidPetugas(),
    val keuangan: EidKeuangan = EidKeuangan(),
    val slideDuration: Int = 10
) {
    fun resolvedStandbyDurationMinutes(): Int =
        (standbyDurationMinutes ?: ((standbyDuration + 59) / 60).coerceAtLeast(1)).coerceIn(1, 60)

    fun resolvedStandbyDurationSeconds(): Long =
        resolvedStandbyDurationMinutes().toLong() * 60L

    fun resolvedRepeatCount(): Int = repeatCount.coerceIn(1, 10)
}

@Serializable
data class QurbanGroup(
    val id: String = "",
    val animalType: String = "Sapi", // "Sapi" | "Kambing"
    val groupName: String = "Kelompok 1",
    val members: List<String> = emptyList()
) {
    /** Non-blank member names capped at [MAX_MEMBERS] (7) for TV display. */
    val activeMembers: List<String>
        get() = sanitizeMembers(members)

    /** True when this group has already reached the maximum [MAX_MEMBERS] (7) members. */
    val isFull: Boolean
        get() = members.size >= MAX_MEMBERS

    companion object {
        const val MAX_MEMBERS: Int = 7
        const val ANIMAL_SAPI: String = "Sapi"
        const val ANIMAL_KAMBING: String = "Kambing"

        fun normalizeAnimalType(raw: String?): String =
            if (raw.equals(ANIMAL_KAMBING, ignoreCase = true)) ANIMAL_KAMBING else ANIMAL_SAPI

        /** Trims, removes blank entries, and enforces the maximum of [MAX_MEMBERS] (7) members. */
        fun sanitizeMembers(rawMembers: List<String>): List<String> =
            rawMembers.map { it.trim() }.filter { it.isNotBlank() }.take(MAX_MEMBERS)

        /** Generates the next unused default tab name: "Kelompok 1", "Kelompok 2", ... */
        fun nextDefaultGroupName(existing: List<QurbanGroup>): String {
            val usedNumbers = existing.mapNotNull { grp ->
                Regex("^Kelompok\\s+(\\d+)$", RegexOption.IGNORE_CASE)
                    .matchEntire(grp.groupName.trim())
                    ?.groupValues?.getOrNull(1)?.toIntOrNull()
            }.toSet()
            var n = 1
            while (n in usedNumbers) n++
            return "Kelompok $n"
        }

        fun createNew(
            existing: List<QurbanGroup>,
            animalType: String = ANIMAL_SAPI,
            customName: String? = null,
            initialMembers: List<String> = emptyList(),
            id: String = "qgrp_${System.currentTimeMillis()}_${existing.size + 1}"
        ): QurbanGroup {
            val resolvedName = customName?.trim()?.takeIf { it.isNotBlank() }
                ?: nextDefaultGroupName(existing)
            return QurbanGroup(
                id = id.ifBlank { "qgrp_${System.currentTimeMillis()}_${existing.size + 1}" },
                animalType = normalizeAnimalType(animalType),
                groupName = resolvedName,
                members = sanitizeMembers(initialMembers)
            )
        }

        fun addGroup(
            groups: List<QurbanGroup>,
            animalType: String = ANIMAL_SAPI,
            customName: String? = null,
            initialMembers: List<String> = emptyList(),
            id: String = "qgrp_${System.currentTimeMillis()}_${groups.size + 1}"
        ): Pair<List<QurbanGroup>, QurbanGroup> {
            val created = createNew(
                existing = groups,
                animalType = animalType,
                customName = customName,
                initialMembers = initialMembers,
                id = id
            )
            return (groups + created) to created
        }

        fun updateGroup(
            groups: List<QurbanGroup>,
            groupId: String,
            groupName: String? = null,
            animalType: String? = null,
            members: List<String>? = null
        ): List<QurbanGroup> {
            val idx = groups.indexOfFirst { it.id == groupId }
            if (idx < 0) return groups
            val target = groups[idx]
            val updated = target.copy(
                groupName = groupName ?: target.groupName,
                animalType = animalType?.let { normalizeAnimalType(it) } ?: target.animalType,
                members = members?.let { sanitizeMembers(it) } ?: target.members
            )
            return groups.toMutableList().apply { this[idx] = updated }
        }

        fun deleteGroup(groups: List<QurbanGroup>, groupId: String): List<QurbanGroup> =
            groups.filterNot { it.id == groupId }

        fun moveGroup(groups: List<QurbanGroup>, groupId: String, delta: Int): List<QurbanGroup> {
            val idx = groups.indexOfFirst { it.id == groupId }
            val targetIdx = idx + delta
            if (idx < 0 || targetIdx !in groups.indices || idx == targetIdx) return groups
            return groups.toMutableList().apply {
                val moved = removeAt(idx)
                add(targetIdx, moved)
            }
        }

        fun addMember(groups: List<QurbanGroup>, groupId: String, memberName: String): List<QurbanGroup> {
            val clean = memberName.trim()
            if (clean.isBlank()) return groups
            val idx = groups.indexOfFirst { it.id == groupId }
            if (idx < 0) return groups
            val target = groups[idx]
            if (target.members.size >= MAX_MEMBERS) return groups
            return groups.toMutableList().apply {
                this[idx] = target.copy(members = target.members + clean)
            }
        }

        fun updateMember(
            groups: List<QurbanGroup>,
            groupId: String,
            memberIndex: Int,
            memberName: String
        ): List<QurbanGroup> {
            val idx = groups.indexOfFirst { it.id == groupId }
            if (idx < 0) return groups
            val target = groups[idx]
            if (memberIndex !in target.members.indices) return groups
            val updatedMembers = target.members.toMutableList().apply {
                this[memberIndex] = memberName
            }
            return groups.toMutableList().apply {
                this[idx] = target.copy(members = updatedMembers)
            }
        }

        fun deleteMember(groups: List<QurbanGroup>, groupId: String, memberIndex: Int): List<QurbanGroup> {
            val idx = groups.indexOfFirst { it.id == groupId }
            if (idx < 0) return groups
            val target = groups[idx]
            if (memberIndex !in target.members.indices) return groups
            val updatedMembers = target.members.filterIndexed { i, _ -> i != memberIndex }
            return groups.toMutableList().apply {
                this[idx] = target.copy(members = updatedMembers)
            }
        }

        fun moveMember(
            groups: List<QurbanGroup>,
            groupId: String,
            memberIndex: Int,
            delta: Int
        ): List<QurbanGroup> {
            val idx = groups.indexOfFirst { it.id == groupId }
            if (idx < 0) return groups
            val target = groups[idx]
            val destIdx = memberIndex + delta
            if (memberIndex !in target.members.indices || destIdx !in target.members.indices || memberIndex == destIdx) {
                return groups
            }
            val updatedMembers = target.members.toMutableList().apply {
                val moved = removeAt(memberIndex)
                add(destIdx, moved)
            }
            return groups.toMutableList().apply {
                this[idx] = target.copy(members = updatedMembers)
            }
        }
    }
}

@Serializable
data class IdulAdhaSettings(
    val enabled: Boolean = false,
    val timeSlots: List<TimeSlot> = listOf(TimeSlot(id = "1", startTime = "06:00", endTime = "09:00", enabled = true)),
    val fullscreenDuration: Int = 30, // legacy field kept for JSON compatibility
    val standbyDuration: Int = 60,    // legacy seconds field kept synced with standbyDurationMinutes
    val standbyDurationMinutes: Int? = null, // minutes in idul_adha_standby before entering idul_adha fullscreen
    val repeatCount: Int = 1,         // number of full slide cycles in idul_adha fullscreen before returning
    val sholatDuration: Int = 45,
    val khutbahDuration: Int = 30,
    val date: String = "",
    val hijriYear: String = "1447",
    val sholatMessage: String = "Semangat Qurban dan Ketaatan",
    val khutbahMessage: String = "Menyimak Khutbah Idul Adha",
    val petugas: EidPetugas = EidPetugas(),
    val qurbanGroups: List<QurbanGroup> = emptyList(),
    val slideDuration: Int = 10
) {
    fun resolvedStandbyDurationMinutes(): Int =
        (standbyDurationMinutes ?: ((standbyDuration + 59) / 60).coerceAtLeast(1)).coerceIn(1, 60)

    fun resolvedStandbyDurationSeconds(): Long =
        resolvedStandbyDurationMinutes().toLong() * 60L

    fun resolvedRepeatCount(): Int = repeatCount.coerceIn(1, 10)
}

@Serializable
data class InfoQurbanSettings(
    val enabled: Boolean = false,
    val timeSlots: List<TimeSlot> = listOf(TimeSlot(id = "1", startTime = "06:00", endTime = "09:00", enabled = true)),
    val slideDuration: Int = 15
)

// ==================== SLIDES, STANDBY SLIDESHOW & SCREENSAVER ====================

@Serializable
data class SlideTextStyle(
    val bold: Boolean = false,
    val italic: Boolean = false,
    val fontSize: String = "3xl",     // "base" | "lg" | "xl" | "2xl" | "3xl" | "4xl" | "5xl" | "6xl"
    val fontColor: String = "#FFFFFF",
    val textAlign: String = "center"  // "left" | "center" | "right"
)

@Serializable
data class SlideGlobalConfig(
    val autoPlay: Boolean = true,
    val defaultDuration: Int = 15,
    val maxVideoResolution: String = "1080p" // "720p" | "1080p" | "4k" | "unlimited"
)

@Serializable
data class SlideItem(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val type: String = "image", // "welcome" | "analog_clock" | "text" | "image" | "video" | system slide types
    val source: String = "",    // "system" | "upload" | "custom_text" (inferred if blank for legacy JSON)
    val imageUrl: String = "",
    val videoUrl: String = "",
    val duration: Int = 10, // seconds
    val enabled: Boolean = true,
    val showInMain: Boolean = true,
    val showInSlideshow: Boolean = true,
    val showInJumat: Boolean = false,
    val showInRamadhan: Boolean = false,
    val showInIdulFitri: Boolean = false,
    val showInIdulAdha: Boolean = false,
    val hideOverlayText: Boolean = false,
    val hideQrCard: Boolean = false,
    val textStyle: SlideTextStyle = SlideTextStyle()
) {
    fun resolvedSource(): String {
        val raw = source.lowercase().trim()
        if (raw == SOURCE_SYSTEM || raw == SOURCE_UPLOAD || raw == SOURCE_CUSTOM_TEXT) return raw
        return when (type.lowercase().trim()) {
            "text" -> SOURCE_CUSTOM_TEXT
            "image", "video" -> SOURCE_UPLOAD
            else -> SOURCE_SYSTEM
        }
    }

    fun isProtectedSystemSlide(): Boolean =
        id == DEFAULT_WELCOME_ID || id == DEFAULT_ANALOG_CLOCK_ID

    companion object {
        const val SOURCE_SYSTEM = "system"
        const val SOURCE_UPLOAD = "upload"
        const val SOURCE_CUSTOM_TEXT = "custom_text"

        const val DEFAULT_WELCOME_ID = "default-slide-welcome"
        const val DEFAULT_ANALOG_CLOCK_ID = "default-slide-analog-clock"

        const val DEFAULT_WELCOME_TEMPLATE: String =
            "SELAMAT DATANG DI\n{{Nama Masjid}}\n{{Alamat Masjid}}\nSELAMA BERADA DI DALAM MASJID\nHARAP TENANG DAN KHIDMAT"

        /**
         * Default system slides (`welcome` & `analog_clock`) used as default in all states.
         */
        fun defaultSystemSlides(): List<SlideItem> = listOf(
            SlideItem(
                id = DEFAULT_WELCOME_ID,
                title = "Ucapan Selamat Datang di Masjid",
                content = DEFAULT_WELCOME_TEMPLATE,
                type = "welcome",
                source = SOURCE_SYSTEM,
                duration = 15,
                enabled = true,
                showInMain = true,
                showInSlideshow = true,
                showInJumat = true,
                showInRamadhan = true,
                showInIdulFitri = true,
                showInIdulAdha = true
            ),
            SlideItem(
                id = DEFAULT_ANALOG_CLOCK_ID,
                title = "Jam Analog Besar",
                content = "Jam Analog Besar",
                type = "analog_clock",
                source = SOURCE_SYSTEM,
                duration = 20,
                enabled = true,
                showInMain = true,
                showInSlideshow = true,
                showInJumat = true,
                showInRamadhan = true,
                showInIdulFitri = true,
                showInIdulAdha = true
            )
        )
    }
}

@Serializable
data class FloatingOverlayItem(
    val id: String = "",
    val title: String = "",
    val message: String = ""
) {
    companion object {
        fun defaultItems(): List<FloatingOverlayItem> = listOf(
            FloatingOverlayItem(
                id = "overlay-default-1",
                title = "Adab & Ketertiban Shaf",
                message = "Selamat datang — Mohon luruskan dan rapatkan shaf serta nonaktifkan dering HP saat sholat berlangsung."
            ),
            FloatingOverlayItem(
                id = "overlay-default-2",
                title = "Ajakan Makmurkan Masjid",
                message = "Mari makmurkan masjid dengan sholat berjamaah tepat waktu dan infaq terbaik."
            )
        )
    }
}

@Serializable
data class SlideshowOverlaySettings(
    val overlayIds: List<String> = emptyList(),
    val overlayPosition: String = SlideshowGroup.POS_BOTTOM_LEFT, // "top-left" | "bottom-left" | "top-right" | "bottom-right"
    val qrContentIds: List<String> = emptyList(), // subset of ["qr_infaq", "qr_finance"]
    val qrPositionMode: String = SlideshowGroup.QR_POS_AUTO_OPPOSITE // "auto_opposite" | "top-left" | "bottom-left" | "top-right" | "bottom-right"
) {
    val normalizedOverlayPosition: String
        get() = SlideshowGroup.normalizeCornerPosition(overlayPosition)

    val resolvedQrCardPosition: String
        get() = if (qrPositionMode == SlideshowGroup.QR_POS_AUTO_OPPOSITE || qrPositionMode.isBlank()) {
            SlideshowGroup.oppositeHorizontalPosition(normalizedOverlayPosition)
        } else {
            SlideshowGroup.normalizeCornerPosition(qrPositionMode)
        }

    val normalizedQrContentIds: List<String>
        get() = qrContentIds.filter { it == QR_CONTENT_INFAQ || it == QR_CONTENT_FINANCE }.distinct()

    val hasAnyQr: Boolean
        get() = normalizedQrContentIds.isNotEmpty()

    fun resolveActiveOverlays(allOverlays: List<FloatingOverlayItem>): List<FloatingOverlayItem> {
        if (overlayIds.isEmpty()) return emptyList()
        val byId = allOverlays.associateBy { it.id }
        return overlayIds.mapNotNull { byId[it] }
            .filter { it.title.isNotBlank() || it.message.isNotBlank() }
    }

    companion object {
        const val QR_CONTENT_INFAQ = "qr_infaq"
        const val QR_CONTENT_FINANCE = "qr_finance"
        val ALL_QR_CONTENTS: List<String> = listOf(QR_CONTENT_INFAQ, QR_CONTENT_FINANCE)
    }
}

enum class SlideshowDisplayArea(val key: String, val label: String) {
    SLIDESHOW_BOX("slideshow", "Area Slideshow"),
    FULLSCREEN("fullscreen", "Fullscreen"),
    BOTH("both", "Keduanya");

    companion object {
        fun fromKey(raw: String): SlideshowDisplayArea = when (raw.lowercase().trim()) {
            "slideshow", "main" -> SLIDESHOW_BOX
            "fullscreen" -> FULLSCREEN
            else -> BOTH
        }
    }
}

enum class OverlayRenderArea(val key: String, val label: String) {
    HIDDEN("hidden", "Sembunyikan"),
    SLIDESHOW_BOX("slideshow", "Area Slideshow"),
    FULLSCREEN("fullscreen", "Fullscreen");

    companion object {
        fun fromKey(raw: String): OverlayRenderArea = when (raw.lowercase().trim()) {
            "hidden", "none", "off" -> HIDDEN
            "fullscreen" -> FULLSCREEN
            else -> SLIDESHOW_BOX
        }
    }
}

enum class SlideshowTargetState(
    val key: String,
    val label: String,
    val supportsDualPresentation: Boolean,
    val supportsHud: Boolean = true
) {
    STANDBY("standby", "Standby", supportsDualPresentation = true, supportsHud = true),
    TARTIL("tartil", "Tartil", supportsDualPresentation = false, supportsHud = false),
    TARHIM("tarhim", "Tarhim", supportsDualPresentation = false, supportsHud = false),
    WAKTU_JUMAT("waktu_jumat", "Waktu Jum'at", supportsDualPresentation = false, supportsHud = true),
    TARAWIH("tarawih", "Tarawih", supportsDualPresentation = false, supportsHud = true),
    IDUL_FITRI("idul_fitri", "Idul Fitri", supportsDualPresentation = true, supportsHud = true),
    IDUL_ADHA("idul_adha", "Idul Adha", supportsDualPresentation = true, supportsHud = true);

    companion object {
        val allKeys: List<String> = entries.map { it.key }
        val dualPresentationEntries: List<SlideshowTargetState> = entries.filter { it.supportsDualPresentation }
        val fullscreenOnlyEntries: List<SlideshowTargetState> = entries.filter { !it.supportsDualPresentation }

        fun fromKey(key: String): SlideshowTargetState? = when (key.lowercase().trim()) {
            "main", "standby", "slideshow", "standby_slideshow" -> STANDBY
            "tartil" -> TARTIL
            "tarhim" -> TARHIM
            "jumat", "waktu_jumat" -> WAKTU_JUMAT
            "ramadhan", "tarawih" -> TARAWIH
            "idul_fitri", "idul_fitri_standby" -> IDUL_FITRI
            "idul_adha", "idul_adha_standby" -> IDUL_ADHA
            else -> null
        }
    }
}

@Serializable
data class SlideshowGroup(
    val id: String = "",
    val name: String = "Group 1",
    val enabled: Boolean = true,
    val slideIds: List<String> = emptyList(),
    val slides: List<SlideItem> = emptyList(), // Legacy embedded slides kept for migration & JSON compatibility
    val displayArea: String = SlideshowDisplayArea.BOTH.key, // Legacy field auto-derived from presentation toggles
    val targetStates: List<String> = emptyList(),
    // Independent presentation toggles & slide lists per tempat penyajian (null = legacy JSON fallback)
    val showInStandbyBox: Boolean? = null,
    val showInFullscreenArea: Boolean? = null,
    val standbySlideIds: List<String>? = null,
    val fullscreenSlideIds: List<String>? = null,
    // Independent extra display settings per context (null = legacy JSON fallback)
    val standbyExtras: SlideshowOverlaySettings? = null,
    val fullscreenExtras: SlideshowOverlaySettings? = null,
    // Legacy shared overlay & QR fields kept for JSON & remote backward compatibility
    val overlayIds: List<String> = emptyList(),
    val overlayRenderArea: String = OverlayRenderArea.SLIDESHOW_BOX.key, // "hidden" | "slideshow" | "fullscreen"
    val overlayPosition: String = POS_BOTTOM_LEFT, // "top-left" | "bottom-left" | "top-right" | "bottom-right"
    val qrRenderArea: String = OverlayRenderArea.SLIDESHOW_BOX.key, // "hidden" | "slideshow" | "fullscreen"
    val qrPositionMode: String = QR_POS_AUTO_OPPOSITE, // "auto_opposite" | "top-left" | "bottom-left" | "top-right" | "bottom-right"
    val showQrCard: Boolean = true, // Legacy boolean kept synced with qrRenderArea != "hidden"
    // Modular HUD toggles & positions (effective when group renders in Fullscreen)
    val showIdentitySimple: Boolean = false,
    val showDateCard: Boolean = false,
    val showClockCard: Boolean = false,
    val hudHeaderPosition: String = HUD_HEADER_TOP, // "top" | "top-reversed"
    val showPrayerCarousel: Boolean = false,
    val hudCarouselPosition: String = HUD_CAROUSEL_BOTTOM, // "bottom" | "left" | "right"
    val showNextPrayerCard: Boolean = false,
    val nextPrayerPosition: String = POS_BOTTOM_RIGHT, // "top-left" | "top-right" | "bottom-left" | "bottom-right"
    val hudItems: List<HudItemConfig> = emptyList(),
    // Legacy state booleans kept for JSON compatibility
    val showInMain: Boolean = true,
    val showInSlideshow: Boolean = true,
    val showInJumat: Boolean = false,
    val showInRamadhan: Boolean = false,
    val showInIdulFitri: Boolean = false,
    val showInIdulAdha: Boolean = false
) {
    fun resolvedShowInStandbyBox(): Boolean {
        if (showInStandbyBox != null) return showInStandbyBox
        if (targetStates.isNotEmpty()) {
            val rawKeys = targetStates.map { it.lowercase().trim() }.toSet()
            val hasExplicitStandbyKey = rawKeys.any {
                it in setOf("standby", "main", "idul_fitri_standby", "idul_adha_standby")
            }
            val hasExplicitFullscreenOnlyKey = rawKeys.any {
                it in setOf("standby_slideshow", "slideshow")
            }
            val area = SlideshowDisplayArea.fromKey(displayArea)
            if (hasExplicitStandbyKey) return area != SlideshowDisplayArea.FULLSCREEN
            if (hasExplicitFullscreenOnlyKey && !hasExplicitStandbyKey) return false
            return resolvedTargetStates().any { it.supportsDualPresentation } &&
                area != SlideshowDisplayArea.FULLSCREEN
        }
        return showInMain && SlideshowDisplayArea.fromKey(displayArea) != SlideshowDisplayArea.FULLSCREEN
    }

    fun resolvedShowInFullscreenArea(): Boolean {
        if (showInFullscreenArea != null) return showInFullscreenArea
        if (targetStates.isNotEmpty()) {
            val rawKeys = targetStates.map { it.lowercase().trim() }.toSet()
            val hasExplicitFullscreenKey = rawKeys.any {
                it in setOf(
                    "standby_slideshow", "slideshow",
                    "tartil", "tarhim", "waktu_jumat", "jumat",
                    "tarawih", "ramadhan", "idul_fitri", "idul_adha"
                )
            }
            val area = SlideshowDisplayArea.fromKey(displayArea)
            if (hasExplicitFullscreenKey) return area != SlideshowDisplayArea.SLIDESHOW_BOX
            return area != SlideshowDisplayArea.SLIDESHOW_BOX
        }
        return (showInSlideshow || showInJumat || showInRamadhan || showInIdulFitri || showInIdulAdha) &&
            SlideshowDisplayArea.fromKey(displayArea) != SlideshowDisplayArea.SLIDESHOW_BOX
    }

    fun derivedDisplayArea(states: Set<SlideshowTargetState> = resolvedTargetStates()): SlideshowDisplayArea {
        val canStandbyBox = states.any { it.supportsDualPresentation } && resolvedShowInStandbyBox()
        val canFullscreen = states.any { !it.supportsDualPresentation } ||
            (states.any { it.supportsDualPresentation } && resolvedShowInFullscreenArea())
        return when {
            canStandbyBox && canFullscreen -> SlideshowDisplayArea.BOTH
            canStandbyBox -> SlideshowDisplayArea.SLIDESHOW_BOX
            canFullscreen -> SlideshowDisplayArea.FULLSCREEN
            else -> SlideshowDisplayArea.fromKey(displayArea)
        }
    }

    fun resolvedDisplayArea(): SlideshowDisplayArea =
        if (targetStates.isNotEmpty() || showInStandbyBox != null || showInFullscreenArea != null) {
            derivedDisplayArea()
        } else {
            SlideshowDisplayArea.fromKey(displayArea)
        }

    fun matchesArea(area: SlideshowDisplayArea): Boolean {
        val states = resolvedTargetStates()
        val hasDual = states.any { it.supportsDualPresentation }
        val hasFsOnly = states.any { !it.supportsDualPresentation }
        return when (area) {
            SlideshowDisplayArea.SLIDESHOW_BOX -> hasDual && resolvedShowInStandbyBox()
            SlideshowDisplayArea.FULLSCREEN -> hasFsOnly || (hasDual && resolvedShowInFullscreenArea())
            SlideshowDisplayArea.BOTH -> (hasDual && resolvedShowInStandbyBox()) || hasFsOnly || (hasDual && resolvedShowInFullscreenArea())
        }
    }

    val hasDualPresentationTargetState: Boolean
        get() = resolvedTargetStates().any { it.supportsDualPresentation }

    val hasStandbyTargetState: Boolean
        get() = hasDualPresentationTargetState && resolvedShowInStandbyBox()

    val hasFullscreenTargetState: Boolean
        get() = resolvedTargetStates().any { !it.supportsDualPresentation } ||
            (hasDualPresentationTargetState && resolvedShowInFullscreenArea())

    fun resolvedStandbyExtras(): SlideshowOverlaySettings {
        if (standbyExtras != null) return standbyExtras
        val ovIds = if (resolvedOverlayArea() == OverlayRenderArea.SLIDESHOW_BOX) overlayIds else emptyList()
        val qrIds = if (resolvedQrArea() == OverlayRenderArea.SLIDESHOW_BOX) {
            SlideshowOverlaySettings.ALL_QR_CONTENTS
        } else {
            emptyList()
        }
        return SlideshowOverlaySettings(
            overlayIds = ovIds,
            overlayPosition = normalizedOverlayPosition,
            qrContentIds = qrIds,
            qrPositionMode = qrPositionMode
        )
    }

    fun resolvedFullscreenExtras(): SlideshowOverlaySettings {
        if (fullscreenExtras != null) return fullscreenExtras
        val ovIds = if (resolvedOverlayArea() != OverlayRenderArea.HIDDEN) overlayIds else emptyList()
        val qrIds = if (resolvedQrArea() != OverlayRenderArea.HIDDEN) {
            SlideshowOverlaySettings.ALL_QR_CONTENTS
        } else {
            emptyList()
        }
        return SlideshowOverlaySettings(
            overlayIds = ovIds,
            overlayPosition = normalizedOverlayPosition,
            qrContentIds = qrIds,
            qrPositionMode = qrPositionMode
        )
    }

    fun extrasFor(isFullscreen: Boolean): SlideshowOverlaySettings =
        if (isFullscreen) resolvedFullscreenExtras() else resolvedStandbyExtras()

    val hasAnyHeaderHud: Boolean
        get() = showIdentitySimple || showDateCard || showClockCard

    val activeHudCount: Int
        get() = listOf(
            showIdentitySimple,
            showDateCard,
            showClockCard,
            showPrayerCarousel,
            showNextPrayerCard
        ).count { it }

    val normalizedHudHeaderPosition: String
        get() = normalizeHudHeaderPosition(hudHeaderPosition)

    val normalizedHudCarouselPosition: String
        get() = normalizeHudCarouselPosition(hudCarouselPosition)

    val normalizedNextPrayerPosition: String
        get() = normalizeCornerPosition(nextPrayerPosition)

    fun resolvedSlideIds(): List<String> =
        if (slideIds.isNotEmpty()) slideIds else slides.map { it.id }.filter { it.isNotBlank() }

    fun resolvedStandbySlideIds(): List<String> =
        standbySlideIds ?: resolvedSlideIds()

    fun resolvedFullscreenSlideIds(): List<String> =
        fullscreenSlideIds ?: resolvedSlideIds()

    fun resolvedSlideIdsFor(area: SlideshowDisplayArea?): List<String> = when (area) {
        SlideshowDisplayArea.SLIDESHOW_BOX -> resolvedStandbySlideIds()
        SlideshowDisplayArea.FULLSCREEN -> resolvedFullscreenSlideIds()
        SlideshowDisplayArea.BOTH, null -> resolvedSlideIds()
    }

    fun resolvedSlides(library: List<SlideItem>, area: SlideshowDisplayArea? = null): List<SlideItem> {
        val explicitAreaIds = when (area) {
            SlideshowDisplayArea.SLIDESHOW_BOX -> standbySlideIds
            SlideshowDisplayArea.FULLSCREEN -> fullscreenSlideIds
            else -> null
        }
        if (explicitAreaIds != null) {
            val byId = library.associateBy { it.id }
            return explicitAreaIds.mapNotNull { byId[it] }
        }
        val ids = resolvedSlideIdsFor(area)
        if (ids.isNotEmpty()) {
            val byId = library.associateBy { it.id }
            val resolved = ids.mapNotNull { byId[it] }
            if (resolved.isNotEmpty()) return resolved
        }
        if (slides.isNotEmpty()) return slides
        return emptyList()
    }

    val activeSlides: List<SlideItem>
        get() = slides.filter { it.enabled }

    fun activeSlidesFor(settings: AppStateSettings, area: SlideshowDisplayArea? = null): List<SlideItem> {
        val resolved = resolvedSlides(settings.slides, area)
        return resolved.filter { it.enabled }
    }

    fun totalDurationSecondsFor(settings: AppStateSettings, area: SlideshowDisplayArea? = null): Int =
        activeSlidesFor(settings, area).sumOf { it.duration.coerceIn(4, 120) }

    val totalDurationSeconds: Int
        get() = activeSlides.sumOf { it.duration.coerceIn(4, 120) }

    val totalAllSlidesDurationSeconds: Int
        get() = slides.sumOf { it.duration.coerceIn(4, 120) }

    val normalizedOverlayPosition: String
        get() = normalizeCornerPosition(overlayPosition)

    fun resolvedOverlayArea(): OverlayRenderArea = OverlayRenderArea.fromKey(overlayRenderArea)

    fun resolvedQrArea(): OverlayRenderArea {
        val area = OverlayRenderArea.fromKey(qrRenderArea)
        if (!showQrCard && qrRenderArea == OverlayRenderArea.SLIDESHOW_BOX.key) {
            return OverlayRenderArea.HIDDEN
        }
        return area
    }

    /**
     * Card QR Infaq & QR Kas Online defaults to horizontally opposite of Floating Overlay
     * when `qrPositionMode == "auto_opposite"`, or uses the explicitly chosen corner.
     */
    val qrCardPosition: String
        get() = if (qrPositionMode == QR_POS_AUTO_OPPOSITE || qrPositionMode.isBlank()) {
            oppositeHorizontalPosition(normalizedOverlayPosition)
        } else {
            normalizeCornerPosition(qrPositionMode)
        }

    fun resolvedTargetStates(): Set<SlideshowTargetState> {
        if (targetStates.isNotEmpty()) {
            return targetStates.mapNotNull { SlideshowTargetState.fromKey(it) }.toSet()
        }
        return buildSet {
            if (showInMain || showInSlideshow) add(SlideshowTargetState.STANDBY)
            if (showInJumat) add(SlideshowTargetState.WAKTU_JUMAT)
            if (showInRamadhan) add(SlideshowTargetState.TARAWIH)
            if (showInIdulFitri) add(SlideshowTargetState.IDUL_FITRI)
            if (showInIdulAdha) add(SlideshowTargetState.IDUL_ADHA)
        }
    }

    fun isAreaDisplaySurface(): Boolean =
        displayArea == SlideshowDisplayArea.SLIDESHOW_BOX.key

    fun matchesState(state: SlideshowTargetState): Boolean = state in resolvedTargetStates()

    fun resolveActiveOverlays(allOverlays: List<FloatingOverlayItem>): List<FloatingOverlayItem> {
        if (overlayIds.isEmpty()) return emptyList()
        val byId = allOverlays.associateBy { it.id }
        return overlayIds.mapNotNull { byId[it] }
            .filter { it.title.isNotBlank() || it.message.isNotBlank() }
    }

    fun overlayDurationMillis(activeOverlayCount: Int, totalDurationSec: Int = totalDurationSeconds): Long {
        if (activeOverlayCount <= 0) return 0L
        val totalMs = totalDurationSec.coerceAtLeast(1) * 1000L
        return (totalMs / activeOverlayCount).coerceAtLeast(1000L)
    }

    companion object {
        const val POS_TOP_LEFT = "top-left"
        const val POS_TOP_CENTER = "top-center"
        const val POS_BOTTOM_LEFT = "bottom-left"
        const val POS_BOTTOM_CENTER = "bottom-center"
        const val POS_TOP_RIGHT = "top-right"
        const val POS_BOTTOM_RIGHT = "bottom-right"
        const val QR_POS_AUTO_OPPOSITE = "auto_opposite"

        const val HUD_HEADER_TOP = "top"
        const val HUD_HEADER_TOP_REVERSED = "top-reversed"

        const val HUD_CAROUSEL_BOTTOM = "bottom"
        const val HUD_CAROUSEL_LEFT = "left"
        const val HUD_CAROUSEL_RIGHT = "right"

        val ALL_HUD_POSITIONS: List<String> = listOf(
            POS_TOP_LEFT,
            POS_TOP_CENTER,
            POS_TOP_RIGHT,
            POS_BOTTOM_LEFT,
            POS_BOTTOM_CENTER,
            POS_BOTTOM_RIGHT
        )

        fun normalizeCornerPosition(raw: String): String = when (raw.lowercase().trim()) {
            "top-left", "top" -> POS_TOP_LEFT
            "top-center" -> POS_TOP_CENTER
            "top-right" -> POS_TOP_RIGHT
            "bottom-center" -> POS_BOTTOM_CENTER
            "bottom-right" -> POS_BOTTOM_RIGHT
            else -> POS_BOTTOM_LEFT
        }

        fun normalizeBottomCornerPosition(raw: String): String = when (raw.lowercase().trim()) {
            "bottom-left", "top-left", "left" -> POS_BOTTOM_LEFT
            else -> POS_BOTTOM_RIGHT
        }

        fun normalizeHudHeaderPosition(raw: String): String = when (raw.lowercase().trim()) {
            HUD_HEADER_TOP_REVERSED, "reversed", "right" -> HUD_HEADER_TOP_REVERSED
            else -> HUD_HEADER_TOP
        }

        fun normalizeHudCarouselPosition(raw: String): String = when (raw.lowercase().trim()) {
            HUD_CAROUSEL_LEFT -> HUD_CAROUSEL_LEFT
            HUD_CAROUSEL_RIGHT -> HUD_CAROUSEL_RIGHT
            else -> HUD_CAROUSEL_BOTTOM
        }

        fun oppositeHorizontalPosition(pos: String): String = when (normalizeCornerPosition(pos)) {
            POS_TOP_LEFT -> POS_TOP_RIGHT
            POS_TOP_RIGHT -> POS_TOP_LEFT
            POS_BOTTOM_LEFT -> POS_BOTTOM_RIGHT
            POS_BOTTOM_RIGHT -> POS_BOTTOM_LEFT
            POS_TOP_CENTER -> POS_TOP_CENTER
            POS_BOTTOM_CENTER -> POS_BOTTOM_CENTER
            else -> POS_BOTTOM_RIGHT
        }

        fun cornerPositionLabel(pos: String): String = when (normalizeCornerPosition(pos)) {
            POS_TOP_LEFT -> "Kiri Atas"
            POS_TOP_CENTER -> "Tengah Atas"
            POS_TOP_RIGHT -> "Kanan Atas"
            POS_BOTTOM_LEFT -> "Kiri Bawah"
            POS_BOTTOM_CENTER -> "Tengah Bawah"
            POS_BOTTOM_RIGHT -> "Kanan Bawah"
            else -> "Kiri Bawah"
        }

        fun nextDefaultGroupName(existing: List<SlideshowGroup>): String {
            val used = existing.map { it.name.trim().lowercase() }.toSet()
            var n = 1
            while ("group $n" in used) {
                n++
            }
            return "Group $n"
        }

        fun defaultGroups(): List<SlideshowGroup> {
            val defaultOverlayIds = FloatingOverlayItem.defaultItems().map { it.id }
            val defaultExtras = SlideshowOverlaySettings(
                overlayIds = defaultOverlayIds,
                overlayPosition = POS_BOTTOM_LEFT,
                qrContentIds = SlideshowOverlaySettings.ALL_QR_CONTENTS,
                qrPositionMode = QR_POS_AUTO_OPPOSITE
            )
            return listOf(
                SlideshowGroup(
                    id = "group-default-1",
                    name = "Group 1",
                    enabled = true,
                    slideIds = SlideItem.defaultSystemSlides().map { it.id },
                    slides = SlideItem.defaultSystemSlides(),
                    displayArea = SlideshowDisplayArea.BOTH.key,
                    targetStates = SlideshowTargetState.allKeys,
                    standbyExtras = defaultExtras,
                    fullscreenExtras = defaultExtras,
                    overlayIds = defaultOverlayIds,
                    overlayRenderArea = OverlayRenderArea.SLIDESHOW_BOX.key,
                    overlayPosition = POS_BOTTOM_LEFT,
                    qrRenderArea = OverlayRenderArea.SLIDESHOW_BOX.key,
                    qrPositionMode = QR_POS_AUTO_OPPOSITE,
                    showQrCard = true,
                    showInMain = true,
                    showInSlideshow = true,
                    showInJumat = true,
                    showInRamadhan = true,
                    showInIdulFitri = true,
                    showInIdulAdha = true
                )
            )
        }
    }
}

/**
 * Modular HUD widgets available per Slideshow Group / State (`StateSlideshowConfig`).
 * Each widget can be independently shown/hidden, placed in one of the 6 positions
 * (`top-left`, `top-center`, `top-right`, `bottom-left`, `bottom-center`, `bottom-right`),
 * and ordered by priority so lower-priority widgets automatically shift when sharing a slot.
 */
enum class HudWidgetType(
    val key: String,
    val label: String,
    val defaultPosition: String,
    val defaultPriority: Int
) {
    BRAND("brand", "Brand", SlideshowGroup.POS_TOP_LEFT, 1),
    CARD_TANGGAL("card_tanggal", "Card Tanggal", SlideshowGroup.POS_TOP_LEFT, 2),
    CARD_JAM("card_jam", "Card Jam", SlideshowGroup.POS_TOP_RIGHT, 1),
    LIST_OVERLAY("list_overlay", "List Overlay", SlideshowGroup.POS_BOTTOM_LEFT, 1),
    QR_INFAQ("qr_infaq", "QR Infaq", SlideshowGroup.POS_BOTTOM_RIGHT, 1),
    QR_FINANCE("qr_finance", "QR Keuangan", SlideshowGroup.POS_BOTTOM_RIGHT, 2),
    CARD_NEXT_PRAYER("card_next_prayer", "Card NextPrayer", SlideshowGroup.POS_BOTTOM_RIGHT, 3),
    CAROUSEL_PRAYER_HORIZONTAL(
        "carousel_prayer_horizontal",
        "Carousel Prayer Times",
        SlideshowGroup.POS_BOTTOM_LEFT,
        4
    ),
    ONE_SLIDE_PRAYER_TIME(
        "one_slide_prayer_time",
        "One Slide Prayer Time",
        SlideshowGroup.POS_BOTTOM_LEFT,
        4
    );

    companion object {
        val AREA_HUD_WIDGET_TYPES: Set<HudWidgetType> = setOf(
            QR_INFAQ,
            QR_FINANCE,
            LIST_OVERLAY
        )

        fun fromKey(raw: String): HudWidgetType? {
            val normalized = raw.trim().lowercase()
            if (normalized == "brand_simple") return BRAND
            return entries.firstOrNull { it.key.equals(normalized, ignoreCase = true) }
        }
    }
}

@Serializable
data class HudItemConfig(
    val type: String,
    val visible: Boolean = false,
    val position: String = SlideshowGroup.POS_TOP_LEFT,
    val priority: Int = 1
) {
    val widgetType: HudWidgetType?
        get() = HudWidgetType.fromKey(type)

    val normalizedPosition: String
        get() = SlideshowGroup.normalizeCornerPosition(position)

    val normalizedPriority: Int
        get() = priority.coerceIn(1, 20)
}

@Serializable
data class StateSlideshowConfig(
    val stateKey: String,
    val enabled: Boolean = true,
    val groupId: String? = null,
    val areaGroupId: String? = null,
    val groupIds: List<String> = emptyList(),
    val areaGroupIds: List<String> = emptyList(),
    val slideIds: List<String> = emptyList(),
    val overlayIds: List<String> = emptyList(),
    val hudItems: List<HudItemConfig> = emptyList()
) {
    fun resolvedGroupIds(isAreaSlide: Boolean = false): List<String> {
        val multi = if (isAreaSlide) areaGroupIds else groupIds
        if (multi.isNotEmpty()) return multi.distinct()
        val single = if (isAreaSlide) areaGroupId else groupId
        if (!single.isNullOrBlank()) return listOf(single)
        return emptyList()
    }
    fun normalizedHudItems(): List<HudItemConfig> {
        val byType = hudItems.mapNotNull { item ->
            val widget = HudWidgetType.fromKey(item.type) ?: return@mapNotNull null
            widget.key to item.copy(type = widget.key)
        }.toMap()
        val defaults = defaultHudItemsForState(stateKey).associateBy { it.type }
        return HudWidgetType.entries.map { widget ->
            val existing = byType[widget.key]
            val def = defaults[widget.key] ?: HudItemConfig(
                type = widget.key,
                visible = false,
                position = widget.defaultPosition,
                priority = widget.defaultPriority
            )
            if (existing != null) {
                existing.copy(
                    type = widget.key,
                    position = SlideshowGroup.normalizeCornerPosition(existing.position),
                    priority = existing.priority.coerceIn(1, 20)
                )
            } else {
                def
            }
        }
    }

    fun hudConfigFor(type: HudWidgetType): HudItemConfig =
        normalizedHudItems().first { it.type == type.key }

    fun resolvedSlides(library: List<SlideItem>): List<SlideItem> {
        val byId = library.associateBy { it.id }
        val resolved = slideIds.distinct().mapNotNull { byId[it] }
        return if (resolved.isNotEmpty()) resolved else emptyList()
    }

    fun activeSlidesFor(settings: AppStateSettings): List<SlideItem> =
        resolvedSlides(settings.slides).filter { it.showInSlideshow }

    fun totalDurationSecondsFor(settings: AppStateSettings): Int =
        activeSlidesFor(settings).sumOf { it.duration.coerceIn(4, 120) }

    fun resolveActiveOverlays(allOverlays: List<FloatingOverlayItem>): List<FloatingOverlayItem> {
        if (overlayIds.isEmpty()) return emptyList()
        val byId = allOverlays.associateBy { it.id }
        return overlayIds.mapNotNull { byId[it] }
            .filter { it.title.isNotBlank() || it.message.isNotBlank() }
    }

    companion object {
        fun defaultHudItemsForState(stateKey: String): List<HudItemConfig> {
            val target = SlideshowTargetState.fromKey(stateKey)
            val supportsHud = target?.supportsHud ?: true
            val isFullscreenSlideshow = stateKey.equals("standby_slideshow", ignoreCase = true)
            val isStandbyBox = !isFullscreenSlideshow && (target?.supportsDualPresentation == true)
            return HudWidgetType.entries.map { widget ->
                val defaultVisible = when {
                    !supportsHud -> false
                    isStandbyBox -> widget == HudWidgetType.LIST_OVERLAY ||
                        widget == HudWidgetType.QR_INFAQ ||
                        widget == HudWidgetType.QR_FINANCE
                    isFullscreenSlideshow -> widget == HudWidgetType.BRAND ||
                        widget == HudWidgetType.CARD_TANGGAL ||
                        widget == HudWidgetType.CARD_JAM ||
                        widget == HudWidgetType.LIST_OVERLAY ||
                        widget == HudWidgetType.QR_INFAQ ||
                        widget == HudWidgetType.QR_FINANCE
                    else -> false
                }
                HudItemConfig(
                    type = widget.key,
                    visible = defaultVisible,
                    position = widget.defaultPosition,
                    priority = widget.defaultPriority
                )
            }
        }

        fun defaultForState(state: SlideshowTargetState): StateSlideshowConfig =
            StateSlideshowConfig(
                stateKey = state.key,
                enabled = true,
                groupId = null,
                slideIds = SlideItem.defaultSystemSlides().map { it.id },
                overlayIds = emptyList(),
                hudItems = defaultHudItemsForState(state.key)
            )

        fun defaultMap(): Map<String, StateSlideshowConfig> =
            SlideshowTargetState.entries.associate { state ->
                state.key to defaultForState(state)
            }
    }
}

@Serializable
data class StandbySlideshowSettings(
    val enabled: Boolean = false,
    val durationMain: Int = 60, // legacy seconds field kept synced with durationMainMinutes
    val durationMainMinutes: Int? = null, // minutes staying in `standby` before entering `standby_slideshow`
    val repeatCount: Int = 1,   // number of full slide cycles in `standby_slideshow` before returning
    val showNextPrayerCard: Boolean = true, // Show floating Next Prayer Card in bottom-right when near Adzan
    val nextPrayerThresholdMinutes: Int = 30
) {
    fun resolvedDurationMainMinutes(): Int =
        (durationMainMinutes ?: ((durationMain + 59) / 60).coerceAtLeast(1)).coerceIn(1, 60)

    fun resolvedDurationMainSeconds(): Long =
        resolvedDurationMainMinutes().toLong() * 60L

    fun resolvedRepeatCount(): Int = repeatCount.coerceIn(1, 10)
}

@Serializable
data class ScreenSaverSchedule(
    val id: String = "default",
    val startTime: String = "22:00",
    val endTime: String = "03:00",
    val enabled: Boolean = true
)

@Serializable
data class ScreenSaverSettings(
    val enabled: Boolean = false,
    val schedules: List<ScreenSaverSchedule> = listOf(ScreenSaverSchedule()),
    val message: String = "Mode Hemat Daya — Al-Gaffar TV"
)

// ==================== LIVE, QR, ONLINE FINANCE, CUSTOM AUDIO ====================

@Serializable
data class LiveScheduleTrigger(
    val id: String = "",
    val prayerId: String = "maghrib",
    val referencePoint: String = "tartil",
    val startOffsetMinutes: Int = -15,
    val durationMinutes: Int = 10,
    val enabled: Boolean = false
)

@Serializable
data class LiveSettings(
    val enabled: Boolean = false,
    val makkahEnabled: Boolean = false,
    val madinahEnabled: Boolean = false,
    val customEnabled: Boolean = false,
    val source: String = "makkah", // "makkah" | "madinah" | "custom"
    val customVideoId: String = "",
    val makkahVideoId: String = "Cm1v4bteXbI",
    val madinahVideoId: String = "9A1S0xAPVIs",
    val makkahHlsUrl: String = "",
    val madinahHlsUrl: String = "",
    val customStreamUrl: String = "",
    val preferNativeHls: Boolean = true,
    val muted: Boolean = false,
    val showInMainSlide: Boolean = false,
    val directLiveEnabled: Boolean = false,
    val directLiveDurationMinutes: Int = 30, // 0 = non-stop / manual stop
    val directLiveStartEpochMs: Long = 0L,
    val schedules: List<LiveScheduleTrigger> = emptyList()
) {
    val activeYoutubeId: String
        get() = when (source) {
            "makkah" -> makkahVideoId
            "madinah" -> madinahVideoId
            else -> customVideoId.ifBlank { makkahVideoId }
        }

    val activeHlsUrl: String
        get() = when (source) {
            "makkah" -> makkahHlsUrl.trim()
            "madinah" -> madinahHlsUrl.trim()
            else -> customStreamUrl.trim().takeIf {
                it.startsWith("http://", true) || it.startsWith("https://", true)
            }?.takeIf {
                it.contains(".m3u8", true) || it.contains("/hls/", true)
            }.orEmpty()
        }
}

@Serializable
data class MasjidQrSettings(
    val enabled: Boolean = false,
    val label: String = "Infaq & Sedekah Digital Masjid",
    val link: String = "",
    val customQrImage: String = "",
    val showFloatingOnMain: Boolean = true,
    val floatingPosition: String = "bottom-right", // "top-left" | "bottom-left" | "top-right" | "bottom-right"
    val bankName: String = "",
    val nomorRekening: String = "",
    val atasNama: String = ""
)

@Serializable
data class OnlineFinanceSettings(
    val enabled: Boolean = false,
    val qrLabel: String = "Laporan Keuangan Online",
    val sheetUrl: String = "",
    val reportUrl: String = "",
    val bankName: String = "",
    val nomorRekening: String = "",
    val atasNama: String = "",
    val refreshIntervalMinutes: Int = 15,
    val showInMainSlide: Boolean = false, // legacy field kept for JSON compatibility
    val showFloatingOnMain: Boolean = true,
    val slideDuration: Int = 15
)

@Serializable
data class ScheduledAudioItem(
    val id: String = "",
    val name: String = "",
    val audioFile: String = "",
    val scheduleType: String = "weekly", // "weekly" | "once"
    val dayOfWeek: Int = 5,              // 0=Sun..6=Sat (5=Fri)
    val date: String = "",               // YYYY-MM-DD for "once"
    val time: String = "11:00",          // HH:mm
    val durationMinutes: Int = 15,
    val enabled: Boolean = true
)

@Serializable
data class CustomAudioSettings(
    val isPlayingLive: Boolean = false,
    val liveAudioFile: String = "",
    val liveDurationMinutes: Int = 10,
    val schedules: List<ScheduledAudioItem> = emptyList()
)

// ==================== RELAY / SWITCH CONTROLLER SETTINGS ====================

@Serializable
data class PrayerSwitchSchedule(
    val onOffset: Int? = null,  // minutes before prayer (positive)
    val offOffset: Int? = null  // minutes after prayer (positive)
)

@Serializable
data class SwitchChannelConfig(
    val id: String = "",
    val name: String = "",
    val pin: Int = 1,
    val enabled: Boolean = false,
    val triggerMode: String = "prayer", // "prayer" | "state"
    val schedules: Map<String, PrayerSwitchSchedule> = emptyMap(),
    val onOffset: Int = -15,            // legacy fallback minutes relative to prayer
    val offOffset: Int = 30,            // legacy fallback minutes after prayer
    val activePrayers: List<String> = listOf("fajr", "dhuhr", "asr", "maghrib", "isha"),
    val onState: String = "tartil",
    val onStateOffset: Int = 0,
    val offState: String = "pelaksanaan_sholat",
    val offStateOffset: Int = 0,
    val manualState: Boolean = false
) {
    companion object {
        fun defaultEmptyPrayerSchedules(): Map<String, PrayerSwitchSchedule> = linkedMapOf(
            "fajr" to PrayerSwitchSchedule(),
            "dhuhr" to PrayerSwitchSchedule(),
            "asr" to PrayerSwitchSchedule(),
            "maghrib" to PrayerSwitchSchedule(),
            "isha" to PrayerSwitchSchedule()
        )
    }
}

@Serializable
data class SwitchSettings(
    val enabled: Boolean = false,
    val connectionType: String = "wifi", // "wifi" | "usb"
    val wifiIp: String = "192.168.1.250",
    val wifiMode: String = "online", // "online" (WiFi Masjid + Live Aktif) | "offline_ap" (Hotspot AP 192.168.4.1)
    val targetWifiSsid: String = "",
    val targetWifiPassword: String = "",
    val staticIpLastOctet: Int = 250,
    val usbPort: String = "/dev/ttyUSB0",
    val baudRate: Int = 9600,
    val boardProfile: String = BOARD_ESP32, // "usb_relay" | "esp32" | "wemos_d1"
    val switches: List<SwitchChannelConfig> = defaultSwitchChannels()
) {
    fun normalizedBoardProfile(): String = normalizeBoardProfile(boardProfile)

    fun maxRelayPins(): Int = when (normalizedBoardProfile()) {
        BOARD_USB_RELAY -> 2
        BOARD_WEMOS_D1 -> 4
        else -> 8
    }

    fun isPlugAndPlayUsbRelay(): Boolean = normalizedBoardProfile() == BOARD_USB_RELAY

    companion object {
        const val BOARD_USB_RELAY = "usb_relay"
        const val BOARD_ESP32 = "esp32"
        const val BOARD_WEMOS_D1 = "wemos_d1"
        const val MAX_RELAY_PINS = 8

        fun normalizeBoardProfile(profile: String?): String = when (profile?.trim()?.lowercase()) {
            BOARD_USB_RELAY, "usb_relay_1", "usb_relay_2" -> BOARD_USB_RELAY
            BOARD_WEMOS_D1, "wemos_4", "wemos_2", "wemos" -> BOARD_WEMOS_D1
            else -> BOARD_ESP32
        }

        fun nextAvailablePin(switches: List<SwitchChannelConfig>, maxPins: Int = MAX_RELAY_PINS): Int {
            val used = switches.map { it.pin }.toSet()
            return (1..maxPins).firstOrNull { it !in used }
                ?: ((switches.maxOfOrNull { it.pin } ?: 0) + 1).coerceIn(1, maxPins)
        }

        private fun acSchedules(): Map<String, PrayerSwitchSchedule> = linkedMapOf(
            "fajr" to PrayerSwitchSchedule(onOffset = 60, offOffset = 30),
            "dhuhr" to PrayerSwitchSchedule(onOffset = 90, offOffset = 60),
            "asr" to PrayerSwitchSchedule(onOffset = 60, offOffset = 45),
            "maghrib" to PrayerSwitchSchedule(onOffset = 60, offOffset = null),
            "isha" to PrayerSwitchSchedule(onOffset = null, offOffset = 45)
        )

        fun defaultSwitchChannels(): List<SwitchChannelConfig> = listOf(
            SwitchChannelConfig(
                id = "saklar_1",
                name = "SAKLAR 1",
                pin = 1,
                enabled = true,
                schedules = linkedMapOf(
                    "fajr" to PrayerSwitchSchedule(onOffset = 30, offOffset = 60),
                    "dhuhr" to PrayerSwitchSchedule(),
                    "asr" to PrayerSwitchSchedule(),
                    "maghrib" to PrayerSwitchSchedule(onOffset = 30, offOffset = null),
                    "isha" to PrayerSwitchSchedule(onOffset = null, offOffset = 60)
                )
            ),
            SwitchChannelConfig(
                id = "saklar_2",
                name = "SAKLAR 2",
                pin = 2,
                enabled = true,
                schedules = linkedMapOf(
                    "fajr" to PrayerSwitchSchedule(onOffset = null, offOffset = 60),
                    "dhuhr" to PrayerSwitchSchedule(),
                    "asr" to PrayerSwitchSchedule(),
                    "maghrib" to PrayerSwitchSchedule(onOffset = 30, offOffset = null),
                    "isha" to PrayerSwitchSchedule()
                )
            ),
            SwitchChannelConfig(
                id = "saklar_3",
                name = "SAKLAR 3",
                pin = 3,
                enabled = true,
                schedules = acSchedules()
            ),
            SwitchChannelConfig(
                id = "saklar_4",
                name = "SAKLAR 4",
                pin = 4,
                enabled = true,
                schedules = acSchedules()
            ),
            SwitchChannelConfig(
                id = "saklar_5",
                name = "SAKLAR 5",
                pin = 5,
                enabled = true,
                schedules = acSchedules()
            ),
            SwitchChannelConfig(
                id = "saklar_6",
                name = "SAKLAR 6",
                pin = 6,
                enabled = true,
                triggerMode = "state",
                onState = "tartil",
                onStateOffset = -1,
                offState = "pelaksanaan_sholat",
                offStateOffset = 5
            ),
            SwitchChannelConfig(
                id = "saklar_7",
                name = "SAKLAR 7",
                pin = 7,
                enabled = true,
                triggerMode = "state",
                onState = "pelaksanaan_sholat",
                onStateOffset = -1,
                offState = "pelaksanaan_sholat",
                offStateOffset = 5
            ),
            SwitchChannelConfig(
                id = "saklar_8",
                name = "SAKLAR 8",
                pin = 8,
                enabled = false
            )
        )
    }
}

// ==================== LAYOUT, THEME & AUTH SETTINGS ====================

@Serializable
enum class LayoutPosition(val serialName: String) {
    @SerialName("horizontal")
    HORIZONTAL("horizontal"),

    @SerialName("vertical-left")
    VERTICAL_LEFT("vertical-left"),

    @SerialName("vertical-right")
    VERTICAL_RIGHT("vertical-right")
}

@Serializable
enum class ScaleMode(val serialName: String) {
    @SerialName("stretch")
    STRETCH("stretch"),

    @SerialName("contain")
    CONTAIN("contain"),

    @SerialName("cover")
    COVER("cover")
}

@Serializable
data class LayoutSettings(
    val position: LayoutPosition = LayoutPosition.HORIZONTAL,
    val autoRotateLayout: Boolean = false,
    val scaleMode: ScaleMode = ScaleMode.STRETCH
)

@Serializable
data class CustomThemeItem(
    val id: String = "",
    val name: String = "Tema Kustom",
    val bgPrimary: String = "#064E3B",
    val bgSecondary: String = "#047857",
    val accent: String = "#10B981",
    val textPrimary: String = "#FFFFFF",
    val textSecondary: String = "#A7F3D0"
)

@Serializable
data class ThemeSettings(
    val currentThemeId: String = "emerald",
    val autoThemeEnabled: Boolean = false,
    val changeOnPrayerTime: Boolean = true,
    val customThemes: List<CustomThemeItem> = emptyList()
)

@Serializable
data class UserAccount(
    val id: String = "superadmin-1",
    val username: String = "admin",
    val pinHash: String = "732911", // Supports both SHA-256 hex or initial default PIN migration
    val role: String = "superadmin" // "superadmin" | "admin" | "user"
)

@Serializable
data class InfoCardItem(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val subtitle: String = "",
    val enabled: Boolean = true,
    val fontScale: Int = 100
)

@Serializable
data class CustomIslamicEventItem(
    val id: String = "",
    val name: String = "",
    val type: String = "hijri", // "hijri" | "gregorian" | "custom"
    val hijriMonth: Int = 1,
    val hijriDay: Int = 1,
    val gregorianDate: String = "",
    val customSubtitle: String = "",
    val enabled: Boolean = true,
    val fontScale: Int = 100
)

@Serializable
data class InfoDisplaySettings(
    val enableSunnahFasting: Boolean = true,
    val sunnahFastingFontScale: Int = 100,
    val lookaheadDays: Int = 60,
    val islamicEvents: List<CustomIslamicEventItem> = defaultIslamicEvents()
) {
    companion object {
        fun defaultIslamicEvents(): List<CustomIslamicEventItem> = listOf(
            CustomIslamicEventItem("phbi-1", "Tahun Baru Islam", "hijri", 1, 1),
            CustomIslamicEventItem("phbi-2", "Hari Asyura", "hijri", 1, 10),
            CustomIslamicEventItem("phbi-3", "Maulid Nabi SAW", "hijri", 3, 12),
            CustomIslamicEventItem("phbi-4", "Isra Mi'raj", "hijri", 7, 27),
            CustomIslamicEventItem("phbi-5", "Nisfu Sya'ban", "hijri", 8, 15),
            CustomIslamicEventItem("phbi-6", "Bulan Ramadhan", "hijri", 9, 1),
            CustomIslamicEventItem("phbi-7", "Nuzulul Qur'an", "hijri", 9, 17),
            CustomIslamicEventItem("phbi-8", "Idul Fitri", "hijri", 10, 1),
            CustomIslamicEventItem("phbi-9", "Puasa Arafah", "hijri", 12, 9),
            CustomIslamicEventItem("phbi-10", "Idul Adha", "hijri", 12, 10)
        )
    }
}

@Serializable
data class MediaDisplaySettings(
    val tartilMediaType: String = "image", // "image" | "video"
    val tarhimMediaType: String = "image", // "image" | "video"
    val tartilVideo: String = "",
    val tarhimVideo: String = "",
    val tartilImages: List<String> = emptyList(),
    val tarhimImages: List<String> = emptyList(),
    val tartilSlideInterval: Int = 12,
    val tarhimSlideInterval: Int = 12,
    val doaAdzanEnabled: Boolean = true,
    val doaAdzanDuration: Int = 45, // seconds (15-120)
    val doaAdzanImage: String = "",
    val khutbahJumatImage: String = "",
    val khutbahIdulFitriImage: String = "",
    val khutbahIdulAdhaImage: String = "",
    val ceramahTarawihImage: String = "",
    val sholat5WaktuImage: String = "",
    val sholatJumatImage: String = "",
    val sholatIdulFitriImage: String = "",
    val sholatIdulAdhaImage: String = "",
    val sholatTarawihWitirImage: String = ""
)

@Serializable
data class KioskMaintenanceSettings(
    val autoRestartMode: String = "off", // "off" | "daily" | "weekly"
    val autoRestartAction: String = "app", // "app" | "reboot_device"
    val autoRestartHour: Int = 3,
    val autoRestartMinute: Int = 0,
    val autoRestartDayOfWeek: Int = 1 // 1 = Senin .. 7 = Minggu (ISO-8601)
)

/**
 * Editable Hadith quotes, Do'a texts, and fullscreen reminder sentences.
 * Eliminates hardcoded religious quotes / screen messages so DKM admins can customize or hide them
 * from both Android TV Settings and Remote PWA.
 */
@Serializable
data class ScreenTextsSettings(
    // 1. Layar Adzan (AppState.ADZAN)
    val adzanHadith: String = "Barangsiapa ketika mendengar adzan mengucapkan doa setelah adzan, maka ia berhak mendapatkan syafa'atku pada hari kiamat. (HR. Bukhari)",
    // 2. Layar Menunggu Iqomah (AppState.MENUNGGU_IQOMAH)
    val iqomahHadith: String = "Doa di antara adzan dan iqomah tidak tertolak. (HR. Abu Dawud & Tirmidzi)",
    val iqomahWarning: String = "Iqomah segera tiba... HARAP TIDAK MEMULAI SHOLAT SUNNAT.",
    // 3. Layar Waktu Jum'at & Tarawih
    val waktuJumatReminder: String = "Mohon tenang dan dengarkan pengumuman serta laporan kas masjid sebelum Khotib naik mimbar.",
    val tarawihReminder: String = "Mohon tenang dan bersiap melaksanakan ibadah Sholat Tarawih & Witir berjamaah.",
    // 4. Layar Hari Raya & Info Qurban
    val idulFitriReminder: String = "Taqabbalallahu Minna Wa Minkum • Mohon tenang dan bersiap melaksanakan Sholat Idul Fitri.",
    val idulAdhaReminder: String = "Allahu Akbar, Allahu Akbar • Mari bersiap melaksanakan Sholat Idul Adha & Ibadah Qurban.",
    val infoQurbanReminder: String = "Semoga Allah menerima amal ibadah Qurban kita semua dan melimpahkan keberkahan.",
    // 5. Layar QR & Keuangan Online
    val masjidQrGuidance: String = "Pindai QR Code di samping menggunakan aplikasi Mobile Banking atau E-Wallet (QRIS) Anda untuk menyalurkan infaq & sedekah terbaik.",
    val financeQrGuidance: String = "Pindai QR Code di samping menggunakan kamera smartphone untuk melihat rincian mutasi pemasukan, pengeluaran, dan saldo kas masjid secara real-time.",
    val onlineFinanceFooterQuote: String = "Transparansi & akuntabilitas pengelolaan infaq jamaah {{Nama Masjid}}. Semoga Allah membalas kebaikan para muhsinin."
)

@Serializable
data class IqomahHadithItem(
    val id: String = "",
    val translation: String = "",
    val source: String = "",
    val enabled: Boolean = true
)

val DEFAULT_ADZAN_HADITHS: List<IqomahHadithItem> = listOf(
    IqomahHadithItem(
        id = "1",
        translation = "“Barangsiapa ketika mendengar adzan mengucapkan doa setelah adzan, maka ia berhak mendapatkan syafa'atku pada hari kiamat.”",
        source = "HR. Bukhari",
        enabled = true
    ),
    IqomahHadithItem(
        id = "2",
        translation = "“Apabila kalian mendengar muadzin, maka ucapkanlah seperti apa yang diucapkan muadzin, kemudian bershalawatlah kepadaku.”",
        source = "HR. Muslim",
        enabled = true
    ),
    IqomahHadithItem(
        id = "3",
        translation = "“Jika panggilan sholat (adzan) dikumandangkan, maka setan akan lari terbirit-birit hingga tidak mendengar adzan.”",
        source = "HR. Bukhari & Muslim",
        enabled = true
    ),
    IqomahHadithItem(
        id = "4",
        translation = "“Sesungguhnya para muadzin adalah orang-orang yang paling mulia dan paling panjang lehernya pada hari kiamat.”",
        source = "HR. Muslim",
        enabled = true
    )
)

val DEFAULT_IQOMAH_HADITHS: List<IqomahHadithItem> = listOf(
    IqomahHadithItem(
        id = "1",
        translation = "“Doa di antara adzan dan iqomah tidak akan ditolak.”",
        source = "HR. Abu Dawud & Tirmidzi",
        enabled = true
    ),
    IqomahHadithItem(
        id = "2",
        translation = "“Salah seorang di antara kalian senantiasa dianggap berada dalam sholat selama ia menunggu sholat.”",
        source = "HR. Bukhari & Muslim",
        enabled = true
    ),
    IqomahHadithItem(
        id = "3",
        translation = "“Luruskanlah shaf-shaf kalian, karena sesungguhnya meluruskan shaf termasuk kesempurnaan shalat.”",
        source = "HR. Bukhari & Muslim",
        enabled = true
    ),
    IqomahHadithItem(
        id = "4",
        translation = "“Luruskanlah shaf, sejajarkanlah bahu-bahu kalian, dan tutuplah celah-celah yang kosong.”",
        source = "HR. Abu Dawud",
        enabled = true
    )
)

/**
 * One playback entry pairing a [SlideItem] with its owning [SlideshowGroup] and that group's
 * isolated [StateSlideshowConfig] (so HUDs & overlays never leak across groups).
 */
data class GroupSlideEntry(
    val slide: SlideItem,
    val ownerGroup: SlideshowGroup? = null,
    val effectiveConfig: StateSlideshowConfig
)

// ==================== ROOT SETTINGS OBJECT ====================

@Serializable
data class AppStateSettings(
    val schemaVersion: Int = 8,
    val onboardingCompleted: Boolean = false,
    val currentState: AppState = AppState.STANDBY,
    val brand: BrandSettings = BrandSettings(),
    val prayerSettings: PrayerSettings = PrayerSettings(),
    val prayers: FivePrayerConfigs = FivePrayerConfigs(),
    val jumat: JumatSettings = JumatSettings(),
    val ramadhan: RamadhanSettings = RamadhanSettings(),
    val idulFitri: IdulFitriSettings = IdulFitriSettings(),
    val idulAdha: IdulAdhaSettings = IdulAdhaSettings(),
    val infoQurban: InfoQurbanSettings = InfoQurbanSettings(),
    val slideConfig: SlideGlobalConfig = SlideGlobalConfig(),
    val slides: List<SlideItem> = SlideItem.defaultSystemSlides(),
    val slideGroups: List<SlideshowGroup> = SlideshowGroup.defaultGroups(),
    val stateSlideshows: Map<String, StateSlideshowConfig> = StateSlideshowConfig.defaultMap(),
    val standbySlideshow: StandbySlideshowSettings = StandbySlideshowSettings(),
    val screensaver: ScreenSaverSettings = ScreenSaverSettings(),
    val live: LiveSettings = LiveSettings(),
    val masjidQr: MasjidQrSettings = MasjidQrSettings(),
    val onlineFinance: OnlineFinanceSettings = OnlineFinanceSettings(),
    val customAudio: CustomAudioSettings = CustomAudioSettings(),
    val switchSettings: SwitchSettings = SwitchSettings(),
    val layoutSettings: LayoutSettings = LayoutSettings(),
    val themeSettings: ThemeSettings = ThemeSettings(),
    val infoSettings: InfoDisplaySettings = InfoDisplaySettings(),
    val media: MediaDisplaySettings = MediaDisplaySettings(),
    val screenTexts: ScreenTextsSettings = ScreenTextsSettings(),
    val adzanHadiths: List<IqomahHadithItem> = DEFAULT_ADZAN_HADITHS,
    val iqomahHadiths: List<IqomahHadithItem> = DEFAULT_IQOMAH_HADITHS,
    val kioskMaintenance: KioskMaintenanceSettings = KioskMaintenanceSettings(),
    val globalVolume: Float = 1.0f,
    val performanceMode: Boolean = true,
    val virtualKeyboardMode: String = "auto", // "auto" | "enabled" | "disabled"
    val floatingOverlays: List<FloatingOverlayItem> = FloatingOverlayItem.defaultItems(),
    val overlayTextList: List<String> = listOf(
        "Selamat datang — Mohon luruskan dan rapatkan shaf serta nonaktifkan dering HP saat sholat berlangsung.",
        "Mari makmurkan masjid dengan sholat berjamaah tepat waktu dan infaq terbaik."
    ),
    val overlayVisibleDuration: Int = 60, // Siklus Tampilan Global: durasi tampil (detik)
    val overlayHiddenDuration: Int = 30,  // Siklus Tampilan Global: durasi sembunyi (detik), 0 = selalu tampil
    val overlaySpeed: Int = 50,           // legacy field kept for JSON compatibility
    val overlayPosition: String = "bottom", // legacy field kept for JSON compatibility
    val overlaySlideClearSeconds: Int = 5,  // legacy field kept for JSON compatibility
    val mosqueInfoList: List<InfoCardItem> = listOf(
        InfoCardItem(
            id = "info-1",
            title = "INFO KAJIAN",
            content = "Memahami Makna Shalat",
            subtitle = "Ba'da Maghrib @ Ruang Utama"
        ),
        InfoCardItem(
            id = "info-2",
            title = "INFAQ & SEDEKAH",
            content = "Salurkan Infaq Terbaik Anda",
            subtitle = "Melalui Kotak Amal / QRIS Masjid"
        )
    ),
    val users: List<UserAccount> = listOf(UserAccount())
) {
    /**
     * Resolves enabled [SlideshowGroup]s explicitly configured for [state] and optional [area].
     * For `IDUL_FITRI` and `IDUL_ADHA` in `SLIDESHOW_BOX` (Layar Utama), temporarily replaces `STANDBY`
     * when dedicated groups exist, falling back to `STANDBY` groups if none are configured.
     */
    fun resolveConfiguredGroupsForState(
        state: SlideshowTargetState,
        area: SlideshowDisplayArea? = null
    ): List<SlideshowGroup> {
        fun filterFor(target: SlideshowTargetState): List<SlideshowGroup> =
            slideGroups.filter { grp ->
                grp.enabled &&
                    grp.matchesState(target) &&
                    (area == null || grp.matchesArea(area)) &&
                    grp.activeSlidesFor(this, area).isNotEmpty()
            }

        val direct = filterFor(state)
        if (direct.isNotEmpty()) return direct

        if ((state == SlideshowTargetState.IDUL_FITRI || state == SlideshowTargetState.IDUL_ADHA) &&
            area == SlideshowDisplayArea.SLIDESHOW_BOX
        ) {
            return filterFor(SlideshowTargetState.STANDBY)
        }

        return emptyList()
    }

    /**
     * Resolves enabled [SlideshowGroup]s for [state] and optional [area], always falling back
     * to default `welcome` & `analog_clock` slides so no state is ever blank.
     */
    fun resolveGroupsForState(
        state: SlideshowTargetState,
        area: SlideshowDisplayArea? = null
    ): List<SlideshowGroup> {
        val configured = resolveConfiguredGroupsForState(state, area)
        if (configured.isNotEmpty()) return configured

        val defaults = SlideItem.defaultSystemSlides()
        return listOf(
            SlideshowGroup(
                id = "fallback-default-${state.key}",
                name = "Default",
                enabled = true,
                slideIds = defaults.map { it.id },
                slides = defaults,
                displayArea = SlideshowDisplayArea.BOTH.key,
                targetStates = listOf(state.key),
                standbyExtras = SlideshowOverlaySettings(),
                fullscreenExtras = SlideshowOverlaySettings(),
                overlayIds = emptyList(),
                overlayRenderArea = OverlayRenderArea.HIDDEN.key,
                qrRenderArea = OverlayRenderArea.HIDDEN.key,
                showQrCard = false
            )
        )
    }

    private fun normalizeHudItemsForState(
        cfg: StateSlideshowConfig,
        state: SlideshowTargetState,
        isAreaSlide: Boolean
    ): List<HudItemConfig> = cfg.normalizedHudItems().let { items ->
        when {
            !state.supportsHud -> items.map { it.copy(visible = false) }
            isAreaSlide -> items.map { item ->
                val w = item.widgetType
                if (w != null && w in HudWidgetType.AREA_HUD_WIDGET_TYPES) item else item.copy(visible = false)
            }
            else -> items
        }
    }

    private fun baseStateConfig(state: SlideshowTargetState): StateSlideshowConfig =
        stateSlideshows[state.key]
            ?: if (state == SlideshowTargetState.IDUL_FITRI || state == SlideshowTargetState.IDUL_ADHA) {
                stateSlideshows[SlideshowTargetState.STANDBY.key]
            } else {
                null
            }
            ?: StateSlideshowConfig.defaultForState(state)

    /**
     * Resolves the ordered list of active [SlideshowGroup]s for [state] & [isAreaSlide] without
     * merging their HUDs together.
     */
    fun resolveActiveGroupsForState(
        state: SlideshowTargetState,
        isAreaSlide: Boolean = false
    ): List<SlideshowGroup> {
        val base = baseStateConfig(state)
        val explicitGroupIds = base.resolvedGroupIds(isAreaSlide = isAreaSlide)
        val explicitGroups = explicitGroupIds.mapNotNull { gid -> slideGroups.firstOrNull { it.id == gid } }
        val surfaceGroups = slideGroups.filter { grp ->
            grp.enabled && (if (isAreaSlide) grp.isAreaDisplaySurface() else !grp.isAreaDisplaySurface())
        }
        val hasCustomLegacySlides = explicitGroups.isEmpty() &&
            slideGroups == SlideshowGroup.defaultGroups() &&
            base.slideIds.isNotEmpty() &&
            base.slideIds != SlideItem.defaultSystemSlides().map { it.id }

        return when {
            explicitGroups.isNotEmpty() -> explicitGroups
            hasCustomLegacySlides -> emptyList()
            else -> surfaceGroups
        }
    }

    /**
     * Builds an isolated [StateSlideshowConfig] for a single [group] so its HUD items and
     * overlays never leak into other groups.
     */
    private fun resolveConfigForSingleGroup(
        base: StateSlideshowConfig,
        group: SlideshowGroup,
        state: SlideshowTargetState,
        isAreaSlide: Boolean
    ): StateSlideshowConfig {
        val rawCfg = base.copy(
            stateKey = state.key,
            groupId = if (isAreaSlide) base.groupId else group.id,
            areaGroupId = if (isAreaSlide) group.id else base.areaGroupId,
            groupIds = if (isAreaSlide) base.groupIds else listOf(group.id),
            areaGroupIds = if (isAreaSlide) listOf(group.id) else base.areaGroupIds,
            slideIds = group.resolvedSlideIds(),
            overlayIds = group.overlayIds,
            hudItems = if (group.hudItems.isNotEmpty()) group.hudItems else base.hudItems
        )
        return rawCfg.copy(
            hudItems = normalizeHudItemsForState(rawCfg, state, isAreaSlide)
        )
    }

    /**
     * Resolves the [StateSlideshowConfig] for [state] (for metadata, slide list summary, and
     * single-group bindings). Multi-group rendering uses [resolveGroupSlideEntries] so each group
     * keeps its own HUD strictly isolated.
     */
    fun resolveStateSlideshow(
        state: SlideshowTargetState,
        isAreaSlide: Boolean = false
    ): StateSlideshowConfig {
        val base = baseStateConfig(state)
        val explicitGroupIds = base.resolvedGroupIds(isAreaSlide = isAreaSlide)
        val explicitGroups = explicitGroupIds.mapNotNull { gid -> slideGroups.firstOrNull { it.id == gid } }
        val activeGroups = resolveActiveGroupsForState(state, isAreaSlide = isAreaSlide)

        val representativeHud = when {
            activeGroups.isEmpty() -> base.hudItems
            else -> activeGroups.first().hudItems.ifEmpty { base.hudItems }
        }

        val resolved = if (activeGroups.isNotEmpty()) {
            base.copy(
                stateKey = state.key,
                groupId = if (isAreaSlide) base.groupId else explicitGroups.firstOrNull()?.id,
                areaGroupId = if (isAreaSlide) explicitGroups.firstOrNull()?.id else base.areaGroupId,
                groupIds = if (isAreaSlide) base.groupIds else explicitGroups.map { it.id },
                areaGroupIds = if (isAreaSlide) explicitGroups.map { it.id } else base.areaGroupIds,
                slideIds = activeGroups.flatMap { it.resolvedSlideIds() }.distinct(),
                overlayIds = activeGroups.first().overlayIds,
                hudItems = representativeHud
            )
        } else {
            base.copy(stateKey = state.key)
        }

        return resolved.copy(
            stateKey = state.key,
            hudItems = normalizeHudItemsForState(resolved, state, isAreaSlide)
        )
    }

    /**
     * Resolves the per-group playback playlist for [state] & [isAreaSlide].
     * Each returned [GroupSlideEntry] carries its own owning [SlideshowGroup] and isolated
     * [StateSlideshowConfig], ensuring HUD items enabled in one group never show on another group.
     */
    fun resolveGroupSlideEntries(
        state: SlideshowTargetState,
        allowEmptyWhenDisabled: Boolean = false,
        isAreaSlide: Boolean = false
    ): List<GroupSlideEntry> {
        val base = baseStateConfig(state)
        if (allowEmptyWhenDisabled && !base.enabled) return emptyList()

        val activeGroups = resolveActiveGroupsForState(state, isAreaSlide = isAreaSlide)
        if (activeGroups.isNotEmpty()) {
            val entries = activeGroups.flatMap { grp ->
                val grpCfg = resolveConfigForSingleGroup(base, grp, state, isAreaSlide)
                grpCfg.activeSlidesFor(this).map { slide ->
                    GroupSlideEntry(
                        slide = slide,
                        ownerGroup = grp,
                        effectiveConfig = grpCfg
                    )
                }
            }
            if (entries.isNotEmpty()) return entries

            val allEmpty = activeGroups.all { it.resolvedSlideIds().isEmpty() }
            if (allowEmptyWhenDisabled && allEmpty) return emptyList()
            val fallbackOwner = activeGroups.first()
            val fallbackCfg = resolveConfigForSingleGroup(base, fallbackOwner, state, isAreaSlide)
            return SlideItem.defaultSystemSlides().map { slide ->
                GroupSlideEntry(
                    slide = slide,
                    ownerGroup = fallbackOwner,
                    effectiveConfig = fallbackCfg
                )
            }
        }

        val singleCfg = resolveStateSlideshow(state, isAreaSlide = isAreaSlide)
        val active = singleCfg.activeSlidesFor(this)
        val finalSlides = if (active.isNotEmpty()) {
            active
        } else if (allowEmptyWhenDisabled && singleCfg.slideIds.isEmpty()) {
            emptyList()
        } else {
            SlideItem.defaultSystemSlides()
        }
        return finalSlides.map { slide ->
            GroupSlideEntry(
                slide = slide,
                ownerGroup = null,
                effectiveConfig = singleCfg
            )
        }
    }

    /**
     * Binds multiple named [SlideshowGroup]s from [slideGroups] to [stateKey] in [stateSlideshows]
     * for either Area Slide (`isAreaSlide = true`) or Fullscreen (`false`).
     * Empty [selectedGroupIds] sets Default mode (all enabled groups on that surface).
     */
    fun assignGroupsToState(
        stateKey: String,
        selectedGroupIds: List<String>,
        isAreaSlide: Boolean = false
    ): AppStateSettings {
        val target = SlideshowTargetState.fromKey(stateKey)
        val existingState = stateSlideshows[stateKey]
            ?: (target?.let { StateSlideshowConfig.defaultForState(it) } ?: StateSlideshowConfig(stateKey = stateKey))
        val updatedStates = stateSlideshows.toMutableMap()
        val chosenGroups = selectedGroupIds.distinct().mapNotNull { gid ->
            slideGroups.firstOrNull { it.id == gid }
        }
        val chosenIds = chosenGroups.map { it.id }
        updatedStates[stateKey] = if (isAreaSlide) {
            existingState.copy(
                stateKey = stateKey,
                areaGroupId = chosenIds.firstOrNull(),
                areaGroupIds = chosenIds
            )
        } else if (chosenGroups.isNotEmpty()) {
            val firstWithHud = chosenGroups.firstOrNull { it.hudItems.isNotEmpty() }
            existingState.copy(
                stateKey = stateKey,
                groupId = chosenIds.first(),
                groupIds = chosenIds,
                slideIds = chosenGroups.flatMap { it.resolvedSlideIds() }.distinct(),
                overlayIds = chosenGroups.first().overlayIds,
                hudItems = firstWithHud?.hudItems ?: existingState.hudItems
            )
        } else {
            existingState.copy(
                stateKey = stateKey,
                groupId = null,
                groupIds = emptyList()
            )
        }

        val runtimeTargetKey = if (isAreaSlide) "${stateKey}_area" else stateKey
        val chosenIdSet = chosenIds.toSet()
        val updatedGroups = slideGroups.map { grp ->
            val withoutState = grp.targetStates.filterNot { it == runtimeTargetKey || (!isAreaSlide && it == stateKey) }
            if (grp.id in chosenIdSet) {
                grp.copy(enabled = true, targetStates = withoutState + runtimeTargetKey)
            } else {
                grp.copy(targetStates = withoutState)
            }
        }
        return copy(stateSlideshows = updatedStates, slideGroups = updatedGroups)
    }

    /**
     * Binds (or clears when [selectedGroupId] is null) a single named [SlideshowGroup] from [slideGroups]
     * to [stateKey] in [stateSlideshows] for either Area Slide (`isAreaSlide = true`) or Fullscreen (`false`).
     */
    fun assignGroupToState(
        stateKey: String,
        selectedGroupId: String?,
        isAreaSlide: Boolean = false
    ): AppStateSettings = assignGroupsToState(
        stateKey = stateKey,
        selectedGroupIds = listOfNotNull(selectedGroupId),
        isAreaSlide = isAreaSlide
    )

    /**
     * Resolves the active [SlideItem] list for [state] from the Slide Library.
     * Falls back to [SlideItem.defaultSystemSlides] when no slides are selected or enabled,
     * unless [allowEmptyWhenDisabled] is true and the state config is explicitly disabled.
     */
    fun resolveSlidesForState(
        state: SlideshowTargetState,
        allowEmptyWhenDisabled: Boolean = false,
        isAreaSlide: Boolean = false
    ): List<SlideItem> =
        resolveGroupSlideEntries(
            state = state,
            allowEmptyWhenDisabled = allowEmptyWhenDisabled,
            isAreaSlide = isAreaSlide
        ).map { it.slide }

    /**
     * Synchronizes [updatedLibrary] and [updatedStates] (plus legacy [slideGroups]) so every state
     * only references slide IDs that still exist in the Library.
     */
    fun withLibraryAndStates(
        updatedLibrary: List<SlideItem>,
        updatedStates: Map<String, StateSlideshowConfig> = stateSlideshows
    ): AppStateSettings {
        val validIdsSet = updatedLibrary.map { it.id }.toSet()
        val syncedStates = updatedStates.mapValues { (_, cfg) ->
            cfg.copy(slideIds = cfg.slideIds.filter { it in validIdsSet })
        }
        val byId = updatedLibrary.associateBy { it.id }
        val syncedGroups = slideGroups.map { grp ->
            val validIds = grp.resolvedSlideIds().filter { byId.containsKey(it) }
            val validStandbyIds = grp.standbySlideIds?.filter { byId.containsKey(it) }
            val validFullscreenIds = grp.fullscreenSlideIds?.filter { byId.containsKey(it) }
            grp.copy(
                slideIds = validIds,
                slides = validIds.mapNotNull { byId[it] },
                standbySlideIds = validStandbyIds,
                fullscreenSlideIds = validFullscreenIds
            )
        }
        return copy(
            slides = updatedLibrary,
            stateSlideshows = syncedStates,
            slideGroups = syncedGroups
        )
    }

    /**
     * Synchronizes [updatedLibrary] and [updatedGroups] so every group only references
     * slide IDs that still exist in the Library.
     */
    fun withLibraryAndGroups(
        updatedLibrary: List<SlideItem>,
        updatedGroups: List<SlideshowGroup> = slideGroups
    ): AppStateSettings = withLibraryAndStates(updatedLibrary, stateSlideshows).let { synced ->
        val byId = updatedLibrary.associateBy { it.id }
        val syncedGroups = updatedGroups.map { grp ->
            val validIds = grp.resolvedSlideIds().filter { byId.containsKey(it) }
            val validStandbyIds = grp.standbySlideIds?.filter { byId.containsKey(it) }
            val validFullscreenIds = grp.fullscreenSlideIds?.filter { byId.containsKey(it) }
            grp.copy(
                slideIds = validIds,
                slides = validIds.mapNotNull { byId[it] },
                standbySlideIds = validStandbyIds,
                fullscreenSlideIds = validFullscreenIds
            )
        }
        synced.copy(slideGroups = syncedGroups)
    }

    /**
     * Deletes [slideId] from the Slide Library (unless protected system slide) and
     * automatically removes it from every State Slideshow's slide list.
     */
    fun deleteSlideFromLibrary(slideId: String): AppStateSettings {
        val target = slides.firstOrNull { it.id == slideId }
        if (target?.isProtectedSystemSlide() == true) return this
        val updatedLibrary = slides.filterNot { it.id == slideId }
        return withLibraryAndStates(updatedLibrary, stateSlideshows)
    }

    /**
     * Prunes deleted floating overlay IDs from all states.
     */
    fun pruneStateOverlays(validOverlayIds: Set<String>): Map<String, StateSlideshowConfig> =
        stateSlideshows.mapValues { (_, cfg) ->
            cfg.copy(overlayIds = cfg.overlayIds.filter { it in validOverlayIds })
        }

    /**
     * Prunes deleted floating overlay IDs from all groups (both legacy and per-context extras).
     */
    fun pruneGroupOverlays(validOverlayIds: Set<String>): List<SlideshowGroup> =
        slideGroups.map { grp ->
            grp.copy(
                overlayIds = grp.overlayIds.filter { it in validOverlayIds },
                standbyExtras = grp.standbyExtras?.let { ex ->
                    ex.copy(overlayIds = ex.overlayIds.filter { it in validOverlayIds })
                },
                fullscreenExtras = grp.fullscreenExtras?.let { ex ->
                    ex.copy(overlayIds = ex.overlayIds.filter { it in validOverlayIds })
                }
            )
        }
}
