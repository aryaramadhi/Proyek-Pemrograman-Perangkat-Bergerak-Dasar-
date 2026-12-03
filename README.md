# TP Laboratory Research Group Android

Aplikasi Android resmi untuk **TP Laboratory Research Group** yang dikembangkan sebagai bagian dari Proyek Pemrograman Perangkat Bergerak Dasar (PPPB).

## Deskripsi Singkat

Aplikasi ini menyediakan akses mobile terhadap informasi penelitian, publikasi dan hibah, berita dan isu terkini, serta prestasi dan pencapaian TP Laboratory Research Group di bidang energi terbarukan dan Building-Integrated Photovoltaics (BIPV), sekaligus fitur pengelolaan konten bagi administrator.

## Teknologi Utama

- Kotlin & Jetpack Compose (Material 3)
- Navigation Compose & ViewModel (`StateFlow`)
- Retrofit, OkHttp, dan Gson untuk komunikasi REST API (Laravel + Sanctum)
- Room Database untuk cache lokal
- DataStore Preferences untuk penyimpanan sesi autentikasi
- Coil 3 untuk pemuatan gambar

## Strategi Branch

- `main`: branch final untuk rilis siap presentasi/evaluasi.
- `develop`: branch utama pengembangan fitur, perbaikan bug, dan pengujian bertahap.
