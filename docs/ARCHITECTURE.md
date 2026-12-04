# Arsitektur Aplikasi TP Laboratory Android

Dokumen ini menjelaskan arsitektur aktual aplikasi Android **TP Laboratory Research Group** (`com.example.tplaboratoryandroid`) berdasarkan implementasi kode pada branch `develop`.

---

## 1. Gambaran Umum Layer

Aplikasi mengikuti pola **MVVM (Model-View-ViewModel) + Repository Pattern** dengan **Manual Dependency Injection** (`DefaultAppContainer`) tanpa Hilt atau Koin.

```text
+-------------------------------------------------------------------+
| UI Layer (Jetpack Compose + Material 3 + Navigation Compose)      |
| - Visitor Screens (10) & Admin Screens (13)                       |
| - AppShell, AppTopBar, AppBottomNavigation, AdminRouteGate        |
+---------------------------------+---------------------------------+
                                  | observes StateFlow / dispatches events
+---------------------------------v---------------------------------+
| Presentation Layer (ViewModels)                                   |
| - Coroutines di viewModelScope                                    |
| - Immutable *UiState data classes                                 |
+---------------------------------+---------------------------------+
                                  | calls suspend / observes Flow
+---------------------------------v---------------------------------+
| Domain Layer                                                      |
| - DomainModels (AdminProfile, ResearchProject, PublicationGrant,  |
|   NewsArticle, Achievement, UploadFilePart, *UpsertInput)         |
| - Repository Interfaces (5)                                       |
+---------------------------------+---------------------------------+
                                  | implemented by
+---------------------------------v---------------------------------+
| Data Layer (Repositories + Mappers)                               |
| - Single source of truth: Room Flow untuk daftar & detail         |
| - Mutasi API via safeApiCall -> sync ke Room / DataStore          |
+----------------+---------------------------------+----------------+
                 |                                 |
+----------------v----------------+ +--------------v----------------+
| Remote Data Source              | | Local Data Source             |
| - Retrofit 3 + Gson             | | - Room (tp_laboratory_cache)  |
| - OkHttp 5 + AuthInterceptor    | | - DataStore Preferences       |
| - Coil 3 ImageLoader            | |   (tp_laboratory_auth_prefs)  |
+---------------------------------+ +-------------------------------+
```

---

## 2. Detail Setiap Komponen

### A. UI Layer
- **Entry Point**: `MainActivity` memuat `TPLaboratoryTheme` (Light-only, `dynamicColor = false`) dan `TpLaboratoryApp(appContainer)`.
- **Design System (`core/designsystem/`)**: memusatkan palet warna Hi-Fi (`TpColors`), tipografi (`TpTypography`), bentuk (`TpShapes`), jarak (`TpSpacing`), serta komponen reusable (`AppTopBar`, `AppBottomNavigation`, `AppCard`, `AppChip`, `AppTextField`, `PrimaryButton`, `SecondaryButton`, `LoadingIndicator`, `EmptyState`, `ErrorState`).
- **Chrome Shell (`core/ui/shell/AppShell.kt`)**: mengatur `Scaffold`, warna status bar (gelap untuk TopBar `#FFFFFF`, terang untuk TopBar Beranda `#434343`), dan visibilitas Bottom Navigation.
- **Media & Konten (`core/ui/component/`)**:
  - `TpRemoteImage`: memuat URL gambar melalui Coil 3 dengan normalisasi URL oleh `ImageUrlNormalizer`, indikator loading, fallback error, dan logging `Log.w` khusus `BuildConfig.DEBUG`.
  - `ArticleDetailContent` + `ContentBodyParser`: memisahkan teks sekitar marker CMS (`[[RESEARCH_IMAGES]]`, `[[NEWS_IMAGES]]`, `[[ACHIEVEMENT_IMAGES]]`) pada halaman Detail dan menghapus marker mentah pada ringkasan kartu daftar.

### B. ViewModel Layer
- Dibuat melalui `singleViewModelFactory` (manual DI) dari `AppContainer` pada setiap destinasi `NavHost`.
- Mengekspos state UI tunggal berbasis `StateFlow<*UiState>` yang dikonsumsi menggunakan `collectAsStateWithLifecycle()`.
- Seluruh operasi asinkron dijalankan pada `viewModelScope` (tidak ada `GlobalScope`) sehingga otomatis dibatalkan saat `ViewModel` dibersihkan.
- Form Admin mencegah pengiriman ganda melalui pemeriksaan `if (state.isSubmitting) return` dan menonaktifkan kontrol saat pengiriman berlangsung.

