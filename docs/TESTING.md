# Dokumentasi Pengujian TP Laboratory Android

Dokumen ini merangkum hasil pengujian aktual yang dijalankan pada **Phase 5**, **Phase 5.1**, dan **Phase 6** terhadap emulator `Pixel_8` (API 34, `1080x2400`) yang terhubung ke backend Laravel 13 + Sanctum lokal (`http://10.0.2.2:8000/api/`), serta hasil JVM unit test dan verifikasi build Gradle.

---

## 1. Ringkasan Unit Test (16/16 Lulus)

Perintah uji: `.\gradlew.bat clean :app:assembleDebug :app:testDebugUnitTest --console=plain`

| Suite Unit Test | Jumlah Test | Gagal | Error | Cakupan Pengujian |
| :--- | :---: | :---: | :---: | :--- |
| `ImageUrlNormalizerTest` | 3 | 0 | 0 | Normalisasi path relatif `/storage/...`, rewrite `localhost`/`127.0.0.1` ke host emulator, dan handling URL null/kosong |
| `SafeApiCallErrorTest` | 3 | 0 | 0 | Pemetaan HTTP 422 + `fieldErrors`, HTTP 401 & 403, serta `IOException` dan `SocketTimeoutException` |
| `ContentBodyParserTest` | 3 | 0 | 0 | Pemisahan konten sekitar token `[[RESEARCH_IMAGES]]`/`[[NEWS_IMAGES]]`/`[[ACHIEVEMENT_IMAGES]]` dan pembersihan ringkasan |
| `FileUploadRulesTest` | 3 | 0 | 0 | Validasi MIME & batas ukuran gambar (`2 MB`) serta dokumen bukti PDF/gambar (`5 MB`), termasuk penolakan format tidak didukung dan file kosong |
| `AppRoutesAdminGuardTest` | 3 | 0 | 0 | Pembedaan rute Visitor vs rute terproteksi `admin/*` dan pembentukan rute edit berparameter ID |
| `ExampleUnitTest` | 1 | 0 | 0 | Baseline test runner |
| **Total** | **16** | **0** | **0** | **100% lulus** |

---

## 2. Matriks Skenario Pengujian Integrasi & Regression

### A. Regression Testing Visitor (Phase 6, Live di Emulator `Pixel_8`)

| No | Skenario Pengujian | Hasil yang Diharapkan | Hasil Aktual | Status |
| :--- | :--- | :--- | :--- | :---: |
| V-01 | Membuka Beranda | TopBar gelap `#434343`, hero carousel, dan 3 section konten tampil | Seluruh elemen tampil dengan data API, 0 crash | Lulus |
| V-02 | Katalog Riset & filter status | Daftar riset sesuai API; filter `Sedang Berjalan` menampilkan empty state bila 0 hasil | Daftar tampil; filter `Sedang Berjalan` menampilkan empty state; filter `Semua` memulihkan daftar | Lulus |
| V-03 | Detail Riset & tombol kembali | Gambar utama, meta, deskripsi, dan galeri pendukung tampil tanpa marker mentah; kembali ke Katalog Riset | Detail tampil bersih tanpa `[[RESEARCH_IMAGES]]`; tombol kembali menuju Katalog Riset | Lulus |
| V-04 | Publikasi & accordion tahun | Grup tahun (`2024`, `2021`) dapat dibuka/tutup dan menampilkan tombol `Buka Tautan` | Accordion `2024` terbuka menampilkan `Solar Power Station For High-Powered Electronics` | Lulus |
| V-05 | Berita & Detail Berita | Daftar berita tampil; Detail Berita menampilkan isi bersih tanpa marker mentah | Tampil bersih tanpa `[[NEWS_IMAGES]]`; tombol kembali bekerja | Lulus |
| V-06 | Prestasi & Detail Prestasi | Daftar prestasi tampil; Detail Prestasi menampilkan tahun, penyelenggara, dan galeri bersih | Tampil bersih tanpa `[[ACHIEVEMENT_IMAGES]]`; tombol kembali bekerja | Lulus |
| V-07 | Akun Guest | Menampilkan kartu sambutan & tombol `Masuk`, tanpa menu Admin | Tampil `Selamat datang` dan `Masuk`; tidak ada menu `Kelola ...` | Lulus |
| V-08 | Login tidak valid (`wrong@tplab.com`) | Menampilkan pesan error autentikasi dan mempertahankan input email | Error tampil; `wrong@tplab.com` tetap terjaga | Lulus |

