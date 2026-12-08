# AGENTS.md — Handover & Project Context for Antigravity Agent

Dokumen ini dibuat khusus sebagai **catatan serah terima (handover) & konteks arsitektur** bagi Agent Antigravity di PC lain yang melanjutkan pengembangan proyek **JWS TV Masjid Al-Gaffar (Native Android TV Edition)**.

---

## 1. Ringkasan Proyek
- **Nama Aplikasi**: JWS TV Masjid Al-Gaffar (Native Android TV Edition)
- **Application ID / Namespace**: `id.algaffar.jwstv`
- **Tujuan**: Rewrite 100% *feature-parity* dari aplikasi JWS TV berbasis Tauri v2 + React 19 ke **Native Android (Kotlin 2.0 + Jetpack Compose for TV)** agar berjalan ringan (< 180 MB RAM), stabil 24/7 di Android TV / STB / Mini PC / Tablet, mendukung navigasi Hybrid (Remote TV D-Pad + Touchscreen), serta mengaktifkan fitur hardware native (Media3 ExoPlayer Audio & HLS Live, USB OTG Serial & WiFi Relay, AudioTrack 1500Hz Beep, Ktor Remote Server port `1421`).
- **Dokumen Spesifikasi Lengkap**: Lihat [PRD.md](./PRD.md) di root repositori untuk detail lengkap spesifikasi fungsional dan arsitektur.

---

## 2. Status Implementasi Saat Ini (100% Fase 1–5 Selesai & Teruji)

Seluruh 5 fase utama dari [PRD.md](./PRD.md) telah diimplementasikan, dikompilasi menjadi APK (`assembleDebug` sukses), dan seluruh **31 Unit Test lulus (`testDebugUnitTest` 100% PASS)**:

### Fase 1: Foundation, Data Layer, Prayer Engine & 28-State Machine
- **Model & Konfigurasi**:
  - `app/src/main/java/id/algaffar/jwstv/domain/model/AppState.kt`: Definisi lengkap **28 `AppState`** (`standby`, `standby_slideshow`, `screensaver`, `tartil`, `tarhim`, `adzan`, `doa_adzan`, `menunggu_iqomah`, `pelaksanaan_sholat`, `waktu_jumat`, `khutbah`, `pelaksanaan_jumat`, `tarawih`, `ceramah_tarawih`, `sholat_tarawih`, `idul_fitri`, `idul_fitri_standby`, `sholat_idul_fitri`, `khutbah_idul_fitri`, `idul_adha`, `idul_adha_standby`, `sholat_idul_adha`, `khutbah_idul_adha`, `info_qurban`, `live`, `masjid_qr`, `finance_qr`, `online_finance`) yang 100% sinkron dengan `jws-algaffar`.
  - `app/src/main/java/id/algaffar/jwstv/domain/model/AppStateSettings.kt`: Skema `@Serializable` lengkap yang 100% kompatibel dengan format backup JSON aplikasi Tauri/Desktop (`schemaVersion = 9`), mencakup `BrandSettings`, `PrayerSettings`, `ThemeSettings`, `LayoutSettings`, `JumatSettings`, `RamadhanSettings`, `IdulFitriSettings`, `IdulAdhaSettings`, `InfoQurbanSettings`, `SwitchSettings`, `LiveSettings`, `MasjidQrSettings`, `OnlineFinanceSettings`, `ScreenSaverSettings`, `SirineSettings`, dan `CustomAudioSettings`.
  - `app/src/main/java/id/algaffar/jwstv/data/repository/SettingsRepository.kt`: Penyimpanan JSON atomik dengan backup `.bak` otomatis + migrasi skema lama.
