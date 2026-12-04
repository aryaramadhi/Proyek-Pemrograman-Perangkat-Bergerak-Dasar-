# TP Laboratory Research Group Android Application

Aplikasi Android untuk **TP Laboratory Research Group** (Departemen Teknik Elektro dan Informatika, Sekolah Vokasi UGM) yang dikembangkan menggunakan Kotlin dan Jetpack Compose sebagai bagian dari Proyek Pemrograman Perangkat Bergerak Dasar (PPPB).

- **Application ID / Package**: `com.example.tplaboratoryandroid`
- **Repository**: `https://github.com/aryaramadhi/Proyek-Pemrograman-Perangkat-Bergerak-Dasar-.git`
- **Branch Pengembangan**: `develop` (`main` disiapkan sebagai branch final)

## Dokumentasi Lengkap

- [Arsitektur Aplikasi](docs/ARCHITECTURE.md)
- [Dokumentasi Fitur Visitor dan Admin](docs/FEATURES.md)
- [Dokumentasi Pengujian (Phase 5, 5.1, dan 6)](docs/TESTING.md)
- [Release Notes dan Panduan Demonstrasi](docs/RELEASE_NOTES.md)

---

## 1. Latar Belakang dan Tujuan

TP Laboratory Research Group adalah kelompok riset terapan di bidang energi terbarukan yang berfokus pada teknologi *Building-Integrated Photovoltaics* (BIPV) dan pengembangan panel surya di bawah bimbingan Dr.Eng. Tika Erna Putri.

Aplikasi Android ini menghadirkan versi mobile dari portal web TP Laboratory Research Group dengan dua tujuan utama:
1. Memberikan akses informasi publik kepada pengunjung (Visitor) mengenai proyek riset, publikasi ilmiah dan hibah, berita dan isu terkini, serta prestasi dan pencapaian laboratorium, termasuk dukungan cache offline.
2. Menyediakan pengelolaan konten (CRUD + upload media gambar dan dokumen PDF) secara terautentikasi bagi Administrator yang terhubung langsung ke backend Laravel + Sanctum.

---

## 2. Fitur Visitor (10 Halaman)

1. **Beranda**: hero carousel, profil singkat laboratorium, dan ringkasan `Hasil riset`, `Berita terkini`, serta `Prestasi & Pencapaian` dengan tautan `Lihat semua`.
2. **Katalog Riset**: daftar proyek riset dengan filter status (`Semua`, `Selesai`, `Sedang Berjalan`), status chip, ringkasan bersih, dan navigasi ke detail.
3. **Detail Riset**: gambar utama, status, rentang tanggal, penulis, deskripsi lengkap, serta galeri gambar pendukung inline (`[[RESEARCH_IMAGES]]`).
4. **Publikasi**: pengelompokan publikasi dan hibah berdasarkan tahun dalam format accordion yang dapat dibuka/tutup, lengkap dengan tombol `Buka Tautan` menuju DOI/URL eksternal.
5. **Berita**: daftar artikel berita pada tab `Kabar` dengan perpindahan sub-tab ke `Prestasi & Pencapaian`.
6. **Detail Berita**: gambar utama, topik, tanggal rilis, penulis, isi berita, dan galeri gambar pendukung inline (`[[NEWS_IMAGES]]`).
7. **Prestasi & Pencapaian**: daftar prestasi dengan badge tahun, penyelenggara, tingkat, dan ringkasan.
8. **Detail Prestasi**: gambar utama, tingkat, tahun, penulis, penyelenggara, deskripsi lengkap, dan galeri pendukung inline (`[[ACHIEVEMENT_IMAGES]]`).
9. **Akun Guest**: tampilan sambutan pengunjung dan tombol `Masuk` untuk menuju halaman autentikasi administrator.
10. **Login / Masuk**: formulir login email dan kata sandi dengan validasi sisi klien, pemetaan error server, dan penyimpanan sesi Sanctum.

---

## 3. Fitur Administrator (13 Halaman)

Seluruh rute Admin diproteksi oleh `AdminRouteGate` dan hanya dapat diakses dengan sesi Sanctum yang aktif:

