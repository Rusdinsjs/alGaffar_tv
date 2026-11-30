# Panduan Mandiri Rilis Produksi, Update OTA & CDN Media — Al-Gaffar TV

Panduan ini disusun sebagai SOP operasional bagi pengembang/teknisi untuk mem-build APK produksi bertanda tangan resmi, merilis pembaruan **OTA (Over-The-Air)** ke seluruh STB masjid, mengelola **Paket Audio & Gambar 1-Klik**, serta menjalankan **Soak Test 24 Jam** via ADB.

---

## 1. Struktur Repositori & File Penting

| Lokasi | Fungsi |
| :--- | :--- |
| `/home/rus/StudioProjects/alGaffar_tv` | Source code aplikasi Android TV (`Rusdinsjs/alGaffar_tv`) |
| `alGaffar_tv/app/build.gradle.kts` | Pengaturan `versionCode` & `versionName` serta guard signing rilis |
| `alGaffar_tv/keystore.jks` & `keystore.properties` | Kunci tanda tangan produksi (**RAHASIA — jangan pernah commit ke Git, wajib backup di Google Drive/external!**) |
| `alGaffar_tv/app/build/outputs/apk/release/alGaffar-tv-jws.apk` | Hasil build APK Release (R8 minified & signed) |
| `/home/rus/StudioProjects/releases` | Repo publik OTA & CDN Media (`algaffartv-ops/releases`) |
| `releases/ota-manifest.json` | Manifest pengecekan update OTA oleh seluruh STB |
| `releases/audio-packs.json` & `releases/image-packs.json` | Katalog unduh 1-klik Paket Audio & Paket Gambar |

---

## 2. Aturan Versi Rilis (Standar Tunggal)

Setiap kali merilis pembaruan OTA, **wajib menaikkan keduanya** secara konsisten:
- **`versionCode`**: naik `+1` setiap rilis (mis. `4` → `5` → `6`). Android & `OtaUpdateManager` mendeteksi pembaruan dari syarat `manifest.versionCode > currentVersionCode`.
- **`versionName`**: naikkan nomor versi (mis. `2.2.1-stb` → `2.2.2-stb`) dan buat **GitHub Release tag baru** yang sama (`v2.2.2-stb`).

Dengan standar tunggal ini, versi yang tampil di layar TV selalu jelas, bebas dari masalah cache CDN, dan riwayat rollback ke versi sebelumnya selalu tersimpan rapi.

---

## 3. SOP Rilis Update OTA

### Langkah 1 — Naikkan Versi di `app/build.gradle.kts`
Edit `/home/rus/StudioProjects/alGaffar_tv/app/build.gradle.kts`:
```kotlin
versionCode = 5            // naikkan +1 dari versi sebelumnya
versionName = "2.2.2-stb"  // naikkan nomor versi
```

### Langkah 2 — Jalankan Unit Test, Build APK Produksi & Hitung SHA-256
```bash
cd /home/rus/StudioProjects/alGaffar_tv
./gradlew testDebugUnitTest assembleRelease
sha256sum app/build/outputs/apk/release/alGaffar-tv-jws.apk
```
Pastikan muncul `BUILD SUCCESSFUL` dan salin kode **SHA-256 (64 karakter hex)** yang keluar.

### Langkah 3 — Upload APK ke GitHub Releases (`algaffartv-ops/releases`)
> **Penting:** Upload APK ke GitHub Releases **terlebih dahulu** sebelum push `ota-manifest.json`, agar saat STB mengecek update, link APK sudah siap (tidak 404).

1. Buka `https://github.com/algaffartv-ops/releases/releases/new`
2. **Choose a tag**: buat tag baru yang persis sama dengan `versionName`, mis. **`v2.2.2-stb`**.
3. **Release title**: `Al-Gaffar TV v2.2.2-stb`
4. **Attach binaries**: unggah `/home/rus/StudioProjects/alGaffar_tv/app/build/outputs/apk/release/alGaffar-tv-jws.apk` *(nama file wajib tetap `alGaffar-tv-jws.apk`)*.
5. Klik **Publish release**.

