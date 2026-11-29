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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import id.algaffar.jwstv.data.auth.UserRole
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.algaffar.jwstv.domain.engine.JwsStateMachine
import id.algaffar.jwstv.domain.model.AppStateSettings
import id.algaffar.jwstv.domain.model.JumatJournalEntry
import id.algaffar.jwstv.domain.model.JumatKeuanganRecord
import id.algaffar.jwstv.domain.model.JumatPetugasRecord
import id.algaffar.jwstv.domain.model.QurbanGroup
import id.algaffar.jwstv.domain.model.RamadhanJadwalItem
import id.algaffar.jwstv.domain.model.ScreenSaverSchedule
import id.algaffar.jwstv.domain.model.TimeSlot
import id.algaffar.jwstv.ui.theme.LocalJwsTheme
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

/**
 * Category 4: ACARA (`jumat`, `ramadhan`, `idulFitri`, `idulAdha`, `state`, `live`, `switches`).
 */

@Composable
fun JumatSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val palette = LocalJwsTheme.current
    val confirmDelete = rememberDeleteConfirm(actions)
    val jumat = settings.jumat
    val today = LocalDate.now()
    val nearestFridayStr = remember(today) { JwsStateMachine.snapToNearestFriday(today).toString() }
    var targetFridayDate by remember { mutableStateOf(jumat.petugas.selectedDate.ifBlank { nearestFridayStr }) }

    val currentPetugas = jumat.petugas.records[targetFridayDate] ?: JumatPetugasRecord()
    val currentKeuangan = jumat.keuangan.records[targetFridayDate] ?: JumatKeuanganRecord(saldoKasLalu = jumat.keuangan.saldoKasLalu)

    var journalDesc by remember { mutableStateOf("") }
    var journalAmountStr by remember { mutableStateOf("") }
    var journalType by remember { mutableStateOf("in") }

    val rupiah = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 }
    }

    fun savePetugas(updated: JumatPetugasRecord) {
        actions.onUpdateSettings { prev ->
            val newMap = prev.jumat.petugas.records.toMutableMap()
            newMap[targetFridayDate] = updated
            prev.copy(
                jumat = prev.jumat.copy(
                    petugas = prev.jumat.petugas.copy(selectedDate = targetFridayDate, records = newMap)
                )
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        HybridSectionCard(
            title = "Pengaturan Mode Hari Jum'at & Petugas",
            subtitle = "Tanggal otomatis di-snap ke Hari Jum'at terdekat dan aktif tampil di TV mulai H-6"
        ) {
            HybridToggleRow(
                label = "Aktifkan Mode Khusus Hari Jum'at (Menggantikan Dzuhur)",
                checked = jumat.enabled,
                onCheckedChange = { v -> actions.onUpdateSettings { it.copy(jumat = it.jumat.copy(enabled = v)) } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridNumberStepper(
                    label = "Waktu Jum'at",
                    value = jumat.waktuJumatDuration,
                    min = 5,
                    max = 45,
                    onValueChange = { v -> actions.onUpdateSettings { it.copy(jumat = it.jumat.copy(waktuJumatDuration = v)) } },
                    modifier = Modifier.weight(1f)
                )
                HybridNumberStepper(
                    label = "Khutbah Jum'at",
                    value = jumat.khutbahDuration,
                    min = 10,
                    max = 60,
                    onValueChange = { v -> actions.onUpdateSettings { it.copy(jumat = it.jumat.copy(khutbahDuration = v)) } },
                    modifier = Modifier.weight(1f)
                )
                HybridNumberStepper(
                    label = "Sholat Jum'at",
                    value = jumat.sholatJumatDuration,
                    min = 10,
                    max = 45,
                    onValueChange = { v -> actions.onUpdateSettings { it.copy(jumat = it.jumat.copy(sholatJumatDuration = v)) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridTextInput(
                    label = "Pesan Layar Khutbah",
                    value = jumat.khutbahMessage,
                    onValueChange = { v -> actions.onUpdateSettings { it.copy(jumat = it.jumat.copy(khutbahMessage = v)) } },
                    modifier = Modifier.weight(1f)
                )
                HybridTextInput(
                    label = "Pesan Layar Sholat Jum'at",
                    value = jumat.sholatMessage,
                    onValueChange = { v -> actions.onUpdateSettings { it.copy(jumat = it.jumat.copy(sholatMessage = v)) } },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridTextInput(
                    label = "Tanggal Jum'at (YYYY-MM-DD)",
                    value = targetFridayDate,
                    onValueChange = { raw ->
                        targetFridayDate = runCatching {
                            JwsStateMachine.snapToNearestFriday(LocalDate.parse(raw.trim())).toString()
                        }.getOrDefault(raw)
                    },
                    modifier = Modifier.weight(1f)
                )
                HybridButton(
                    label = "Snap ke Jum'at Terdekat ($nearestFridayStr)",
                    onClick = {
                        targetFridayDate = nearestFridayStr
                        actions.onPostStatusMessage("✅ Tanggal Jum'at diset ke $nearestFridayStr.")
                    }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HybridTextInput("Nama Khotib", currentPetugas.khotib, { savePetugas(currentPetugas.copy(khotib = it)) }, modifier = Modifier.weight(1f))
                HybridTextInput("Nama Imam", currentPetugas.imam, { savePetugas(currentPetugas.copy(imam = it)) }, modifier = Modifier.weight(1f))
                HybridTextInput("Nama Muadzin / Bilal", currentPetugas.muadzin, { savePetugas(currentPetugas.copy(muadzin = it)) }, modifier = Modifier.weight(1f))
            }
        }

        HybridSectionCard(
            title = "Buku Kas & Jurnal Transaksi Jum'at ($targetFridayDate)",
            subtitle = "Saldo Akhir = ${rupiah.format(currentKeuangan.saldoAkhir)} (Masuk: ${rupiah.format(currentKeuangan.pemasukan)} • Keluar: ${rupiah.format(currentKeuangan.pengeluaran)})"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridTextInput(
                    label = "Judul Laporan Kas Jum'at",
                    value = jumat.keuangan.customTitle,
                    onValueChange = { v ->
                        actions.onUpdateSettings { it.copy(jumat = it.jumat.copy(keuangan = it.jumat.keuangan.copy(customTitle = v))) }
                    },
                    modifier = Modifier.weight(1f)
                )
                HybridTextInput(
                    label = "Saldo Kas Pekan Lalu (Rp)",
                    value = currentKeuangan.saldoKasLalu.toString(),
                    onValueChange = { v ->
                        val saldo = v.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        actions.onUpdateSettings { prev ->
                            val newMap = prev.jumat.keuangan.records.toMutableMap()
                            newMap[targetFridayDate] = currentKeuangan.copy(saldoKasLalu = saldo)
                            prev.copy(jumat = prev.jumat.copy(keuangan = prev.jumat.keuangan.copy(saldoKasLalu = saldo, records = newMap)))
                        }
                    },
                    modifier = Modifier.weight(0.8f)
                )
            }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("SUMBER DATA KAS JUM'AT", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                HybridSegmentedRow(
                    options = listOf("manual" to "Manual Lokal", "online" to "Google Sheets Online"),
                    selectedId = jumat.keuangan.source,
                    onSelect = { src ->
                        actions.onUpdateSettings { it.copy(jumat = it.jumat.copy(keuangan = it.jumat.keuangan.copy(source = src))) }
                    }
                )
            }

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HybridTextInput("Uraian Transaksi", journalDesc, { journalDesc = it }, "Infaq Kotak Amal Jum'at", modifier = Modifier.weight(1.3f))
                HybridTextInput("Nominal (Rp)", journalAmountStr, { journalAmountStr = it.filter { c -> c.isDigit() } }, "500000", modifier = Modifier.weight(0.8f))
                HybridButton(
                    label = if (journalType == "in") "MASUK (+)" else "KELUAR (-)",
                    isPrimary = (journalType == "in"),
                    isDanger = (journalType == "out"),
                    onClick = { journalType = if (journalType == "in") "out" else "in" }
                )
                HybridButton(
                    label = "+ Tambah",
                    icon = Icons.Default.Add,
                    isPrimary = true,
                    onClick = {
                        val amt = journalAmountStr.toLongOrNull() ?: 0L
                        if (journalDesc.isBlank() || amt <= 0L) {
                            actions.onPostStatusMessage("❌ Isi uraian dan nominal transaksi (> 0) terlebih dahulu!")
                        } else {
                            val newEntry = JumatJournalEntry(System.currentTimeMillis().toString(), journalDesc.trim(), amt, journalType)
                            val updatedEntries = currentKeuangan.entries + newEntry
                            val totalIn = updatedEntries.filter { it.type == "in" }.sumOf { it.amount }
                            val totalOut = updatedEntries.filter { it.type == "out" }.sumOf { it.amount }
                            actions.onUpdateSettings { prev ->
                                val newMap = prev.jumat.keuangan.records.toMutableMap()
                                newMap[targetFridayDate] = currentKeuangan.copy(pemasukan = totalIn, pengeluaran = totalOut, entries = updatedEntries)
                                prev.copy(jumat = prev.jumat.copy(keuangan = prev.jumat.keuangan.copy(records = newMap)))
                            }
                            actions.onPostStatusMessage("✅ Transaksi '${newEntry.description}' berhasil ditambahkan.")
                            journalDesc = ""
                            journalAmountStr = ""
                        }
                    }
                )
            }

            if (currentKeuangan.entries.isNotEmpty()) {
                currentKeuangan.entries.forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.bgPrimary.copy(alpha = 0.8f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(entry.description, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(
                            text = (if (entry.type == "in") "+ " else "- ") + rupiah.format(entry.amount),
                            color = if (entry.type == "in") Color(0xFF34D399) else Color(0xFFF87171),
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        HybridButton(
                            label = "Hapus",
                            icon = Icons.Default.Delete,
                            isDanger = true,
                            onClick = {
                                confirmDelete(
                                    itemLabel = "transaksi kas Jum'at",
                                    detail = entry.description
                                ) {
                                    val remaining = currentKeuangan.entries.filterNot { it.id == entry.id }
                                    val totalIn = remaining.filter { it.type == "in" }.sumOf { it.amount }
                                    val totalOut = remaining.filter { it.type == "out" }.sumOf { it.amount }
                                    actions.onUpdateSettings { prev ->
                                        val newMap = prev.jumat.keuangan.records.toMutableMap()
                                        newMap[targetFridayDate] = currentKeuangan.copy(pemasukan = totalIn, pengeluaran = totalOut, entries = remaining)
                                        prev.copy(jumat = prev.jumat.copy(keuangan = prev.jumat.keuangan.copy(records = newMap)))
                                    }
                                }
                            },
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RamadhanSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val palette = LocalJwsTheme.current
    val confirmDelete = rememberDeleteConfirm(actions)
    val ramadhan = settings.ramadhan
    val nightIdx = (ramadhan.currentNight - 1).coerceIn(0, 29)
    val currentPetugas = ramadhan.petugas.getOrNull(nightIdx)
    val currentKeuangan = ramadhan.keuangan.getOrNull(nightIdx)
    val currentTakjilList = ramadhan.takjil[ramadhan.currentNight.toString()].orEmpty()
    var newDonorName by remember { mutableStateOf("") }
    var newJadwalLabel by remember { mutableStateOf("") }
    var newJadwalSource by remember { mutableStateOf("custom") }
    var newJadwalPrayerId by remember { mutableStateOf("imsak") }
    var newJadwalCustomTime by remember { mutableStateOf("03:00") }
    var newJadwalHighlighted by remember { mutableStateOf(false) }

    val prayerSourceOptions = remember {
        listOf(
            HybridSelectOption("imsak", "Otomatis: Imsak"),
            HybridSelectOption("fajr", "Otomatis: Subuh"),
            HybridSelectOption("sunrise", "Otomatis: Syuruq"),
            HybridSelectOption("dhuha", "Otomatis: Dhuha"),
            HybridSelectOption("dhuhr", "Otomatis: Dzuhur"),
            HybridSelectOption("asr", "Otomatis: Ashar"),
            HybridSelectOption("maghrib", "Otomatis: Maghrib"),
            HybridSelectOption("isha", "Otomatis: Isya")
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        HybridSectionCard(
            title = "Mode Ramadhan, Durasi Tarawih & Petugas Malam Ke-${ramadhan.currentNight}",
            subtitle = "Otomatis menampilkan sesi Tarawih, Ceramah & Sholat Tarawih setelah Sholat Isya"
        ) {
            HybridToggleRow(
                label = "Aktifkan Mode Bulan Suci Ramadhan",
                checked = ramadhan.isRamadhan,
                onCheckedChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(isRamadhan = v)) } }
            )
            HybridToggleRow(
                label = "Sinkronkan Otomatis Malam Ramadhan dari Kalender Hijriah",
                checked = ramadhan.autoSyncNightFromHijri,
                onCheckedChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(autoSyncNightFromHijri = v)) } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridNumberStepper(
                    label = "Malam / Hari Ramadhan Aktif",
                    value = ramadhan.currentNight,
                    min = 1,
                    max = 30,
                    unit = "Ramadhan",
                    onValueChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(currentNight = v)) } },
                    modifier = Modifier.weight(1f)
                )
                HybridTextInput(
                    label = "Tahun Hijriah",
                    value = ramadhan.hijriYear,
                    onValueChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(hijriYear = v)) } },
                    modifier = Modifier.weight(0.6f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridNumberStepper("Slide Tarawih", ramadhan.tarawihDuration, { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(tarawihDuration = v)) } }, 1, 60, modifier = Modifier.weight(1f))
                HybridNumberStepper("Ceramah Tarawih", ramadhan.ceramahDuration, { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(ceramahDuration = v)) } }, 0, 60, modifier = Modifier.weight(1f))
                HybridNumberStepper("Sholat Tarawih", ramadhan.sholatTarawihDuration, { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(sholatTarawihDuration = v)) } }, 10, 90, modifier = Modifier.weight(1f))
            }

            if (currentPetugas != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HybridTextInput(
                        label = "Penceramah Malam #${ramadhan.currentNight}",
                        value = currentPetugas.penceramah,
                        onValueChange = { v ->
                            actions.onUpdateSettings { prev ->
                                val list = prev.ramadhan.petugas.toMutableList()
                                list[nightIdx] = currentPetugas.copy(penceramah = v)
                                prev.copy(ramadhan = prev.ramadhan.copy(petugas = list))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    HybridTextInput(
                        label = "Imam Tarawih",
                        value = currentPetugas.imamTarawih,
                        onValueChange = { v ->
                            actions.onUpdateSettings { prev ->
                                val list = prev.ramadhan.petugas.toMutableList()
                                list[nightIdx] = currentPetugas.copy(imamTarawih = v)
                                prev.copy(ramadhan = prev.ramadhan.copy(petugas = list))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    HybridTextInput(
                        label = "Imam Witir",
                        value = currentPetugas.imamWitir,
                        onValueChange = { v ->
                            actions.onUpdateSettings { prev ->
                                val list = prev.ramadhan.petugas.toMutableList()
                                list[nightIdx] = currentPetugas.copy(imamWitir = v)
                                prev.copy(ramadhan = prev.ramadhan.copy(petugas = list))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (currentKeuangan != null) {
            HybridSectionCard(
                title = "Laporan Kas Ramadhan Malam Ke-${ramadhan.currentNight}",
                subtitle = "Saldo Akhir = Rp ${String.format(Locale("id", "ID"), "%,d", currentKeuangan.saldoAkhir)}"
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HybridTextInput(
                        label = "Saldo Awal (Rp)",
                        value = currentKeuangan.saldoAwal.toString(),
                        onValueChange = { v ->
                            val num = v.filter { it.isDigit() }.toLongOrNull() ?: 0L
                            actions.onUpdateSettings { prev ->
                                val list = prev.ramadhan.keuangan.toMutableList()
                                list[nightIdx] = currentKeuangan.copy(saldoAwal = num)
                                prev.copy(ramadhan = prev.ramadhan.copy(keuangan = list))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    HybridTextInput(
                        label = "Infaq Pria (Rp)",
                        value = currentKeuangan.penerimaanPria.toString(),
                        onValueChange = { v ->
                            val num = v.filter { it.isDigit() }.toLongOrNull() ?: 0L
                            actions.onUpdateSettings { prev ->
                                val list = prev.ramadhan.keuangan.toMutableList()
                                list[nightIdx] = currentKeuangan.copy(penerimaanPria = num)
                                prev.copy(ramadhan = prev.ramadhan.copy(keuangan = list))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    HybridTextInput(
                        label = "Infaq Wanita (Rp)",
                        value = currentKeuangan.penerimaanWanita.toString(),
                        onValueChange = { v ->
                            val num = v.filter { it.isDigit() }.toLongOrNull() ?: 0L
                            actions.onUpdateSettings { prev ->
                                val list = prev.ramadhan.keuangan.toMutableList()
                                list[nightIdx] = currentKeuangan.copy(penerimaanWanita = num)
                                prev.copy(ramadhan = prev.ramadhan.copy(keuangan = list))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    HybridTextInput(
                        label = "Pengeluaran (Rp)",
                        value = currentKeuangan.pengeluaran.toString(),
                        onValueChange = { v ->
                            val num = v.filter { it.isDigit() }.toLongOrNull() ?: 0L
                            actions.onUpdateSettings { prev ->
                                val list = prev.ramadhan.keuangan.toMutableList()
                                list[nightIdx] = currentKeuangan.copy(pengeluaran = num)
                                prev.copy(ramadhan = prev.ramadhan.copy(keuangan = list))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        HybridSectionCard(
            title = "Sirine Ramadhan (Berbuka Maghrib, Sahur & Imsak)",
            subtitle = "Memutar file audio sirine atau sirine sintetis otomatis tepat pada waktunya"
        ) {
            val sir = ramadhan.sirine
            HybridToggleRow(
                label = "Aktifkan Sirine Ramadhan",
                checked = sir.enabled,
                onCheckedChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(sirine = it.ramadhan.sirine.copy(enabled = v))) } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HybridToggleRow("Saat Maghrib (Berbuka)", sir.playAtMaghrib, { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(sirine = it.ramadhan.sirine.copy(playAtMaghrib = v))) } }, modifier = Modifier.weight(1f))
                HybridToggleRow("Saat Imsak", sir.playAtImsak, { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(sirine = it.ramadhan.sirine.copy(playAtImsak = v))) } }, modifier = Modifier.weight(1f))
                HybridToggleRow("Saat Sahur", sir.playAtSahur, { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(sirine = it.ramadhan.sirine.copy(playAtSahur = v))) } }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridTextInput(
                    label = "Jam Sirine Sahur (HH:mm)",
                    value = sir.sahurTime,
                    onValueChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(sirine = it.ramadhan.sirine.copy(sahurTime = v))) } },
                    modifier = Modifier.weight(1f)
                )
                HybridNumberStepper(
                    label = "Jumlah Pengulangan Sirine",
                    value = sir.repeatCount,
                    min = 1,
                    max = 5,
                    unit = "kali",
                    onValueChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(sirine = it.ramadhan.sirine.copy(repeatCount = v))) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        HybridSectionCard(
            title = "Jadwal Penyumbang Ta'jil 30 Hari & Import Excel (.xlsx)",
            subtitle = "Hari ke-${ramadhan.currentNight}: ${currentTakjilList.joinToString(", ").ifBlank { "Belum ada donatur" }}"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridButton("Download Template Excel (.xlsx)", onClick = actions.onExportTakjilTemplate)
                HybridButton("Import Jadwal Ta'jil dari Excel (.xlsx)", isPrimary = true, onClick = actions.onImportTakjilExcel)
            }
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HybridTextInput("Tambah Donatur Ta'jil Hari Ke-${ramadhan.currentNight}", newDonorName, { newDonorName = it }, "Keluarga H. Ahmad", modifier = Modifier.weight(1f))
                HybridButton(
                    label = "+ Tambah Donatur",
                    icon = Icons.Default.Add,
                    isPrimary = true,
                    onClick = {
                        val cleanDonor = newDonorName.trim()
                        if (cleanDonor.isBlank()) {
                            actions.onPostStatusMessage("❌ Isi nama donatur Ta'jil terlebih dahulu!")
                        } else {
                            val key = ramadhan.currentNight.toString()
                            actions.onUpdateSettings { prev ->
                                val map = prev.ramadhan.takjil.toMutableMap()
                                map[key] = (map[key].orEmpty() + cleanDonor).distinct()
                                prev.copy(ramadhan = prev.ramadhan.copy(takjil = map))
                            }
                            actions.onPostStatusMessage("✅ Donatur '$cleanDonor' ditambahkan ke Malam ke-${ramadhan.currentNight}.")
                            newDonorName = ""
                        }
                    }
                )
            }
        }

        // ==================== JADWAL IMSAKIYAH & RAMADHAN DINAMIS ====================
        val activeJadwalCount = ramadhan.jadwalImsakiyah.count { it.enabled }
        HybridSectionCard(
            title = "Jadwal Imsakiyah & Ramadhan Dinamis ($activeJadwalCount Aktif)",
            subtitle = "Atur item jadwal yang tampil pada Slide Jadwal Ramadhan & layar Tarawih (Otomatis dari Hisab Sholat atau Jam Manual)",
            headerAction = {
                HybridButton(
                    label = "Reset Default",
                    onClick = {
                        confirmDelete.request(
                            ConfirmRequest(
                                title = "Reset Default Jadwal Imsakiyah?",
                                message = "Semua item jadwal imsakiyah kustom akan dikembalikan ke daftar bawaan.",
                                confirmLabel = "Ya, Reset",
                                successMessage = "🔄 Jadwal Imsakiyah dikembalikan ke default.",
                                onConfirm = {
                                    actions.onUpdateSettings { prev ->
                                        prev.copy(
                                            ramadhan = prev.ramadhan.copy(
                                                jadwalTitle = "JADWAL IMSAKIYAH & BERBUKA RAMADHAN",
                                                jadwalImsakiyah = RamadhanJadwalItem.defaultImsakiyahItems()
                                            )
                                        )
                                    }
                                }
                            )
                        )
                    }
                )
            }
        ) {
            HybridTextInput(
                label = "Judul Slide Jadwal Imsakiyah",
                value = ramadhan.jadwalTitle,
                placeholder = "JADWAL IMSAKIYAH & BERBUKA RAMADHAN",
                onValueChange = { v ->
                    actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(jadwalTitle = v)) }
                }
            )

            // Toggle tampilan slide yang ikut berputar di layar Tarawih / Mode Ramadhan
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HybridToggleRow(
                    label = "Tampil Petugas",
                    checked = ramadhan.slideshow.showPetugas,
                    onCheckedChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(slideshow = it.ramadhan.slideshow.copy(showPetugas = v))) } },
                    modifier = Modifier.weight(1f)
                )
                HybridToggleRow(
                    label = "Tampil Keuangan",
                    checked = ramadhan.slideshow.showKeuangan,
                    onCheckedChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(slideshow = it.ramadhan.slideshow.copy(showKeuangan = v))) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HybridToggleRow(
                    label = "Tampil Jadwal Imsakiyah",
                    checked = ramadhan.slideshow.showJadwal,
                    onCheckedChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(slideshow = it.ramadhan.slideshow.copy(showJadwal = v))) } },
                    modifier = Modifier.weight(1f)
                )
                HybridToggleRow(
                    label = "Tampil Daftar Ta'jil",
                    checked = ramadhan.slideshow.showTakjil,
                    onCheckedChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(slideshow = it.ramadhan.slideshow.copy(showTakjil = v))) } },
                    modifier = Modifier.weight(1f)
                )
            }

            // Daftar Item Jadwal Dinamis (Edit Label, Sumber Otomatis/Manual, Sorotan, Urutan, Hapus)
            ramadhan.jadwalImsakiyah.forEachIndexed { idx, item ->
                fun updateItem(transform: (RamadhanJadwalItem) -> RamadhanJadwalItem) {
                    actions.onUpdateSettings { prev ->
                        val list = prev.ramadhan.jadwalImsakiyah.toMutableList()
                        if (idx in list.indices) {
                            list[idx] = transform(list[idx])
                        }
                        prev.copy(ramadhan = prev.ramadhan.copy(jadwalImsakiyah = list))
                    }
                }
                fun moveItem(delta: Int) {
                    actions.onUpdateSettings { prev ->
                        val list = prev.ramadhan.jadwalImsakiyah.toMutableList()
                        val target = idx + delta
                        if (idx in list.indices && target in list.indices) {
                            val moved = list.removeAt(idx)
                            list.add(target, moved)
                        }
                        prev.copy(ramadhan = prev.ramadhan.copy(jadwalImsakiyah = list))
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.bgPrimary.copy(alpha = if (item.enabled) 0.85f else 0.45f))
                        .border(
                            1.dp,
                            if (item.enabled && item.highlighted) palette.accentSecondary.copy(alpha = 0.65f) else palette.border,
                            RoundedCornerShape(14.dp)
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        HybridTextInput(
                            label = "Label #${idx + 1}",
                            value = item.label,
                            placeholder = "IMSAK / SAHUR / BUKA PUASA",
                            onValueChange = { v -> updateItem { it.copy(label = v) } },
                            modifier = Modifier.weight(1.2f)
                        )
                        if (item.sourceType.equals("custom", ignoreCase = true)) {
                            HybridTextInput(
                                label = "Jam Manual (HH:mm)",
                                value = item.customTime,
                                placeholder = "03:00",
                                onValueChange = { v -> updateItem { it.copy(customTime = v) } },
                                modifier = Modifier.weight(0.9f)
                            )
                        } else {
                            HybridSelectDropdown(
                                label = "Sumber Hisab",
                                selectedId = item.prayerId,
                                options = prayerSourceOptions,
                                onSelect = { pid -> updateItem { it.copy(prayerId = pid) } },
                                modifier = Modifier.weight(0.9f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HybridButton(
                            label = if (item.enabled) "TAMPIL" else "NONAKTIF",
                            isPrimary = item.enabled,
                            onClick = { updateItem { it.copy(enabled = !it.enabled) } }
                        )
                        HybridButton(
                            label = if (item.sourceType.equals("custom", ignoreCase = true)) "Mode: Manual" else "Mode: Hisab",
                            onClick = {
                                updateItem {
                                    val nextSource = if (it.sourceType.equals("custom", ignoreCase = true)) "prayer" else "custom"
                                    it.copy(
                                        sourceType = nextSource,
                                        customTime = if (nextSource == "custom" && it.customTime.isBlank()) "03:00" else it.customTime
                                    )
                                }
                            }
                        )
                        HybridButton(
                            label = if (item.highlighted) "★ Disorot" else "Sorot",
                            isPrimary = item.highlighted,
                            onClick = { updateItem { it.copy(highlighted = !it.highlighted) } }
                        )
                        HybridButton(
                            label = "⬆",
                            enabled = idx > 0,
                            onClick = { moveItem(-1) }
                        )
                        HybridButton(
                            label = "⬇",
                            enabled = idx < ramadhan.jadwalImsakiyah.lastIndex,
                            onClick = { moveItem(1) }
                        )
                        HybridButton(
                            label = "Hapus",
                            icon = Icons.Default.Delete,
                            isDanger = true,
                            onClick = {
                                val itemLabel = item.label.ifBlank { "Jadwal #${idx + 1}" }
                                confirmDelete(
                                    itemLabel = "item jadwal imsakiyah",
                                    detail = itemLabel
                                ) {
                                    actions.onUpdateSettings { prev ->
                                        prev.copy(
                                            ramadhan = prev.ramadhan.copy(
                                                jadwalImsakiyah = prev.ramadhan.jadwalImsakiyah.filterIndexed { i, _ -> i != idx }
                                            )
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // Form Tambah Item Jadwal Baru (Hisab Otomatis atau Manual HH:mm)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.bgPrimary.copy(alpha = 0.65f))
                    .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "+ TAMBAH ITEM JADWAL IMSAKIYAH / RAMADHAN BARU",
                    color = palette.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    HybridTextInput(
                        label = "Nama Jadwal",
                        value = newJadwalLabel,
                        placeholder = "Mis: SAHUR / KAJIAN / QIYAMUL LAIL",
                        onValueChange = { newJadwalLabel = it },
                        modifier = Modifier.weight(1.2f)
                    )
                    if (newJadwalSource == "custom") {
                        HybridTextInput(
                            label = "Jam (HH:mm)",
                            value = newJadwalCustomTime,
                            placeholder = "03:00",
                            onValueChange = { newJadwalCustomTime = it },
                            modifier = Modifier.weight(0.8f)
                        )
                    } else {
                        HybridSelectDropdown(
                            label = "Sumber Hisab",
                            selectedId = newJadwalPrayerId,
                            options = prayerSourceOptions,
                            onSelect = { newJadwalPrayerId = it },
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HybridButton(
                        label = if (newJadwalSource == "custom") "Sumber: Jam Manual" else "Sumber: Otomatis Hisab",
                        onClick = { newJadwalSource = if (newJadwalSource == "custom") "prayer" else "custom" }
                    )
                    HybridButton(
                        label = if (newJadwalHighlighted) "★ Sorot Aktif" else "Sorot Kartu",
                        isPrimary = newJadwalHighlighted,
                        onClick = { newJadwalHighlighted = !newJadwalHighlighted }
                    )
                    HybridButton(
                        label = "+ Tambah Jadwal",
                        icon = Icons.Default.Add,
                        isPrimary = true,
                        onClick = {
                            if (newJadwalLabel.isBlank()) {
                                actions.onPostStatusMessage("❌ Isi nama jadwal terlebih dahulu!")
                            } else {
                                val added = RamadhanJadwalItem(
                                    id = "im_${System.currentTimeMillis()}",
                                    label = newJadwalLabel.trim(),
                                    sourceType = newJadwalSource,
                                    prayerId = newJadwalPrayerId,
                                    customTime = if (newJadwalSource == "custom") newJadwalCustomTime.trim() else "",
                                    highlighted = newJadwalHighlighted,
                                    enabled = true
                                )
                                actions.onUpdateSettings { prev ->
                                    prev.copy(ramadhan = prev.ramadhan.copy(jadwalImsakiyah = prev.ramadhan.jadwalImsakiyah + added))
                                }
                                actions.onPostStatusMessage("✅ Jadwal '${added.label}' berhasil ditambahkan.")
                                newJadwalLabel = ""
                                newJadwalHighlighted = false
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun IdulFitriSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val fitri = settings.idulFitri
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        HybridSectionCard(
            title = "Mode Hari Raya Idul Fitri",
            subtitle = "Jadwal tayang bergantian Fullscreen/Standby Idul Fitri, lalu otomatis masuk Sholat & Khutbah Idul Fitri"
        ) {
            HybridToggleRow(
                label = "Aktifkan Mode Hari Raya Idul Fitri",
                checked = fitri.enabled,
                onCheckedChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(enabled = v)) } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridNumberStepper(
                    label = "Durasi Layar Penuh",
                    value = fitri.fullscreenDuration,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(fullscreenDuration = v)) } },
                    min = 10,
                    max = 300,
                    step = 5,
                    unit = "dtk",
                    modifier = Modifier.weight(1f)
                )
                HybridNumberStepper(
                    label = "Durasi Standby",
                    value = fitri.standbyDuration,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(standbyDuration = v)) } },
                    min = 10,
                    max = 300,
                    step = 5,
                    unit = "dtk",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridNumberStepper(
                    label = "Durasi Sholat Ied",
                    value = fitri.sholatDuration,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(sholatDuration = v)) } },
                    min = 10,
                    max = 90,
                    unit = "mnt",
                    modifier = Modifier.weight(1f)
                )
                HybridNumberStepper(
                    label = "Durasi Khutbah Ied",
                    value = fitri.khutbahDuration,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(khutbahDuration = v)) } },
                    min = 10,
                    max = 60,
                    unit = "mnt",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HybridTextInput(
                    label = "Khotib Idul Fitri",
                    value = fitri.petugas.khotib,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(petugas = prev.idulFitri.petugas.copy(khotib = v))) } },
                    modifier = Modifier.weight(1f)
                )
                HybridTextInput(
                    label = "Imam Idul Fitri",
                    value = fitri.petugas.imam,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(petugas = prev.idulFitri.petugas.copy(imam = v))) } },
                    modifier = Modifier.weight(1f)
                )
                HybridTextInput(
                    label = "Bilal / Muadzin",
                    value = fitri.petugas.bilal,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(petugas = prev.idulFitri.petugas.copy(bilal = v))) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HybridTextInput(
                    label = "Pesan Sholat Ied",
                    value = fitri.sholatMessage,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(sholatMessage = v)) } },
                    modifier = Modifier.weight(1f)
                )
                HybridTextInput(
                    label = "Pesan Khutbah Ied",
                    value = fitri.khutbahMessage,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(khutbahMessage = v)) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        TimeSlotListCard(
            title = "Slot Jam Tayang Idul Fitri (${fitri.timeSlots.size} Slot)",
            subtitle = "Setelah jam selesai terlewati, TV otomatis masuk tahap Sholat Idul Fitri -> Khutbah Idul Fitri",
            slots = fitri.timeSlots,
            actions = actions,
            onUpdateSlots = { updated -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(timeSlots = updated)) } }
        )
    }
}