1. **Profil Admin**: sinkronisasi profil aktif via `GET /api/me`, pemulihan sesi otomatis saat aplikasi dibuka ulang, 4 menu manajemen konten, dan tombol `Keluar` dengan dialog konfirmasi.
2. **Kelola Riset**, **Tambah Riset**, dan **Edit Riset**: CRUD penuh dengan DatePicker (`dd/MM/yyyy` -> ISO `yyyy-MM-dd`), dropdown status, upload gambar utama, pasangan 2 gambar pendukung atomik, penyisipan token `[[RESEARCH_IMAGES]]`, dan konfirmasi hapus.
3. **Kelola Publikasi**, **Tambah Publikasi**, dan **Edit Publikasi**: CRUD penuh dengan dropdown jenis, validasi tahun 4 digit, validasi URL/DOI, dan konfirmasi hapus.
4. **Kelola Berita**, **Tambah Berita Baru**, dan **Edit Berita**: CRUD penuh dengan DatePicker, topik utama opsional, upload gambar utama, pasangan 2 gambar pendukung, penyisipan token `[[NEWS_IMAGES]]`, dan konfirmasi hapus.
5. **Kelola Prestasi & Pencapaian**, **Tambah Prestasi & Pencapaian**, dan **Edit Prestasi & Pencapaian**: CRUD penuh dengan tahun 4 digit, penyelenggara, tingkat, upload gambar utama (<= 2MB), upload/penggantian dokumen bukti PDF/gambar (<= 5MB), pasangan gambar pendukung, dan penyisipan token `[[ACHIEVEMENT_IMAGES]]`.

Detail lengkap perilaku masing-masing halaman tersedia pada [docs/FEATURES.md](docs/FEATURES.md).

---

## 4. Teknologi yang Digunakan

Berdasarkan [gradle/libs.versions.toml](gradle/libs.versions.toml) dan [app/build.gradle.kts](app/build.gradle.kts):

| Kategori | Teknologi & Versi |
| :--- | :--- |
| Bahasa & Build | Kotlin `2.2.10`, Android Gradle Plugin `9.4.1`, Gradle `9.6.0`, KSP `2.3.14` |
| SDK Android | `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`, Java `11` target |
| UI & Design System | Jetpack Compose BOM `2026.02.01`, Material 3, Material Icons Extended, Light-only custom `TPLaboratoryTheme` |
| Navigasi & Lifecycle | Navigation Compose `2.10.2`, Lifecycle Runtime/ViewModel Compose `2.11.1` |
| Networking | Retrofit `3.0.0`, Gson Converter `3.0.0`, OkHttp `5.5.1`, OkHttp Logging Interceptor `5.5.1` |
| Penyimpanan Lokal | Room `2.8.5` (`tp_laboratory_cache.db`, schema v1), DataStore Preferences `1.3.0` (`tp_laboratory_auth_preferences`) |
| Pemuatan Gambar | Coil 3 (`coil-compose` & `coil-network-okhttp` `3.4.0`) |
| Dependency Injection | Manual `DefaultAppContainer` pada `TpLaboratoryApplication` (tanpa Hilt/Koin) |
| Backend | Laravel 13 + Sanctum 4 |
| Pengujian | JUnit `4.13.2` (16 JVM unit test), pengujian integrasi live pada emulator `Pixel_8` |

---

## 5. Arsitektur Aplikasi

Aplikasi menerapkan **MVVM + Repository Pattern** dengan pemisahan layer `UI (Compose)` -> `ViewModel (StateFlow)` -> `Domain (Model & Repository Interface)` -> `Data (RepositoryImpl, Retrofit API, Room DAO, DataStore)`.

