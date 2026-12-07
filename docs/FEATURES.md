# Dokumentasi Fitur Aplikasi TP Laboratory Android

Dokumen ini mencatat seluruh fitur Visitor dan Administrator yang **benar-benar diimplementasikan** pada aplikasi Android TP Laboratory Research Group.

---

## 1. Fitur Visitor (10 Halaman)

Seluruh halaman Visitor dapat diakses tanpa login dan mendukung pemuatan ulang serta cache offline Room.

| No | Halaman | Rute | Fitur yang Diimplementasikan |
| :--- | :--- | :--- | :--- |
| 1 | **Beranda** | `beranda` | TopBar gelap (`#434343`) dengan tombol pintas ikon akun, hero carousel dengan indikator aktif, deskripsi profil TP Laboratory Research Group, ringkasan `Hasil riset`, `Berita terkini`, dan `Prestasi & Pencapaian`, serta tautan `Lihat semua` ke tab masing-masing. |
| 2 | **Katalog Riset** | `riset` | Daftar proyek riset dengan gambar utama, status chip (`Selesai` / `Sedang Berjalan`), judul, ringkasan bersih (tanpa token CMS mentah), filter chip (`Semua`, `Selesai`, `Sedang Berjalan`), dan empty state saat filter tidak memiliki hasil. |
| 3 | **Detail Riset** | `riset/{researchId}` | TopBar terang dengan tombol kembali, gambar utama, status chip, rentang tanggal format Indonesia (`DateFormatters.formatDateRange`), penulis, isi deskripsi, dan galeri gambar pendukung inline pada posisi marker `[[RESEARCH_IMAGES]]`. |
| 4 | **Publikasi** | `publikasi` | Pengelompokan publikasi ilmiah & hibah berdasarkan tahun secara menurun dalam accordion yang dapat dibuka/tutup, menampilkan badge jenis, judul, penulis, jurnal/skema, deskripsi, dan tombol `Buka Tautan` (membuka DOI/URL eksternal lewat browser perangkat). |
| 5 | **Berita** | `kabar/berita` | Tab `Kabar` dengan sub-tab `Berita` dan `Prestasi & Pencapaian`; menampilkan daftar artikel berita beserta gambar utama, ringkasan bersih, dan tombol `Lihat Detail Berita`. |
| 6 | **Detail Berita** | `berita/{newsId}` | TopBar dengan tombol kembali, gambar utama, chip topik utama, tanggal rilis format Indonesia, penulis, isi artikel, dan galeri gambar pendukung inline (`[[NEWS_IMAGES]]`). |
| 7 | **Prestasi & Pencapaian** | `kabar/prestasi` | Sub-tab kedua di bawah `Kabar`; menampilkan kartu prestasi dengan foto utama, badge tahun perolehan, judul, penyelenggara, tingkat, dan ringkasan bersih. |
| 8 | **Detail Prestasi** | `prestasi/{achievementId}` | TopBar dengan tombol kembali, gambar utama, chip tingkat, meta tahun/penulis/penyelenggara, deskripsi lengkap, dan galeri gambar pendukung inline (`[[ACHIEVEMENT_IMAGES]]`). |
| 9 | **Akun Guest** | `akun` (tanpa sesi) | Kartu sambutan `Selamat datang`, keterangan akses akun TP Laboratory, dan tombol utama `Masuk`. Tidak menampilkan menu manajemen Admin. |
| 10 | **Login / Masuk** | `masuk` | Input `Email` dan `Kata sandi` (dengan toggle tampil/sembunyi sandi), tombol `Masuk` dan `Batal`, validasi lokal email/sandi kosong, loading state anti-submit ganda, tampilan error kredensial salah tanpa menghapus email yang sudah diketik, dan pengalihan otomatis kembali ke tab `Akun` (`Profil Admin`) saat sukses. |

---

## 2. Fitur Administrator (13 Halaman)

Seluruh halaman manajemen Admin berada di bawah prefix rute `admin/*` dan diproteksi oleh `AdminRouteGate`.