@Composable
fun IdulAdhaSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val adha = settings.idulAdha

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        HybridSectionCard(
            title = "Mode Hari Raya Idul Adha",
            subtitle = "Jadwal tayang bergantian Fullscreen/Standby Idul Adha, lalu otomatis masuk Sholat & Khutbah Idul Adha"
        ) {
            HybridToggleRow(
                label = "Aktifkan Mode Hari Raya Idul Adha",
                checked = adha.enabled,
                onCheckedChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(enabled = v)) } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridNumberStepper(
                    label = "Durasi Layar Penuh",
                    value = adha.fullscreenDuration,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(fullscreenDuration = v)) } },
                    min = 10,
                    max = 300,
                    step = 5,
                    unit = "dtk",
                    modifier = Modifier.weight(1f)
                )
                HybridNumberStepper(
                    label = "Durasi Standby",
                    value = adha.standbyDuration,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(standbyDuration = v)) } },
                    min = 10,
                    max = 300,
                    step = 5,
                    unit = "dtk",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridNumberStepper(
                    label = "Durasi Sholat Ied",
                    value = adha.sholatDuration,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(sholatDuration = v)) } },
                    min = 10,
                    max = 90,
                    unit = "mnt",
                    modifier = Modifier.weight(1f)
                )
                HybridNumberStepper(
                    label = "Durasi Khutbah Ied",
                    value = adha.khutbahDuration,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(khutbahDuration = v)) } },
                    min = 10,
                    max = 60,
                    unit = "mnt",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HybridTextInput(
                    label = "Khotib Idul Adha",
                    value = adha.petugas.khotib,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(petugas = prev.idulAdha.petugas.copy(khotib = v))) } },
                    modifier = Modifier.weight(1f)
                )
                HybridTextInput(
                    label = "Imam Idul Adha",
                    value = adha.petugas.imam,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(petugas = prev.idulAdha.petugas.copy(imam = v))) } },
                    modifier = Modifier.weight(1f)
                )
                HybridTextInput(
                    label = "Bilal / Muadzin",
                    value = adha.petugas.bilal,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(petugas = prev.idulAdha.petugas.copy(bilal = v))) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HybridTextInput(
                    label = "Pesan Sholat Ied",
                    value = adha.sholatMessage,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(sholatMessage = v)) } },
                    modifier = Modifier.weight(1f)
                )
                HybridTextInput(
                    label = "Pesan Khutbah Ied",
                    value = adha.khutbahMessage,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(khutbahMessage = v)) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        TimeSlotListCard(
            title = "Slot Jam Tayang Idul Adha (${adha.timeSlots.size} Slot)",
            subtitle = "Setelah jam selesai terlewati, TV otomatis masuk tahap Sholat Idul Adha -> Khutbah Idul Adha",
            slots = adha.timeSlots,
            actions = actions,
            onUpdateSlots = { updated -> actions.onUpdateSettings { prev -> prev.copy(idulAdha = prev.idulAdha.copy(timeSlots = updated)) } }
        )
    }
}