Penjelasan rinci tiap layer dan alur data tersedia di [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## 6. Struktur Package

Root package: `com.example.tplaboratoryandroid`

```text
com.example.tplaboratoryandroid
├── MainActivity.kt
├── TpLaboratoryApplication.kt
├── core
│   ├── common            # Wrapper Resource<T> (Success, Error, Loading)
│   ├── designsystem
│   │   ├── component     # AppTopBar, AppBottomNavigation, AppCard, AppChip, AppTextField, Primary/SecondaryButton, Loading/Empty/ErrorState
│   │   └── theme         # TpColors, TpTypography, TpShapes, TpSpacing, TPLaboratoryTheme
│   ├── di                # AppContainer dan DefaultAppContainer
│   ├── network           # NetworkConfig, SafeApiCall, ImageUrlNormalizer
│   ├── ui
│   │   ├── component     # TpRemoteImage, ArticleDetailContent
│   │   └── shell         # AppShell
│   └── util              # ContentBodyParser, DateFormatters, UriFileReader & FileUploadRules
├── data
│   ├── local
│   │   ├── database      # TpLaboratoryDatabase, dao/*, entity/*
│   │   └── preferences   # AuthPreferencesDataStore
│   ├── mapper            # DataMappers (DTO <-> Entity <-> Domain)
│   ├── remote
│   │   ├── api           # AuthApiService, ResearchApiService, PublicationApiService, NewsApiService, AchievementApiService
│   │   ├── dto           # DTO request/response sesuai kontrak Laravel
│   │   └── interceptor   # AuthInterceptor (X-Requires-Auth & auto-clear 401)
│   └── repository        # Implementasi 5 Repository
├── domain
│   ├── model             # DomainModels & input Upsert
│   └── repository        # Interface 5 Repository
├── feature
│   ├── home              # Beranda
│   ├── research          # Katalog Riset & Detail Riset
│   ├── publication       # Publikasi (accordion tahun)
│   ├── news              # Berita & Detail Berita
│   ├── achievement       # Prestasi & Detail Prestasi
│   ├── account           # Akun Guest, Login, AccountViewModel
│   └── admin
│       ├── component     # AdminFormComponents, AdminListComponents
│       ├── profile       # Profil Admin
│       ├── research      # Kelola/Tambah/Edit Riset
│       ├── publication   # Kelola/Tambah/Edit Publikasi
│       ├── news          # Kelola/Tambah/Edit Berita
│       └── achievement   # Kelola/Tambah/Edit Prestasi
└── navigation            # AppRoutes, TopLevelDestination, TpLaboratoryNavHost
```

---

## 7. Integrasi API Laravel

Base URL debug dikonfigurasi terpusat lewat `BuildConfig.API_BASE_URL` di [app/build.gradle.kts](app/build.gradle.kts):
- **Debug (emulator)**: `http://10.0.2.2:8000/api/`
- **Release**: `""` (wajib diisi URL `https://` produksi sebelum distribusi; `NetworkConfig.resolveBaseUrl()` menolak URL kosong atau HTTP non-HTTPS pada build release).

Ringkasan endpoint yang dikonsumsi:
- **Autentikasi**: `POST login`, `GET me` (auth), `POST logout` (auth).
- **Riset**: `GET proyek-riset`, `GET proyek-riset/{id}`, `POST proyek-riset` (multipart, auth), `POST proyek-riset/{id}` (multipart update, auth), `DELETE proyek-riset/{id}` (auth).
- **Publikasi**: `GET publikasi-hibah`, `GET publikasi-hibah/{id}`, `POST publikasi-hibah` (auth), `PUT publikasi-hibah/{id}` (auth), `DELETE publikasi-hibah/{id}` (auth).
- **Berita**: `GET berita-isu`, `GET berita-isu/{id}`, `POST berita-isu` (multipart, auth), `POST berita-isu/{id}` (multipart update, auth), `DELETE berita-isu/{id}` (auth).
- **Prestasi**: `GET prestasi-pencapaian`, `GET prestasi-pencapaian/{id}`, `POST prestasi-pencapaian` (multipart + PDF `document`, auth), `POST prestasi-pencapaian/{id}` (multipart update, auth), `DELETE prestasi-pencapaian/{id}` (auth).

---

## 8. Penyimpanan Lokal dan Mekanisme Offline

- **Room Database (`tp_laboratory_cache.db`, versi 1)**: menyimpan 4 tabel cache (`research_projects`, `publication_grants`, `news_articles`, `achievements`) dengan ekspor schema di `app/schemas/.../1.json`.
  - Daftar & detail Visitor maupun daftar Admin mengamati `Flow` dari Room DAO sebagai *single source of truth*.
  - Saat `refresh*()` berhasil, data Room diperbarui via `dao.replaceAll(...)`.
  - Saat Create/Update Admin berhasil, hasil server langsung masuk Room via `dao.upsert(...)`; saat Delete berhasil, dihapus via `dao.deleteById(...)`.
  - Saat backend tidak dapat dijangkau (offline), cache Room terakhir tetap ditampilkan tanpa menimpa atau menghapus data yang sudah tersimpan.
- **DataStore Preferences (`tp_laboratory_auth_preferences`)**: menyimpan Bearer token Sanctum dan metadata profil admin (tanpa menyimpan kata sandi). Token dibersihkan saat Logout maupun saat endpoint terautentikasi menerima HTTP 401.
- **Coil 3 Disk/Memory Cache**: gambar yang sudah dimuat tetap tersedia dari cache saat perangkat offline.

---

## 9. Persyaratan Perangkat dan Software

- **Android Studio** dengan Bundled JBR (OpenJDK 25 / minimal JDK 17+ untuk Gradle 9.6.0)
- **Android SDK** API 37 (`compileSdk = 37`, `targetSdk = 37`) dan emulator Android API 24+ (teruji pada `Pixel_8` API 34)
- **Backend Laravel lokal**: PHP + Composer + MySQL (misalnya melalui Laragon) menjalankan proyek backend Website TP Laboratory Research Group pada port `8000`

---

## 10. Langkah Konfigurasi dan Menjalankan Aplikasi

### A. Menjalankan Backend Laravel Lokal

1. Pastikan layanan MySQL aktif dan database backend TP Laboratory sudah dimigrasi serta di-seed (termasuk akun admin dari `AdminSeeder`).
2. Jalankan server Laravel pada alamat yang dapat dijangkau emulator (`0.0.0.0:8000`):
   ```powershell
   php artisan serve --host=0.0.0.0 --port=8000
   ```
3. Verifikasi API merespons HTTP `200`:
   ```powershell
   curl.exe -s -o NUL -w "%{http_code}\n" http://127.0.0.1:8000/api/proyek-riset
   ```
4. Pada emulator Android, `10.0.2.2:8000` otomatis memetakan ke `127.0.0.1:8000` milik mesin host, sehingga `BuildConfig.API_BASE_URL` (`http://10.0.2.2:8000/api/`) langsung terhubung. Konfigurasi cleartext hanya aktif di `app/src/debug/AndroidManifest.xml` dan `app/src/debug/res/xml/network_security_config.xml`.

### B. Menjalankan Aplikasi Android

1. Buka folder `TPLaboratoryAndroid` di Android Studio, atau gunakan terminal PowerShell dengan `JAVA_HOME` mengarah ke JBR Android Studio:
   ```powershell
   $env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
   $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
   ```
2. Jalankan emulator `Pixel_8` lalu klik **Run** di Android Studio, atau pasang APK Debug lewat `adb`:
   ```powershell
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   adb shell am start -n com.example.tplaboratoryandroid/.MainActivity
   ```

---

## 11. Menjalankan Unit Test

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat :app:testDebugUnitTest --console=plain
```

Laporan hasil test tersimpan di `app/build/reports/tests/testDebugUnitTest/index.html`.

---

## 12. Membangun APK Debug

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat :app:assembleDebug --console=plain
```

Lokasi hasil build APK Debug:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 13. Catatan Konfigurasi Release

Build `assembleRelease` telah terverifikasi menghasilkan `app/build/outputs/apk/release/app-release-unsigned.apk` dan lolos `lintVitalRelease` tanpa izin storage luas maupun konfigurasi cleartext. Sebelum distribusi produksi, masih diperlukan:
1. Konfigurasi `API_BASE_URL` produksi berbasis `https://` di `app/build.gradle.kts`.
2. Konfigurasi `signingConfig` menggunakan keystore rilis resmi (disimpan di luar Git).
3. Evaluasi `isMinifyEnabled = true` (R8/ProGuard rules untuk Retrofit/Gson/Room) dan build APK/AAB final bertanda tangan.

Detail checklist rilis tersedia di [docs/RELEASE_NOTES.md](docs/RELEASE_NOTES.md).