### B. Autentikasi, Session Management & Keamanan (Phase 5, 5.1, 6)

| No | Skenario Pengujian | Hasil yang Diharapkan | Hasil Aktual | Status |
| :--- | :--- | :--- | :--- | :---: |
| A-01 | Login valid dengan akun admin lokal | Token tersimpan di DataStore, pindah ke `Profil Admin`, dan memanggil `GET /api/me` | Pindah ke `Profil Admin`, server mencatat `GET /api/me`, profil & chip peran tampil | Lulus |
| A-02 | Pemulihan sesi setelah force-stop | Membuka ulang aplikasi lalu masuk tab `Akun` tetap menampilkan `Profil Admin` | Sesi pulih dari DataStore dan memanggil `GET /api/me` | Lulus |
| A-03 | Logout dengan dialog konfirmasi | Dialog `Keluar dari Akun Admin?` tampil; konfirmasi memanggil `POST /api/logout` dan kembali ke `Akun Guest` | `POST /api/logout` tercatat di server; UI kembali ke `Akun Guest` | Lulus |
| A-04 | HTTP 401 saat token dicabut di backend | Sesi lokal dibersihkan otomatis dan pengguna dialihkan keluar dari rute Admin | Awalnya gagal di Phase 5.1 (terjebak di form); setelah perbaikan `AuthInterceptor`, sesi langsung bersih dan dialihkan ke `Akun Guest` | Lulus (diperbaiki di Phase 5.1) |
| A-05 | HTTP 403 (akses ditolak) | Pesan error 403 dipetakan tanpa crash | Diverifikasi lewat unit test `SafeApiCallErrorTest` (akun seed lokal hanya memiliki peran admin valid sehingga 403 tidak dipicu langsung pada backend lokal) | Lulus (Unit Test) |
| A-06 | Privasi token di Logcat & source code | 0 token `Bearer` tercetak di Logcat; 0 kredensial hardcoded di source code | 0 kemunculan `Bearer ` pada Logcat; 0 kredensial hardcoded pada scan statis `app/src/main` | Lulus |

### C. CRUD Admin & Upload Gambar/PDF (Phase 5, 5.1, 6)

| No | Skenario Pengujian | Hasil yang Diharapkan | Hasil Aktual | Status |
| :--- | :--- | :--- | :--- | :---: |
| C-01 | CRUD Penuh Publikasi (Phase 5) | Validasi kosong, `POST`, `PUT` (prefill & update judul), `DELETE` via dialog konfirmasi, bersih di UI & API | Seluruh siklus lulus; data kembali ke jumlah asli (2) | Lulus |
| C-02 | CRUD Penuh Berita + Upload SAF (Phase 5) | Upload gambar PNG lewat SAF `OpenDocument`, sisipkan `[[NEWS_IMAGES]]`, `POST /api/berita-isu`, buka `Edit Berita`, lalu hapus via tombol `Hapus` di Edit | Gambar tersimpan di `/storage/news/...`, tampil di UI, dan terhapus bersih lewat halaman Edit | Lulus |
| C-03 | CRUD Penuh Riset + 3 Gambar + Ganti Gambar Edit (Phase 5.1) | Upload gambar utama + pasangan `sup1` & `sup2`, verifikasi API, ubah judul/status/gambar utama saat Edit, lalu hapus via konfirmasi | Ketiga URL tersimpan di API; Edit memperbarui status ke `Selesai` & mengganti `image_url`; Delete mengembalikan jumlah ke 2 | Lulus |
| C-04 | CRUD Penuh Prestasi + Gambar + PDF + Pasangan Pendukung (Phase 5.1) | Upload gambar utama, bukti PDF (`document_url`), dan 2 gambar pendukung; Edit judul mempertahankan PDF; hapus via konfirmasi | Keempat file tersimpan di API (`/storage/achievements/...` & `.pdf`); Edit judul sukses; Delete mengembalikan jumlah ke 2 | Lulus |
| C-05 | Penggantian PDF Langsung pada Edit Prestasi (Phase 6) | Memilih PDF pengganti (`p6_proof2.pdf`) saat Edit Prestasi mengubah `document_url` pada backend | `document_url` berubah dari `w43znz...pdf` ke `hp4Qso...pdf` pada `GET /api/prestasi-pencapaian/16`; data uji dihapus bersih | Lulus |