@Composable
fun InfoQurbanScheduleSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val qurban = settings.infoQurban

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        HybridSectionCard(
            title = "Rotasi Tayang Info Qurban",
            subtitle = "Selama slot jam aktif (di luar waktu sholat 5 waktu), TV bergantian Layar Penuh Info Qurban ↔ Standby biasa"
        ) {
            HybridToggleRow(
                label = "Aktifkan Info Qurban",
                checked = qurban.enabled,
                onCheckedChange = { v -> actions.onUpdateSettings { prev -> prev.copy(infoQurban = prev.infoQurban.copy(enabled = v)) } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HybridNumberStepper(
                    label = "Durasi Layar Penuh",
                    value = qurban.fullscreenDuration,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(infoQurban = prev.infoQurban.copy(fullscreenDuration = v)) } },
                    min = 10,
                    max = 300,
                    step = 5,
                    unit = "dtk",
                    modifier = Modifier.weight(1f)
                )
                HybridNumberStepper(
                    label = "Durasi Standby",
                    value = qurban.standbyDuration,
                    onValueChange = { v -> actions.onUpdateSettings { prev -> prev.copy(infoQurban = prev.infoQurban.copy(standbyDuration = v)) } },
                    min = 10,
                    max = 300,
                    step = 5,
                    unit = "dtk",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        TimeSlotListCard(
            title = "Slot Jam Tayang Info Qurban (${qurban.timeSlots.size} Slot)",
            subtitle = "Otomatis mengalah saat masuk waktu sholat 5 waktu (Tartil/Tarhim/Adzan/Iqomah/Sholat) & tidak masuk tahap Sholat Ied",
            slots = qurban.timeSlots,
            actions = actions,
            onUpdateSlots = { updated -> actions.onUpdateSettings { prev -> prev.copy(infoQurban = prev.infoQurban.copy(timeSlots = updated)) } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QurbanGroupsSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val palette = LocalJwsTheme.current
    val adha = settings.idulAdha
    val groups = adha.qurbanGroups

    var selectedGroupId by remember { mutableStateOf(groups.firstOrNull()?.id) }
    val activeGroupIndex = groups.indexOfFirst { it.id == selectedGroupId }
        .let { if (it >= 0) it else if (groups.isNotEmpty()) 0 else -1 }
    val activeGroup = groups.getOrNull(activeGroupIndex)

    fun addNewGroupTab(animalType: String = QurbanGroup.ANIMAL_SAPI) {
        val newId = "qgrp_${System.currentTimeMillis()}_${groups.size + 1}"
        actions.onUpdateSettings { prev ->
            val (updatedGroups, _) = QurbanGroup.addGroup(
                groups = prev.idulAdha.qurbanGroups,
                animalType = animalType,
                id = newId
            )
            prev.copy(idulAdha = prev.idulAdha.copy(qurbanGroups = updatedGroups))
        }
        selectedGroupId = newId
        actions.onPostStatusMessage("✅ Kelompok Qurban baru berhasil ditambahkan.")
    }

    fun deleteGroupTab(groupId: String) {
        val delIdx = groups.indexOfFirst { it.id == groupId }
        val remaining = groups.filterNot { it.id == groupId }
        selectedGroupId = if (remaining.isEmpty()) {
            null
        } else {
            remaining[delIdx.coerceIn(0, remaining.lastIndex)].id
        }
        actions.onUpdateSettings { prev ->
            prev.copy(
                idulAdha = prev.idulAdha.copy(
                    qurbanGroups = QurbanGroup.deleteGroup(prev.idulAdha.qurbanGroups, groupId)
                )
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {

        HybridSectionCard(
            title = "Kelompok Peserta Qurban (${groups.size} Kelompok)",
            subtitle = "Kelola setiap kelompok melalui tab di bawah — maksimal ${QurbanGroup.MAX_MEMBERS} anggota (mudhohi) dalam 1 kelompok",
            headerAction = {
                HybridButton(
                    label = "+ Tambah Kelompok",
                    icon = Icons.Default.Add,
                    isPrimary = true,
                    onClick = { addNewGroupTab() }
                )
            }
        ) {
            if (groups.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.bgPrimary.copy(alpha = 0.65f))
                        .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Belum ada Kelompok Qurban",
                        color = palette.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Tambahkan tab kelompok baru untuk mengisi daftar peserta Qurban (maksimal ${QurbanGroup.MAX_MEMBERS} anggota per kelompok).",
                        color = palette.textSecondary,
                        fontSize = 13.sp
                    )
                    HybridButton(
                        label = "+ Tambah Kelompok Pertama",
                        icon = Icons.Default.Add,
                        isPrimary = true,
                        onClick = { addNewGroupTab() }
                    )
                }
            } else {
                // ==================== TAB BAR KELOMPOK QURBAN ====================
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.bgPrimary.copy(alpha = 0.6f))
                        .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "TAB KELOMPOK QURBAN (${groups.size} TAB • PILIH TAB UNTUK CRUD ANGGOTA)",
                        color = palette.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        groups.forEachIndexed { idx, grp ->
                            QurbanGroupTabPill(
                                group = grp,
                                index = idx,
                                isSelected = activeGroup?.id == grp.id,
                                onSelect = { selectedGroupId = grp.id }
                            )
                        }
                        HybridButton(
                            label = "+ Tab Kelompok",
                            icon = Icons.Default.Add,
                            isPrimary = false,
                            onClick = { addNewGroupTab() }
                        )
                    }
                }

                // ==================== PANEL CRUD TAB AKTIF ====================
                if (activeGroup != null) {
                    key(activeGroup.id) {
                        QurbanGroupTabEditor(
                            group = activeGroup,
                            groupIndex = activeGroupIndex,
                            totalGroups = groups.size,
                            actions = actions,
                            onUpdateGroup = { newName, newAnimal ->
                                actions.onUpdateSettings { prev ->
                                    prev.copy(
                                        idulAdha = prev.idulAdha.copy(
                                            qurbanGroups = QurbanGroup.updateGroup(
                                                groups = prev.idulAdha.qurbanGroups,
                                                groupId = activeGroup.id,
                                                groupName = newName,
                                                animalType = newAnimal
                                            )
                                        )
                                    )
                                }
                            },
                            onAddMember = { memberName ->
                                actions.onUpdateSettings { prev ->
                                    prev.copy(
                                        idulAdha = prev.idulAdha.copy(
                                            qurbanGroups = QurbanGroup.addMember(
                                                groups = prev.idulAdha.qurbanGroups,
                                                groupId = activeGroup.id,
                                                memberName = memberName
                                            )
                                        )
                                    )
                                }
                            },
                            onUpdateMember = { memberIdx, memberName ->
                                actions.onUpdateSettings { prev ->
                                    prev.copy(
                                        idulAdha = prev.idulAdha.copy(
                                            qurbanGroups = QurbanGroup.updateMember(
                                                groups = prev.idulAdha.qurbanGroups,
                                                groupId = activeGroup.id,
                                                memberIndex = memberIdx,
                                                memberName = memberName
                                            )
                                        )
                                    )
                                }
                            },
                            onDeleteMember = { memberIdx ->
                                actions.onUpdateSettings { prev ->
                                    prev.copy(
                                        idulAdha = prev.idulAdha.copy(
                                            qurbanGroups = QurbanGroup.deleteMember(
                                                groups = prev.idulAdha.qurbanGroups,
                                                groupId = activeGroup.id,
                                                memberIndex = memberIdx
                                            )
                                        )
                                    )
                                }
                            },
                            onMoveMember = { memberIdx, delta ->
                                actions.onUpdateSettings { prev ->
                                    prev.copy(
                                        idulAdha = prev.idulAdha.copy(
                                            qurbanGroups = QurbanGroup.moveMember(
                                                groups = prev.idulAdha.qurbanGroups,
                                                groupId = activeGroup.id,
                                                memberIndex = memberIdx,
                                                delta = delta
                                            )
                                        )
                                    )
                                }
                            },
                            onMoveGroup = { delta ->
                                actions.onUpdateSettings { prev ->
                                    prev.copy(
                                        idulAdha = prev.idulAdha.copy(
                                            qurbanGroups = QurbanGroup.moveGroup(
                                                groups = prev.idulAdha.qurbanGroups,
                                                groupId = activeGroup.id,
                                                delta = delta
                                            )
                                        )
                                    )
                                }
                            },
                            onDeleteGroup = { deleteGroupTab(activeGroup.id) },
                            onAddNewGroupTab = { addNewGroupTab(activeGroup.animalType) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QurbanGroupTabPill(
    group: QurbanGroup,
    index: Int,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val palette = LocalJwsTheme.current
    var isFocused by remember { mutableStateOf(false) }

    val memberCount = group.members.size
    val isFull = memberCount >= QurbanGroup.MAX_MEMBERS
    val isOverflow = memberCount > QurbanGroup.MAX_MEMBERS

    val bgColor = when {
        isSelected && isFocused -> palette.accentSecondary
        isSelected -> palette.accent
        isFocused -> palette.accent.copy(alpha = 0.28f)
        else -> palette.bgSecondary.copy(alpha = 0.9f)
    }
    val titleColor = if (isSelected) palette.bgPrimary else palette.textPrimary
    val badgeBg = when {
        isSelected -> palette.bgPrimary.copy(alpha = 0.22f)
        isOverflow -> Color(0xFFF59E0B).copy(alpha = 0.22f)
        isFull -> Color(0xFF10B981).copy(alpha = 0.22f)
        else -> palette.bgPrimary.copy(alpha = 0.85f)
    }
    val badgeTextColor = when {
        isSelected -> palette.bgPrimary
        isOverflow -> Color(0xFFFBBF24)
        isFull -> Color(0xFF34D399)
        else -> palette.accentSecondary
    }
    val borderColor = when {
        isFocused -> TvFocusAmber
        isSelected -> palette.accentSecondary
        else -> palette.border
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = if (isFocused) 3.dp else if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onSelect() }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = group.groupName.ifBlank { "Kelompok ${index + 1}" },
            color = titleColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(badgeBg)
                .padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${group.animalType} • $memberCount/${QurbanGroup.MAX_MEMBERS}",
                color = badgeTextColor,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold
            )
            if (memberCount == QurbanGroup.MAX_MEMBERS) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = badgeTextColor,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun QurbanGroupTabEditor(
    group: QurbanGroup,
    groupIndex: Int,
    totalGroups: Int,
    actions: SettingsActions,
    onUpdateGroup: (groupName: String?, animalType: String?) -> Unit,
    onAddMember: (String) -> Unit,
    onUpdateMember: (index: Int, name: String) -> Unit,
    onDeleteMember: (index: Int) -> Unit,
    onMoveMember: (index: Int, delta: Int) -> Unit,
    onMoveGroup: (delta: Int) -> Unit,
    onDeleteGroup: () -> Unit,
    onAddNewGroupTab: () -> Unit
) {
    val palette = LocalJwsTheme.current
    val confirmDelete = rememberDeleteConfirm(actions)

    var nextSlotUid by remember(group.id) { mutableLongStateOf(1L) }
    val slotUids = remember(group.id) {
        mutableStateListOf<Long>().apply {
            repeat(group.members.size) { add(nextSlotUid++) }
        }
    }
    val deletedUids = remember(group.id) { mutableSetOf<Long>() }
    var isDeletingGroup by remember(group.id) { mutableStateOf(false) }

    var newMemberInput by remember(group.id) { mutableStateOf("") }
    var addResetCounter by remember(group.id) { mutableIntStateOf(0) }

    // Reconcile local stable row keys if members were added/removed externally (e.g., Remote PWA)
    while (slotUids.size < group.members.size) {
        slotUids.add(nextSlotUid++)
    }
    while (slotUids.size > group.members.size) {
        slotUids.removeAt(slotUids.lastIndex)
    }

    val memberCount = group.members.size
    val isFull = memberCount >= QurbanGroup.MAX_MEMBERS
    val isOverflow = memberCount > QurbanGroup.MAX_MEMBERS
    val remainingSlots = (QurbanGroup.MAX_MEMBERS - memberCount).coerceAtLeast(0)

    fun commitAddMember() {
        val clean = newMemberInput.trim()
        if (clean.isBlank()) {
            actions.onPostStatusMessage("❌ Isi nama anggota Qurban terlebih dahulu!")
            return
        }
        if (group.members.size >= QurbanGroup.MAX_MEMBERS) {
            actions.onPostStatusMessage("❌ Kuota maksimal ${QurbanGroup.MAX_MEMBERS} anggota sudah penuh!")
            return
        }
        slotUids.add(nextSlotUid++)
        onAddMember(clean)
        actions.onPostStatusMessage("✅ Anggota '$clean' berhasil ditambahkan.")
        newMemberInput = ""
        addResetCounter++
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.bgPrimary.copy(alpha = 0.85f))
            .border(1.5.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ==================== HEADER TAB AKTIF & AKSI KELOMPOK ====================
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.accent.copy(alpha = 0.2f))
                        .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "TAB #${groupIndex + 1} / $totalGroups",
                        color = palette.accent,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                val statusColor = when {
                    isOverflow -> Color(0xFFF59E0B)
                    isFull -> Color(0xFF10B981)
                    else -> palette.accentSecondary
                }
                val statusLabel = when {
                    isOverflow -> "$memberCount/${QurbanGroup.MAX_MEMBERS} Anggota (Melebihi Batas)"
                    isFull -> "$memberCount/${QurbanGroup.MAX_MEMBERS} Anggota • PENUH"
                    else -> "$memberCount/${QurbanGroup.MAX_MEMBERS} Anggota • Sisa $remainingSlots slot"
                }
                Text(
                    text = statusLabel,
                    color = statusColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HybridButton(
                    label = "⬅",
                    enabled = groupIndex > 0,
                    onClick = { onMoveGroup(-1) }
                )
                HybridButton(
                    label = "➡",
                    enabled = groupIndex < totalGroups - 1,
                    onClick = { onMoveGroup(1) }
                )
                HybridButton(
                    label = "Hapus Kelompok",
                    icon = Icons.Default.Delete,
                    isDanger = true,
                    onClick = {
                        val groupLabel = group.groupName.ifBlank { "Kelompok ${groupIndex + 1}" }
                        val activeCount = group.activeMembers.size
                        val msg = if (activeCount > 0) {
                            "Yakin ingin menghapus \"$groupLabel\" beserta $activeCount anggota?\nTindakan ini tidak dapat dibatalkan."
                        } else {
                            "Yakin ingin menghapus \"$groupLabel\"?\nTindakan ini tidak dapat dibatalkan."
                        }
                        confirmDelete.request(
                            ConfirmRequest(
                                title = "Hapus Kelompok Qurban?",
                                message = msg,
                                confirmLabel = "Ya, Hapus",
                                successMessage = "🗑️ Kelompok Qurban \"$groupLabel\" berhasil dihapus.",
                                onConfirm = {
                                    isDeletingGroup = true
                                    onDeleteGroup()
                                }
                            )
                        )
                    }
                )
            }
        }

        // ==================== IDENTITAS KELOMPOK (NAMA & JENIS HEWAN) ====================
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            HybridTextInput(
                label = "Nama Kelompok",
                value = group.groupName,
                placeholder = "Contoh: Kelompok 1 / Sapi RT 01",
                onValueChange = { updatedName ->
                    if (!isDeletingGroup) onUpdateGroup(updatedName, null)
                },
                modifier = Modifier.weight(1.35f)
            )
            Column(
                modifier = Modifier.weight(0.85f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "JENIS HEWAN",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HybridButton(
                        label = QurbanGroup.ANIMAL_SAPI,
                        isPrimary = group.animalType.equals(QurbanGroup.ANIMAL_SAPI, ignoreCase = true),
                        onClick = { onUpdateGroup(null, QurbanGroup.ANIMAL_SAPI) },
                        modifier = Modifier.weight(1f)
                    )
                    HybridButton(
                        label = QurbanGroup.ANIMAL_KAMBING,
                        isPrimary = group.animalType.equals(QurbanGroup.ANIMAL_KAMBING, ignoreCase = true),
                        onClick = { onUpdateGroup(null, QurbanGroup.ANIMAL_KAMBING) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ==================== DAFTAR ANGGOTA (MAKSIMAL 7 ANGGOTA) ====================
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DAFTAR ANGGOTA / MUDHOHI ($memberCount/${QurbanGroup.MAX_MEMBERS})",
                    color = palette.accentSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "Edit langsung pada nama, urutkan (⬆/⬇), atau hapus",
                    color = palette.textSecondary,
                    fontSize = 12.sp
                )
            }

            if (isOverflow) {
                HybridInfoBanner(
                    text = "Kelompok ini memiliki $memberCount anggota (melebihi batas ${QurbanGroup.MAX_MEMBERS}). Hanya ${QurbanGroup.MAX_MEMBERS} anggota pertama yang tampil di layar TV. Hapus kelebihan anggota atau pindahkan ke tab kelompok baru.",
                    accentColor = Color(0xFFF59E0B)
                )
            }

            if (group.members.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.bgSecondary.copy(alpha = 0.55f))
                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Belum ada anggota pada kelompok ini. Ketik nama peserta pada kolom 'Tambah Anggota' di bawah (maksimal ${QurbanGroup.MAX_MEMBERS} anggota).",
                        color = palette.textSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                slotUids.forEachIndexed { idx, uid ->
                    val memberValue = group.members.getOrElse(idx) { "" }
                    val isExcessRow = idx >= QurbanGroup.MAX_MEMBERS
                    key(uid) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isExcessRow) Color(0xFFF59E0B).copy(alpha = 0.1f)
                                    else palette.bgSecondary.copy(alpha = 0.65f)
                                )
                                .border(
                                    1.dp,
                                    if (isExcessRow) Color(0xFFF59E0B).copy(alpha = 0.55f) else palette.border,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isExcessRow) Color(0xFFF59E0B).copy(alpha = 0.25f)
                                        else palette.accent.copy(alpha = 0.18f)
                                    )
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}.",
                                    color = if (isExcessRow) Color(0xFFFBBF24) else palette.accent,
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            HybridTextInput(
                                label = "",
                                value = memberValue,
                                placeholder = "Nama anggota #${idx + 1}",
                                onValueChange = { updatedText ->
                                    if (isDeletingGroup || uid in deletedUids) return@HybridTextInput
                                    val liveIdx = slotUids.indexOf(uid)
                                    if (liveIdx >= 0) {
                                        onUpdateMember(liveIdx, updatedText)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )

                            HybridButton(
                                label = "⬆",
                                enabled = idx > 0,
                                onClick = {
                                    val liveIdx = slotUids.indexOf(uid)
                                    val targetIdx = liveIdx - 1
                                    if (liveIdx > 0 && targetIdx in slotUids.indices) {
                                        val moved = slotUids.removeAt(liveIdx)
                                        slotUids.add(targetIdx, moved)
                                        onMoveMember(liveIdx, -1)
                                    }
                                }
                            )
                            HybridButton(
                                label = "⬇",
                                enabled = idx < group.members.lastIndex,
                                onClick = {
                                    val liveIdx = slotUids.indexOf(uid)
                                    val targetIdx = liveIdx + 1
                                    if (liveIdx >= 0 && targetIdx in slotUids.indices) {
                                        val moved = slotUids.removeAt(liveIdx)
                                        slotUids.add(targetIdx, moved)
                                        onMoveMember(liveIdx, 1)
                                    }
                                }
                            )
                            HybridButton(
                                label = "Hapus",
                                icon = Icons.Default.Delete,
                                isDanger = true,
                                onClick = {
                                    val memberLabel = memberValue.ifBlank { "Anggota #${idx + 1}" }
                                    confirmDelete(
                                        itemLabel = "anggota qurban",
                                        detail = memberLabel
                                    ) {
                                        val liveIdx = slotUids.indexOf(uid)
                                        if (liveIdx >= 0) {
                                            deletedUids.add(uid)
                                            slotUids.removeAt(liveIdx)
                                            onDeleteMember(liveIdx)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // ==================== FORM TAMBAH ANGGOTA / INFO KUOTA PENUH ====================
            if (!isFull) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.bgSecondary.copy(alpha = 0.5f))
                        .border(1.dp, palette.accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        key(addResetCounter) {
                            HybridTextInput(
                                label = "Tambah Anggota #${memberCount + 1} (Sisa $remainingSlots dari ${QurbanGroup.MAX_MEMBERS} slot)",
                                value = newMemberInput,
                                placeholder = "Contoh: H. Ahmad beserta keluarga",
                                onValueChange = { newMemberInput = it },
                                debounceMs = 0L,
                                onSubmit = { commitAddMember() }
                            )
                        }
                    }
                    HybridButton(
                        label = "+ Tambah Anggota",
                        icon = Icons.Default.Add,
                        isPrimary = true,
                        enabled = newMemberInput.isNotBlank(),
                        onClick = { commitAddMember() }
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HybridInfoBanner(
                        text = "Kuota maksimal ${QurbanGroup.MAX_MEMBERS} anggota dalam 1 kelompok sudah terpenuhi ($memberCount/${QurbanGroup.MAX_MEMBERS}). Tambah tab kelompok baru untuk memasukkan peserta berikutnya.",
                        accentColor = Color(0xFF10B981)
                    )
                    HybridButton(
                        label = "+ Tambah Tab Kelompok Baru",
                        icon = Icons.Default.Add,
                        isPrimary = true,
                        onClick = onAddNewGroupTab
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeSlotListCard(
    title: String,
    slots: List<TimeSlot>,
    actions: SettingsActions,
    onUpdateSlots: (List<TimeSlot>) -> Unit,
    subtitle: String = "Setelah jam selesai terlewati, TV otomatis masuk tahap Sholat Ied -> Khutbah Ied"
) {
    val palette = LocalJwsTheme.current
    val confirmDelete = rememberDeleteConfirm(actions)
    HybridSectionCard(
        title = title,
        subtitle = subtitle,
        headerAction = {
            HybridButton(
                label = "+ Tambah Slot",
                icon = Icons.Default.Add,
                isPrimary = true,
                onClick = {
                    onUpdateSlots(slots + TimeSlot(System.currentTimeMillis().toString(), "06:00", "08:00", true))
                    actions.onPostStatusMessage("✅ Slot jam tayang baru (06:00 - 08:00) ditambahkan.")
                }
            )
        }
    ) {
        slots.forEachIndexed { idx, slot ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.bgPrimary.copy(alpha = 0.8f))
                    .padding(12.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HybridTextInput("Jam Mulai (HH:mm)", slot.startTime, { v ->
                    val list = slots.toMutableList(); list[idx] = slot.copy(startTime = v); onUpdateSlots(list)
                }, modifier = Modifier.weight(1f))
                HybridTextInput("Jam Selesai (HH:mm)", slot.endTime, { v ->
                    val list = slots.toMutableList(); list[idx] = slot.copy(endTime = v); onUpdateSlots(list)
                }, modifier = Modifier.weight(1f))
                HybridButton(if (slot.enabled) "AKTIF" else "OFF", isPrimary = slot.enabled, onClick = {
                    val list = slots.toMutableList(); list[idx] = slot.copy(enabled = !slot.enabled); onUpdateSlots(list)
                })
                HybridButton("Hapus", icon = Icons.Default.Delete, isDanger = true, onClick = {
                    confirmDelete(
                        itemLabel = "slot jam tayang",
                        detail = "${slot.startTime} - ${slot.endTime}"
                    ) {
                        onUpdateSlots(slots.filterIndexed { i, _ -> i != idx })
                    }
                })
            }
        }
    }
}

@Composable
fun ScreensaverStateSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val palette = LocalJwsTheme.current
    val confirmDelete = rememberDeleteConfirm(actions)
    val ss = settings.screensaver

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        HybridSectionCard(
            title = if (ss.enabled) "Mode Malam / Screensaver Anti Burn-In (${ss.schedules.size} Jadwal)" else "Mode Malam / Screensaver Anti Burn-In",
            subtitle = if (ss.enabled) "Layar hitam hemat daya dengan jam melayang pada jam istirahat malam" else "Aktifkan untuk membuka pengaturan jadwal mode malam dan pesan screensaver",
            headerAction = if (ss.enabled) {
                {
                    HybridButton(
                        label = "+ Tambah Jadwal",
                        icon = Icons.Default.Add,
                        isPrimary = true,
                        onClick = {
                            val item = ScreenSaverSchedule("ss-${System.currentTimeMillis()}", "22:00", "03:00", true)
                            actions.onUpdateSettings { it.copy(screensaver = it.screensaver.copy(schedules = it.screensaver.schedules + item)) }
                            actions.onPostStatusMessage("✅ Jadwal screensaver (22:00 - 03:00) ditambahkan.")
                        }
                    )
                }
            } else null
        ) {
            HybridToggleRow(
                label = "Aktifkan Mode Malam (Screensaver Otomatis)",
                description = if (ss.enabled) "${ss.schedules.size} jadwal aktif/terdaftar" else "Nonaktif — detail pengaturan disembunyikan",
                checked = ss.enabled,
                onCheckedChange = { v -> actions.onUpdateSettings { it.copy(screensaver = it.screensaver.copy(enabled = v)) } }
            )
            if (ss.enabled) {
                HybridTextInput(
                    label = "Pesan Tampilan Screensaver",
                    value = ss.message,
                    onValueChange = { v -> actions.onUpdateSettings { it.copy(screensaver = it.screensaver.copy(message = v)) } }
                )

                ss.schedules.forEachIndexed { idx, sched ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.bgPrimary.copy(alpha = 0.8f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HybridTextInput("Mulai (HH:mm)", sched.startTime, { v ->
                            actions.onUpdateSettings { prev ->
                                val list = prev.screensaver.schedules.toMutableList()
                                if (idx in list.indices) list[idx] = list[idx].copy(startTime = v)
                                prev.copy(screensaver = prev.screensaver.copy(schedules = list))
                            }
                        }, modifier = Modifier.weight(1f))
                        HybridTextInput("Selesai (HH:mm)", sched.endTime, { v ->
                            actions.onUpdateSettings { prev ->
                                val list = prev.screensaver.schedules.toMutableList()
                                if (idx in list.indices) list[idx] = list[idx].copy(endTime = v)
                                prev.copy(screensaver = prev.screensaver.copy(schedules = list))
                            }
                        }, modifier = Modifier.weight(1f))
                        HybridButton(if (sched.enabled) "AKTIF" else "OFF", isPrimary = sched.enabled, onClick = {
                            actions.onUpdateSettings { prev ->
                                val list = prev.screensaver.schedules.toMutableList()
                                if (idx in list.indices) list[idx] = list[idx].copy(enabled = !list[idx].enabled)
                                prev.copy(screensaver = prev.screensaver.copy(schedules = list))
                            }
                        })
                        HybridButton("Hapus", icon = Icons.Default.Delete, isDanger = true, onClick = {
                            confirmDelete(
                                itemLabel = "jadwal screensaver",
                                detail = "${sched.startTime} - ${sched.endTime}"
                            ) {
                                actions.onUpdateSettings { prev ->
                                    prev.copy(screensaver = prev.screensaver.copy(schedules = prev.screensaver.schedules.filterIndexed { i, _ -> i != idx }))
                                }
                            }
                        })
                    }
                }
            }
        }

        if (ss.enabled) {
            HybridSectionCard(
                title = "Panel Simulasi 31-State & Uji Audio",
                subtitle = "Uji langsung semua layar state (Adzan, Do'a Adzan, Iqomah, Jum'at, Tarawih, QR, Live, CCTV, Beep, Sirine)"
            ) {
                HybridButton(
                    label = "Buka Panel Simulasi 31-State",
                    icon = Icons.Default.PlayArrow,
                    isPrimary = true,
                    onClick = actions.onOpenDebugSimulator
                )
            }
        }
    }
}

@Composable
fun MakkahLiveSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val live = settings.live
    LiveChannelSettingsTab(
        channelTitle = "Makkah Live",
        channelSubtitle = "Siaran langsung Masjidil Haram, Makkah (YouTube & Native HLS .m3u8)",
        sourceKey = "makkah",
        isChannelEnabled = live.makkahEnabled,
        onChannelEnabledChange = { enabled ->
            actions.onUpdateSettings { it.copy(live = it.live.copy(makkahEnabled = enabled)) }
        },
        videoIdLabel = "Preset ID Makkah Live (YouTube)",
        videoIdPlaceholder = "Cm1v4bteXbI",
        videoIdValue = live.makkahVideoId,
        onVideoIdChange = { v -> actions.onUpdateSettings { it.copy(live = it.live.copy(makkahVideoId = v)) } },
        hlsUrlLabel = "URL HLS (.m3u8) Makkah (Opsional)",
        hlsUrlPlaceholder = "https://.../makkah.m3u8",
        hlsUrlValue = live.makkahHlsUrl,
        onHlsUrlChange = { v -> actions.onUpdateSettings { it.copy(live = it.live.copy(makkahHlsUrl = v)) } },
        customIdForStart = "",
        settings = settings,
        actions = actions
    )
}

@Composable
fun MadinahLiveSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val live = settings.live
    LiveChannelSettingsTab(
        channelTitle = "Madinah Live",
        channelSubtitle = "Siaran langsung Masjid Nabawi, Madinah (YouTube & Native HLS .m3u8)",
        sourceKey = "madinah",
        isChannelEnabled = live.madinahEnabled,
        onChannelEnabledChange = { enabled ->
            actions.onUpdateSettings { it.copy(live = it.live.copy(madinahEnabled = enabled)) }
        },
        videoIdLabel = "Preset ID Madinah Live (YouTube)",
        videoIdPlaceholder = "9A1S0xAPVIs",
        videoIdValue = live.madinahVideoId,
        onVideoIdChange = { v -> actions.onUpdateSettings { it.copy(live = it.live.copy(madinahVideoId = v)) } },
        hlsUrlLabel = "URL HLS (.m3u8) Madinah (Opsional)",
        hlsUrlPlaceholder = "https://.../madinah.m3u8",
        hlsUrlValue = live.madinahHlsUrl,
        onHlsUrlChange = { v -> actions.onUpdateSettings { it.copy(live = it.live.copy(madinahHlsUrl = v)) } },
        customIdForStart = "",
        settings = settings,
        actions = actions
    )
}

@Composable
fun CustomLiveSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val live = settings.live
    LiveChannelSettingsTab(
        channelTitle = "Live Kustom",
        channelSubtitle = "Putar siaran langsung kajian/acara masjid via YouTube atau URL HLS (.m3u8)",
        sourceKey = "custom",
        isChannelEnabled = live.customEnabled,
        onChannelEnabledChange = { enabled ->
            actions.onUpdateSettings { it.copy(live = it.live.copy(customEnabled = enabled)) }
        },
        videoIdLabel = "URL atau Video ID YouTube Kustom",
        videoIdPlaceholder = "https://www.youtube.com/watch?v=... atau Video ID",
        videoIdValue = live.customVideoId,
        onVideoIdChange = { v -> actions.onUpdateSettings { it.copy(live = it.live.copy(customVideoId = v)) } },
        hlsUrlLabel = "URL Stream HLS Kustom (.m3u8) — Opsional",
        hlsUrlPlaceholder = "https://.../stream.m3u8 (kosongkan jika pakai YouTube ID)",
        hlsUrlValue = live.customStreamUrl,
        onHlsUrlChange = { v -> actions.onUpdateSettings { it.copy(live = it.live.copy(customStreamUrl = v)) } },
        customIdForStart = live.customVideoId,
        settings = settings,
        actions = actions
    )
}

@Composable
private fun LiveChannelSettingsTab(
    channelTitle: String,
    channelSubtitle: String,
    sourceKey: String,
    isChannelEnabled: Boolean,
    onChannelEnabledChange: (Boolean) -> Unit,
    videoIdLabel: String,
    videoIdPlaceholder: String,
    videoIdValue: String,
    onVideoIdChange: (String) -> Unit,
    hlsUrlLabel: String,
    hlsUrlPlaceholder: String,
    hlsUrlValue: String,
    onHlsUrlChange: (String) -> Unit,
    customIdForStart: String,
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val palette = LocalJwsTheme.current
    val live = settings.live
    val isLiveRunning = actions.isLiveActiveNow || live.directLiveEnabled
    val isThisChannelActive = isLiveRunning && live.source == sourceKey

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        HybridSectionCard(
            title = channelTitle,
            subtitle = when {
                isThisChannelActive -> "STATUS: $channelTitle SEDANG TAYANG"
                isChannelEnabled -> channelSubtitle
                else -> "Aktifkan untuk membuka detail pengaturan dan kontrol putar $channelTitle"
            }
        ) {
            HybridToggleRow(
                label = "Aktifkan $channelTitle",
                description = if (isChannelEnabled) "Aktif — detail pengaturan terbuka" else "Nonaktif — detail pengaturan disembunyikan",
                checked = isChannelEnabled,
                onCheckedChange = { enabled ->
                    onChannelEnabledChange(enabled)
                    if (!enabled && isThisChannelActive) {
                        actions.onStopDirectLive()
                    }
                }
            )
        }

        if (isChannelEnabled) {
            HybridSectionCard(
                title = "Kontrol Putar $channelTitle",
                subtitle = if (isThisChannelActive) "STATUS: $channelTitle SEDANG TAYANG" else "Putar langsung atau atur durasi tayang $channelTitle"
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (isThisChannelActive) {
                        HybridButton(
                            label = "Hentikan $channelTitle",
                            icon = Icons.Default.Stop,
                            isDanger = true,
                            onClick = actions.onStopDirectLive
                        )
                    } else {
                        HybridButton(
                            label = "Mulai Putar $channelTitle",
                            icon = Icons.Default.PlayArrow,
                            isPrimary = true,
                            onClick = {
                                actions.onUpdateSettings { it.copy(live = it.live.copy(source = sourceKey)) }
                                actions.onStartDirectLive(sourceKey, customIdForStart, live.directLiveDurationMinutes)
                            }
                        )
                        if (isLiveRunning) {
                            HybridButton(
                                label = "Hentikan Live Aktif",
                                icon = Icons.Default.Stop,
                                isDanger = true,
                                onClick = actions.onStopDirectLive
                            )
                        }
                    }
                    HybridToggleRow(
                        label = "Bisukan Suara (Mute)",
                        checked = live.muted,
                        onCheckedChange = { v -> actions.onUpdateSettings { it.copy(live = it.live.copy(muted = v)) } },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("DURASI PUTAR LANGSUNG", color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                HybridSegmentedRow(
                    options = listOf("15" to "15 Menit", "30" to "30 Menit", "60" to "60 Menit", "0" to "Non-Stop"),
                    selectedId = live.directLiveDurationMinutes.toString(),
                    onSelect = { d ->
                        d.toIntOrNull()?.let { mins ->
                            actions.onUpdateSettings { it.copy(live = it.live.copy(directLiveDurationMinutes = mins)) }
                        }
                    }
                )
            }

            HybridSectionCard(
                title = "Sumber Stream $channelTitle",
                subtitle = "Konfigurasi Video ID YouTube & URL HLS (.m3u8) khusus $channelTitle"
            ) {
                HybridTextInput(
                    label = videoIdLabel,
                    value = videoIdValue,
                    placeholder = videoIdPlaceholder,
                    onValueChange = onVideoIdChange
                )

                HybridToggleRow(
                    label = "Utamakan Native ExoPlayer HLS (.m3u8) — Lebih Hemat RAM di STB 2GB",
                    checked = live.preferNativeHls,
                    onCheckedChange = { v -> actions.onUpdateSettings { it.copy(live = it.live.copy(preferNativeHls = v)) } }
                )

                HybridTextInput(
                    label = hlsUrlLabel,
                    value = hlsUrlValue,
                    placeholder = hlsUrlPlaceholder,
                    onValueChange = onHlsUrlChange
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SwitchHardwareSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    val palette = LocalJwsTheme.current
    val confirmDelete = rememberDeleteConfirm(actions)
    val sw = settings.switchSettings
    val normalizedProfile = sw.normalizedBoardProfile()
    val isUsbRelay = normalizedProfile == id.algaffar.jwstv.domain.model.SwitchSettings.BOARD_USB_RELAY

    val maxPins = sw.maxRelayPins()
    val visibleSwitches = sw.switches.filter { it.pin in 1..maxPins }

    var selectedId by remember { mutableStateOf(visibleSwitches.firstOrNull()?.id ?: "hardware") }
    val selectedIdx = sw.switches.indexOfFirst { it.id == selectedId }
    val selectedChannel = sw.switches.getOrNull(selectedIdx)?.takeIf { it.pin in 1..maxPins }

    val prayerLabels = remember {
        listOf(
            "fajr" to "Subuh",
            "dhuhr" to "Dzuhur",
            "asr" to "Ashar",
            "maghrib" to "Maghrib",
            "isha" to "Isya"
        )
    }

    val statePresets = remember {
        listOf(
            "tartil" to "Tartil",
            "tarhim" to "Tarhim",
            "adzan" to "Adzan",
            "menunggu_iqomah" to "Iqomah",
            "pelaksanaan_sholat" to "Sholat",
            "standby" to "Standby"
        )
    }

    fun updateChannel(idx: Int, transform: (id.algaffar.jwstv.domain.model.SwitchChannelConfig) -> id.algaffar.jwstv.domain.model.SwitchChannelConfig) {
        actions.onUpdateSettings { prev ->
            val list = prev.switchSettings.switches.toMutableList()
            val cur = list.getOrNull(idx) ?: return@onUpdateSettings prev
            list[idx] = transform(cur)
            prev.copy(switchSettings = prev.switchSettings.copy(switches = list))
        }
    }

    fun addChannel() {
        if (visibleSwitches.size >= maxPins) {
            actions.onPostStatusMessage("❌ Batas maksimal $maxPins channel saklar tercapai!")
            return
        }
        val nextPin = id.algaffar.jwstv.domain.model.SwitchSettings.nextAvailablePin(sw.switches, maxPins)
        val newId = "ch_${System.currentTimeMillis()}_$nextPin"
        val newChannel = id.algaffar.jwstv.domain.model.SwitchChannelConfig(
            id = newId,
            name = "SAKLAR $nextPin",
            pin = nextPin,
            enabled = true,
            schedules = id.algaffar.jwstv.domain.model.SwitchChannelConfig.defaultEmptyPrayerSchedules()
        )
        actions.onUpdateSettings { prev ->
            val limit = prev.switchSettings.maxRelayPins()
            if (prev.switchSettings.switches.count { it.pin in 1..limit } >= limit) {
                return@onUpdateSettings prev
            }
            prev.copy(
                switchSettings = prev.switchSettings.copy(
                    switches = prev.switchSettings.switches + newChannel
                )
            )
        }
        selectedId = newId
        actions.onPostStatusMessage("✅ Channel ${newChannel.name} (PIN $nextPin) berhasil ditambahkan.")
    }

    fun deleteChannel(channelId: String) {
        val remaining = visibleSwitches.filterNot { it.id == channelId }
        actions.onUpdateSettings { prev ->
            prev.copy(
                switchSettings = prev.switchSettings.copy(
                    switches = prev.switchSettings.switches.filterNot { it.id == channelId }
                )
            )
        }
        selectedId = remaining.firstOrNull()?.id ?: "hardware"
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HybridSectionCard(
            title = "Saklar Otomatis",
            subtitle = if (sw.enabled) "Otomasi relay aktif — pilih board & atur channel" else "Aktifkan untuk mengatur board dan jadwal saklar"
        ) {
            HybridToggleRow(
                label = "Aktifkan Otomasi Saklar Relay",
                description = if (sw.enabled) "Aktif — detail board dan channel terbuka" else "Nonaktif — detail pengaturan disembunyikan",
                checked = sw.enabled,
                onCheckedChange = { v -> actions.onUpdateSettings { it.copy(switchSettings = it.switchSettings.copy(enabled = v)) } }
            )
            if (sw.enabled) {
                HybridSegmentedRow(
                    options = listOf(
                        id.algaffar.jwstv.domain.model.SwitchSettings.BOARD_USB_RELAY to "USB Relay (HID Plug & Play)",
                        id.algaffar.jwstv.domain.model.SwitchSettings.BOARD_ESP32 to "ESP32",
                        id.algaffar.jwstv.domain.model.SwitchSettings.BOARD_WEMOS_D1 to "Wemos D1"
                    ),
                    selectedId = normalizedProfile,
                    onSelect = { profile ->
                        val newMax = when (profile) {
                            id.algaffar.jwstv.domain.model.SwitchSettings.BOARD_USB_RELAY -> 2
                            id.algaffar.jwstv.domain.model.SwitchSettings.BOARD_WEMOS_D1 -> 4
                            else -> 8
                        }
                        if (selectedChannel != null && selectedChannel.pin > newMax) {
                            selectedId = sw.switches.firstOrNull { it.pin in 1..newMax }?.id ?: "hardware"
                        }
                        actions.onUpdateSettings { prev ->
                            val nextConn = if (profile == id.algaffar.jwstv.domain.model.SwitchSettings.BOARD_USB_RELAY) {
                                "usb"
                            } else {
                                prev.switchSettings.connectionType
                            }
                            prev.copy(
                                switchSettings = prev.switchSettings.copy(
                                    boardProfile = profile,
                                    connectionType = nextConn
                                )
                            )
                        }
                    }
                )
            }
        }

        if (sw.enabled) {
            HybridSectionCard(
                title = "Channel Saklar (${visibleSwitches.size}/$maxPins Channel)",
                subtitle = "Pilih koneksi hardware atau kelola channel relay"
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HybridButton(
                        label = "⚙ Koneksi Hardware",
                        isPrimary = selectedId == "hardware",
                        onClick = { selectedId = "hardware" }
                    )
                    visibleSwitches.forEach { ch ->
                        val isPinOn = actions.relayPinStates[ch.pin] == true
                        val activeTag = if (ch.enabled) "•" else ""
                        HybridButton(
                            label = "PIN ${ch.pin}: ${ch.name} $activeTag".trim(),
                            isPrimary = selectedId == ch.id || isPinOn,
                            onClick = { selectedId = ch.id }
                        )
                    }
                    if (visibleSwitches.size < maxPins) {
                        HybridButton(
                            label = "+ Tambah Channel",
                            onClick = { addChannel() }
                        )
                    }
                }
            }

            if (selectedId == "hardware" || selectedChannel == null) {
            if (isUsbRelay) {
                HybridSectionCard(
                    title = "Koneksi USB Relay (HID Plug & Play)",
                    subtitle = "Langsung colok kabel USB modul relay ke port USB TV/STB — tanpa WiFi & tanpa atur baudrate"
                ) {
                    HybridButton(
                        label = "Deteksi & Minta Izin USB Relay",
                        isPrimary = true,
                        onClick = actions.onRequestUsbPermission
                    )
                    Text(
                        text = "Mode Plug & Play Aktif (USB HID / LCUS): Otomatis terhubung saat modul USB Relay terpasang.",
                        color = Color(0xFF34D399),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                val boardLabel = if (normalizedProfile == id.algaffar.jwstv.domain.model.SwitchSettings.BOARD_WEMOS_D1) "Wemos D1" else "ESP32"
                HybridSectionCard(
                    title = "Koneksi Hardware $boardLabel",
                    subtitle = "Pilih koneksi WiFi HTTP atau USB Serial OTG ke modul $boardLabel"
                ) {
                    HybridSegmentedRow(
                        options = listOf(
                            "wifi" to "WiFi HTTP Relay",
                            "usb" to "USB Serial OTG"
                        ),
                        selectedId = sw.connectionType,
                        onSelect = { ct -> actions.onUpdateSettings { it.copy(switchSettings = it.switchSettings.copy(connectionType = ct)) } }
                    )
                    if (sw.connectionType == "wifi") {
                        HybridSegmentedRow(
                            options = listOf(
                                "online" to "Mode Online (WiFi Masjid)",
                                "offline_ap" to "Mode Offline (AP 192.168.4.1)"
                            ),
                            selectedId = sw.wifiMode.ifBlank { "online" },
                            onSelect = { mode ->
                                actions.onUpdateSettings { prev ->
                                    val nextIp = if (mode == "offline_ap") "192.168.4.1" else prev.switchSettings.wifiIp
                                    prev.copy(
                                        switchSettings = prev.switchSettings.copy(
                                            wifiMode = mode,
                                            wifiIp = nextIp
                                        )
                                    )
                                }
                            }
                        )

                        HybridTextInput(
                            label = "IP Modul Relay",
                            value = sw.wifiIp,
                            placeholder = if (sw.wifiMode == "offline_ap") "192.168.4.1" else "192.168.1.250",
                            onValueChange = { v -> actions.onUpdateSettings { it.copy(switchSettings = it.switchSettings.copy(wifiIp = v)) } }
                        )

                        if (sw.wifiMode != "offline_ap") {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                HybridTextInput(
                                    label = "SSID WiFi Masjid",
                                    value = sw.targetWifiSsid,
                                    placeholder = "WiFi_Masjid",
                                    onValueChange = { v -> actions.onUpdateSettings { it.copy(switchSettings = it.switchSettings.copy(targetWifiSsid = v)) } },
                                    modifier = Modifier.weight(1f)
                                )
                                HybridTextInput(
                                    label = "Password WiFi",
                                    value = sw.targetWifiPassword,
                                    placeholder = "Password",
                                    onValueChange = { v -> actions.onUpdateSettings { it.copy(switchSettings = it.switchSettings.copy(targetWifiPassword = v)) } },
                                    modifier = Modifier.weight(1f)
                                )
                                HybridTextInput(
                                    label = "IP Akhir",
                                    value = sw.staticIpLastOctet.toString(),
                                    placeholder = "250",
                                    onValueChange = { raw ->
                                        val digits = raw.filter { it.isDigit() }.toIntOrNull()?.coerceIn(0, 254) ?: 250
                                        actions.onUpdateSettings { it.copy(switchSettings = it.switchSettings.copy(staticIpLastOctet = digits)) }
                                    },
                                    modifier = Modifier.weight(0.55f)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            HybridButton(
                                label = "Kirim Pengaturan WiFi ke $boardLabel",
                                isPrimary = true,
                                onClick = actions.onProvisionRelayWifiConfig
                            )
                            if (sw.wifiMode == "offline_ap" && sw.wifiIp != "192.168.4.1") {
                                HybridButton(
                                    label = "Set IP 192.168.4.1",
                                    onClick = {
                                        actions.onUpdateSettings { it.copy(switchSettings = it.switchSettings.copy(wifiIp = "192.168.4.1")) }
                                        actions.onPostStatusMessage("✅ IP Modul Relay diatur ke 192.168.4.1.")
                                    }
                                )
                            }
                        }
                    } else {
                        HybridButton(
                            label = "Deteksi & Minta Izin USB Serial OTG",
                            isPrimary = true,
                            onClick = actions.onRequestUsbPermission
                        )
                        HybridTextInput(
                            label = "Port USB (Opsional, kosongkan untuk otomatis)",
                            value = sw.usbPort,
                            placeholder = "/dev/ttyUSB0",
                            onValueChange = { v -> actions.onUpdateSettings { it.copy(switchSettings = it.switchSettings.copy(usbPort = v)) } }
                        )
                        HybridSegmentedRow(
                            options = listOf(
                                "9600" to "9600 bps",
                                "19200" to "19200",
                                "38400" to "38400",
                                "57600" to "57600",
                                "115200" to "115200"
                            ),
                            selectedId = sw.baudRate.toString(),
                            onSelect = { bStr ->
                                bStr.toIntOrNull()?.let { b ->
                                    actions.onUpdateSettings { it.copy(switchSettings = it.switchSettings.copy(baudRate = b)) }
                                }
                            }
                        )
                    }
                }
            }
        } else {
            val isPinOn = actions.relayPinStates[selectedChannel.pin] == true
            HybridSectionCard(
                title = "Channel PIN ${selectedChannel.pin}: ${selectedChannel.name}",
                subtitle = "Atur nama, pin relay, uji manual, dan jadwal otomatis"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    HybridTextInput(
                        label = "Nama Channel",
                        value = selectedChannel.name,
                        onValueChange = { v -> updateChannel(selectedIdx) { it.copy(name = v.uppercase()) } },
                        modifier = Modifier.weight(1f)
                    )
                    HybridNumberStepper(
                        label = "Pin Relay",
                        value = selectedChannel.pin,
                        min = 1,
                        max = maxPins,
                        unit = "",
                        onValueChange = { newPin -> updateChannel(selectedIdx) { it.copy(pin = newPin) } },
                        modifier = Modifier.weight(0.75f)
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HybridButton(
                        label = if (selectedChannel.enabled) "Status: AKTIF" else "Status: NONAKTIF",
                        isPrimary = selectedChannel.enabled,
                        onClick = { updateChannel(selectedIdx) { it.copy(enabled = !it.enabled) } }
                    )
                    HybridButton(
                        label = if (isPinOn) "Test Relay: ON" else "Test Relay: OFF",
                        isPrimary = isPinOn,
                        onClick = { actions.onToggleManualRelay(selectedChannel.pin, !isPinOn) }
                    )
                    HybridButton(
                        label = "Hapus Channel",
                        icon = Icons.Default.Delete,
                        isDanger = true,
                        onClick = {
                            confirmDelete(
                                itemLabel = "channel saklar",
                                detail = "PIN ${selectedChannel.pin}: ${selectedChannel.name}"
                            ) {
                                deleteChannel(selectedChannel.id)
                            }
                        }
                    )
                }

                if (selectedChannel.enabled) {
                    HybridSegmentedRow(
                        options = listOf(
                            "prayer" to "Jadwal Waktu Sholat",
                            "state" to "Status Layar TV"
                        ),
                        selectedId = selectedChannel.triggerMode,
                        onSelect = { mode -> updateChannel(selectedIdx) { it.copy(triggerMode = mode) } }
                    )

                    if (selectedChannel.triggerMode == "prayer") {
                    Text(
                        text = "Isi menit sebelum (ON) / sesudah (OFF) waktu sholat. Kosongkan jika tidak dipakai.",
                        color = palette.textSecondary,
                        fontSize = 12.sp
                    )
                    prayerLabels.forEach { (prayerId, label) ->
                        val curSched = selectedChannel.schedules[prayerId] ?: id.algaffar.jwstv.domain.model.PrayerSwitchSchedule()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.bgPrimary.copy(alpha = 0.78f))
                                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label.uppercase(),
                                color = palette.accentSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(0.35f)
                            )
                            HybridTextInput(
                                label = "ON Sblm (mnt)",
                                value = curSched.onOffset?.toString().orEmpty(),
                                placeholder = "-",
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }
                                    val parsed = digits.toIntOrNull()
                                    updateChannel(selectedIdx) { ch ->
                                        val nextMap = ch.schedules.toMutableMap()
                                        nextMap[prayerId] = curSched.copy(onOffset = parsed)
                                        ch.copy(schedules = nextMap)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            HybridTextInput(
                                label = "OFF Ssdh (mnt)",
                                value = curSched.offOffset?.toString().orEmpty(),
                                placeholder = "-",
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }
                                    val parsed = digits.toIntOrNull()
                                    updateChannel(selectedIdx) { ch ->
                                        val nextMap = ch.schedules.toMutableMap()
                                        nextMap[prayerId] = curSched.copy(offOffset = parsed)
                                        ch.copy(schedules = nextMap)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.bgPrimary.copy(alpha = 0.78f))
                            .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("MENYALA (ON) SAAT", color = Color(0xFF34D399), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            statePresets.forEach { (stId, stLabel) ->
                                HybridButton(
                                    label = stLabel,
                                    isPrimary = selectedChannel.onState == stId,
                                    onClick = { updateChannel(selectedIdx) { it.copy(onState = stId) } }
                                )
                            }
                        }
                        HybridNumberStepper(
                            label = "Delay ON",
                            value = selectedChannel.onStateOffset,
                            min = -30,
                            max = 60,
                            unit = "mnt",
                            onValueChange = { v -> updateChannel(selectedIdx) { it.copy(onStateOffset = v) } }
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.bgPrimary.copy(alpha = 0.78f))
                            .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("MATI (OFF) SAAT", color = Color(0xFFF87171), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            statePresets.forEach { (stId, stLabel) ->
                                HybridButton(
                                    label = stLabel,
                                    isPrimary = selectedChannel.offState == stId,
                                    onClick = { updateChannel(selectedIdx) { it.copy(offState = stId) } }
                                )
                            }
                        }
                        HybridNumberStepper(
                            label = "Delay OFF",
                            value = selectedChannel.offStateOffset,
                            min = -30,
                            max = 60,
                            unit = "mnt",
                            onValueChange = { v -> updateChannel(selectedIdx) { it.copy(offStateOffset = v) } }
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
 * Modular Sub-Tab 4.1: Jum'at & Ramadhan (`jumatRamadhan`).
 * Keeps quick toggles & durations right on the detail pane, opening Level-3 Slide-Over Drawers
 * for detailed Jum'at Kas/Petugas & Ramadhan Schedules/Ta'jil/Sirine.
 */
@Composable
fun JumatAndRamadhanSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    var activeDrawer by remember { mutableStateOf<String?>(null) } // "jumat" | "ramadhan"
    val jumat = settings.jumat
    val ram = settings.ramadhan

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HybridSectionCard(
            title = "Mode Sholat Jum'at",
            subtitle = "Pengaturan cepat mode Jum'at + laci lengkap petugas & jurnal buku kas"
        ) {
            HybridToggleRow(
                label = "Aktifkan Mode Khusus Hari Jum'at (Menggantikan Dzuhur)",
                checked = jumat.enabled,
                onCheckedChange = { v -> actions.onUpdateSettings { it.copy(jumat = it.jumat.copy(enabled = v)) } }
            )
            if (jumat.enabled) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HybridNumberStepper(
                        label = "Waktu Jum'at",
                        value = jumat.waktuJumatDuration,
                        min = 5,
                        max = 45,
                        unit = "mnt",
                        onValueChange = { v -> actions.onUpdateSettings { it.copy(jumat = it.jumat.copy(waktuJumatDuration = v)) } },
                        modifier = Modifier.weight(1f)
                    )
                    HybridNumberStepper(
                        label = "Khutbah Jum'at",
                        value = jumat.khutbahDuration,
                        min = 10,
                        max = 60,
                        unit = "mnt",
                        onValueChange = { v -> actions.onUpdateSettings { it.copy(jumat = it.jumat.copy(khutbahDuration = v)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
                HybridNavigationRow(
                    label = "Petugas Khotib/Imam & Buku Kas Jum'at",
                    description = "Kelola jadwal petugas Jum'at, saldo kas pekan lalu, dan jurnal transaksi masuk/keluar",
                    valueSummary = "Buka Editor Jum'at",
                    icon = Icons.Default.CalendarMonth,
                    accentBadgeColor = Color(0xFFFBBF24),
                    onClick = { activeDrawer = "jumat" }
                )
            }
        }

        HybridSectionCard(
            title = "Mode Bulan Suci Ramadhan",
            subtitle = "Jadwal Tarawih, Penceramah, Kas Infaq, Ta'jil Excel 30 Hari & Sirine Imsak/Maghrib"
        ) {
            HybridToggleRow(
                label = "Aktifkan Mode Khusus Ramadhan",
                description = "Malam aktif: Malam ke-${ram.currentNight} • Tahun ${ram.hijriYear} H",
                checked = ram.isRamadhan,
                onCheckedChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(isRamadhan = v)) } }
            )
            if (ram.isRamadhan) {
                HybridToggleRow(
                    label = "Aktifkan Sirine Ramadhan (Sahur / Imsak / Maghrib)",
                    checked = ram.sirine.enabled,
                    onCheckedChange = { v -> actions.onUpdateSettings { it.copy(ramadhan = it.ramadhan.copy(sirine = it.ramadhan.sirine.copy(enabled = v))) } }
                )
                HybridNavigationRow(
                    label = "Petugas, Kas, Ta'jil Excel & Sirine Ramadhan",
                    description = "Import/export Excel Ta'jil 30 hari, petugas tarawih/witir, keuangan & jadwal sirine",
                    valueSummary = "Malam ke-${ram.currentNight}",
                    icon = Icons.Default.NightsStay,
                    accentBadgeColor = Color(0xFFFBBF24),
                    onClick = { activeDrawer = "ramadhan" }
                )
            }
        }
    }

    when (activeDrawer) {
        "jumat" -> {
            HybridSideDrawer(
                title = "Pengaturan Lengkap Hari Jum'at",
                subtitle = "Petugas, durasi, pesan layar khutbah & jurnal buku kas Jum'at",
                accentColor = Color(0xFFFBBF24),
                onDismiss = { activeDrawer = null }
            ) {
                JumatSettingsTab(settings, actions)
            }
        }
        "ramadhan" -> {
            HybridSideDrawer(
                title = "Pengaturan Lengkap Ramadhan",
                subtitle = "Jadwal Tarawih, Kas, Import/Export Ta'jil Excel & Sirine Ramadhan",
                accentColor = Color(0xFFFBBF24),
                onDismiss = { activeDrawer = null }
            ) {
                RamadhanSettingsTab(settings, actions)
            }
        }
    }
}

/**
 * Modular Sub-Tab 4.2: Idul Fitri & Adha (`hariRayaQurban`).
 */
@Composable
fun HariRayaAndQurbanSettingsTab(
    settings: AppStateSettings,
    actions: SettingsActions
) {
    var activeDrawer by remember { mutableStateOf<String?>(null) } // "fitri" | "adha" | "qurban" | "qurban_schedule"
    val fitri = settings.idulFitri
    val adha = settings.idulAdha
    val qurban = settings.infoQurban

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HybridSectionCard(
            title = "Mode Hari Raya Idul Fitri",
            subtitle = "Slot jam tayang, rotasi layar penuh/standby, petugas sholat Ied & pesan khutbah"
        ) {
            HybridToggleRow(
                label = "Aktifkan Mode Hari Raya Idul Fitri",
                checked = fitri.enabled,
                onCheckedChange = { v -> actions.onUpdateSettings { prev -> prev.copy(idulFitri = prev.idulFitri.copy(enabled = v)) } }
            )
            if (fitri.enabled) {
                HybridNavigationRow(
                    label = "Petugas, Durasi & Slot Jam Idul Fitri",
                    description = "Khotib: ${fitri.petugas.khotib.ifBlank { "-" }}  •  ${fitri.timeSlots.size} Slot  •  Rotasi ${fitri.fullscreenDuration}d/${fitri.standbyDuration}d",
                    valueSummary = "Kelola Idul Fitri",
                    icon = Icons.Default.Event,
                    accentBadgeColor = Color(0xFFFBBF24),
                    onClick = { activeDrawer = "fitri" }
                )
            }
        }

        HybridSectionCard(
            title = "Mode Hari Raya Idul Adha & Info Qurban",
            subtitle = "Info Qurban terjadwal (mengalah saat sholat 5 waktu), kelompok peserta Qurban & petugas sholat Ied"
        ) {
            HybridToggleRow(
                label = "Aktifkan Info Qurban",
                checked = qurban.enabled,
                onCheckedChange = { v ->
                    actions.onUpdateSettings { prev ->
                        prev.copy(infoQurban = prev.infoQurban.copy(enabled = v))
                    }
                }
            )
            if (qurban.enabled) {
                HybridNavigationRow(
                    label = "Kelompok Peserta Qurban",
                    description = "Input & kelola daftar kelompok peserta hewan Qurban (Slide System Daftar Qurban / Mode Info Qurban)",
                    valueSummary = "${adha.qurbanGroups.size} Kelompok",
                    icon = Icons.Default.Groups,
                    accentBadgeColor = Color(0xFFFBBF24),
                    onClick = { activeDrawer = "qurban" }
                )
                HybridNavigationRow(
                    label = "Jadwal & Rotasi Tayang Info Qurban",
                    description = "Bergantian Layar Penuh Info Qurban ↔ Standby biasa di luar waktu sholat 5 waktu  •  Rotasi ${qurban.fullscreenDuration}d/${qurban.standbyDuration}d",
                    valueSummary = "${qurban.timeSlots.count { it.enabled }} Slot Aktif",
                    icon = Icons.Default.Schedule,
                    accentBadgeColor = Color(0xFFFBBF24),
                    onClick = { activeDrawer = "qurban_schedule" }
                )
            }
            HybridToggleRow(
                label = "Aktifkan Mode Hari Raya Idul Adha",
                checked = adha.enabled,
                onCheckedChange = { v ->
                    actions.onUpdateSettings { prev ->
                        prev.copy(idulAdha = prev.idulAdha.copy(enabled = v))
                    }
                }
            )
            if (adha.enabled) {
                HybridNavigationRow(
                    label = "Petugas, Durasi & Slot Jam Idul Adha",
                    description = "Khotib: ${adha.petugas.khotib.ifBlank { "-" }}  •  ${adha.timeSlots.size} Slot  •  Rotasi ${adha.fullscreenDuration}d/${adha.standbyDuration}d",
                    valueSummary = "Kelola Idul Adha",
                    icon = Icons.Default.Event,
                    accentBadgeColor = Color(0xFFFBBF24),
                    onClick = { activeDrawer = "adha" }
                )
            }
        }
    }

    when (activeDrawer) {
        "fitri" -> {
            HybridSideDrawer(
                title = "Pengaturan Idul Fitri",
                subtitle = "Petugas, durasi rotasi, Sholat/Khutbah Ied, pesan layar & slot jam",
                accentColor = Color(0xFFFBBF24),
                onDismiss = { activeDrawer = null }
            ) {
                IdulFitriSettingsTab(settings, actions)
            }
        }
        "adha" -> {
            HybridSideDrawer(
                title = "Pengaturan Idul Adha",
                subtitle = "Petugas, durasi rotasi, Sholat/Khutbah Ied, pesan layar & slot jam",
                accentColor = Color(0xFFFBBF24),
                onDismiss = { activeDrawer = null }
            ) {
                IdulAdhaSettingsTab(settings, actions)
            }
        }
        "qurban" -> {
            HybridSideDrawer(
                title = "Kelompok Peserta Qurban",
                subtitle = "CRUD Kelompok & Anggota (Mudhohi) Qurban (${adha.qurbanGroups.size} Kelompok)",
                accentColor = Color(0xFFFBBF24),
                onDismiss = { activeDrawer = null }
            ) {
                QurbanGroupsSettingsTab(settings, actions)
            }
        }
        "qurban_schedule" -> {
            HybridSideDrawer(
                title = "Jadwal & Rotasi Info Qurban",
                subtitle = "Slot jam & durasi rotasi Layar Penuh Info Qurban ↔ Standby biasa",
                accentColor = Color(0xFFFBBF24),
                onDismiss = { activeDrawer = null }
            ) {
                InfoQurbanScheduleSettingsTab(settings, actions)
            }
        }
    }
}
