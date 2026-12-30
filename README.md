# PawCare
Aplikasi Reservasi dan Rekam Medis Klinik Hewan Berbasis Android (Kotlin Jetpack Compose)

## Fitur Utama

Aplikasi mendukung 2 peran pengguna (**Pet Owner** dan **Clinic Admin**) dengan 5 fitur CRUDS utama:

| Fitur / Modul | Peran Pengguna | Operasi | Deskripsi & Kemampuan |
| :--- | :--- | :--- | :--- |
| **Autentikasi** | Pet Owner & Admin | **C, R** | Registrasi akun pemilik hewan, login, pengecekan sesi otomatis (*Splash Screen*), dan logout. |
| **Layanan Klinik** | Pet Owner & Admin | **CRUDS** | Menampilkan katalog dan pencarian layanan klinik (Owner); mengelola data layanan beserta estimasi tarif (Admin). |
| **Hewan Peliharaan** | Pet Owner | **CRUD** | Menambah, melihat daftar/detail, memperbarui, dan menghapus data hewan peliharaan beserta fotonya. |
| **Profil & Pemilik** | Pet Owner & Admin | **R, U** | Melihat dan memperbarui data profil pribadi (Owner); memantau daftar serta detail pemilik hewan (Admin). |
| **Reservasi** | Pet Owner & Admin | **CRUDS** | Mengajukan, melihat, mencari, mengubah, dan membatalkan jadwal kunjungan (Owner); mengelola daftar serta memperbarui status reservasi (Admin). |
| **Rekam Medis** | Pet Owner & Admin | **CRUDS** | Melihat riwayat, pencarian, dan detail rekam medis beserta ekspor **TXT** (Owner/Admin); menambahkan data rekam medis baru (Admin). |


## Progress Mingguan

### Minggu 9: Penentuan Ide, Analisis Awal, dan Setup Project
- Menentukan tema (Kesehatan) dan judul project: PawCare
- Menyusun deskripsi aplikasi, 2 role (Pet Owner dan Clinic Admin), dan 5 fitur CRUDS
- Menentukan entitas data: User, Hewan, Layanan, Reservasi, Rekam Medis
- Memilih teknologi: Kotlin Jetpack Compose, MVVM, Navigation Compose, backend REST API, Database
- Membuat repository dan inisialisasi project Android (`PawCare`) sebagai `First Commit` beserta README awal

### Minggu 10: Perancangan Sistem (Penyusunan SRS)
- Menyusun draft SRS (pendahuluan, deskripsi umum, fitur sistem, kebutuhan nonfungsional)
- Membuat Use Case Diagram, ERD, dan RAT
- Membuat Flow Diagram dan Activity Diagram untuk tiap fitur

### Minggu 11: Pengumpulan SRS Sementara
- Merampungkan dokumen SRS sementara beserta seluruh diagram analisis per fitur
- Melakukan revisi dan pengecekan konsistensi isi dokumen SRS
- Mengumpulkan SRS sementara sebagai acuan implementasi aplikasi

### Minggu 12 (30 November – 6 Desember 2026)
- Menyusun dan menyempurnakan dokumen **Software Requirement Specification (SRS) PawCare v0.1** (5 entitas data, 5 fitur CRUDS penuh, Use Case Diagram, ERD, RAT, Kamus Data, Flow Diagram, Activity Diagram).
- Membuat project database cloud **PostgreSQL di Supabase** beserta 5 tabel relasional (`users`, `hewan`, `layanan`, `reservasi`, dan `rekam_medis`).
- Mengimplementasikan koneksi database (`db.js`) serta *seeder* (`seed.js`) untuk akun default **Clinic Admin** (`admin@pawcare.com`) dengan hashing `bcrypt` dan data awal layanan klinik.
- Mengimplementasikan seluruh endpoint **Backend REST API** (`server.js`) dengan autentikasi **JWT** (*access token* & *refresh token*), otorisasi berbasis *role* (`admin` & `owner`), serta seluruh aturan validasi bisnis sesuai SRS Bab 3 dan Bab 5.
- Melakukan pengujian endpoint dasar dan melakukan *commit* ke repository `0215_API_PawCare`.

