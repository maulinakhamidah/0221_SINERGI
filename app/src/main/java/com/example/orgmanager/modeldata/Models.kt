package com.example.orgmanager.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class Divisi(
    val id: String,
    val namaDivisi: String,
    val deskripsi: String = "",
    val koordinator: String = "Koordinator Divisi",
    val kuota: Int = 20
)

@Serializable
data class User(
    val id: String,
    val name: String,
    val nim: String,
    val password: String = "",
    val role: String, // "ADMIN" atau "MEMBER"
    val divisionName: String,
    val email: String = "",
    val noTelepon: String = "-"
)

@Serializable
data class Event(
    val id: String,
    val title: String,
    val date: String,
    val location: String,
    val status: String = "Direncanakan"
)

@Serializable
data class Announcement(
    val id: String,
    val title: String,
    val content: String,
    val date: String,
    val kategori: String = "Umum",
    val prioritas: String = "Info"
)

/**
 * Model Data Notulensi Rapat yang dikelola oleh SEKRETARIS tiap divisi
 */
@Serializable
data class NotulensiRapat(
    val id: String,
    val judulRapat: String,
    val divisionName: String,
    val tanggal: String,
    val isiNotulensi: String,
    val namaSekretaris: String = "Sekretaris Organisasi",
    val namaFileLampiran: String = "Notulensi_Rapat.pdf",
    val fileUri: String? = null
)

/**
 * Model Data Iuran Kas Organisasi yang dicatat oleh BENDAHARA tiap divisi
 */
@Serializable
data class IuranKas(
    val id: String,
    val namaAnggota: String,
    val nim: String,
    val divisionName: String,
    val jumlahIuran: Long,
    val bulan: String,
    val tanggalBayar: String,
    val status: String, // "LUNAS" atau "BELUM LUNAS"
    val dicatatOleh: String = "Bendahara Organisasi"
)

/**
 * Model Data Pesan Chat Perizinan Tidak Hadir (Lengkap dengan Tanggal & Jam)
 */
@Serializable
data class PerizinanChat(
    val id: String,
    val senderName: String,
    val senderNim: String,
    val divisionName: String,
    val tanggal: String,          // e.g. "23 Nov 2026"
    val jam: String,              // e.g. "16:00 WIB"
    val agenda: String,           // e.g. "Rapat Pleno & Koordinasi"
    val alasan: String,           // e.g. "Ada jadwal praktikum pengganti di Lab 2"
    val tipeIzin: String,         // "Izin Kuliah", "Sakit", "Tugas Kampus", "Keluarga"
    val status: String = "Disetujui", // "Disetujui", "Menunggu", "Ditolak"
    val waktuKirim: String = "15:30 WIB"
)

/**
 * Model Data Presensi / Absensi Kehadiran Tiap Divisi
 */
@Serializable
data class AbsensiDivisi(
    val id: String,
    val namaAnggota: String,
    val nim: String,
    val divisionName: String,
    val tanggal: String,          // e.g. "23 Nov 2026"
    val jamPresensi: String,      // e.g. "16:05 WIB" atau "-"
    val agendaKegiatan: String,   // e.g. "Rapat Rutin Organisasi"
    val statusKehadiran: String   // "HADIR", "IZIN", "SAKIT", "ALPHA"
)

object OrgDataRepository {
    val divisions = mutableListOf(
        Divisi("1", "Ketua & BPH", "Badan Pengurus Harian inti organisasi", "Maulina Khamidah", 10),
        Divisi("2", "Divisi Kominfo", "Komunikasi, informasi, media sosial, dan dokumentasi", "Ahmad Arsyad", 25),
        Divisi("3", "Divisi PSDM", "Pengembangan sumber daya mahasiswa dan kaderisasi", "Rania Dewi Wicaksono", 25),
        Divisi("4", "Divisi Hubungan Masyarakat", "Relasi eksternal, sponsorship, dan kemitraan kampus", "Budi Santoso", 25),
        Divisi("5", "Divisi Dana Usaha", "Penggalangan dana mandiri dan kewirausahaan", "Kevin Sanjaya", 20),
        Divisi("6", "Divisi Minat & Bakat", "Pengembangan kreativitas, seni, dan olahraga anggota", "Bagas Firmansyah", 20)
    )

