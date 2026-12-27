package com.example.pawcare.ui.navigation

sealed class Screen(val route: String) {
    // Auth
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")

    // Owner Main Tabs
    data object BerandaOwner : Screen("owner/beranda")
    data object HewanList : Screen("owner/hewan")
    data object ReservasiOwnerList : Screen("owner/reservasi")
    data object RekamMedisList : Screen("rekam_medis")
    data object Profil : Screen("profil")

    // Admin Main Tabs
    data object ReservasiAdminList : Screen("admin/reservasi")
    data object LayananListAdmin : Screen("admin/layanan")
    data object PemilikList : Screen("admin/pemilik")

    // Hewan Sub-screens
    data object AddHewan : Screen("hewan/add")
    data object HewanDetail : Screen("hewan/detail/{hewanId}") {
        fun createRoute(hewanId: Int) = "hewan/detail/$hewanId"
    }
    data object EditHewan : Screen("hewan/edit/{hewanId}") {
        fun createRoute(hewanId: Int) = "hewan/edit/$hewanId"
    }

    // Layanan Sub-screens (Admin)
    data object AddLayanan : Screen("layanan/add")
    data object EditLayanan : Screen("layanan/edit/{layananId}") {
        fun createRoute(layananId: Int) = "layanan/edit/$layananId"
    }

    // Profil & Pemilik Sub-screens
    data object EditProfil : Screen("profil/edit")
    data object PemilikDetail : Screen("pemilik/detail/{pemilikId}") {
        fun createRoute(pemilikId: Int) = "pemilik/detail/$pemilikId"
    }

    // Reservasi Sub-screens
    data object CreateReservasi : Screen("reservasi/create?layananId={layananId}") {
        fun createRoute(layananId: Int = -1) = "reservasi/create?layananId=$layananId"
    }
    data object ReservasiOwnerDetail : Screen("owner/reservasi/detail/{reservasiId}") {
        fun createRoute(reservasiId: Int) = "owner/reservasi/detail/$reservasiId"
    }
    data object EditReservasi : Screen("owner/reservasi/edit/{reservasiId}") {
        fun createRoute(reservasiId: Int) = "owner/reservasi/edit/$reservasiId"
    }
    data object ReservasiAdminDetail : Screen("admin/reservasi/detail/{reservasiId}") {
        fun createRoute(reservasiId: Int) = "admin/reservasi/detail/$reservasiId"
    }

    // Rekam Medis Sub-screens
    data object RekamMedisDetail : Screen("rekam_medis/detail/{rekamMedisId}") {
        fun createRoute(rekamMedisId: Int) = "rekam_medis/detail/$rekamMedisId"
    }
    data object AddRekamMedis : Screen("rekam_medis/add?reservasiId={reservasiId}") {
        fun createRoute(reservasiId: Int = -1) = "rekam_medis/add?reservasiId=$reservasiId"
    }
    data object EditRekamMedis : Screen("rekam_medis/edit/{rekamMedisId}") {
        fun createRoute(rekamMedisId: Int) = "rekam_medis/edit/$rekamMedisId"
    }
}