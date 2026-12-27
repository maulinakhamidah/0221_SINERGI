package com.example.orgmanager.uicontroller

interface DestinasiNavigasi {
    val route: String
    val titleRes: String
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = "Masuk SINERGI"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = "Daftar Akun"
}

object DestinasiMemberHome : DestinasiNavigasi {
    override val route = "member_home"
    override val titleRes = "Beranda Anggota"
}

object DestinasiAdminDashboard : DestinasiNavigasi {
    override val route = "admin_dashboard"
    override val titleRes = "Dashboard Pengurus"
}

object DestinasiEntryKegiatan : DestinasiNavigasi {
    override val route = "entry_kegiatan"
    override val titleRes = "Tambah Kegiatan"
}

object DestinasiEditKegiatan : DestinasiNavigasi {
    override val route = "edit_kegiatan"
    override val titleRes = "Edit Kegiatan"
    const val eventIdArg = "eventId"
    val routeWithArgs = "$route/{$eventIdArg}"
}

object DestinasiDetailNotulensi : DestinasiNavigasi {
    override val route = "detail_notulensi"
    override val titleRes = "Detail Notulensi"
    const val notulensiIdArg = "notulensiId"
    val routeWithArgs = "$route/{$notulensiIdArg}"
}