    // Daftar awal pengguna sebelum sinkronisasi dengan backend (autentikasi selalu lewat API)
    val users = mutableListOf(
        User(
            id = "1",
            name = "Maulina Khamidah",
            nim = "20240140221",
            role = "ADMIN",
            divisionName = "Ketua & BPH"
        ),
        User(
            id = "2",
            name = "Ahmad Arsyad",
            nim = "20240140101",
            role = "MEMBER",
            divisionName = "Divisi Kominfo"
        ),
        User(
            id = "3",
            name = "Rania Dewi Wicaksono",
            nim = "20240140150",
            role = "MEMBER",
            divisionName = "Divisi PSDM"
        ),
        User(
            id = "4",
            name = "Budi Santoso",
            nim = "20240140188",
            role = "MEMBER",
            divisionName = "Divisi Hubungan Masyarakat"
        )
    )

    val events = mutableListOf(
        Event("1", "Rapat Kerja Tahunan Organisasi", "15 November 2026", "Auditorium Gedung D"),
        Event("2", "Workshop Mobile Programming (Jetpack Compose)", "22 November 2026", "Lab Komputer 3"),
        Event("3", "Malam Keakraban (Makrab) Anggota Baru", "05 Desember 2026", "Kaliurang Camping Ground")
    )

    val announcements = mutableListOf(
        Announcement(
            "1",
            "Pendaftaran Panitia Seminar Nasional 2026",
            "Dibutuhkan panitia untuk divisi Acara, Humas, dan Perlengkapan. Pendaftaran dibuka hingga 15 November.",
            "06 Nov 2026"
        ),
        Announcement(
            "2",
            "Pembayaran Iuran Kas Bulanan",
            "Batas waktu pembayaran kas wajib anggota bulan November adalah tanggal 20. Harap disetorkan ke bendahara divisi.",
            "04 Nov 2026"
        ),
        Announcement(
            "3",
            "Briefing Persiapan Bakti Sosial",
            "Briefing umum persiapan baksos akan dilaksanakan pada hari Jumat pukul 16.00 WIB via Google Meet.",
            "02 Nov 2026"
        )
    )

    // Data Notulensi Rapat Hasil Kerja SEKRETARIS
    val notulensiList = mutableListOf(
        NotulensiRapat(
            id = "1",
            judulRapat = "Rapat Pleno Program Kerja Semester Genap",
            divisionName = "Ketua & BPH",
            tanggal = "20 Nov 2026",
            isiNotulensi = "Penyelarasan target kepengurusan, penetapan tanggal pelaksanaan seminar nasional, dan pengesahan SOP pelaporan pertanggungjawaban divisi.",
            namaSekretaris = "Sekretaris Umum",
            namaFileLampiran = "Notulensi_Pleno_BPH_Nov.pdf"
        ),
        NotulensiRapat(
            id = "2",
            judulRapat = "Rapat Koordinasi Media Publikasi & Branding",
            divisionName = "Divisi Kominfo",
            tanggal = "18 Nov 2026",
            isiNotulensi = "Penyusunan jadwal konten media sosial, pembuatan template feed Instagram organisasi, dan pembagian tugas dokumentasi kegiatan.",
            namaSekretaris = "Sekretaris Divisi Kominfo",
            namaFileLampiran = "Notulensi_Kominfo_Media.pdf"
        ),
        NotulensiRapat(
            id = "3",
            judulRapat = "Rapat Perancangan Pelatihan Leadership Mahasiswa",
            divisionName = "Divisi PSDM",
            tanggal = "16 Nov 2026",
            isiNotulensi = "Penyusunan modul pelatihan kepemimpinan, konfirmasi kehadiran pemateri, dan teknis presensi kehadiran peserta.",
            namaSekretaris = "Sekretaris Divisi PSDM",
            namaFileLampiran = "Notulensi_PSDM_Leadership.pdf"
        ),
        NotulensiRapat(
            id = "4",
            judulRapat = "Rapat Kemitraan Eksternal & Sponsorship",
            divisionName = "Divisi Hubungan Masyarakat",
            tanggal = "14 Nov 2026",
            isiNotulensi = "Pemetaan calon sponsor kegiatan, penyebaran proposal ke instansi mitra, dan alur komunikasi perizinan tempat kampus.",
            namaSekretaris = "Sekretaris Divisi Humas",
            namaFileLampiran = "Notulensi_Humas_Kemitraan.pdf"
        ),
        NotulensiRapat(
            id = "5",
            judulRapat = "Rapat Strategi Bazaar & Penggalangan Dana Usaha",
            divisionName = "Divisi Dana Usaha",
            tanggal = "12 Nov 2026",
            isiNotulensi = "Penentuan produk merchandise himpunan, pembagian jadwal piket stand bazar kampus, dan target pemasukan dana usaha.",
            namaSekretaris = "Sekretaris Divisi Dana Usaha",
            namaFileLampiran = "Notulensi_Danus_Bazaar.pdf"
        ),
        NotulensiRapat(
            id = "6",
            judulRapat = "Rapat Persiapan Pekan Olahraga & Seni Mahasiswa",
            divisionName = "Divisi Minat & Bakat",
            tanggal = "10 Nov 2026",
            isiNotulensi = "Pendataan cabang lomba futsal, badminton, dan akustik, penyewaan lapangan, serta penjadwalan latihan rutin anggota.",
            namaSekretaris = "Sekretaris Divisi Minat & Bakat",
            namaFileLampiran = "Notulensi_Miba_Porseni.pdf"
        )
    )