### C. Repository Layer (`data/repository/` & `domain/repository/`)
Terdiri atas 5 kontrak dan implementasi:
1. `AuthRepository` / `AuthRepositoryImpl`
2. `ResearchRepository` / `ResearchRepositoryImpl`
3. `PublicationRepository` / `PublicationRepositoryImpl`
4. `NewsRepository` / `NewsRepositoryImpl`
5. `AchievementRepository` / `AchievementRepositoryImpl`

Seluruh repository mengembalikan `Resource<T>` (`Resource.Success`, `Resource.Error(message, httpCode, fieldErrors)`, `Resource.Loading`) sehingga ViewModel tidak bergantung langsung pada Retrofit `Response` atau exception jaringan.

### D. Remote Data Source (Retrofit, OkHttp, SafeApiCall)
- **Konfigurasi Terpusat (`core/network/NetworkConfig.kt`)**:
  - Membaca `BuildConfig.API_BASE_URL` dan memastikan diakhiri `/`.
  - Pada build non-debug (`!BuildConfig.DEBUG`), menolak URL kosong maupun protokol non-HTTPS.
  - Menetapkan timeout (`connect = 20s`, `read = 30s`, `write = 30s`).
  - Memasang `HttpLoggingInterceptor` **hanya pada `BuildConfig.DEBUG`** dengan `Level.BASIC` serta redaksi header `Authorization` dan `Cookie`.
- **API Services (`data/remote/api/`)**: 5 antarmuka Retrofit (`AuthApiService`, `ResearchApiService`, `PublicationApiService`, `NewsApiService`, `AchievementApiService`). Endpoint terproteksi ditandai `@Headers(AuthHeaderMarker.HEADER_REQUIRED)`. Update multipart menggunakan `@Multipart @POST("{resource}/{id}")` sesuai kontrak `Route::match(['put', 'post'], ...)` pada Laravel.
- **Error Handling (`core/network/SafeApiCall.kt`)**: membungkus panggilan Retrofit, mem-parse payload error Laravel (`ApiErrorResponse` dengan `message` dan map `errors` per field untuk HTTP 422), serta memetakan HTTP 401/403/404/429/5xx, `SocketTimeoutException`, `UnknownHostException`, dan `IOException` menjadi pesan ramah pengguna dalam Bahasa Indonesia.
- **Coil 3 ImageLoader (`TpLaboratoryApplication.kt`)**: mengimplementasikan `SingletonImageLoader.Factory`; pada mode `DEBUG` membatasi `maxRequestsPerHost = 1` dan mengaktifkan `retryOnConnectionFailure(true)` agar server PHP lokal single-thread tidak menjatuhkan koneksi gambar pendukung.

### E. Local Data Source (Room Database & DataStore)
- **Room Database (`data/local/database/TpLaboratoryDatabase.kt`)**:
  - Nama database: `tp_laboratory_cache.db`, versi `1`, `exportSchema = true` (`app/schemas/.../1.json`).
  - Entitas: `ResearchProjectEntity`, `PublicationGrantEntity`, `NewsArticleEntity`, `AchievementEntity`.
  - Setiap DAO menyediakan `observeAll(): Flow<List<*>>`, `observeById(id): Flow<*?>`, `upsert(...)`, `replaceAll(...)` (transaksional), dan `deleteById(id)`.
- **DataStore Preferences (`data/local/preferences/AuthPreferencesDataStore.kt`)**:
  - Nama preference: `tp_laboratory_auth_preferences`.
  - Menyimpan `access_token`, `admin_id`, `admin_email`, `admin_name`, `admin_role`, `admin_access_enabled`, dan `admin_last_login`. Kata sandi tidak pernah disimpan.
  - Mengekspos `sessionFlow: Flow<AdminSession?>` untuk reaktivitas sesi di seluruh aplikasi.