| No | Halaman | Rute | Fitur yang Diimplementasikan |
| :--- | :--- | :--- | :--- |
| 1 | **Profil Admin** | `akun` (dengan sesi) | Kartu profil admin (email, nama lengkap, chip peran dan status `Akses Aktif`/`Nonaktif`), sinkronisasi otomatis `GET /api/me`, blok `EMAIL`, 4 menu manajemen (`Kelola Riset`, `Kelola Publikasi`, `Kelola Berita`, `Kelola Prestasi & Pencapaian`), serta tombol `Keluar` dengan dialog konfirmasi `Keluar dari Akun Admin?`. |
| 2 | **Kelola Riset** | `admin/riset` | Header manajemen + tombol `+ Tambah Riset`, daftar proyek riset dengan thumbnail, badge status, penulis, rentang tanggal, tombol `Edit`, tombol `Hapus` (dengan dialog konfirmasi `Hapus Proyek Riset?`), serta banner feedback sukses/error. |
| 3 | **Tambah Riset** | `admin/riset/tambah` | Input `Judul Riset` (wajib), `Penulis`, `Tanggal Mulai` (DatePicker, wajib), `Tanggal Selesai (Opsional)` (DatePicker), `Gambar Riset` (wajib, <= 2MB), dropdown `Status` (`Sedang Berjalan` / `Selesai`), `Gambar Pendukung 1 & 2 (Opsional)` berpasangan atomik, tombol `+ Sisipkan Gambar Pendukung` (`[[RESEARCH_IMAGES]]`), `Deskripsi` (wajib), `Simpan`, dan `Batal`. |
| 4 | **Edit Riset** | `admin/riset/edit/{researchId}` | Prefill seluruh field dan preview gambar tersimpan dari Room/API, penggantian gambar utama opsional, penggantian atau penghapusan pasangan gambar pendukung (`remove_supporting_image_1/2`), tombol `Simpan`, `Batal`, dan `Hapus` dengan dialog konfirmasi. |
| 5 | **Kelola Publikasi** | `admin/publikasi` | Header manajemen + tombol `+ Tambah Publikasi`, daftar publikasi dengan badge tahun & jenis, penulis, jurnal/skema, tombol `Edit`, dan tombol `Hapus` dengan dialog konfirmasi `Hapus Publikasi?`. |
| 6 | **Tambah Publikasi** | `admin/publikasi/tambah` | Input `Judul Publikasi` (wajib), dropdown `Jenis` (`Publikasi Jurnal`, `Prosiding Konferensi`, `Hibah Penelitian`, `Buku / Monograf`, `Lainnya`), `Penulis`, `Nama Jurnal / Skema`, `Tahun` (4 digit numerik), `DOI / tautan` (validasi `http(s)://` atau `10.xxxx/...`), `Deskripsi Pencapaian (Opsional)`, `Simpan`, dan `Batal`. |
| 7 | **Edit Publikasi** | `admin/publikasi/edit/{publicationId}` | Prefill data publikasi, pembaruan field via `PUT /api/publikasi-hibah/{id}`, tombol `Simpan`, `Batal`, dan `Hapus` dengan dialog konfirmasi. |
| 8 | **Kelola Berita** | `admin/berita` | Header manajemen + tombol `+ Tambah Berita`, daftar artikel berita dengan thumbnail, badge topik, penulis, tanggal rilis, tombol `Edit`, dan tombol `Hapus` dengan dialog konfirmasi `Hapus Berita?`. |
| 9 | **Tambah Berita Baru** | `admin/berita/tambah` | Input `Judul Berita` (wajib), `Penulis`, `Tanggal` (DatePicker), `Topik Utama (Opsional)`, `Gambar utama` (wajib, <= 2MB), pasangan `Gambar Pendukung 1 & 2 (Opsional)`, tombol `+ Sisipkan Gambar Pendukung` (`[[NEWS_IMAGES]]`), `Isi berita`, `Simpan`, dan `Batal`. |
| 10 | **Edit Berita** | `admin/berita/edit/{newsId}` | Prefill data berita + preview gambar tersimpan, penggantian gambar opsional, tombol `Simpan`, `Batal`, dan `Hapus` dengan dialog konfirmasi. |
| 11 | **Kelola Prestasi & Pencapaian** | `admin/prestasi` | Header manajemen + tombol `+ Tambah Prestasi`, daftar prestasi dengan thumbnail, badge tingkat/tahun, penyelenggara, penulis, tombol `Edit`, dan tombol `Hapus` dengan dialog konfirmasi `Hapus Prestasi?`. |
| 12 | **Tambah Prestasi & Pencapaian** | `admin/prestasi/tambah` | Input `Judul prestasi & pencapaian` (wajib), `Penulis`, `Tahun Diperoleh` (4 digit numerik), `Penyelenggara (Opsional)`, `Tingkat (Opsional)`, `Gambar utama` (wajib, <= 2MB), `Dokumentasi Bukti (Opsional)` (PDF/JPEG/PNG/WEBP <= 5MB), pasangan `Gambar Pendukung 1 & 2 (Opsional)`, tombol `+ Sisipkan Gambar Pendukung` (`[[ACHIEVEMENT_IMAGES]]`), `Isi prestasi & pencapaian`, `Simpan`, dan `Batal`. |
| 13 | **Edit Prestasi & Pencapaian** | `admin/prestasi/edit/{achievementId}` | Prefill data prestasi, preview gambar tersimpan, status dokumen bukti tersimpan, penggantian gambar maupun file PDF bukti secara opsional, tombol `Simpan`, `Batal`, dan `Hapus` dengan dialog konfirmasi. |

---

## 3. Aturan Validasi Upload dan Formulir

- **Pemilih File Aman**: seluruh upload menggunakan `ActivityResultContracts.OpenDocument()` (Android SAF) tanpa izin penyimpanan luas di `AndroidManifest.xml`.
- **Gambar Utama & Pendukung**: format `JPEG`, `PNG`, `WEBP`; ukuran maksimal `2 MB`.
- **Dokumen Bukti Prestasi**: format `PDF`, `JPEG`, `PNG`, `WEBP`; ukuran maksimal `5 MB`.
- **Aturan Pasangan Gambar Pendukung**: gambar pendukung 1 dan 2 divalidasi secara atomik (harus diisi keduanya atau dikosongkan keduanya) sesuai aturan backend Laravel.
- **Umpan Balik Error**: error validasi per kolom dan error respons server (HTTP 422/403/jaringan) ditampilkan langsung pada kolom terkait, banner atas (dengan auto-scroll untuk error server), serta banner ringkasan tepat di atas tombol `Simpan` tanpa menghilangkan input pengguna.