    // Data Pembayaran Iuran Kas yang Dikelola oleh BENDAHARA (Dikelompokkan Rapi Per Divisi)
    val iuranKasList = mutableListOf(
        // KELOMPOK: KETUA & BPH
        IuranKas(
            id = "1",
            namaAnggota = "Maulina Khamidah",
            nim = "20240140221",
            divisionName = "Ketua & BPH",
            jumlahIuran = 25000,
            bulan = "November 2026",
            tanggalBayar = "10 Nov 2026",
            status = "LUNAS",
            dicatatOleh = "Bendahara Umum"
        ),
        IuranKas(
            id = "2",
            namaAnggota = "Siti Nurhaliza",
            nim = "20240140225",
            divisionName = "Ketua & BPH",
            jumlahIuran = 25000,
            bulan = "November 2026",
            tanggalBayar = "11 Nov 2026",
            status = "LUNAS",
            dicatatOleh = "Bendahara Umum"
        ),

        // KELOMPOK: DIVISI KOMINFO
        IuranKas(
            id = "3",
            namaAnggota = "Ahmad Arsyad",
            nim = "20240140101",
            divisionName = "Divisi Kominfo",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "12 Nov 2026",
            status = "LUNAS",
            dicatatOleh = "Bendahara Kominfo"
        ),
        IuranKas(
            id = "4",
            namaAnggota = "Fikri Ramadhan",
            nim = "20240140105",
            divisionName = "Divisi Kominfo",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "14 Nov 2026",
            status = "LUNAS",
            dicatatOleh = "Bendahara Kominfo"
        ),
        IuranKas(
            id = "5",
            namaAnggota = "Dimas Prasetyo",
            nim = "20240140109",
            divisionName = "Divisi Kominfo",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "-",
            status = "BELUM LUNAS",
            dicatatOleh = "Bendahara Kominfo"
        ),

        // KELOMPOK: DIVISI PSDM
        IuranKas(
            id = "6",
            namaAnggota = "Rania Dewi Wicaksono",
            nim = "20240140150",
            divisionName = "Divisi PSDM",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "15 Nov 2026",
            status = "LUNAS",
            dicatatOleh = "Bendahara PSDM"
        ),
        IuranKas(
            id = "7",
            namaAnggota = "Farhan Maulana",
            nim = "20240140156",
            divisionName = "Divisi PSDM",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "17 Nov 2026",
            status = "LUNAS",
            dicatatOleh = "Bendahara PSDM"
        ),
        IuranKas(
            id = "8",
            namaAnggota = "Nadia Safitri",
            nim = "20240140160",
            divisionName = "Divisi PSDM",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "-",
            status = "BELUM LUNAS",
            dicatatOleh = "Bendahara PSDM"
        ),

        // KELOMPOK: DIVISI HUBUNGAN MASYARAKAT
        IuranKas(
            id = "9",
            namaAnggota = "Cindy Claudia",
            nim = "20240140192",
            divisionName = "Divisi Hubungan Masyarakat",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "16 Nov 2026",
            status = "LUNAS",
            dicatatOleh = "Bendahara Humas"
        ),
        IuranKas(
            id = "10",
            namaAnggota = "Ilham Pratama",
            nim = "20240140195",
            divisionName = "Divisi Hubungan Masyarakat",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "18 Nov 2026",
            status = "LUNAS",
            dicatatOleh = "Bendahara Humas"
        ),
        IuranKas(
            id = "11",
            namaAnggota = "Budi Santoso",
            nim = "20240140188",
            divisionName = "Divisi Hubungan Masyarakat",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "-",
            status = "BELUM LUNAS",
            dicatatOleh = "Bendahara Humas"
        ),

        // KELOMPOK: DIVISI DANA USAHA
        IuranKas(
            id = "12",
            namaAnggota = "Kevin Sanjaya",
            nim = "20240140202",
            divisionName = "Divisi Dana Usaha",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "13 Nov 2026",
            status = "LUNAS",
            dicatatOleh = "Bendahara Danus"
        ),
        IuranKas(
            id = "13",
            namaAnggota = "Zahra Amelia",
            nim = "20240140205",
            divisionName = "Divisi Dana Usaha",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "-",
            status = "BELUM LUNAS",
            dicatatOleh = "Bendahara Danus"
        ),

        // KELOMPOK: DIVISI MINAT & BAKAT
        IuranKas(
            id = "14",
            namaAnggota = "Bagas Firmansyah",
            nim = "20240140212",
            divisionName = "Divisi Minat & Bakat",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "14 Nov 2026",
            status = "LUNAS",
            dicatatOleh = "Bendahara Miba"
        ),
        IuranKas(
            id = "15",
            namaAnggota = "Dinda Kirana",
            nim = "20240140218",
            divisionName = "Divisi Minat & Bakat",
            jumlahIuran = 20000,
            bulan = "November 2026",
            tanggalBayar = "19 Nov 2026",
            status = "LUNAS",
            dicatatOleh = "Bendahara Miba"
        )
    )