### D. Validasi Upload, HTTP 422, Sinkronisasi Room & Offline (Phase 5.1 & 6)

| No | Skenario Pengujian | Hasil yang Diharapkan | Hasil Aktual | Status |
| :--- | :--- | :--- | :--- | :---: |
| E-01 | Validasi form kosong + visibilitas error di form panjang | Pesan error tampil pada kolom wajib dan langsung terlihat dekat tombol `Simpan` | Setelah perbaikan Phase 5.1, banner ringkasan tampil tepat di atas `Simpan` selain pada masing-masing field | Lulus (diperbaiki di Phase 5.1) |
| E-02 | Penolakan file gambar > 2MB | File `p51_oversize.png` (6.7 MB) ditolak tanpa menghapus input lain | Ditolak dengan `Ukuran file melebihi batas maksimal 2MB.` dan input lain tetap utuh | Lulus |
| E-03 | Penolakan pasangan gambar pendukung tunggal | Memilih hanya gambar pendukung 1 ditolak saat submit | Ditolak dengan `Gambar pendukung 1 dan 2 harus diisi keduanya atau dikosongkan keduanya.` | Lulus |
| E-04 | Penolakan format tidak didukung | Picker SAF membatasi MIME; validator menolak MIME non-didukung | Picker OS memfilter MIME yang diizinkan; `FileUploadRulesTest` memverifikasi penolakan MIME non-valid | Lulus |
| E-05 | Respons HTTP 422 (live Laravel) | Duplikasi `tautan_eksternal` menampilkan error server per field dan mempertahankan input | Banner & error kolom `DOI / tautan` menampilkan `The tautan eksternal has already been taken.`, judul tetap utuh | Lulus |
| E-06 | Sinkronisasi Room Admin -> Visitor (Online) | Item baru dari CRUD Admin langsung tampil di layar Visitor; item terhapus langsung hilang | `Uji Riset Phase51` langsung tampil di `Katalog Riset`; `Uji Prestasi Phase51` langsung tampil di `Prestasi & Pencapaian` | Lulus |
| E-07 | Perilaku Offline (Backend Dimatikan) | Submit gagal tidak menghapus input & mengunci tombol saat loading; layar Visitor & Admin tetap menampilkan cache Room tanpa memunculkan data terhapus | Input tetap utuh saat koneksi terputus; `Katalog Riset`, `Publikasi`, `Kabar`, dan `Kelola Publikasi` tetap tampil dari Room dengan 0 crash | Lulus |

---

## 3. Verifikasi Build Debug & Release (Phase 6)

Perintah yang dijalankan:
`.\gradlew.bat clean :app:assembleDebug :app:testDebugUnitTest :app:assembleRelease --console=plain`

- **Build Status**: `BUILD SUCCESSFUL` (termasuk `:app:lintVitalAnalyzeRelease` dan `:app:lintVitalRelease`).
- **APK Debug**: `app/build/outputs/apk/debug/app-debug.apk` (21,634,963 bytes).
- **APK Release**: `app/build/outputs/apk/release/app-release-unsigned.apk` (14,686,669 bytes).
- **Audit Merged Release Manifest**: hanya izin `android.permission.INTERNET` (+ `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` AndroidX); `networkSecurityConfig = False`, `usesCleartextTraffic = False`, `debuggable = False`.
