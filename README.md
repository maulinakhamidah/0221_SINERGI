# SINERGI — Aplikasi Sistem Informasi Manajemen Kegiatan, Pengumuman Resmi, dan Direktori Anggota Organisasi Mahasiswa

Aplikasi mobile Android berbasis **100% Jetpack Compose (Material Design 3)**, **Navigator Compose**, arsitektur **MVVM**, otentikasi **JWT berpasangan (Access Token + Refresh Token)**, **Role-Based Access Control (Admin & Member)**, **REST API (Node.js/Express)**, basis data terpusat **PostgreSQL 16+**, serta **Local File Storage (PDF)** sesuai **SRS SINERGI** dan **Pedoman Project Akhir PAM 2026**.

- **Nama Lengkap:** Maulina Khamidah
- **NIM:** 20240140221
- **Kelas:** C
- **Mata Kuliah:** Pengembangan Aplikasi Mobile (PAM) — Teknologi Informasi UMY

---

## Fitur Utama (Selaras SRS SF-01 s.d. SF-10)

1. **Otentikasi & Otorisasi JWT (`SF-01A`, `SF-01B`)**
   - Register akun baru dengan validasi format email, NIM unik, nomor WhatsApp, divisi, dan kata sandi minimal 8 karakter (hash `bcrypt`).
   - Login menggunakan NIM atau email, penerbitan **Access Token (1 jam)** & **Refresh Token (30 hari)**, penyegaran token otomatis (*Automatic Token Refresh*) melalui `AuthInterceptor`, serta proteksi route `ADMIN` vs `MEMBER` dan Logout.
2. **Manajemen Agenda Kegiatan — CRUDS 1 (`SF-02`)**
   - Create, Read, Update, Delete, dan Search agenda kegiatan lengkap dengan tanggal (`DatePicker`), lokasi, dan status pelaksanaan (`Direncanakan`, `Berlangsung`, `Selesai`, `Dibatalkan`) serta dialog konfirmasi hapus.
3. **Papan Pengumuman Resmi — CRUDS 2 (`SF-03`)**
   - Publikasi, penyuntingan, penghapusan, dan pencarian warta resmi dilengkapi kategori (`Rapat`, `Administrasi`, `Acara`, `Umum`) dan badge prioritas urgensi (`Urgent`, `Penting`, `Info`).
4. **Direktori Anggota & Profil — CRUDS 3 (`SF-04`)**
   - Katalog anggota lengkap dengan NIM, divisi, email, dan nomor WhatsApp aktif, fitur pencarian instan, **Edit Profil Mandiri** (Member & Admin), serta manajemen tambah/hapus anggota oleh Admin.
5. **Manajemen Struktur Divisi — CRUDS 4 (`SF-05`)**
   - Pengelolaan master data divisi kepengurusan (nama divisi, koordinator, kuota anggota, deskripsi tupoksi) dengan fitur CRUDS penuh bagi Admin dan akses baca/cari bagi Member.
6. **Presensi Kehadiran Digital — CRUDS 5 (`SF-06`)**
   - Check-in presensi mandiri anggota (`HADIR`, `SAKIT`, `IZIN`), pembaruan status kehadiran, penghapusan rekaman presensi tidak valid oleh Admin, serta filter per divisi.
7. **Local File Storage PDF Rekap Kegiatan & Notulensi (`SF-07`, `SF-08`)**
   - Ekspor dokumen PDF lokal `SINERGI_Laporan_Kegiatan_[Tanggal].pdf` (ringkasan agenda kegiatan & rekap presensi) ke Scoped Storage perangkat dan pembacaan offline langsung di dalam aplikasi (`LocalFilePreviewDialog` / `PdfRenderer`).
   - Manajemen Notulensi Rapat (CRUDS) oleh Sekretaris dengan pemilih file PDF (*Storage Access Framework*) dan pratinjau dokumen lokal.
8. **Pencatatan & Monitoring Iuran Kas (`SF-09`)**
   - Pencatatan kas per divisi oleh Bendahara dengan format mata uang `formatRupiah`, status `LUNAS` / `BELUM LUNAS`, progres pelunasan, dan kartu transparansi kas pribadi di beranda Member.
9. **Kanal Chat Perizinan Tidak Hadir (`SF-10`)**
   - Pengajuan surat izin rapat/kegiatan (`Izin Kuliah`, `Sakit`, `Tugas Kampus`, `Keluarga`), persetujuan (`Disetujui`) atau penolakan (`Ditolak`) oleh Admin, serta sinkronisasi otomatis status izin ke data presensi divisi.

---

## Arsitektur & Teknologi

- **UI Layer:** 100% Jetpack Compose Material 3 + Navigation Compose (`PetaNavigasi.kt`, tanpa XML layout)
- **State Management:** MVVM (`AuthViewModel`, `DashboardViewModel`, `EntryKegiatanViewModel`, `EditKegiatanViewModel`, `DetailNotulensiViewModel`) + `StateFlow` & `UiState`
- **Network Layer:** Retrofit 2 + OkHttp 3 (`AuthInterceptor`, `DynamicBaseUrlInterceptor`) + Kotlinx Serialization JSON
- **Local File Storage:** `PdfDocument`, `PdfRenderer`, `FileProvider`, & Scoped Storage (`LocalFileStorage.kt`)
- **Backend & Database:** Node.js + Express + Sequelize + **PostgreSQL 16+** (tanpa Room Database)

---