- **Mesin Kalkulasi Waktu Sholat & Hijriah**:
  - `app/src/main/java/id/algaffar/jwstv/domain/engine/PrayerTimeCalculator.kt`: Kalkulasi 8 waktu harian (`Imsak`, `Subuh`, `Syuruq`, `Dhuha`, `Dzuhur/Jum'at`, `Ashar`, `Maghrib`, `Isya`), 12 metode kalkulasi (termasuk Kemenag/Singapore), 2 madzhab, koreksi per waktu, dan pengaman `ihtiyati`.
  - `app/src/main/java/id/algaffar/jwstv/domain/engine/HijriCalculator.kt`: Kalender Hijriah `HijrahDate` (Umm al-Qura) dengan **pergantian hari otomatis +1 saat waktu Maghrib tiba**, deteksi puasa sunnah (Senin-Kamis, Ayyamul Bidh kecuali Hari Tasyrik, Syawal, Tasu'a/Asyura, Arafah), dan hitung mundur 12 PHBI (lookahead 60 hari).
- **Mesin State Deterministik**:
  - `app/src/main/java/id/algaffar/jwstv/domain/engine/JwsStateMachine.kt`: Evaluasi transisi 1Hz dengan **Past-Prayer-Time Persistence & Crash Recovery** (jika TV baru menyala di tengah waktu Adzan/Iqomah/Sholat/Jum'at/Tarawih, otomatis melompat ke state yang sedang berlangsung dengan sisa detik yang akurat), auto-sync durasi Tarhim & Adzan dari durasi file MP3, serta prioritas state Hari Raya/Qurban/Jadwal Khusus.

### Fase 2: Main Standby UI, 3 Layouts, 17 Themes & 5 Artistic Clocks
- `app/src/main/java/id/algaffar/jwstv/ui/components/Responsive1080pCanvas.kt`: Kanvas logis `1920x1080 dp` dengan mode `stretch`, `contain`, dan `cover`.
- `app/src/main/java/id/algaffar/jwstv/ui/theme/ThemeEngine.kt`: 17 tema bawaan + dukungan tema kustom + rotasi tema otomatis 24 jam tanpa pengulangan.
- `app/src/main/java/id/algaffar/jwstv/ui/components/clock/ArtisticClocks.kt`: 5 gaya jam artistik berbasis Compose Canvas (`classic`, `golden`, `glass`, `wood`, `neon`) untuk varian `header` dan `main`.
- `app/src/main/java/id/algaffar/jwstv/ui/screens/standby/`:
  - `StandbyScreen.kt` (3 layout: `horizontal`, `vertical-left`, `vertical-right` + rotasi layout otomatis tiap 4 jam).
  - `HeaderBar.kt`, `InfoRotatorAndNextPrayer.kt`, `MainSlideContainer.kt`, `PrayerTimesCarousel.kt` (circular 4-item window dari 8 waktu sholat), `OverlayRunningText.kt` (animasi marquee 60 FPS + floating QR masjid).

### Fase 3: Fullscreen Modes, Media3 Audio Engine & 1500Hz Beep
- `app/src/main/java/id/algaffar/jwstv/ui/screens/fullscreen/`:
  - `FullScreenRouter.kt`: Router terpusat untuk seluruh 28 state.
  - `DailyPrayerFullscreens.kt` & `AdditionalFullscreens.kt`: Layar `tartil`, `tarhim`, `adzan`, `doa_adzan`, `menunggu_iqomah` (dengan banner peringatan larangan sholat sunnah pada sisa waktu <= 120 detik), dan `pelaksanaan_sholat` (mode tenang).
  - `SpecialAndHolidayFullscreens.kt`: Layar `waktu_jumat`, `khutbah`, `pelaksanaan_jumat`, `tarawih`, `ceramah_tarawih`, `sholat_tarawih`, `idul_fitri`, `idul_adha`, `info_qurban` (terjadwal otomatis via `timeSlots` maupun simulasi), `standby_slideshow`, dan `screensaver` (jam melayang anti-burn-in).
  - `CctvAndLiveFullscreens.kt`: Layar YouTube / Native HLS Live Streaming, QR Infaq & Keuangan Masjid penuh, dan tabel Keuangan Online Google Sheets.
- `app/src/main/java/id/algaffar/jwstv/data/audio/`:
  - `BeepGenerator.kt`: Sinyal sinus murni `1500Hz` via Android `AudioTrack` (3x sebelum Adzan, 5x sebelum Iqomah) dan sweep sirine Ramadhan.
  - `JwsAudioEngine.kt`: Integrasi `Media3 ExoPlayer`, resolusi hierarki folder playlist audio (`jws-assets/audio/{category}/{prayerId}`), pembacaan durasi file MP3 otomatis untuk sinkronisasi Tarhim/Adzan, *smooth volume fade-out* 3 detik terakhir, Sirine Ramadhan, dan jadwal Custom Audio.

### Fase 4: Hybrid TV Settings UI (D-Pad + Touch), Multi-Role Auth, Excel, SAF & ZIP Backup
- `app/src/main/java/id/algaffar/jwstv/data/auth/AuthManager.kt`: Autentikasi PIN (PBKDF2-HMAC-SHA256 + auto-migrasi SHA-256, lockout brute-force, & Offline PIN Recovery via `BuildConfig.RECOVERY_MASTER_SECRET`) multi-role (`superadmin` default PIN `732911`, `admin`, `user`).
- `app/src/main/java/id/algaffar/jwstv/data/excel/TakjilExcelManager.kt`: Pembaca & pembuat template `.xlsx` (FastExcel) untuk jadwal penyumbang Ta'jil 30 hari Ramadhan.
- `app/src/main/java/id/algaffar/jwstv/data/backup/BackupRestoreManager.kt`: Export/Import arsip `.zip` lengkap (termasuk kompatibilitas penuh dengan file backup `.zip` dari aplikasi Tauri/Desktop).
- `app/src/main/java/id/algaffar/jwstv/ui/settings/`:
  - `HybridSettingsComponents.kt`, `SettingsModal.kt`, & `TvFilePickerDialog.kt`: Modal pengaturan ramah Remote TV D-Pad + layar sentuh, terintegrasi penuh dengan SAF (`ActivityResultContracts`) dan fallback `TvFilePickerDialog` untuk STB tanpa picker sistem, dilengkapi panel **Simulasi & Debug** untuk seluruh 28 state.

### Fase 5: Embedded Ktor Remote Server (Port 1421), Relay WiFi/USB, Online Finance & Kiosk Mode
- `app/src/main/java/id/algaffar/jwstv/data/server/KtorRemoteServer.kt` & `app/src/main/assets/remote/remote_html.html`: Server HTTP REST di port `1421` dengan proteksi Bearer Token persisten (`RemoteTokenStore`), rate-limiter 180 req/menit/IP, QR Code pairing, dan kontrak `RemoteCommandPayload` yang seragam dengan `jws-algaffar`.
- `app/src/main/java/id/algaffar/jwstv/data/hardware/SwitchController.kt`: Otomasi 8 channel saklar relay berdasarkan offset waktu sholat (`prayer`) atau transisi state (`state`) melalui **WiFi HTTP Relay** (validasi IP privat LAN) dan **USB Serial OTG** (`usb-serial-for-android`).
- `app/src/main/java/id/algaffar/jwstv/data/cctv/CctvAndOnlineFinanceManager.kt`: `OnlineFinanceManager` untuk sinkronisasi CSV/JSON Google Sheets laporan keuangan online dengan cache offline.
- `app/src/main/java/id/algaffar/jwstv/service/`: `JwsForegroundService.kt`, `BootCompletedReceiver.kt`, & `JwsDeviceAdminReceiver.kt` untuk operasi Kiosk 24/7 dan auto-start saat listrik menyala.

---

## 3. Cara Build & Menjalankan Test di PC Baru

1. **Pastikan JDK 17+ dan Android SDK (API 35) terpasang**:
   Buat file `local.properties` di root proyek (otomatis dibuat oleh Android Studio, atau buat manual):
   ```properties
   sdk.dir=C\:\\Users\\<USERNAME>\\AppData\\Local\\Android\\Sdk
   ```
   *(Sesuaikan path SDK dengan OS/PC baru Anda).*

2. **Menjalankan Seluruh Unit Test (31 Test)**:
   ```bash
   ./gradlew testDebugUnitTest
   ```

3. **Membuat APK Debug**:
   ```bash
   ./gradlew assembleDebug
   ```
   Output APK akan berada di: `app/build/outputs/apk/debug/app-debug.apk`.

---

## 4. Panduan Lanjutan untuk Agent Antigravity Berikutnya
Jika pengguna meminta pengembangan lebih lanjut di PC baru, beberapa area yang dapat dieksplorasi atau disempurnakan:
- **Uji Coba di Perangkat Fisik / Emulator Android TV**: Menginstal `alGaffar-tv-jws-debug.apk` via `adb install`, menguji navigasi D-Pad pada setiap tab `SettingsModal`, dan menguji koneksi HP ke `http://<IP_TV>:1421/remote`.
- **Release Signing & Konfigurasi Secret Produksi**: Menyiapkan `keystore.properties` (termasuk `recoveryMasterSecret`) untuk `assembleRelease` saat diproduksi ke perangkat TV Masjid Al-Gaffar.