    // Data Pesan Chat Perizinan Tidak Hadir (Tanggal & Jam Rapat)
    val perizinanList = mutableListOf(
        PerizinanChat(
            id = "1",
            senderName = "Ahmad Arsyad",
            senderNim = "20240140101",
            divisionName = "Divisi Kominfo",
            tanggal = "23 Nov 2026",
            jam = "16:00 WIB",
            agenda = "Rapat Koordinasi Media Sosial",
            alasan = "Mohon izin belum bisa hadir karena bentrok praktikum pemrograman jaringan di Lab Komputer 2.",
            tipeIzin = "Izin Kuliah",
            status = "Disetujui",
            waktuKirim = "15:30 WIB"
        ),
        PerizinanChat(
            id = "2",
            senderName = "Nadia Safitri",
            senderNim = "20240140160",
            divisionName = "Divisi PSDM",
            tanggal = "23 Nov 2026",
            jam = "16:00 WIB",
            agenda = "Evaluasi Program Kerja PSDM",
            alasan = "Kondisi badan sedang demam dan flu, istirahat dokter di asrama kampus.",
            tipeIzin = "Sakit",
            status = "Disetujui",
            waktuKirim = "15:40 WIB"
        ),
        PerizinanChat(
            id = "3",
            senderName = "Kevin Sanjaya",
            senderNim = "20240140202",
            divisionName = "Divisi Dana Usaha",
            tanggal = "24 Nov 2026",
            jam = "19:00 WIB",
            agenda = "Briefing Sponsorship Seminar",
            alasan = "Menghadiri agenda musyawarah keluarga besar di luar kota.",
            tipeIzin = "Keluarga",
            status = "Menunggu",
            waktuKirim = "16:10 WIB"
        )
    )

