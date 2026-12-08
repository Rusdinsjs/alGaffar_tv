---
trigger: always_on
description: Aturan wajib sinkronisasi perubahan dari jws-algaffar ke alGaffar_tv (feature-parity lintas aplikasi)
---

# Aturan Sinkronisasi Perubahan Lintas Aplikasi (`jws-algaffar` & `alGaffar_tv`)

Proyek JWS Masjid Al-Gaffar terdiri dari dua repositori/aplikasi yang berjalan berdampingan:
1. **`jws-algaffar`** (`d:\Ngoding\jws-algaffar`) — Aplikasi Desktop Windows/Linux/macOS (Tauri v2 + Rust + React 19 / TypeScript).
2. **`alGaffar_tv`** (`d:\Ngoding\alGaffar_tv`) — Aplikasi Native Android TV (Kotlin 2.0 + Jetpack Compose, `id.algaffar.jwstv`).

## Ketentuan Wajib
1. **Sinkronisasi Otomatis (`jws-algaffar` -> `alGaffar_tv`)**:
   Setiap perubahan fitur, logika domain/bisnis (state machine, waktu sholat, Hijriah, audio, jadwal, saklar/relay, remote control port `1421`), skema pengaturan (`AppStateSettings`), tampilan UI/UX, tema, maupun perbaikan bug yang dilakukan pada **`jws-algaffar` WAJIB diberlakukan dan diimplementasikan juga secara setara (*feature-parity*) pada `alGaffar_tv`**.
2. **Pengecualian Eksplisit**:
   Sinkronisasi ke kedua aplikasi **hanya boleh dilewati jika pengguna memberikan perintah eksplisit** untuk mengkhususkan perubahan pada salah satu aplikasi saja (contoh: *"khusus di jws-algaffar"*, *"hanya untuk desktop/Tauri"*, atau *"khusus di alGaffar_tv saja"*). Jika pengguna tidak menyebutkan pembatasan aplikasi, anggap perubahan berlaku untuk keduanya.

## Pedoman Pelaksanaan untuk Agent
- **Perencanaan & Eksekusi Ganda**: Saat mengerjakan tugas perubahan di `jws-algaffar` (tanpa pengecualian), selalu petakan file terkait di kedua workspace, terapkan perubahan di `jws-algaffar` (React/TS/Rust), lalu terapkan padanan native-nya di `alGaffar_tv` (Kotlin/Jetpack Compose) dalam rangkaian tugas yang sama.
- **Kompatibilitas Skema & Protokol**: Pastikan struktur JSON pengaturan (`AppStateSettings`), format backup `.zip`, dan endpoint HTTP/WebSocket Remote Server (port `1421`) tetap kompatibel di antara kedua aplikasi.
- **Standar Platform Masing-Masing**:
  - Di `jws-algaffar`, ikuti arsitektur React 19 + Tauri v2 yang berlaku.
  - Di `alGaffar_tv`, terapkan secara idiomatik menggunakan Jetpack Compose pada `Responsive1080pCanvas`, tetap pertahankan dukungan navigasi Hybrid (**Remote TV D-Pad** + **Touchscreen**), serta pastikan build/unit test tetap lulus.