### Minggu 13 (7 Desember – 13 Desember 2026)
* Mendaftarkan kelas aplikasi `PawCareApp` pada `AndroidManifest.xml` serta menyimpan konfigurasi lingkungan pengembangan Android Studio (`JDK 25` pada `misc.xml`, `GradleMigrationSettings` pada `gradle.xml`, dan urutan kolom Device Manager pada `deviceManager.xml`).
* Mengimplementasikan sistem desain dan identitas visual **Material Design 3** melalui penambahan palet warna kustom (`Color.kt`), skala tipografi (`Type.kt`), serta dukungan tema adaptif **Light Mode** dan **Dark Mode** (`Theme.kt`).
* Mengimplementasikan modul utilitas inti aplikasi yang mencakup pembungkus *state* antarmuka (`UiState.kt`), validasi input pengguna (`Validators.kt` untuk domain email `@gmail.com`, panjang *password*, dan nomor HP numerik), serta fitur ekspor rekam medis ke berkas teks (`TxtExportHelper.kt`).
* Melakukan *commit* bertahap untuk seluruh konfigurasi dasar, tema antarmuka, dan utilitas inti ke repository `0215_PawCare` (commit `9c1cc71` hingga `a039cda`).

### Minggu 14 (14 Desember – 20 Desember 2026)
* Menambahkan utilitas penyimpanan foto hewan peliharaan ke *internal storage* perangkat (`ImageStorageHelper.kt`).
* Mendefinisikan pembungkus respons generik API dan *state* data (`ApiResponse`, `Resource` pada `ApiResponse.kt`) serta *enum* peran pengguna (`UserRole.kt`) dan status reservasi klinik (`StatusReservasi.kt`) lengkap dengan *helper* `fromString`.
* Mengimplementasikan seluruh **Model Data dan Request/Response API** (`data.model`) untuk 5 entitas utama PawCare:
  * **Pengguna & Autentikasi:** `UserModel.kt`, `UpdateProfilRequest.kt`, `LoginRequest.kt`, `RegisterRequest.kt`, `RefreshRequest.kt`, dan `AuthResponse.kt`.
  * **Hewan Peliharaan & Layanan Klinik:** `HewanModel.kt`, `HewanRequest.kt`, `LayananModel.kt`, dan `LayananRequest.kt`.
  * **Reservasi & Rekam Medis:** `ReservasiModel.kt`, `ReservasiRequest.kt`, `UpdateStatusRequest.kt`, `RekamMedisModel.kt`, dan `RekamMedisRequest.kt`.
* Melakukan *commit* bertahap secara terstruktur untuk lapisan `util` dan seluruh lapisan `data.model` ke repository `0215_PawCare`.
* Mengimplementasikan **Penyimpanan Lokal & Networking** (`data.local` & `data.remote`) untuk mendukung autentikasi JWT dan komunikasi ke REST API:
  * **Manajemen Sesi & Interceptor:** `TokenManager.kt` (DataStore), `AuthInterceptor.kt` (penyisipan *Bearer token*), dan `TokenAuthenticator.kt` (*refresh token* otomatis).
  * **Konfigurasi HTTP Client:** `RetrofitClient.kt` (instance Retrofit dan OkHttpClient).
  * **Definisi Endpoint API:** `AuthApiService.kt`, `PemilikApiService.kt`, `HewanApiService.kt`, `LayananApiService.kt`, `ReservasiApiService.kt`, dan `RekamMedisApiService.kt`.
* Mengimplementasikan **Repository & Dependency Injection** (`data.repository` & `di`) sebagai penghubung antara lapisan data dengan *presentation layer*:
  * **Repository:** `AuthRepository.kt` (login, register, logout), `PemilikRepository.kt` (profil dan daftar pemilik), `HewanRepository.kt` (CRUD data hewan), `LayananRepository.kt` (CRUD layanan klinik), `ReservasiRepository.kt` (jadwal dan status reservasi), serta `RekamMedisRepository.kt` (riwayat medis).
  * **Dependency Injection:** `AppContainer.kt` (*manual dependency injection*).
  * Mengimplementasikan **ViewModel & Factory** (`viewmodel`) untuk manajemen *state* antarmuka dan validasi logika bisnis:
  * **Autentikasi & Pemilik:** `AuthViewModel.kt` (logika autentikasi & validasi), `ProfilViewModel.kt` (pengelolaan profil pemilik), dan `PemilikAdminViewModel.kt` (pencarian & daftar pemilik untuk admin).
  * **Hewan & Layanan:** `HewanViewModel.kt` (*state management* CRUD hewan) dan `LayananViewModel.kt` (*state management* CRUD layanan).
  * **Reservasi & Rekam Medis:** `ReservasiOwnerViewModel.kt` (manajemen reservasi pemilik), `ReservasiAdminViewModel.kt` (validasi status reservasi admin), dan `RekamMedisViewModel.kt` (manajemen rekam medis).
  * **Factory:** `ViewModelFactory.kt` (pendaftaran seluruh *ViewModel*).