    // Data Absensi Kehadiran Per Divisi (Presensi Kegiatan & Rapat)
    val absensiList = mutableListOf(
        // Ketua & BPH
        AbsensiDivisi("1", "Maulina Khamidah", "20240140221", "Ketua & BPH", "23 Nov 2026", "15:55 WIB", "Rapat Pleno BPH & Divisi", "HADIR"),
        AbsensiDivisi("2", "Siti Nurhaliza", "20240140225", "Ketua & BPH", "23 Nov 2026", "16:02 WIB", "Rapat Pleno BPH & Divisi", "HADIR"),

        // Divisi Kominfo
        AbsensiDivisi("3", "Fikri Ramadhan", "20240140105", "Divisi Kominfo", "23 Nov 2026", "16:04 WIB", "Rapat Pleno BPH & Divisi", "HADIR"),
        AbsensiDivisi("4", "Ahmad Arsyad", "20240140101", "Divisi Kominfo", "23 Nov 2026", "16:00 WIB", "Rapat Pleno BPH & Divisi", "IZIN"),
        AbsensiDivisi("5", "Dimas Prasetyo", "20240140109", "Divisi Kominfo", "23 Nov 2026", "-", "Rapat Pleno BPH & Divisi", "ALPHA"),

        // Divisi PSDM
        AbsensiDivisi("6", "Rania Dewi Wicaksono", "20240140150", "Divisi PSDM", "23 Nov 2026", "15:58 WIB", "Rapat Pleno BPH & Divisi", "HADIR"),
        AbsensiDivisi("7", "Farhan Maulana", "20240140156", "Divisi PSDM", "23 Nov 2026", "16:06 WIB", "Rapat Pleno BPH & Divisi", "HADIR"),
        AbsensiDivisi("8", "Nadia Safitri", "20240140160", "Divisi PSDM", "23 Nov 2026", "16:00 WIB", "Rapat Pleno BPH & Divisi", "SAKIT"),

        // Divisi Hubungan Masyarakat
        AbsensiDivisi("9", "Cindy Claudia", "20240140192", "Divisi Hubungan Masyarakat", "23 Nov 2026", "16:01 WIB", "Rapat Pleno BPH & Divisi", "HADIR"),
        AbsensiDivisi("10", "Ilham Pratama", "20240140195", "Divisi Hubungan Masyarakat", "23 Nov 2026", "16:05 WIB", "Rapat Pleno BPH & Divisi", "HADIR"),
        AbsensiDivisi("11", "Budi Santoso", "20240140188", "Divisi Hubungan Masyarakat", "23 Nov 2026", "16:12 WIB", "Rapat Pleno BPH & Divisi", "HADIR"),

        // Divisi Dana Usaha
        AbsensiDivisi("12", "Zahra Amelia", "20240140205", "Divisi Dana Usaha", "23 Nov 2026", "16:03 WIB", "Rapat Pleno BPH & Divisi", "HADIR"),
        AbsensiDivisi("13", "Kevin Sanjaya", "20240140202", "Divisi Dana Usaha", "23 Nov 2026", "16:00 WIB", "Rapat Pleno BPH & Divisi", "IZIN"),

        // Divisi Minat & Bakat
        AbsensiDivisi("14", "Bagas Firmansyah", "20240140212", "Divisi Minat & Bakat", "23 Nov 2026", "15:56 WIB", "Rapat Pleno BPH & Divisi", "HADIR"),
        AbsensiDivisi("15", "Dinda Kirana", "20240140218", "Divisi Minat & Bakat", "23 Nov 2026", "16:07 WIB", "Rapat Pleno BPH & Divisi", "HADIR")
    )

    var currentUser: User? = null
}
