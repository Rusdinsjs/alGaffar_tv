# Panduan Lengkap Build & Rilis Produksi (OTA) — Ekosistem JWS Masjid Al-Gaffar

Dokumen ini adalah panduan standar operasional (SOP) langkah demi langkah yang disusun secara lengkap dan mudah dipahami untuk mem-build installer, menandatangani paket keamanan (*code signing*), hingga menerbitkan pembaruan online **OTA (*Over-The-Air*)** untuk seluruh perangkat:

1. **JWS Al-Gaffar Desktop (`jws-algaffar`)** — Versi **Windows** (`.exe` / `.msi`) & **Linux** (`.deb` / `.AppImage` / `.rpm`).
2. **Al-Gaffar TV (`alGaffar_tv`)** — Versi **Android TV / STB / Tablet** (`.apk`).

---

## Daftar Isi
- [Gambaran Umum Arsitektur Rilis & OTA](#gambaran-umum-arsitektur-rilis--ota)
- [BAGIAN 1: JWS Al-Gaffar Desktop (`jws-algaffar`) — Windows & Linux](#bagian-1-jws-al-gaffar-desktop-jws-algaffar--windows--linux)
  - [1.1 Persiapan Awal (Hanya Dilakukan Sekali di PC Baru)](#11-persiapan-awal-hanya-dilakukan-sekali-di-pc-baru)
  - [1.2 Langkah 1 — Uji Kode Sebelum Rilis](#12-langkah-1--uji-kode-sebelum-rilis)
  - [1.3 Langkah 2 — Naikkan Nomor Versi di 3 File](#13-langkah-2--naikkan-nomor-versi-di-3-file)
  - [1.4 Langkah 3A — Build & Sign di WINDOWS (PowerShell)](#14-langkah-3a--build--sign-di-windows-powershell)
  - [1.5 Langkah 3B — Build & Sign di LINUX / DEBIAN (Bash)](#15-langkah-3b--build--sign-di-linux--debian-bash)
  - [1.6 Langkah 3C — Alternatif Build Otomatis via GitHub Actions](#16-langkah-3c--alternatif-build-otomatis-via-github-actions)
  - [1.7 Langkah 4 — Unggah Installer ke GitHub Releases](#17-langkah-4--unggah-installer-ke-github-releases)
  - [1.8 Langkah 5 — Perbarui Manifest `desktop-latest.json`](#18-langkah-5--perbarui-manifest-desktop-latestjson)
  - [1.9 Langkah 6 — Simpan Kode ke Git & Verifikasi OTA Desktop](#19-langkah-6--simpan-kode-ke-git--verifikasi-ota-desktop)
- [BAGIAN 2: Al-Gaffar TV (`alGaffar_tv`) — Android TV / STB](#bagian-2-al-gaffar-tv-algaffar_tv--android-tv--stb)
  - [2.1 Persiapan Awal & Aturan Emas Keystore Android](#21-persiapan-awal--aturan-emas-keystore-android)
  - [2.2 Langkah 1 — Naikkan `versionCode` & `versionName`](#22-langkah-1--naikkan-versioncode--versionname)
  - [2.3 Langkah 2 — Uji Unit Test & Build APK Release](#23-langkah-2--uji-unit-test--build-apk-release)
  - [2.4 Langkah 3 — Hitung Kode Keamanan `SHA-256`](#24-langkah-3--hitung-kode-keamanan-sha-256)
  - [2.5 Langkah 4 — Unggah APK ke GitHub Releases](#25-langkah-4--unggah-apk-ke-github-releases)
  - [2.6 Langkah 5 — Perbarui Manifest `ota-manifest.json`](#26-langkah-5--perbarui-manifest-ota-manifestjson)
  - [2.7 Langkah 6 — Simpan Kode ke Git & Uji Update di TV/STB](#27-langkah-6--simpan-kode-ke-git--uji-update-di-tvstb)
  - [2.8 Cara Instalasi Offline (USB / Remote HP / ADB)](#28-cara-instalasi-offline-usb--remote-hp--adb)
- [BAGIAN 3: Checklist Keamanan & Solusi Masalah Umum (Troubleshooting)](#bagian-3-checklist-keamanan--solusi-masalah-umum-troubleshooting)

---

## Gambaran Umum Arsitektur Rilis & OTA

Kedua aplikasi (Desktop & Android TV) menggunakan **satu repositori rilis publik yang sama** di GitHub, yaitu **`https://github.com/algaffartv-ops/releases`**, namun memakai nama file manifest dan format tag yang terpisah agar **tidak pernah saling bentrok**:

```text
                  Repositori Publik: algaffartv-ops/releases
                  ──────────────────────────────────────────
                         │                          │
         ┌───────────────┴──────────────┐           └───────────────┬──────────────┐
         ▼                              │                           ▼              │
[JWS Al-Gaffar Desktop]                 │                  [Al-Gaffar TV Android]  │
• Manifest : desktop-latest.json        │                  • Manifest : ota-manifest.json
• Tag Rilis: desktop-v1.0.2             │                  • Tag Rilis: v2.2.8-stb
• File     : .exe, .deb, .AppImage, .rpm│                  • File     : alGaffar-tv-jws.apk
• Keamanan : Tanda tangan Minisign (.sig)                  • Keamanan : Keystore (.jks) + SHA-256
```

| Komponen | JWS Al-Gaffar Desktop (`jws-algaffar`) | Al-Gaffar TV Android (`alGaffar_tv`) |
| :--- | :--- | :--- |
| **Teknologi** | Tauri v2 (Rust) + React 19 + TypeScript | Kotlin 2.0 + Jetpack Compose for TV |
| **ID Aplikasi** | `id.algaffar.jwsdesktop` | `id.algaffar.jwstv` |
| **File Kunci Rahasia** | `jws-algaffar.key` (+ password) | `keystore.jks` + `keystore.properties` |
| **File Manifest OTA** | `desktop-latest.json` (branch `main`) | `ota-manifest.json` (branch `main`) |
| **Format Tag Release** | `desktop-vX.Y.Z` *(contoh: `desktop-v1.0.2`)* | `vX.Y.Z-stb` *(contoh: `v2.2.8-stb`)* |
| **Cara Cek Versi Baru** | SemVer lebih tinggi (`1.0.3` > `1.0.2`) | `versionCode` lebih besar (`9` > `8`) |

---

# BAGIAN 1: JWS Al-Gaffar Desktop (`jws-algaffar`) — Windows & Linux

Bagian ini menjelaskan cara merilis aplikasi Desktop untuk Mini PC / Laptop Windows dan Linux.

---

## 1.1 Persiapan Awal (Hanya Dilakukan Sekali di PC Baru)

### A. Perangkat Lunak yang Dibutuhkan
* **Di Windows (10/11 64-bit):**
  1. **Node.js (v20+)** / **Bun**
  2. **Rust Toolchain** (`rustup-init.exe`) + **Microsoft C++ Build Tools** (Visual Studio Desktop C++)
  3. **WebView2 Runtime** (sudah bawaan di Windows 10/11 modern)
* **Di Linux (Debian / Ubuntu / Mint 64-bit):**
  Jalankan perintah berikut sekali saja untuk memasang pustaka sistem yang dibutuhkan Tauri & audio `rodio`:
  ```bash
  sudo apt-get update
  sudo apt-get install -y \
    build-essential curl wget file patchelf \
    libwebkit2gtk-4.1-dev libgtk-3-dev \
    libayatana-appindicator3-dev librsvg2-dev \
    libssl-dev libasound2-dev libxdo-dev
  ```
  Pastikan juga **Node.js v20+** dan **Rust (`curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh`)** sudah terpasang.

### B. Memahami Kunci Tanda Tangan OTA (`jws-algaffar.key`)
> **Penjelasan Sederhana:**
> Di dalam `src-tauri/tauri.conf.json` sudah tertanam **Kunci Publik (`pubkey`)**. Saat aplikasi di masjid mengunduh pembaruan dari internet, aplikasi akan memeriksa apakah file update tersebut memiliki **Tanda Tangan Digital (`.sig`)** yang dibuat oleh **Kunci Privat (`jws-algaffar.key`)** milik Anda.
> Jika tidak cocok (misalnya dibajak orang atau lupa ditandatangani), aplikasi otomatis **menolak** menginstal update demi keamanan.

Pastikan file kunci privat `jws-algaffar.key` sudah disalin ke folder `.tauri` di komputer tempat Anda melakukan build:
* **Lokasi di Windows:** `C:\Users\<NAMA_USER>\.tauri\jws-algaffar.key`
* **Lokasi di Linux:** `/home/<NAMA_USER>/.tauri/jws-algaffar.key` (atau `~/.tauri/jws-algaffar.key`)

> **PERINGATAN KERAS:** Jangan pernah membuat kunci baru (`tauri signer generate`) untuk menggantikan kunci lama jika sudah ada Mini PC masjid yang terpasang aplikasi! Mengganti `pubkey` berarti semua aplikasi versi lama di lapangan tidak akan mau menerima update OTA baru tanpa di-install ulang manual.

---

## 1.2 Langkah 1 — Uji Kode Sebelum Rilis

Sebelum menaikkan versi dan mem-build installer (yang memakan waktu beberapa menit), pastikan tidak ada error TypeScript, unit test frontend, maupun unit test Rust.

Jalankan di terminal (sama untuk Windows maupun Linux):
```bash
# 1. Jalankan seluruh unit test Frontend (Vitest)
npm run test:run

# 2. Pastikan kompilasi TypeScript & Vite bersih tanpa error
npm run build

# 3. Jalankan unit test Backend Rust (keamanan, autentikasi remote, rate-limiter)
cargo test --lib --manifest-path src-tauri/Cargo.toml
```
Pastikan ketiganya lulus (`PASS` / `exit code 0`) sebelum lanjut ke Langkah 2.

---

## 1.3 Langkah 2 — Naikkan Nomor Versi di 3 File

**Penjelasan:** Sistem update Tauri menggunakan aturan *Semantic Versioning* (`MAJOR.MINOR.PATCH`, contoh `1.0.2` → `1.0.3`). Aplikasi hanya akan menganggap ada update jika nomor versi di server **lebih tinggi** daripada versi yang sedang terpasang.

Ubah nomor versi secara **seragam (harus sama persis)** pada **3 file berikut**:

1. **`package.json`** (baris `"version"`):
   ```json
   "version": "1.0.3",
   ```
2. **`src-tauri/Cargo.toml`** (di bawah `[package]`):
   ```toml
   version = "1.0.3"
   ```
3. **`src-tauri/tauri.conf.json`** (baris `"version"`):
   ```json
   "version": "1.0.3",
   ```

---

## 1.4 Langkah 3A — Build & Sign di WINDOWS (PowerShell)

> *Catatan: Installer `.exe` (NSIS) dan `.msi` untuk Windows harus di-build di komputer Windows (atau melalui GitHub Actions di Langkah 3C).*

### 1. Build Resmi + Otomatis Buat Tanda Tangan OTA (`.sig`)
Buka **PowerShell**, masuk ke folder proyek, muat kunci privat ke variabel *environment*, lalu jalankan `npm run tauri build`:

```powershell
cd D:\Ngoding\jws-algaffar

# 1. Baca isi file private key ke memori sesi PowerShell ini
$env:TAURI_SIGNING_PRIVATE_KEY = Get-Content "$env:USERPROFILE\.tauri\jws-algaffar.key" -Raw

# 2. Masukkan password private key Anda
$env:TAURI_SIGNING_PRIVATE_KEY_PASSWORD = "<MASUKKAN_PASSWORD_KEY_ANDA>"

# 3. Mulai proses kompilasi & pembuatan installer bertanda tangan
npm run tauri build
```

**Apa yang terjadi saat perintah ini berjalan?**
1. Menjalankan `npm run build` (membundel tampilan React ke folder `dist/`).
2. Mengompilasi kode Rust dalam mode optimalisasi tinggi (`release`).
3. Membungkus aplikasi menjadi installer Windows dan menandatanganinya menjadi file `.sig`.

**Lokasi Hasil Build Windows:**
* Installer NSIS (Direkomendasikan untuk OTA & User):
  * `src-tauri\target\release\bundle\nsis\JWS Al-Gaffar_1.0.3_x64-setup.exe`
  * `src-tauri\target\release\bundle\nsis\JWS Al-Gaffar_1.0.3_x64-setup.exe.sig` *(file teks berisi kode tanda tangan)*
* Installer MSI (Opsional):
  * `src-tauri\target\release\bundle\msi\JWS Al-Gaffar_1.0.3_x64_en-US.msi`
  * `src-tauri\target\release\bundle\msi\JWS Al-Gaffar_1.0.3_x64_en-US.msi.sig`

### 2. Opsional Windows: Build Tes Lokal Cepat (Tanpa Signing OTA)
Jika Anda hanya ingin mengetes file `.exe` di laptop sendiri tanpa mengurus kunci OTA:
```powershell
npm run tauri build -- --config '{\"bundle\":{\"createUpdaterArtifacts\":false}}'
```

### 3. Opsional Windows: Menandatangani File `.exe` Secara Manual
Jika build sudah selesai tapi Anda lupa mengeset variabel key tadi (sehingga file `.sig` belum ada), **tidak perlu kompilasi ulang dari awal**. Cukup jalankan dalam 1 detik:
```powershell
$env:TAURI_SIGNING_PRIVATE_KEY_PASSWORD = "<MASUKKAN_PASSWORD_KEY_ANDA>"
npx tauri signer sign -f "$env:USERPROFILE\.tauri\jws-algaffar.key" --app-version 1.0.3 "src-tauri\target\release\bundle\nsis\JWS Al-Gaffar_1.0.3_x64-setup.exe"
```

---

## 1.5 Langkah 3B — Build & Sign di LINUX / DEBIAN (Bash)

> *Catatan: Paket installer Linux (`.deb`, `.AppImage`, `.rpm`) harus di-build di komputer Linux seperti Debian/Ubuntu (atau melalui GitHub Actions di Langkah 3C).*

### 1. Build Resmi + Otomatis Buat Tanda Tangan OTA (`.sig`)
Buka terminal **Bash** di Linux. Perhatikan bahwa di Bash **tidak boleh ada spasi di kiri-kanan tanda `=`** saat memakai `export`:

```bash
cd ~/Projects/jws-algaffar

# 1. Baca isi file private key ke memori sesi terminal ini
export TAURI_SIGNING_PRIVATE_KEY="$(cat "$HOME/.tauri/jws-algaffar.key")"

# 2. Masukkan password private key Anda
export TAURI_SIGNING_PRIVATE_KEY_PASSWORD="<MASUKKAN_PASSWORD_KEY_ANDA>"

# 3. Mulai proses kompilasi & pembuatan 3 jenis paket Linux + file .sig
npm run tauri build
```

**Penjelasan 3 Paket Linux yang Dihasilkan di `src-tauri/target/release/bundle/`:**
1. **Paket `.deb` (`deb/JWS Al-Gaffar_1.0.3_amd64.deb` + `.deb.sig`) — ~12,5 MB**
   * **Fungsi:** Installer standar untuk **Debian, Ubuntu, Linux Mint, Raspberry Pi OS (x64)** — sangat ringan dan terintegrasi langsung ke menu aplikasi sistem. Paling direkomendasikan untuk Mini PC berbasis Debian/Ubuntu.
2. **Paket `.AppImage` (`appimage/JWS Al-Gaffar_1.0.3_amd64.AppImage` + `.AppImage.sig`) — ~115 MB**
   * **Fungsi:** Aplikasi portabel mandiri (sudah membawa seluruh pustaka di dalamnya). Ukuran lebih besar, tapi bisa langsung diklik dua kali di hampir semua distro Linux tanpa instalasi `apt`.
3. **Paket `.rpm` (`rpm/JWS Al-Gaffar-1.0.3-1.x86_64.rpm` + `.rpm.sig`) — ~12,5 MB**
   * **Fungsi:** Installer standar untuk keluarga distro **Fedora, RHEL, AlmaLinux, openSUSE**.

### 2. Opsional Linux: Build Tes Lokal (Tanpa Signing OTA)
Jika Anda hanya ingin membuat `.deb` / `.AppImage` untuk dites langsung di komputer lokal tanpa membuat file `.sig`:
```bash
npm run tauri build -- --config '{"bundle":{"createUpdaterArtifacts":false}}'
```
Untuk menginstal hasil `.deb` di Mini PC Debian/Ubuntu secara lokal:
```bash
sudo apt install "./src-tauri/target/release/bundle/deb/JWS Al-Gaffar_1.0.3_amd64.deb"
```

### 3. Opsional Linux: Menandatangani Paket Secara Manual (Tanpa Build Ulang)
Jika `.deb`, `.rpm`, dan `.AppImage` sudah selesai dibuat tetapi terhenti di akhir karena lupa mengisi `TAURI_SIGNING_PRIVATE_KEY`, cukup jalankan perintah berikut (hanya butuh 1 detik, tidak perlu menunggu kompilasi Rust lagi):
```bash
export TAURI_SIGNING_PRIVATE_KEY_PASSWORD="<MASUKKAN_PASSWORD_KEY_ANDA>"

# Tandatangani .deb
npx tauri signer sign -f "$HOME/.tauri/jws-algaffar.key" --app-version 1.0.3 \
  "src-tauri/target/release/bundle/deb/JWS Al-Gaffar_1.0.3_amd64.deb"

# Tandatangani .AppImage
npx tauri signer sign -f "$HOME/.tauri/jws-algaffar.key" --app-version 1.0.3 \
  "src-tauri/target/release/bundle/appimage/JWS Al-Gaffar_1.0.3_amd64.AppImage"

# Tandatangani .rpm
npx tauri signer sign -f "$HOME/.tauri/jws-algaffar.key" --app-version 1.0.3 \
  "src-tauri/target/release/bundle/rpm/JWS Al-Gaffar-1.0.3-1.x86_64.rpm"
```

### 4. Konfigurasi Sekali Saja di Mini PC Masjid Linux Kiosk (Agar Update `.deb` Tanpa Password)
Pada Mini PC Masjid berbasis Debian/Ubuntu/MX Linux yang berjalan 24/7 dalam mode Kiosk Fullscreen (di mana *Polkit Authentication Agent* dimatikan atau tidak ada keyboard untuk mengetik password `sudo`), jalankan perintah ini **cukup sekali saja** di Mini PC target agar instalasi update OTA `.deb` (`pkexec dpkg -i` / `sudo dpkg -i`) berjalan 100% senyap tanpa popup password:

```bash
sudo bash -c '
cat > /etc/polkit-1/rules.d/49-jws-updater.rules << "EOF"
polkit.addRule(function(action, subject) {
    if (action.id == "org.freedesktop.policykit.exec" &&
        action.lookup("program") == "/usr/bin/dpkg" &&
        subject.isInGroup("sudo")) {
        return polkit.Result.YES;
    }
});
EOF
chmod 644 /etc/polkit-1/rules.d/49-jws-updater.rules

cat > /etc/sudoers.d/jws-algaffar-updater << "EOF"
%sudo ALL=(root) NOPASSWD: /usr/bin/dpkg -i /tmp/tauri_deb_update*/package.deb, /usr/bin/dpkg -i /home/*/.cache/tauri_deb_update*/package.deb
EOF
chmod 440 /etc/sudoers.d/jws-algaffar-updater
systemctl restart polkit 2>/dev/null || true
'
```

---

## 1.6 Langkah 3C — Alternatif Build Otomatis via GitHub Actions

Jika Anda sedang bekerja di Linux saja namun ingin sekaligus menghasilkan installer **Windows + Linux + macOS** tanpa pindah komputer, repositori ini sudah memiliki workflow `.github/workflows/build.yml`:

1. Buka pengaturan repositori kode sumber `jws-algaffar` di GitHub: **Settings → Secrets and variables → Actions**.
2. Pastikan 2 *Repository Secrets* ini sudah tersimpan:
   * `TAURI_SIGNING_PRIVATE_KEY` → berisi seluruh teks isi file `jws-algaffar.key`.
   * `TAURI_SIGNING_PRIVATE_KEY_PASSWORD` → berisi password kunci tersebut.
3. Commit kenaikan versi (Langkah 2) lalu dorong tag berawalan `v`:
   ```bash
   git add package.json src-tauri/Cargo.toml src-tauri/tauri.conf.json
   git commit -m "chore: bump version to v1.0.3"
   git tag v1.0.3
   git push origin main --tags
   ```
4. Buka tab **Actions** di GitHub, tunggu semua mesin virtual (`windows-latest`, `ubuntu-22.04`, `macos-latest`) selesai, lalu unduh file installer dan signature dari *Draft Release* yang terbentuk.

---

## 1.7 Langkah 4 — Unggah Installer ke GitHub Releases

> **ATURAN URUTAN WAJIB:** Selalu unggah & terbitkan file installer di **GitHub Releases TERLEBIH DAHULU** sebelum Anda memperbarui `desktop-latest.json` (Langkah 5). Jika dibalik, Mini PC masjid yang kebetulan mengecek update di detik tersebut akan mendapati error `404 Not Found` karena file installernya belum selesai diunggah.

1. Buka browser ke: **`https://github.com/algaffartv-ops/releases/releases/new`**
2. Pada kolom **Choose a tag**, ketik **`desktop-v1.0.3`** (sesuaikan nomor versi) lalu klik **Create new tag: desktop-v1.0.3 on publish**.
3. Isi **Release title**: `JWS Al-Gaffar Desktop v1.0.3`.
4. Isi deskripsi singkat perubahan apa saja yang ada di versi ini.
5. Pada kotak **Attach binaries by dropping them here or selecting them**, unggah file installer utama (cukup file installernya saja, file `.sig` tidak wajib diunggah karena isinya akan ditempel ke dalam JSON):
   * Windows: `JWS Al-Gaffar_1.0.3_x64-setup.exe`
   * Linux Debian/Ubuntu: `JWS Al-Gaffar_1.0.3_amd64.deb`
   * Linux Portabel: `JWS Al-Gaffar_1.0.3_amd64.AppImage`
   * Linux RPM (opsional): `JWS Al-Gaffar-1.0.3-1.x86_64.rpm`
6. Klik tombol hijau **Publish release**.
7. Setelah terbit, **klik kanan → Copy Link Address** pada masing-masing file yang baru diunggah untuk mencatat URL unduhannya.
   * *Perhatian Penting:* GitHub secara otomatis mengubah karakter **spasi** pada nama file menjadi **titik (`.`)** di URL! Contoh: `JWS Al-Gaffar_1.0.3_amd64.deb` berubah menjadi `.../JWS.Al-Gaffar_1.0.3_amd64.deb`. Selalu gunakan link hasil *Copy Link Address* agar tidak salah ketik.

---

## 1.8 Langkah 5 — Perbarui Manifest `desktop-latest.json`

**Penjelasan Teknis Penting (Bagaimana Tauri v2 Memilih File Update):**
Plugin updater pada `jws-algaffar` (`tauri-plugin-updater` v2.14+) secara cerdas mendeteksi bagaimana aplikasi awalnya diinstal di komputer pengguna, lalu mencari kunci target di dalam objek `"platforms"` dengan urutan prioritas berikut:
* Pengguna Windows (`.exe` NSIS) mencari: `"windows-x86_64-nsis"` → jika tidak ada, ambil `"windows-x86_64"`.
* Pengguna Linux yang menginstal via `.deb` mencari: `"linux-x86_64-deb"` → jika tidak ada, ambil `"linux-x86_64"`.
* Pengguna Linux yang menjalankan `.AppImage` mencari: `"linux-x86_64-appimage"` → jika tidak ada, ambil `"linux-x86_64"`.
* Pengguna Linux yang menginstal via `.rpm` mencari: `"linux-x86_64-rpm"` → jika tidak ada, ambil `"linux-x86_64"`.

Dengan mengisi kunci spesifik di bawah ini, baik pengguna Windows, Debian `.deb`, maupun `.AppImage` semuanya akan mendapatkan paket update yang tepat sesuai format sistemnya masing-masing!

### 1. Cara Mengambil Isi Teks `.sig`
* **Di Windows (PowerShell — langsung masuk Clipboard):**
  ```powershell
  Get-Content "src-tauri\target\release\bundle\nsis\JWS Al-Gaffar_1.0.3_x64-setup.exe.sig" -Raw | Set-Clipboard
  ```
* **Di Linux (Bash — tampilkan di layar lalu blok & copy semua teksnya dalam 1 baris utuh tanpa enter tambahan):**
  ```bash
  cat "src-tauri/target/release/bundle/deb/JWS Al-Gaffar_1.0.3_amd64.deb.sig" && echo ""
  cat "src-tauri/target/release/bundle/appimage/JWS Al-Gaffar_1.0.3_amd64.AppImage.sig" && echo ""
  ```

### 2. Edit File `desktop-latest.json`
Buka `https://github.com/algaffartv-ops/releases/blob/main/desktop-latest.json` (atau edit di folder lokal `releases/desktop-latest.json`), lalu sesuaikan dengan format lengkap berikut:

```json
{
  "version": "1.0.3",
  "notes": "Peningkatan performa pemecahan bundel aplikasi dan perbaikan stabilitas jadwal sholat.",
  "pub_date": "2026-12-03T08:00:00Z",
  "platforms": {
    "windows-x86_64": {
      "signature": "<TEMPEL_ISI_FILE_.exe.sig_DI_SINI>",
      "url": "https://github.com/algaffartv-ops/releases/releases/download/desktop-v1.0.3/JWS.Al-Gaffar_1.0.3_x64-setup.exe"
    },
    "linux-x86_64-deb": {
      "signature": "<TEMPEL_ISI_FILE_.deb.sig_DI_SINI>",
      "url": "https://github.com/algaffartv-ops/releases/releases/download/desktop-v1.0.3/JWS.Al-Gaffar_1.0.3_amd64.deb"
    },
    "linux-x86_64-appimage": {
      "signature": "<TEMPEL_ISI_FILE_.AppImage.sig_DI_SINI>",
      "url": "https://github.com/algaffartv-ops/releases/releases/download/desktop-v1.0.3/JWS.Al-Gaffar_1.0.3_amd64.AppImage"
    },
    "linux-x86_64": {
      "signature": "<TEMPEL_ISI_FILE_.AppImage.sig_DI_SINI>",
      "url": "https://github.com/algaffartv-ops/releases/releases/download/desktop-v1.0.3/JWS.Al-Gaffar_1.0.3_amd64.AppImage"
    }
  }
}
```
> *Catatan:*
> * Kolom `"pub_date"` wajib berformat tanggal & jam UTC standar ISO-8601 (diakhiri huruf `Z`, contoh `"2026-12-03T08:00:00Z"`).
> * Jika pada suatu rilis Anda juga mengunggah `.rpm`, Anda tinggal menambahkan blok `"linux-x86_64-rpm"` dengan pola yang sama.
> * Simpan perubahan (**Commit changes** ke branch `main`).

---

## 1.9 Langkah 6 — Simpan Kode ke Git & Verifikasi OTA Desktop

### 1. Commit Perubahan Versi di Repo Kode Sumber `jws-algaffar`
```bash
cd ~/Projects/jws-algaffar
git add package.json src-tauri/Cargo.toml src-tauri/tauri.conf.json
git commit -m "chore: release desktop v1.0.3"
git tag desktop-v1.0.3
git push origin main --tags
```

### 2. Cek Validitas Link & Manifest Secara Otomatis
Jalankan skrip pemeriksaan cepat ini untuk memastikan tidak ada salah ketik URL atau JSON yang rusak:

* **Dari Terminal Linux (Bash):**
  ```bash
  python3 -c '
  import urllib.request, json
  url = "https://raw.githubusercontent.com/algaffartv-ops/releases/main/desktop-latest.json"
  m = json.loads(urllib.request.urlopen(url).read().decode())
  print("Versi Manifest:", m["version"])
  for target, info in m["platforms"].items():
      req = urllib.request.Request(info["url"], method="HEAD")
      with urllib.request.urlopen(req) as r:
          mb = int(r.headers.get("Content-Length", 0)) / (1024 * 1024)
          print(f"[OK HTTP {r.status} | {mb:.2f} MB | sig={len(info[\"signature\"])} chars] {target}")
  '
  ```

* **Dari Terminal Windows (PowerShell):**
  ```powershell
  $m = (Invoke-WebRequest "https://raw.githubusercontent.com/algaffartv-ops/releases/main/desktop-latest.json" -UseBasicParsing).Content | ConvertFrom-Json
  Write-Host "Versi Manifest: $($m.version)"
  $m.platforms.PSObject.Properties | ForEach-Object {
      $r = Invoke-WebRequest $_.Value.url -Method Head -UseBasicParsing
      Write-Host "[OK HTTP $($r.StatusCode) | $([math]::Round([double]$r.Headers['Content-Length']/1MB,2)) MB | sig=$($_.Value.signature.Length) chars] $($_.Name)"
  }
  ```

Jika seluruh baris menampilkan **`[OK HTTP 200]`** dan **`sig > 0 chars`**, buka aplikasi JWS Al-Gaffar Desktop → tekan `Ctrl+T` (**Pengaturan**) → tab **Backup & Update** → klik **Cek Pembaruan Online**.

---
---

# BAGIAN 2: Al-Gaffar TV (`alGaffar_tv`) — Android TV / STB

Bagian ini menjelaskan langkah lengkap merilis aplikasi native Android (`id.algaffar.jwstv`) untuk perangkat Android TV, STB, Mini PC Android, maupun Tablet.

---

## 2.1 Persiapan Awal & Aturan Emas Keystore Android

### A. Kebutuhan Perangkat Lunak di Komputer Build
1. **JDK 17** atau lebih baru (disarankan JDK 17/21 bawaan Android Studio).
2. **Android SDK (API 35)** terpasang, dan file `local.properties` di root folder `alGaffar_tv` menunjuk ke lokasi SDK Anda:
   * Contoh di Linux: `sdk.dir=/home/rus/Android/Sdk`
   * Contoh di Windows: `sdk.dir=C\:\\Users\\<NAMA_USER>\\AppData\\Local\\Android\\Sdk`

### B. Aturan Emas Kunci Tanda Tangan (`keystore.jks` & `keystore.properties`)
> **Penjelasan Sederhana:**
> Sistem operasi Android mewajibkan setiap file `.apk` memiliki sertifikat tanda tangan digital. Ketika STB di masjid melakukan update dari versi lama ke versi baru, Android akan mencocokkan sidik jari sertifikat APK lama dan APK baru.
> **Jika file `keystore.jks` berbeda**, Android akan **menolak keras** proses update (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`) demi mencegah aplikasi palsu menimpa aplikasi asli.

Pastikan 2 file rahasia berikut selalu ada di root folder `alGaffar_tv` (dan **jangan pernah** di-commit ke Git, serta simpan cadangannya di tempat aman):
1. **`keystore.jks`** — File brankas sertifikat digital produksi Al-Gaffar TV.
2. **`keystore.properties`** — Berisi kredensial untuk membuka `keystore.jks`:
   ```properties
   storeFile=keystore.jks
   storePassword=<PASSWORD_KEYSTORE_ANDA>
   keyAlias=algaffar_release
   keyPassword=<PASSWORD_KEY_ANDA>
   ```
*(Sebagai pengaman ekstra, file `app/build.gradle.kts` sudah diprogram otomatis memblokir pembuatan APK Release apabila `keystore.properties` belum terpasang, sehingga Anda tidak akan pernah tanpa sengaja merilis APK tanpa tanda tangan resmi).*

---

## 2.2 Langkah 1 — Naikkan `versionCode` & `versionName`

Buka file **`app/build.gradle.kts`** pada bagian `defaultConfig` (sekitar baris 25–26):

```kotlin
defaultConfig {
    applicationId = "id.algaffar.jwstv"
    minSdk = 26
    targetSdk = 35
    versionCode = 9             // <-- WAJIB NAIK minimal +1 (contoh: dari 8 menjadi 9)
    versionName = "2.2.9-stb"   // <-- Naikkan teks versi tampilan (contoh: dari "2.2.8-stb" ke "2.2.9-stb")
}
```

**Penjelasan Perbedaan Keduanya (Penting!):**
* **`versionCode` (Angka Bulat):** Ini yang dibaca oleh mesin `OtaUpdateManager` dan sistem Android (`manifest.versionCode > currentVersionCode`). Setiap kali merilis pembaruan sekecil apa pun, angka ini **wajib bertambah besar** (`8` → `9` → `10`), tidak boleh sama dan tidak boleh mundur.
* **`versionName` (Teks):** Ini adalah label versi yang dilihat oleh pengurus masjid di layar TV dan juga dipakai sebagai nama tag rilis di GitHub (tambahkan awalan `v`, misalnya `v2.2.9-stb`).

---

## 2.3 Langkah 2 — Uji Unit Test & Build APK Release

Jalankan seluruh pengujian otomatis (31+ unit test mesin jadwal sholat, Hijriah, dan 27-state machine) sekaligus membangun APK Release yang sudah diperkecil ukurannya oleh R8 (*minified & resource-shrunk*) dan ditandatangani dengan `keystore.jks`:

* **Di Linux / macOS (Bash):**
  ```bash
  cd /home/rus/StudioProjects/alGaffar_tv
  ./gradlew testDebugUnitTest assembleRelease
  ```

* **Di Windows (PowerShell / CMD):**
  ```powershell
  cd D:\Ngoding\alGaffar_tv
  .\gradlew.bat testDebugUnitTest assembleRelease
  ```

Pastikan di akhir terminal tertulis **`BUILD SUCCESSFUL`**.

**Lokasi Hasil APK Produksi:**
* `app/build/outputs/apk/release/alGaffar-tv-jws.apk`
  *(Nama file otomatis dinamai `alGaffar-tv-jws.apk` oleh konfigurasi Gradle).*

> *Tips Pengembang:* Jika suatu saat Anda sedang mengembangkan di laptop lain yang tidak menyimpan `keystore.jks` dan hanya ingin mengetes performa mode Release secara lokal, tambahkan flag `-PallowDebugReleaseSigning=true` (jangan pernah gunakan hasil flag ini untuk rilis OTA publik!).

---

## 2.4 Langkah 3 — Hitung Kode Keamanan `SHA-256`

**Penjelasan:** Saat STB masjid mengunduh `alGaffar-tv-jws.apk` melalui internet WiFi masjid yang terkadang tidak stabil, `OtaUpdateManager` akan menghitung rumus sidik jari **SHA-256 (64 karakter huruf `a-f` dan angka `0-9`)** dari file yang baru diunduh lalu mencocokkannya dengan catatan di `ota-manifest.json`. Jika meleset 1 huruf saja (file rusak/korup atau disusupi), instalasi otomatis dibatalkan agar STB tidak error.

Hitung kode SHA-256 dari file APK yang baru saja selesai di-build:

* **Di Linux (Bash):**
  ```bash
  sha256sum app/build/outputs/apk/release/alGaffar-tv-jws.apk
  ```
* **Di Windows (PowerShell):**
  ```powershell
  (Get-FileHash "app\build\outputs\apk\release\alGaffar-tv-jws.apk" -Algorithm SHA256).Hash.ToLower()
  ```

Salin deretan **64 karakter** yang muncul (contoh bentuknya: `8f4e2b9c...d31a04`).

---

## 2.5 Langkah 4 — Unggah APK ke GitHub Releases

> **ATURAN URUTAN WAJIB:** Sama seperti versi Desktop, unggah dan terbitkan APK ke **GitHub Releases TERLEBIH DAHULU** sebelum Anda mengubah `ota-manifest.json` di Langkah 5 agar STB tidak mengalami gagal unduh `HTTP 404`.

1. Buka browser ke: **`https://github.com/algaffartv-ops/releases/releases/new`**
2. Pada **Choose a tag**, ketik **`v2.2.9-stb`** (awali `versionName` dengan huruf `v`) lalu klik **Create new tag: v2.2.9-stb on publish**.
3. Isi **Release title**: `Al-Gaffar TV v2.2.9-stb (Build 9)`.
4. Isi catatan pembaruan pada kolom deskripsi.
5. Pada kotak **Attach binaries**, tarik & lepas file:
   * `app/build/outputs/apk/release/alGaffar-tv-jws.apk`
   *(Pastikan nama file tetap `alGaffar-tv-jws.apk` tanpa spasi).*
6. Klik tombol hijau **Publish release**.

---

## 2.6 Langkah 5 — Perbarui Manifest `ota-manifest.json`

Sekarang beri tahu seluruh perangkat TV/STB bahwa versi baru sudah siap diunduh dengan memperbarui file `ota-manifest.json` di branch `main` repositori `algaffartv-ops/releases`.

### Format Isi `ota-manifest.json`
```json
{
  "versionCode": 9,
  "versionName": "2.2.9-stb",
  "changelog": "Ringkasan perbaikan fitur atau peningkatan stabilitas pada versi 2.2.9-stb.",
  "apkUrl": "https://github.com/algaffartv-ops/releases/releases/download/v2.2.9-stb/alGaffar-tv-jws.apk",
  "sha256": "<TEMPEL_64_KARAKTER_SHA256_DARI_LANGKAH_3_DI_SINI>",
  "minAndroidSdk": 26
}
```

**Penjelasan Setiap Kolom:**
* `versionCode`: Harus **persis sama** dengan angka `versionCode` di `app/build.gradle.kts` (`9`).
* `versionName`: Harus sama dengan `versionName` di `app/build.gradle.kts` (`"2.2.9-stb"`).
* `changelog`: Kalimat penjelasan singkat bahasa Indonesia yang akan ditampilkan di layar TV saat pengguna mengecek update.
* `apkUrl`: Link unduhan langsung menuju file APK pada tag rilis yang baru dibuat di Langkah 4 (wajib `https://`).
* `sha256`: 64 karakter hex hasil perhitungan Langkah 3 (tanpa spasi).
* `minAndroidSdk`: Versi minimum Android API yang didukung (`26` = Android 8.0 Oreo ke atas). STB dengan Android di bawah versi ini akan diberi pemberitahuan ramah tanpa memaksa unduh.

### Cara Menyimpan Perubahan `ota-manifest.json`
* **Cara 1 — Lewat Folder Git Lokal (`/home/rus/StudioProjects/releases`):**
  ```bash
  cd /home/rus/StudioProjects/releases
  nano ota-manifest.json
  # (Setelah diedit, tekan Ctrl+O -> Enter -> Ctrl+X)

  git add ota-manifest.json
  git commit -m "OTA Android v2.2.9-stb (Build 9)"
  git push origin main
  ```
* **Cara 2 — Lewat Browser GitHub:**
  Buka `https://github.com/algaffartv-ops/releases/blob/main/ota-manifest.json` → klik ikon **Edit (pensil)** → perbarui isinya → klik **Commit changes** langsung ke branch `main`.

---

## 2.7 Langkah 6 — Simpan Kode ke Git & Uji Update di TV/STB

### 1. Commit & Buat Tag di Repo Kode Sumber `alGaffar_tv`
```bash
cd /home/rus/StudioProjects/alGaffar_tv
git add app/build.gradle.kts
git commit -m "chore: release v2.2.9-stb (Build 9)"
git tag -a v2.2.9-stb -m "Release v2.2.9-stb (Build 9)"
git push origin main && git push origin v2.2.9-stb
```

### 2. Verifikasi Otomatis Manifest & Kecocokan URL APK
Jalankan perintah ini di terminal Linux untuk memverifikasi bahwa `ota-manifest.json` di GitHub sudah aktif dan link APK benar-benar dapat diakses (`HTTP 200`):
```bash
python3 -c '
import urllib.request, json
url = "https://raw.githubusercontent.com/algaffartv-ops/releases/main/ota-manifest.json"
m = json.loads(urllib.request.urlopen(url).read().decode())
print(f"Manifest Aktif: v{m[\"versionName\"]} (versionCode={m[\"versionCode\"]})")
assert len(m["sha256"]) == 64, "ERROR: Panjang SHA-256 bukan 64 karakter!"
req = urllib.request.Request(m["apkUrl"], method="HEAD")
with urllib.request.urlopen(req) as r:
    mb = int(r.headers.get("Content-Length", 0)) / (1024 * 1024)
    print(f"[OK HTTP {r.status} | {mb:.2f} MB | sha256={m[\"sha256\"][:12]}...] APK siap diunduh STB!")
'
```

### 3. Uji Pembaruan Langsung di Perangkat TV / STB
Anda bisa memicu update OTA melalui salah satu dari 2 cara mudah ini:
1. **Lewat Layar TV (Remote TV / Layar Sentuh):** Buka **Pengaturan → tab Sistem → Cek Pembaruan Online (OTA)** → klik **Unduh & Instal**.
2. **Lewat HP Pengurus Masjid (Remote PWA):** Buka browser HP ke `http://<IP_TV>:1421/remote` → masuk ke bagian **Sistem / Pembaruan OTA** → tekan **Cek & Update**.
   *(Catatan: Jika STB sudah diset sebagai **Device Owner / Kiosk**, instalasi berjalan 100% senyap tanpa perlu klik konfirmasi di layar TV. Jika STB biasa, akan muncul jendela konfirmasi instalasi standar Android — klik **Update/Instal**).*

---

## 2.8 Cara Instalasi Offline (USB / Remote HP / ADB)

Apabila di suatu masjid belum tersedia koneksi internet WiFi sama sekali, Anda tetap dapat memperbarui `alGaffar_tv` tanpa internet dengan 3 pilihan:

1. **Via Remote HP PWA (WiFi Lokal Tanpa Internet):**
   Hubungkan HP ke router/hotspot lokal yang sama dengan STB → buka `http://<IP_STB>:1421/remote` → unggah file `alGaffar-tv-jws.apk` dari memori HP melalui menu **Update Offline APK**.
2. **Via Flashdisk USB OTG:**
   Salin `alGaffar-tv-jws.apk` ke Flashdisk → tancapkan ke port USB STB → pilih instalasi APK dari menu pengaturan/file manager STB.
3. **Via Kabel / Jaringan ADB (Untuk Teknisi):**
   ```bash
   adb connect <IP_STB>:5555
   adb install -r app/build/outputs/apk/release/alGaffar-tv-jws.apk
   ```
   *(Flag `-r` berarti *replace*: memperbarui aplikasi dengan tetap mempertahankan seluruh data pengaturan jadwal masjid, tema, dan audio yang sudah tersimpan).*

---
---

# BAGIAN 3: Checklist Keamanan & Solusi Masalah Umum (Troubleshooting)

## Checklist Wajib Sebelum Menekan Tombol Rilis
- [ ] **Kunci Aman & Ter-backup:** File `~/.tauri/jws-algaffar.key` (Desktop) serta `keystore.jks` + `keystore.properties` (Android) tersimpan cadangannya di penyimpanan offline aman dan **tidak ikut ter-commit ke Git** (`git status` bersih dari file `.key`/`.jks`).
- [ ] **Unit Test Lulus:** `npm run test:run` (Desktop) atau `./gradlew testDebugUnitTest` (Android) sudah 100% lulus.
- [ ] **Versi Sudah Naik:** Ketiga file di Desktop (`package.json`, `Cargo.toml`, `tauri.conf.json`) atau kedua field di Android (`versionCode` + `versionName`) sudah dinaikkan.
- [ ] **Urutan Publikasi Benar:** File binary (`.exe`/`.deb`/`.AppImage`/`.apk`) sudah selesai **Publish** di GitHub Releases **sebelum** file manifest JSON di branch `main` diperbarui.
- [ ] **Spasi URL Sudah Dicek:** Nama file yang mengandung spasi di GitHub Releases sudah menggunakan tanda titik (`.`) sesuai link asli GitHub (`JWS.Al-Gaffar_...`).

---

## Tabel Solusi Masalah Umum (Troubleshooting)

### A. Masalah pada `jws-algaffar` Desktop (Windows & Linux)

| Pesan Error / Gejala | Penyebab | Solusi Perbaikan |
| :--- | :--- | :--- |
| `Error A public key has been found, but no private key. Make sure to set TAURI_SIGNING_PRIVATE_KEY` | Variabel environment `TAURI_SIGNING_PRIVATE_KEY` kosong atau salah sintaks di terminal. | Di Linux Bash gunakan `export TAURI_SIGNING_PRIVATE_KEY="$(cat "$HOME/.tauri/jws-algaffar.key")"` (tanpa spasi di sekitar `=`). Di PowerShell gunakan `$env:TAURI_SIGNING_PRIVATE_KEY = Get-Content "$env:USERPROFILE\.tauri\jws-algaffar.key" -Raw`. |
| `bash: export: '=': not a valid identifier` | Menjalankan perintah gaya PowerShell atau memberi spasi di kiri-kanan tanda `=` di terminal Linux. | Hapus semua spasi di kiri-kanan tanda `=` pada perintah `export NAMA_VAR="nilai"`. |
| Build sudah telanjur jalan 2,5 menit lalu gagal di akhir hanya gara-gara lupa set key | File `.deb`/`.AppImage`/`.exe` sebenarnya sudah jadi, hanya file `.sig` yang belum dibuat. | **Jangan build ulang!** Langsung buat `.sig` dalam 1 detik dengan: `npx tauri signer sign -f ~/.tauri/jws-algaffar.key --app-version <VERSI> "<PATH_FILE>"`. |
| Aplikasi Desktop berkata *"Sudah menggunakan versi terbaru"* padahal manifest sudah diubah | 1. Nomor `"version"` di `desktop-latest.json` belum lebih tinggi dari versi terpasang.<br>2. Cache CDN GitHub Raw butuh waktu 1–3 menit. | Pastikan versi mengikuti SemVer lebih besar (`1.0.3` > `1.0.2`), lalu tunggu ~2 menit dan coba klik **Cek Pembaruan Online** lagi. |
| Gagal update OTA di tengah jalan (*Signature verification failed* / *Target not found*) | Isi `"signature"` di `desktop-latest.json` tertukar (mis. signature `.deb` ditempel ke `.AppImage`) atau kunci platform belum terdaftar. | Pastikan isi `.exe.sig` masuk ke `"windows-x86_64"`, `.deb.sig` ke `"linux-x86_64-deb"`, dan `.AppImage.sig` ke `"linux-x86_64-appimage"` & `"linux-x86_64"`. |
| `invalid updater binary format` | Aplikasi Linux diinstal lewat paket `.deb`, tetapi di `desktop-latest.json` belum ada kunci `"linux-x86_64-deb"` sehingga aplikasi mengunduh `.AppImage` lalu ditolak oleh `dpkg`. | Unggah file `.deb` ke GitHub Releases dan tambahkan kunci `"linux-x86_64-deb"` beserta signature `.deb.sig` di `desktop-latest.json`. |
| `Failed to install package` (di Mini PC Linux) | Saat memasang `.deb` (`dpkg -i`), dialog password `pkexec`/`zenity`/`sudo` gagal karena *Polkit Agent* dimatikan pada mode Kiosk atau tertutup layar Fullscreen. | Jalankan konfigurasi Polkit & Sudoers tanpa password di Mini PC (lihat **Bagian 1.5 poin 4** di atas). |
| `warning: ... will be rejected by a future version of Rust: proc-macro-error2` | Peringatan informasi dari sub-dependensi Cargo untuk versi Rust masa depan. | Aman diabaikan sepenuhnya, tidak memengaruhi fungsi maupun keamanan aplikasi. |

---

### B. Masalah pada `alGaffar_tv` (Android TV / STB)

| Pesan Error / Gejala | Penyebab | Solusi Perbaikan |
| :--- | :--- | :--- |
| `Release build blocked: keystore.properties is missing or incomplete` | File `keystore.properties` atau `keystore.jks` belum ada di folder utama `alGaffar_tv`. | Salin `keystore.jks` dan buat `keystore.properties` (lihat contoh di `keystore.properties.example`) dengan `storeFile`, `storePassword`, `keyAlias`, dan `keyPassword` yang benar. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` saat install / update di STB | Aplikasi lama yang terpasang di STB dulunya adalah versi *Debug* (dari Android Studio), sedangkan APK baru adalah versi *Release* resmi. | 1. Ekspor/Backup pengaturan masjid ke `.zip` dulu.<br>2. Hapus aplikasi debug lama sekali saja: `adb uninstall id.algaffar.jwstv`.<br>3. Instal APK Release resmi. Untuk seterusnya, semua update OTA berikutnya akan berjalan mulus tanpa perlu uninstall lagi. |
| `Verifikasi SHA-256 APK gagal! File dibatalkan demi keamanan.` | Kode `sha256` di `ota-manifest.json` tidak cocok dengan file `alGaffar-tv-jws.apk` yang diunggah ke GitHub Releases (atau salah unggah APK lama). | Jalankan ulang `sha256sum app/build/outputs/apk/release/alGaffar-tv-jws.apk`, pastikan file APK itulah yang diunggah ke GitHub Releases, lalu salin ulang 64 karakter hash-nya ke `ota-manifest.json` dan `git push`. |
| Muncul pesan *"Izin 'Instal aplikasi tidak dikenal' belum aktif"* di layar TV | Pada STB non-Device-Owner, Android 8.0+ meminta izin sekali saja agar Al-Gaffar TV boleh memasang pembaruan dirinya sendiri. | Saat layar pengaturan Android terbuka otomatis, aktifkan saklar **Izinkan dari sumber ini (*Allow from this source*)** untuk **JWS TV Masjid Al-Gaffar**, tekan tombol *Back* di remote, lalu klik **Instal** sekali lagi. |
| `Gagal mengunduh APK (HTTP 404)` saat update OTA di TV | Nama tag atau nama file pada `"apkUrl"` di `ota-manifest.json` salah ketik, atau rilis di GitHub masih berstatus *Draft* (belum diklik *Publish*). | Buka halaman GitHub Releases `algaffartv-ops/releases`, pastikan rilis sudah **Published** (bukan *Draft*), lalu salin ulang link unduhan `alGaffar-tv-jws.apk` ke dalam `"apkUrl"`. |