### F. Navigation (`navigation/`)
- **`AppRoutes.kt`**: mendefinisikan 10 rute Visitor dan 12 rute manajemen/form Admin (`admin/*`) serta helper `AppRoutes.isAdminRoute(route)`.
- **`TopLevelDestination.kt`**: 5 tab Bottom Navigation (`Beranda`, `Riset`, `Publikasi`, `Kabar`, `Akun`).
- **`TpLaboratoryNavHost.kt`**:
  - Mengelola top bar & bottom bar secara deklaratif via `resolveScreenChrome(route)`.
  - Memisahkan tab `Akun` secara reaktif menjadi `GuestAccountScreen` (ketika `session == null`) atau `AdminProfileScreen` (ketika `session != null`).
  - Membungkus seluruh 12 destinasi `admin/*` dengan `AdminRouteGate` dan `LaunchedEffect(currentRoute, sessionGate)` berbasis `SessionGateState` (`Loading`, `Guest`, `Authenticated`) agar akses tanpa sesi otomatis dialihkan ke `AppRoutes.ACCOUNT`.

### G. Authentication & Session Management
- **Login (`POST /api/login`)**: menerima token Sanctum dan profil admin -> disimpan ke `AuthPreferencesDataStore`.
- **Injeksi Token (`data/remote/interceptor/AuthInterceptor.kt`)**:
  - Membaca marker header `X-Requires-Auth: true`, menghapus marker sebelum keluar ke jaringan, lalu menyisipkan `Authorization: Bearer <token>` jika token tersedia.
  - Jika endpoint bertanda `X-Requires-Auth: true` mengembalikan **HTTP 401**, interceptor langsung memanggil `authPreferences.clearSession()`, memicu `sessionFlow` menjadi `null` dan `AdminRouteGate` mengalihkan pengguna ke `Akun Guest`.
- **Sinkronisasi Profil (`GET /api/me`)**: `AccountViewModel` otomatis memanggil `fetchCurrentAdmin()` ketika token aktif terdeteksi (termasuk setelah aplikasi dibuka ulang) untuk memperbarui metadata profil dan memvalidasi sesi ke backend.
- **Logout (`POST /api/logout`)**: menghapus token di backend dan membersihkan sesi lokal di DataStore (tetap membersihkan sesi lokal bila gagal jaringan agar pengguna tidak terjebak).

---

## 3. Alur Data End-to-End

### A. Alur Baca Konten (Visitor & Daftar Admin)
1. Composable mengamati `viewModel.uiState`.
2. `ViewModel` menggabungkan (`combine`) `Flow` dari Room DAO dengan status loading/error.
3. Saat layar dibuka (atau pengguna menekan muat ulang), `ViewModel` memanggil `repository.refresh*()`.
4. `RepositoryImpl` memanggil Retrofit `GET` lewat `safeApiCall`.
5. Jika sukses: DTO dipetakan ke Room Entity (`DataMappers`), lalu disimpan melalui `dao.replaceAll(...)`. Room langsung memancarkan data terbaru ke UI (Visitor dan Admin otomatis sinkron).
6. Jika gagal (misalnya offline): data Room lama tidak dihapus; UI tetap menampilkan cache lokal terakhir dan hanya menampilkan `ErrorState` bila cache kosong.

### B. Alur Mutasi Konten + Upload File (Admin CRUD)
1. Pengguna memilih file lewat Android Storage Access Framework (`ActivityResultContracts.OpenDocument`), lalu `UriFileReader` membaca byte melalui `ContentResolver` dan memvalidasi MIME + ukuran via `FileUploadRules`.
2. Saat `Simpan` ditekan, Form `ViewModel` menjalankan validasi lokal (field wajib, tahun, URL/DOI, gambar utama saat tambah, dan aturan berpasangan gambar pendukung).
3. Jika valid, `ViewModel` menyusun `*UpsertInput` dan memanggil `repository.create*()` atau `repository.update*()`.
4. `RepositoryImpl` mengonversi teks dan `UploadFilePart` menjadi `RequestBody` / `MultipartBody.Part` lalu memanggil Retrofit (`AuthInterceptor` menyisipkan Bearer token).
5. Jika server membalas sukses (`200`/`201`): hasil data terbaru dipetakan dan langsung di-`dao.upsert(...)` ke Room, lalu form menandai `isFinished = true` dan kembali ke halaman daftar yang sudah memuat data terbaru.
6. Jika server membalas error (`422`, `403`, jaringan): error dipetakan ke field spesifik dan banner ringkasan di dekat tombol `Simpan` tanpa menghapus input yang sudah diketik; jika `401`, sesi dibersihkan dan pengguna diarahkan ke `Akun Guest`.