### Langkah 4 — Perbarui `ota-manifest.json` & Push
Buka manifest:
```bash
nano /home/rus/StudioProjects/releases/ota-manifest.json
```
Sesuaikan isinya:
```json
{
  "versionCode": 5,
  "versionName": "2.2.2-stb",
  "changelog": "Perbaikan tombol test/toggle manual saklar relay dan tampilan slot audio Default.",
  "apkUrl": "https://github.com/algaffartv-ops/releases/releases/download/v2.2.2-stb/alGaffar-tv-jws.apk",
  "sha256": "TEMPEL_64_KARAKTER_SHA256_DARI_LANGKAH_2",
  "minAndroidSdk": 26
}
```
Simpan (`Ctrl+O` → `Enter` → `Ctrl+X`), lalu commit & push:
```bash
cd /home/rus/StudioProjects/releases
git add ota-manifest.json
git commit -m "OTA v2.2.2-stb (Build 5)"
git push
```

### Langkah 5 — Simpan (Commit & Tag) Source Code
```bash
cd /home/rus/StudioProjects/alGaffar_tv
git add -A
git commit -m "Release v2.2.2-stb (Build 5)"
git tag -a v2.2.2-stb -m "Release v2.2.2-stb"
git push && git push origin v2.2.2-stb
```

### Langkah 6 — Uji Update OTA di STB
Di TV (**Pengaturan → Sistem → Update OTA**) atau di Remote PWA (`http://<IP_STB>:1421/remote`), klik **Cek Pembaruan** → **Unduh & Instal**.

---

## 4. Mengelola Paket Audio & Gambar 1-Klik (`releases/`)

Jika Anda menambah atau mengganti file MP3/JPG/PNG di `/home/rus/StudioProjects/releases/audio/` atau `images/`:
1. Pastikan nama file & ekstensi di folder persis sama dengan URL di `audio-packs.json` / `image-packs.json`.
2. Perbarui `sha256` & `sizeLabel` otomatis dengan skrip cepat berikut:
   ```bash
   cd /home/rus/StudioProjects/releases
   python3 -c '
   import json, os, hashlib
   PREFIX = "https://raw.githubusercontent.com/algaffartv-ops/releases/main/"
   def sha256_file(p):
       h = hashlib.sha256()
       with open(p, "rb") as f:
           for c in iter(lambda: f.read(65536), b""): h.update(c)
       return h.hexdigest()
   for mp, lk in [("audio-packs.json", "tracks"), ("image-packs.json", "assets")]:
       with open(mp) as f: d = json.load(f)
       for p in d["packs"]:
           tot = 0
           for it in p[lk]:
               rel = it["url"].replace(PREFIX, "")
               assert os.path.isfile(rel), f"File hilang: {rel}"
               tot += os.path.getsize(rel)
               it["sha256"] = sha256_file(rel)
           p["sizeLabel"] = f"~{max(1, round(tot/1024/1024))} MB"
       with open(mp, "w") as f:
           json.dump(d, f, indent=2, ensure_ascii=False); f.write("\n")
   print("OK: Semua file & SHA-256 valid!")
   '
   ```
3. Commit & push:
   ```bash
   git add -A && git commit -m "Update CDN audio/image packs" && git push
   ```

---

## 5. Uji Soak Test 24 Jam di STB via ADB

```bash
cd /home/rus/StudioProjects/alGaffar_tv
adb connect <IP_STB>:5555
adb devices

# Monitoring 24 jam tanpa install ulang (interval tiap 5 menit, batas RAM 180 MB):
./tools/stb_soak_test.sh --device <IP_STB>:5555 --hours 24 --interval 300 --max-pss-mb 180

# Atau sekaligus install APK release terbaru lalu monitoring:
./tools/stb_soak_test.sh --device <IP_STB>:5555 --install --hours 24 --interval 300 --max-pss-mb 180
```
Hasil pemantauan tersimpan di `soak_report_<timestamp>.csv` dan `soak_crashes_<timestamp>.log`.

---

## 6. Troubleshooting Umum

| Masalah | Penyebab & Solusi |
| :--- | :--- |
| `Release build blocked: keystore.properties is missing` | Pastikan `keystore.jks` dan `keystore.properties` ada di root `alGaffar_tv`. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` saat install via ADB | Di STB terpasang versi debug lama. Backup pengaturan dulu, jalankan `adb uninstall id.algaffar.jwstv`, lalu install APK produksi. Setelah itu semua update OTA berikutnya bisa langsung menimpa tanpa uninstall. |
| `Verifikasi SHA-256 APK gagal!` saat OTA | Hash di `ota-manifest.json` tidak sama dengan APK yang diunggah ke GitHub Releases. Cek ulang dengan `sha256sum` dan pastikan `ota-manifest.json` sudah di-push. |
| `Permission to algaffartv-ops/releases.git denied` saat push | Pastikan akun GitHub Anda sudah terdaftar sebagai Collaborator (Write/Admin) di `algaffartv-ops/releases`. |
