package id.algaffar.jwstv.domain.engine

import id.algaffar.jwstv.data.logging.AppLogger
import id.algaffar.jwstv.data.logging.LogLevel
import id.algaffar.jwstv.data.repository.SettingsRepository
import id.algaffar.jwstv.domain.model.AppState
import id.algaffar.jwstv.domain.model.AppStateSettings
import id.algaffar.jwstv.domain.model.IdulAdhaSettings
import id.algaffar.jwstv.domain.model.IdulFitriSettings
import id.algaffar.jwstv.domain.model.InfoQurbanSettings
import id.algaffar.jwstv.domain.model.JumatPetugasRecord
import id.algaffar.jwstv.domain.model.LiveSettings
import id.algaffar.jwstv.domain.model.MediaDisplaySettings
import id.algaffar.jwstv.domain.model.PrayerId
import id.algaffar.jwstv.domain.model.RamadhanSettings
import id.algaffar.jwstv.domain.model.ScreenSaverSchedule
import id.algaffar.jwstv.domain.model.ScreenSaverSettings
import id.algaffar.jwstv.domain.model.TimeSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class JwsStateMachineTest {

    private val prayerCalculator = PrayerTimeCalculator()
    private val stateMachine = JwsStateMachine(prayerCalculator)
    private val makassarZone = ZoneId.of("Asia/Makassar")

    @Test
    fun `5-time prayer sequence transitions cleanly from Tartil to Tarhim to Adzan to Iqomah to Sholat to Standby`() {
        val base = AppStateSettings()
        val settings = base.copy(
            prayers = base.prayers.copy(
                dhuhr = base.prayers.dhuhr.copy(
                    isTartil = true,
                    isTarhim = true,
                    isAdzan = true,
                    tartilDuration = 10,
                    tarhimDuration = 5,
                    adzanDuration = 4,
                    iqomahDuration = 10,
                    sholatDuration = 15
                )
            ),
            media = base.media.copy(doaAdzanEnabled = false)
        )
        // Pick a Tuesday (non-Friday): 2026-03-10
        val sampleDay = ZonedDateTime.of(2026, 3, 10, 9, 0, 0, 0, makassarZone)
        val schedule = prayerCalculator.calculateSchedule(sampleDay, settings.prayerSettings)
        val dhuhrTime = schedule.timeFor(PrayerId.DHUHR)

        // Dhuhr config: tartil=10m, tarhim=5m, adzan=4m, iqomah=10m, sholat=15m
        // 1) 8 minutes before Dhuhr -> TARTIL
        val tickTartil = stateMachine.evaluateTick(dhuhrTime.minusMinutes(8), settings, schedule)
        assertEquals(AppState.TARTIL, tickTartil.state)
        assertEquals(PrayerId.DHUHR, tickTartil.activePrayerId)
        assertFalse(tickTartil.shouldTriggerBeep)

        // 2) 3 minutes before Dhuhr -> TARHIM
        val tickTarhim = stateMachine.evaluateTick(dhuhrTime.minusMinutes(3), settings, schedule)
        assertEquals(AppState.TARHIM, tickTarhim.state)
        assertFalse(tickTarhim.shouldTriggerBeep)

        // 3) 2 seconds before Dhuhr -> TARHIM with 3x Beep & Volume FadeOut active
        val tickTarhimBeep = stateMachine.evaluateTick(dhuhrTime.minusSeconds(2), settings, schedule)
        assertEquals(AppState.TARHIM, tickTarhimBeep.state)
        assertTrue(tickTarhimBeep.shouldTriggerBeep)
        assertTrue(tickTarhimBeep.shouldFadeOutAudio)

        // 4) Exact Dhuhr time -> ADZAN
        val tickAdzan = stateMachine.evaluateTick(dhuhrTime, settings, schedule)
        assertEquals(AppState.ADZAN, tickAdzan.state)
        assertEquals(4 * 60L, tickAdzan.countdownSeconds)

        // 5) Crash/Reboot Recovery: TV boots 6 minutes after Dhuhr (2 mins into 10-min Iqomah)
        val tickIqomahRecovery = stateMachine.evaluateTick(dhuhrTime.plusMinutes(6), settings, schedule)
        assertEquals(AppState.MENUNGGU_IQOMAH, tickIqomahRecovery.state)
        assertEquals(8 * 60L, tickIqomahRecovery.countdownSeconds)
        assertFalse(tickIqomahRecovery.isNoSunnahWarningActive)

        // 6) 90 seconds left in Iqomah -> Red Warning Banner ("HARAP TIDAK MEMULAI SHOLAT SUNNAT") active
        val tickIqomahWarning = stateMachine.evaluateTick(
            dhuhrTime.plusMinutes(4).plusSeconds(10 * 60L - 90L),
            settings,
            schedule
        )
        assertEquals(AppState.MENUNGGU_IQOMAH, tickIqomahWarning.state)
        assertTrue(tickIqomahWarning.isNoSunnahWarningActive)

        // 7) 4 seconds left in Iqomah -> 5x Countdown Beep active
        val tickIqomahBeep = stateMachine.evaluateTick(
            dhuhrTime.plusMinutes(4).plusSeconds(10 * 60L - 4L),
            settings,
            schedule
        )
        assertEquals(AppState.MENUNGGU_IQOMAH, tickIqomahBeep.state)
        assertTrue(tickIqomahBeep.shouldTriggerBeep)

        // 8) 15 minutes after Dhuhr (inside 15-min Pelaksanaan Sholat) -> PELAKSANAAN_SHOLAT
        val tickSholat = stateMachine.evaluateTick(dhuhrTime.plusMinutes(15), settings, schedule)
        assertEquals(AppState.PELAKSANAAN_SHOLAT, tickSholat.state)
        assertEquals(14 * 60L, tickSholat.countdownSeconds)

        // 9) 30 minutes after Dhuhr (after 4m Adzan + 10m Iqomah + 15m Sholat = 29m) -> STANDBY
        val tickStandbyAfter = stateMachine.evaluateTick(dhuhrTime.plusMinutes(30), settings, schedule)
        assertEquals(AppState.STANDBY, tickStandbyAfter.state)
    }

    @Test
    fun `Tarhim and Adzan durations automatically sync with actual MP3 file length when provided`() {
        val base = AppStateSettings()
        val settings = base.copy(
            prayers = base.prayers.copy(
                asr = base.prayers.asr.copy(isTartil = true, isTarhim = true, isAdzan = true)
            ),
            media = base.media.copy(doaAdzanEnabled = false)
        )
        val sampleDay = ZonedDateTime.of(2026, 3, 10, 9, 0, 0, 0, makassarZone)
        val schedule = prayerCalculator.calculateSchedule(sampleDay, settings.prayerSettings)
        val asrTime = schedule.timeFor(PrayerId.ASR)

        // Actual MP3 durations: Tarhim = 318s (5m 18s), Adzan = 195s (3m 15s)
        val audioDurations = AudioFileDurations(
            tarhimSecondsByPrayer = mapOf(PrayerId.ASR to 318L),
            adzanSecondsByPrayer = mapOf(PrayerId.ASR to 195L)
        )

        // At 310 seconds before Asr -> Already in TARHIM because audio is 318s long
        val tickTarhim = stateMachine.evaluateTick(
            asrTime.minusSeconds(310),
            settings,
            schedule,
            audioDurations
        )
        assertEquals(AppState.TARHIM, tickTarhim.state)
        assertEquals(310L, tickTarhim.countdownSeconds)

        // At 200 seconds after Asr -> Already in MENUNGGU_IQOMAH because Adzan audio finished at 195s
        val tickIqomah = stateMachine.evaluateTick(
            asrTime.plusSeconds(200),
            settings,
            schedule,
            audioDurations
        )
        assertEquals(AppState.MENUNGGU_IQOMAH, tickIqomah.state)
    }

    @Test
    fun `Friday Dhuhr transitions directly to WAKTU_JUMAT, KHUTBAH, and PELAKSANAAN_JUMAT without ADZAN`() {
        val settings = AppStateSettings()
        // 2026-03-13 is a Friday
        val friday = ZonedDateTime.of(2026, 3, 13, 9, 0, 0, 0, makassarZone)
        val schedule = prayerCalculator.calculateSchedule(friday, settings.prayerSettings)
        val jumatTime = schedule.timeFor(PrayerId.DHUHR)

        // Default jws-android-algaffar: waktuJumat=12m (ends at +12m), khutbah=30m (ends at +42m), sholatJumat=20m (ends at +62m)
        val tickWaktuJumatAtZero = stateMachine.evaluateTick(jumatTime.plusSeconds(10), settings, schedule)
        assertEquals(AppState.WAKTU_JUMAT, tickWaktuJumatAtZero.state)

        val tickKhutbah = stateMachine.evaluateTick(jumatTime.plusMinutes(15), settings, schedule)
        assertEquals(AppState.KHUTBAH, tickKhutbah.state)

        val tickPelaksanaanJumat = stateMachine.evaluateTick(jumatTime.plusMinutes(45), settings, schedule)
        assertEquals(AppState.PELAKSANAAN_JUMAT, tickPelaksanaanJumat.state)

        val tickDone = stateMachine.evaluateTick(jumatTime.plusMinutes(63), settings, schedule)
        assertEquals(AppState.STANDBY, tickDone.state)
    }

    @Test
    fun `Ramadhan mode appends TARAWIH and SHOLAT_TARAWIH right after Isha prayer finishes`() {
        val base = AppStateSettings()
        val settings = base.copy(
            media = base.media.copy(doaAdzanEnabled = false),
            ramadhan = RamadhanSettings(
                isRamadhan = true,
                tarawihDuration = 15,
                sholatTarawihDuration = 45
            )
        )
        val day = ZonedDateTime.of(2026, 3, 10, 19, 0, 0, 0, makassarZone)
        val schedule = prayerCalculator.calculateSchedule(day, settings.prayerSettings)
        val ishaTime = schedule.timeFor(PrayerId.ISHA)

        // Default Isha (jws-android-algaffar): adzan=5m + iqomah=10m + sholat=15m = 30m.
        // At +31m -> TARAWIH (kultum/info for 15m, ends at +45m)
        val tickTarawih = stateMachine.evaluateTick(ishaTime.plusMinutes(31), settings, schedule)
        assertEquals(AppState.TARAWIH, tickTarawih.state)

        // At +50m -> SHOLAT_TARAWIH (45m, ends at +90m)
        val tickSholatTarawih = stateMachine.evaluateTick(ishaTime.plusMinutes(50), settings, schedule)
        assertEquals(AppState.SHOLAT_TARAWIH, tickSholatTarawih.state)
    }

    @Test
    fun `Idul Fitri timeSlot takes top priority and transitions to Sholat and Khutbah Idul Fitri after slot ends`() {
        val settings = AppStateSettings(
            idulFitri = IdulFitriSettings(
                enabled = true,
                timeSlots = listOf(TimeSlot(id = "1", startTime = "06:00", endTime = "07:00", enabled = true)),
                standbyDurationMinutes = 1,
                repeatCount = 1,
                sholatDuration = 45,
                khutbahDuration = 30
            )
        )
        // Default system slides = 15s + 20s = 35s per cycle; standby = 60s -> 95s total cycle
        // At 06:00:10 (elapsed = 10s < 60s) -> IDUL_FITRI_STANDBY
        val at0600 = ZonedDateTime.of(2026, 3, 20, 6, 0, 10, 0, makassarZone)
        val tickFitriStandby = stateMachine.evaluateTick(at0600, settings)
        assertEquals(AppState.IDUL_FITRI_STANDBY, tickFitriStandby.state)
        assertEquals(60L, tickFitriStandby.totalStageSeconds)

        // At 06:01:10 (elapsed = 70s, 60 <= 70 < 95) -> IDUL_FITRI fullscreen
        val at0601_10 = ZonedDateTime.of(2026, 3, 20, 6, 1, 10, 0, makassarZone)
        val tickFitri = stateMachine.evaluateTick(at0601_10, settings)
        assertEquals(AppState.IDUL_FITRI, tickFitri.state)
        assertEquals(35L, tickFitri.totalStageSeconds)
        assertEquals(25L, tickFitri.countdownSeconds)

        // Right after 07:00 -> SHOLAT_IDUL_FITRI (for 45m)
        val at0710 = ZonedDateTime.of(2026, 3, 20, 7, 10, 0, 0, makassarZone)
        val tickSholatEid = stateMachine.evaluateTick(at0710, settings)
        assertEquals(AppState.SHOLAT_IDUL_FITRI, tickSholatEid.state)

        // At 07:50 -> KHUTBAH_IDUL_FITRI (for 30m)
        val at0750 = ZonedDateTime.of(2026, 3, 20, 7, 50, 0, 0, makassarZone)
        val tickKhutbahEid = stateMachine.evaluateTick(at0750, settings)
        assertEquals(AppState.KHUTBAH_IDUL_FITRI, tickKhutbahEid.state)
    }

    @Test
    fun `Idul Adha timeSlot alternates IDUL_ADHA_STANDBY and IDUL_ADHA by minutes and repeatCount then transitions to Sholat and Khutbah Idul Adha`() {
        val settings = AppStateSettings(
            idulAdha = IdulAdhaSettings(
                enabled = true,
                timeSlots = listOf(TimeSlot(id = "1", startTime = "06:00", endTime = "07:00", enabled = true)),
                standbyDurationMinutes = 2,
                repeatCount = 2,
                sholatDuration = 40,
                khutbahDuration = 20
            )
        )
        // Default system slides = 35s * 2 repeats = 70s fullscreen; standby = 120s -> 190s total cycle
        val at0600_10 = ZonedDateTime.of(2026, 5, 27, 6, 0, 10, 0, makassarZone)
        val tickStandby = stateMachine.evaluateTick(at0600_10, settings)
        assertEquals(AppState.IDUL_ADHA_STANDBY, tickStandby.state)
        assertEquals(120L, tickStandby.totalStageSeconds)

        val at0602_10 = ZonedDateTime.of(2026, 5, 27, 6, 2, 10, 0, makassarZone)
        val tickFullscreen = stateMachine.evaluateTick(at0602_10, settings)
        assertEquals(AppState.IDUL_ADHA, tickFullscreen.state)
        assertEquals(70L, tickFullscreen.totalStageSeconds)
        assertEquals(60L, tickFullscreen.countdownSeconds)

        val at0715 = ZonedDateTime.of(2026, 5, 27, 7, 15, 0, 0, makassarZone)
        assertEquals(AppState.SHOLAT_IDUL_ADHA, stateMachine.evaluateTick(at0715, settings).state)

        val at0745 = ZonedDateTime.of(2026, 5, 27, 7, 45, 0, 0, makassarZone)
        assertEquals(AppState.KHUTBAH_IDUL_ADHA, stateMachine.evaluateTick(at0745, settings).state)
    }

    @Test
    fun `Overnight ScreenSaver schedule activates at 23_00 and 02_00 and exits at 03_01`() {
        val settings = AppStateSettings(
            screensaver = ScreenSaverSettings(
                enabled = true,
                schedules = listOf(ScreenSaverSchedule(startTime = "22:00", endTime = "03:00", enabled = true))
            )
        )
        val at2300 = ZonedDateTime.of(2026, 3, 10, 23, 0, 0, 0, makassarZone)
        assertEquals(AppState.SCREENSAVER, stateMachine.evaluateTick(at2300, settings).state)

        val at0200 = ZonedDateTime.of(2026, 3, 11, 2, 0, 0, 0, makassarZone)
        assertEquals(AppState.SCREENSAVER, stateMachine.evaluateTick(at0200, settings).state)

        val at0305 = ZonedDateTime.of(2026, 3, 11, 3, 5, 0, 0, makassarZone)
        assertEquals(AppState.STANDBY, stateMachine.evaluateTick(at0305, settings).state)
    }

    @Test
    fun `findEffectivePetugasJumatDate picks upcoming Friday within H-6 window and legacy path migration cleans URLs`() {
        val records = mapOf(
            "2026-03-06" to JumatPetugasRecord(khotib = "Ust. A"),
            "2026-03-13" to JumatPetugasRecord(khotib = "Ust. B"),
            "2026-03-20" to JumatPetugasRecord(khotib = "Ust. C")
        )
        // On Monday 2026-03-09 (4 days before Friday 2026-03-13), effective date is 2026-03-13
        val effectiveKey = JwsStateMachine.findEffectivePetugasJumatDate(records, LocalDate.of(2026, 3, 9))
        assertEquals("2026-03-13", effectiveKey)

        // Legacy Tauri asset URL migration test
        val legacyJson = """{"logo":"https://asset.localhost/C%3A/Users/dkm/AppData/jws-assets/images/logo%20masjid.png"}"""
        val migrated = SettingsRepository.migrateLegacyJsonPaths(legacyJson)
        assertEquals("""{"logo":"jws-assets/images/logo masjid.png"}""", migrated)
    }

    @Test
    fun `DOA_ADZAN, CERAMAH_TARAWIH, Direct Live and AppLogger work end-to-end`() {
        val settings = AppStateSettings(
            media = MediaDisplaySettings(doaAdzanEnabled = true, doaAdzanDuration = 45),
            ramadhan = RamadhanSettings(
                isRamadhan = true,
                tarawihDuration = 10,
                ceramahDuration = 15,
                sholatTarawihDuration = 45
            )
        )
        val day = ZonedDateTime.of(2026, 3, 10, 19, 0, 0, 0, makassarZone)
        val schedule = prayerCalculator.calculateSchedule(day, settings.prayerSettings)
        val ishaTime = schedule.timeFor(PrayerId.ISHA)

        // Immediately after 5m Adzan -> DOA_ADZAN for 45 seconds
        val tickDoa = stateMachine.evaluateTick(ishaTime.plusMinutes(5).plusSeconds(10), settings, schedule)
        assertEquals(AppState.DOA_ADZAN, tickDoa.state)
        assertEquals(35L, tickDoa.countdownSeconds)

        // After 5m Adzan + 45s Doa + 10m Iqomah + 15m Sholat + 10m Tarawih = 40m 45s -> CERAMAH_TARAWIH
        val tickCeramah = stateMachine.evaluateTick(ishaTime.plusMinutes(43), settings, schedule)
        assertEquals(AppState.CERAMAH_TARAWIH, tickCeramah.state)

        // Direct Live On-Demand activates LIVE state when enabled
        val liveNow = ZonedDateTime.of(2026, 3, 10, 10, 0, 0, 0, makassarZone)
        val liveSettings = AppStateSettings(
            live = LiveSettings(
                enabled = true,
                source = "makkah",
                directLiveEnabled = true,
                directLiveDurationMinutes = 30,
                directLiveStartEpochMs = liveNow.minusMinutes(5).toInstant().toEpochMilli()
            )
        )
        val tickLive = stateMachine.evaluateTick(liveNow, liveSettings)
        assertEquals(AppState.LIVE, tickLive.state)
        assertEquals(25 * 60L, tickLive.countdownSeconds)

        // AppLogger records and clears logs
        AppLogger.clear()
        AppLogger.info("TEST", "Halo JWS")
        AppLogger.warn("TEST", "Peringatan")
        assertEquals(2, AppLogger.logsFlow.value.size)
        assertEquals(LogLevel.WARN, AppLogger.logsFlow.value.last().level)
        AppLogger.clear()
        assertTrue(AppLogger.logsFlow.value.isEmpty())
    }

    @Test
    fun `Tartil duration does not add to Tarhim duration when tartilDuration is less than or equal to tarhimDuration`() {
        val base = AppStateSettings()
        val settings = base.copy(
            prayers = base.prayers.copy(
                asr = base.prayers.asr.copy(
                    isTartil = true,
                    isTarhim = true,
                    tartilDuration = 5,
                    tarhimDuration = 5
                )
            )
        )
        val day = ZonedDateTime.of(2026, 3, 10, 12, 0, 0, 0, makassarZone)
        val schedule = prayerCalculator.calculateSchedule(day, settings.prayerSettings)
        val asrTime = schedule.timeFor(PrayerId.ASR)

        // At -7 minutes before Asr -> must still be STANDBY (NOT 5 + 5 = 10 minutes!)
        val tick7mBefore = stateMachine.evaluateTick(asrTime.minusMinutes(7), settings, schedule)
        assertEquals(AppState.STANDBY, tick7mBefore.state)

        // At -4 minutes before Asr -> TARHIM
        val tick4mBefore = stateMachine.evaluateTick(asrTime.minusMinutes(4), settings, schedule)
        assertEquals(AppState.TARHIM, tick4mBefore.state)
    }

    @Test
    fun `Overnight holiday TimeSlot remains active after midnight before endTime`() {
        val settings = AppStateSettings(
            idulFitri = IdulFitriSettings(
                enabled = true,
                timeSlots = listOf(TimeSlot(id = "takbiran", startTime = "22:00", endTime = "04:00", enabled = true)),
                standbyDurationMinutes = 1,
                repeatCount = 1,
                sholatDuration = 45,
                khutbahDuration = 30
            )
        )
        // Before midnight at 23:00:10 -> elapsed = 3610s, 3610 % 95 = 0 < 60 -> IDUL_FITRI_STANDBY
        val at2300 = ZonedDateTime.of(2026, 3, 19, 23, 0, 10, 0, makassarZone)
        assertEquals(AppState.IDUL_FITRI_STANDBY, stateMachine.evaluateTick(at2300, settings).state)

        // After midnight at 01:30:10 -> elapsed = 12610s, 12610 % 95 = 70 >= 60 -> IDUL_FITRI fullscreen
        val at0130 = ZonedDateTime.of(2026, 3, 20, 1, 30, 10, 0, makassarZone)
        assertEquals(AppState.IDUL_FITRI, stateMachine.evaluateTick(at0130, settings).state)

        // At 01:30:40 -> elapsed = 12640s, 12640 % 95 = 5 < 60 -> alternates to IDUL_FITRI_STANDBY
        val at0130_40 = ZonedDateTime.of(2026, 3, 20, 1, 30, 40, 0, makassarZone)
        assertEquals(AppState.IDUL_FITRI_STANDBY, stateMachine.evaluateTick(at0130_40, settings).state)
    }

    @Test
    fun `Scheduled Live triggered after Isha remains active after crossing midnight`() {
        val base = AppStateSettings()
        val settings = base.copy(
            live = LiveSettings(
                enabled = true,
                source = "makkah",
                schedules = listOf(
                    id.algaffar.jwstv.domain.model.LiveScheduleTrigger(
                        id = "late-night-live",
                        prayerId = "isha",
                        referencePoint = "sholat",
                        startOffsetMinutes = 240, // ~4 hours after Isha sholat ends (~23:45)
                        durationMinutes = 90,     // runs until ~01:15 next day
                        enabled = true
                    )
                )
            )
        )
        val afterMidnight = ZonedDateTime.of(2026, 3, 11, 0, 30, 0, 0, makassarZone)
        val schedule = prayerCalculator.calculateSchedule(afterMidnight, settings.prayerSettings)
        val tick = stateMachine.evaluateTick(afterMidnight, settings, schedule)
        assertEquals(AppState.LIVE, tick.state)
        assertEquals(PrayerId.ISHA, tick.activePrayerId)
        assertTrue(tick.countdownSeconds > 0L)
    }

    @Test
    fun `Scheduled InfoQurban activates automatically within enabled timeSlots and yields to prayer cycle`() {
        val base = AppStateSettings()
        val settings = base.copy(
            infoQurban = InfoQurbanSettings(
                enabled = true,
                timeSlots = listOf(TimeSlot(id = "q1", startTime = "08:00", endTime = "10:00", enabled = true)),
                slideDuration = 15
            )
        )
        // Inside 08:00 - 10:00 slot (far from prayer times) -> INFO_QURBAN
        val at0830 = ZonedDateTime.of(2026, 5, 28, 8, 30, 0, 0, makassarZone)
        val tickInside = stateMachine.evaluateTick(at0830, settings)
        assertEquals(AppState.INFO_QURBAN, tickInside.state)
        assertEquals(90 * 60L, tickInside.countdownSeconds)
        assertEquals(120 * 60L, tickInside.totalStageSeconds)

        // Outside slot at 10:05 -> STANDBY
        val at1005 = ZonedDateTime.of(2026, 5, 28, 10, 5, 0, 0, makassarZone)
        val tickOutside = stateMachine.evaluateTick(at1005, settings)
        assertEquals(AppState.STANDBY, tickOutside.state)
    }

    @Test
    fun `Post-sholat LiveScheduleTrigger accounts for doaAdzanDuration and timeSlotsArg parses desktop format`() {
        val base = AppStateSettings()
        val settings = base.copy(
            media = base.media.copy(doaAdzanEnabled = true, doaAdzanDuration = 60),
            prayers = base.prayers.copy(
                asr = base.prayers.asr.copy(adzanDuration = 5, iqomahDuration = 10, sholatDuration = 10)
            ),
            live = LiveSettings(
                enabled = true,
                source = "makkah",
                schedules = listOf(
                    id.algaffar.jwstv.domain.model.LiveScheduleTrigger(
                        id = "post-asr-live",
                        prayerId = "asr",
                        referencePoint = "sholat",
                        startOffsetMinutes = 0,
                        durationMinutes = 15,
                        enabled = true
                    )
                )
            )
        )
        val day = ZonedDateTime.of(2026, 3, 10, 15, 0, 0, 0, makassarZone)
        val schedule = prayerCalculator.calculateSchedule(day, settings.prayerSettings)
        val asrTime = schedule.timeFor(PrayerId.ASR)

        // 5m Adzan + 60s Doa + 10m Iqomah + 10m Sholat = 26m total; at +25m 30s still PELAKSANAAN_SHOLAT
        val duringSholat = stateMachine.evaluateTick(asrTime.plusMinutes(25).plusSeconds(30), settings, schedule)
        assertEquals(AppState.PELAKSANAAN_SHOLAT, duringSholat.state)

        // At +26m 05s -> LIVE starts right after sholat + doaAdzan finishes, with 14m 55s remaining (not 13m 55s!)
        val liveStart = stateMachine.evaluateTick(asrTime.plusMinutes(26).plusSeconds(5), settings, schedule)
        assertEquals(AppState.LIVE, liveStart.state)
        assertEquals(15 * 60L - 5L, liveStart.countdownSeconds)

        // RemoteCommandPayload.timeSlotsArg parses desktop startHour/startMinute/endHour/endMinute format
        val rawJson = kotlinx.serialization.json.Json.parseToJsonElement(
            """{"action":"update_info_qurban","timeSlots":[{"id":"s1","startHour":6,"startMinute":30,"endHour":9,"endMinute":15,"enabled":true}]}"""
        ) as kotlinx.serialization.json.JsonObject
        val payload = id.algaffar.jwstv.data.server.RemoteCommandPayload("update_info_qurban", rawJson)
        val slots = payload.timeSlotsArg("timeSlots")
        assertEquals(1, slots?.size)
        assertEquals("06:30", slots?.first()?.startTime)
        assertEquals("09:15", slots?.first()?.endTime)
    }
}