## Struktur Folder Android (`com.example.orgmanager`)

```text
app/src/main/java/com/example/orgmanager/
├── apiservice/       # SinergiApiService.kt, AuthInterceptor.kt
├── modeldata/        # Models.kt, ApiDtos.kt, UiState.kt
├── repositori/       # ContainerApp.kt, SessionManager.kt, LocalFileStorage.kt, SinergiRepository.kt
├── ui/theme/         # Color.kt, Theme.kt, Type.kt
├── uicontroller/     # DestinasiNavigasi.kt, PetaNavigasi.kt
├── view/             # LoginScreen, RegisterScreen, AdminDashboardScreen, MemberHomeScreen,
│                     # EntryKegiatanScreen, EditKegiatanScreen, DetailNotulensiScreen,
│                     # SinergiComponents, FormatUtils
├── viewmodel/        # AuthViewModel, DashboardViewModel, KegiatanFormViewModel, PenyediaViewModel
├── MainActivity.kt
└── SinergiApplication.kt
```

---

## Cara Menjalankan Proyek

1. **Jalankan Backend REST API (`sinergi-backend`)** yang terhubung ke database PostgreSQL `sinergi_db`:
   ```bash
   cd C:\PAM\sinergi-backend
   npm install
   npm start
   ```
2. **Buka Proyek Android (`ProjekAkhirPAM`)** di Android Studio, lakukan Gradle Sync, lalu jalankan di Emulator Android (`http://10.0.2.2:3000/api/v1/`) atau perangkat fisik (atur alamat IP server melalui ikon Pengaturan di layar Login).

---

## Log Progres Mingguan

### Minggu ke-1
- Penentuan tema proyek akhir **SINERGI** dan inisialisasi repositori proyek.

### Minggu ke-2
- **Rabu, 18 November 2026:** Penyusunan dokumen SRS Bab 1 (Pendahuluan, tujuan, ruang lingkup, singkatan, dan referensi IEEE 830-1998).
- **Jumat, 20 November 2026:** Penyusunan dokumen SRS Bab 2 (Deskripsi Umum Sistem, karakteristik peran Admin & Member, serta batasan arsitektur).

### Minggu ke-3
- **Senin, 23 November 2026:** Penyesuaian arsitektur ke PostgreSQL Backend REST API (tanpa Room), penyusunan SRS Bab 3–6, diagram Use Case, Flowchart, dan rancangan tabel database.
- **Rabu, 25 November 2026:** Pembaruan SRS menyesuaikan model aplikasi (Notulensi PDF Sekretaris, Iuran Kas Bendahara, Chat Perizinan, Presensi per Divisi) serta ERD dan RAT basis data PostgreSQL.

### Minggu ke-4 & Minggu ke-5
- **Senin, 7 Desember 2026:** Implementasi awal antarmuka Jetpack Compose (`LoginScreen`, `RegisterScreen`, `MemberHomeScreen`, `AdminDashboardScreen`), tema SINERGI, dan navigasi Compose.

### Minggu ke-6
- **Jumat, 18 Desember 2026:** Pengembangan backend RESTful API Express + Sequelize + PostgreSQL (`sinergi-backend`), otentikasi JWT + bcrypt, seeding data awal, dan integrasi Retrofit di Android.

### Minggu ke-7
- **Minggu, 27 Desember 2026:** Refactor arsitektur MVVM penuh (`AuthViewModel`, `DashboardViewModel`, `KegiatanFormViewModel`), `AuthInterceptor` dengan refresh token, `LocalFileStorage` PDF notulensi, CRUD Kegiatan (`EntryKegiatanScreen`, `EditKegiatanScreen`), dan `DetailNotulensiScreen`.

### Minggu ke-8 (Finalisasi Penyelarasan SRS)
- **Rabu, 30 Desember 2026:** Penyelarasan 100% fitur dengan SRS revisi akhir:
  - Penambahan CRUDS penuh **Struktur Divisi** (`SF-05`) dan **Direktori Anggota + Edit Profil Mandiri** (`SF-04`) di backend & Android.
  - Penyelarasan **Register** (email, nomor telepon WA, validasi password minimal 8 karakter) & **Login** (NIM/email) serta JWT 1 jam / 30 hari (`SF-01`).
  - Penambahan **Status Kegiatan** (`Direncanakan`, `Berlangsung`, `Selesai`, `Dibatalkan`) dan **Ekspor PDF Rekap Kegiatan & Presensi** (`SINERGI_Laporan_Kegiatan_[Tanggal].pdf`) di Scoped Storage (`SF-02`, `SF-07`).
  - Penambahan **Kategori & Prioritas Pengumuman** (`Urgent`, `Penting`, `Info`) beserta filter chip urgensi, filter tab kegiatan (**Mendatang** / **Riwayat Selesai**), EmptyState pencarian, validasi batas 255 karakter izin, tombol **Tolak Perizinan** (`SF-10`), serta tombol **Hapus Presensi** (`SF-06`).
  - Penambahan unit test JUnit (`FormatUtilsTest`, `ModelDataTest`, `ApiDtosTest`), proteksi pemulihan sesi korup (`SessionManager`), verifikasi build APK (`assembleDebug`, 18,97 MB) & unit test tanpa error, serta pembaruan dokumentasi `README.md`.

### Pengujian Unit & Build

```bash
# Menjalankan unit test JUnit
./gradlew testDebugUnitTest

# Build APK Debug
./gradlew assembleDebug
```
