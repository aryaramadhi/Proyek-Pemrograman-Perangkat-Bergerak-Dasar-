# Release Notes dan Panduan Demonstrasi

Dokumen ini berisi panduan persiapan demonstrasi menggunakan APK Debug pada emulator lokal serta catatan teknis pekerjaan yang masih diperlukan sebelum distribusi produksi (Release).

---

## 1. Status Kesiapan Saat Ini

- **Status Demonstrasi (Debug / Lokal)**: **Siap digunakan**. Seluruh 10 halaman Visitor, 13 halaman Admin, upload gambar & PDF (Android SAF), autentikasi Sanctum, proteksi rute, dan cache offline Room telah lulus pengujian langsung pada emulator `Pixel_8` bersama backend Laravel 13 lokal.
- **Status Produksi (Release)**: **Menunggu konfigurasi lingkungan produksi** (domain HTTPS backend, keystore penandatanganan rilis, serta evaluasi R8/ProGuard).

---

## 2. Panduan Demonstrasi (APK Debug)

### Membangun APK Debug

Jalankan dari direktori root proyek (`TPLaboratoryAndroid`):

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat :app:assembleDebug --console=plain
```

Lokasi hasil build:
- `app/build/outputs/apk/debug/app-debug.apk`

### Menjalankan Demonstrasi pada Emulator

1. Pastikan layanan MySQL aktif dan jalankan backend Laravel lokal pada port `8000`:
   ```powershell
   php artisan serve --host=0.0.0.0 --port=8000
   ```
2. Jalankan emulator Android (teruji pada `Pixel_8`, API 34).
3. Pasang dan jalankan APK Debug:
   ```powershell
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   adb shell am start -n com.example.tplaboratoryandroid/.MainActivity
   ```
4. Aplikasi terhubung otomatis ke `http://10.0.2.2:8000/api/` melalui `BuildConfig.API_BASE_URL` varian debug.

---

## 3. Catatan Keamanan Konfigurasi Release Saat Ini

Hasil pemeriksaan build `assembleRelease` dan merged manifest (`app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml`):
- Tidak menyertakan `networkSecurityConfig` debug maupun `usesCleartextTraffic`.
- `debuggable` bernilai `false`.
- `HttpLoggingInterceptor` tidak diaktifkan pada build release (`if (BuildConfig.DEBUG)`).
- `Log.w` pada `TpRemoteImage` hanya aktif pada `BuildConfig.DEBUG`.
- `NetworkConfig.resolveBaseUrl()` menolak `API_BASE_URL` kosong atau protokol HTTP non-HTTPS pada build release.
- Permission aplikasi hanya `android.permission.INTERNET` (tanpa izin baca/tulis storage luas).

---

## 4. Pekerjaan yang Masih Diperlukan untuk Distribusi Produksi

Sebelum menerbitkan aplikasi ke pengguna akhir (Google Play / distribusi APK produksi), selesaikan 4 langkah berikut:

### 1. Konfigurasi Production API HTTPS
- Pada `app/build.gradle.kts`, `buildTypes.release` saat ini sengaja menetapkan:
  ```kotlin
  buildConfigField("String", "API_BASE_URL", "\"\"")
  ```
- Ganti dengan URL API produksi resmi berbasis `https://` yang diakhiri `/` (atau injeksikan dari properti build / CI environment di luar Git) setelah domain backend produksi tersedia.

### 2. Konfigurasi Release Signing Keystore
- Saat ini `:app:assembleRelease` menghasilkan `app-release-unsigned.apk` karena belum ada `signingConfig` produksi.
- Buat atau gunakan keystore `.jks` resmi tim/organisasi, simpan file keystore beserta kredensialnya **di luar repository Git** (misalnya melalui `keystore.properties` yang masuk `.gitignore` atau secret CI), lalu tautkan ke `signingConfigs.create("release")` di `app/build.gradle.kts`.

### 3. Evaluasi R8 / ProGuard (`isMinifyEnabled`)
- Saat ini `buildTypes.release` menggunakan `optimization { enable = false }` sesuai template awal proyek.
- Sebelum rilis produksi, evaluasi pengaktifan minifikasi/obfuskasi R8 dan tambahkan aturan keep pada `app/proguard-rules.pro` untuk DTO Gson (`data/remote/dto/*`), Retrofit API interfaces, serta entitas Room, lalu uji ulang seluruh alur JSON serialization/deserialization dan multipart upload pada build release.

### 4. Build & Uji APK / AAB Final
- Setelah poin 1 sampai 3 selesai, bangun artefak bertanda tangan:
  - APK final: `.\gradlew.bat :app:assembleRelease`
  - Android App Bundle (untuk Play Store): `.\gradlew.bat :app:bundleRelease`
- Lakukan smoke test langsung pada perangkat fisik terhadap server API HTTPS produksi sebelum distribusi.