### Minggu 15 (21 Desember – 27 Desember 2026)
* Mengimplementasikan **Komponen UI Reusable** (`ui.components`) untuk menjaga konsistensi desain:
  * **Input & Aksi:** `PawCareButton.kt` (tombol kustom), `PawCareTextField.kt` (input teks kustom), dan `SearchBarField.kt` (kolom pencarian).
  * **Status & Feedback:** `StatusBadge.kt` (*badge* status reservasi), `EmptyStateView.kt` (tampilan data kosong), `ErrorStateView.kt` (tampilan *error* dengan tombol coba lagi), dan `ConfirmDeleteDialog.kt` (dialog konfirmasi hapus data).
* Mengimplementasikan **Rute Navigasi & Bottom Bar** (`ui.navigation`):
  * `Screen.kt` (definisi seluruh rute navigasi layar).
  * `OwnerBottomBar.kt` (navigasi bawah peran pemilik) dan `AdminBottomBar.kt` (navigasi bawah peran admin).
* Mengimplementasikan seluruh **Layar Antarmuka** (`ui.screens`):
  * **Autentikasi:** `SplashScreen.kt` (pengecekan sesi login), `LoginScreen.kt` (validasi kredensial), dan `RegisterScreen.kt` (validasi email `@gmail.com` & nomor HP).
  * **Layanan Klinik:** `BerandaOwnerScreen.kt` (katalog & pencarian layanan), `LayananListAdminScreen.kt`, `AddLayananScreen.kt`, dan `EditLayananScreen.kt`.
  * **Hewan Peliharaan:** `HewanListScreen.kt`, `AddHewanScreen.kt`, `HewanDetailScreen.kt`, dan `EditHewanScreen.kt`.
  * **Profil & Pemilik:** `ProfilScreen.kt`, `EditProfilScreen.kt`, `PemilikListScreen.kt` (admin), dan `PemilikDetailScreen.kt` (admin).
  * **Reservasi:** `ReservasiOwnerListScreen.kt`, `CreateReservasiScreen.kt` (validasi tanggal & slot jam), `ReservasiOwnerDetailScreen.kt`, `EditReservasiScreen.kt`, `ReservasiAdminListScreen.kt`, dan `ReservasiAdminDetailScreen.kt` (validasi status reservasi).
  * **Rekam Medis:** `RekamMedisListScreen.kt`, `RekamMedisDetailScreen.kt` (ekspor TXT), `AddRekamMedisScreen.kt`, dan `EditRekamMedisScreen.kt`.
* Menghubungkan **Navigasi Utama & Entry Point Aplikasi**:
  * `PawCareNavHost.kt` (penghubung seluruh alur dan rute navigasi).
  * `PawCareApp.kt` (inisialisasi `AppContainer`) dan `MainActivity.kt` (integrasi `NavHost`).

  ## Minggu 16 (28 Desember 2026 – 30 Desember 2026)

* Memperketat **Validasi Input Form** pada layar autentikasi, profil, dan data hewan:
  * **Autentikasi:** `RegisterScreen.kt` (pembatasan input nama lengkap hanya huruf dan spasi serta kewajiban domain email `@gmail.com`).
  * **Profil & Pemilik:** `EditProfilScreen.kt` (penambahan validasi nama lengkap tanpa angka/simbol, minimal 3 karakter huruf).
  * **Hewan Peliharaan:** `AddHewanScreen.kt` dan `EditHewanScreen.kt` (validasi input nama hewan hanya huruf dan spasi beserta pesan *error* langsung pada *text field*).
* Menyeragamkan **Format Tanggal & Jam (WIB)** serta validasi **Slot Jam Real-Time** pada modul **Reservasi** (`ui.screens.reservasi`):
  * **Utilitas Tanggal & Jam:** Penambahan fungsi *helper* internal `formatTanggalIndo` dan `formatJamSingkat` untuk mengonversi *ISO-8601 UTC string* ke format lokal Indonesia (WIB / UTC+7), serta `normalizeToApiDate` untuk menjaga format `yyyy-MM-dd` saat pengiriman ulang ke API.
  * **Tampilan Reservasi:** `ReservasiOwnerDetailScreen.kt` (penerapan format tanggal/jam rapi dan pembaruan tampilan *Card* putih bersih dengan sudut `20.dp` dan *border* tipis) serta `ReservasiOwnerListScreen.kt` (penerapan format tanggal dan jam yang konsisten).
  * **Validasi Jadwal Real-Time:** `EditReservasiScreen.kt` (penambahan *helper* internal `isSlotPassed` untuk menonaktifkan slot jam yang sudah lewat pada hari ini dan reset jam otomatis saat ganti tanggal) serta `CreateReservasiScreen.kt` (penerapan validasi `isSlotPassed`, format tanggal `formatTanggalIndo`, dan kewajiban memilih slot jam sebelum mengirim reservasi).
