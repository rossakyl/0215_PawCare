# PawCare
Aplikasi Reservasi dan Rekam Medis Klinik Hewan Berbasis Android (Kotlin Jetpack Compose)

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
