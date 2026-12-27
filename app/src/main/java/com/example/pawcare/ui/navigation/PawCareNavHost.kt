package com.example.pawcare.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pawcare.di.AppContainer
import com.example.pawcare.ui.screens.auth.LoginScreen
import com.example.pawcare.ui.screens.auth.RegisterScreen
import com.example.pawcare.ui.screens.auth.SplashScreen
import com.example.pawcare.ui.screens.hewan.AddHewanScreen
import com.example.pawcare.ui.screens.hewan.EditHewanScreen
import com.example.pawcare.ui.screens.hewan.HewanDetailScreen
import com.example.pawcare.ui.screens.hewan.HewanListScreen
import com.example.pawcare.ui.screens.layanan.AddLayananScreen
import com.example.pawcare.ui.screens.layanan.BerandaOwnerScreen
import com.example.pawcare.ui.screens.layanan.EditLayananScreen
import com.example.pawcare.ui.screens.layanan.LayananListAdminScreen
import com.example.pawcare.ui.screens.pemilik.EditProfilScreen
import com.example.pawcare.ui.screens.pemilik.PemilikDetailScreen
import com.example.pawcare.ui.screens.pemilik.PemilikListScreen
import com.example.pawcare.ui.screens.pemilik.ProfilScreen
import com.example.pawcare.ui.screens.rekam_medis.AddRekamMedisScreen
import com.example.pawcare.ui.screens.rekam_medis.EditRekamMedisScreen
import com.example.pawcare.ui.screens.rekam_medis.RekamMedisDetailScreen
import com.example.pawcare.ui.screens.rekam_medis.RekamMedisListScreen
import com.example.pawcare.ui.screens.reservasi.CreateReservasiScreen
import com.example.pawcare.ui.screens.reservasi.EditReservasiScreen
import com.example.pawcare.ui.screens.reservasi.ReservasiAdminDetailScreen
import com.example.pawcare.ui.screens.reservasi.ReservasiAdminListScreen
import com.example.pawcare.ui.screens.reservasi.ReservasiOwnerDetailScreen
import com.example.pawcare.ui.screens.reservasi.ReservasiOwnerListScreen
import com.example.pawcare.viewmodel.ViewModelFactory
import com.example.pawcare.viewmodel.auth.AuthViewModel
import com.example.pawcare.viewmodel.hewan.HewanViewModel
import com.example.pawcare.viewmodel.layanan.LayananViewModel
import com.example.pawcare.viewmodel.pemilik.PemilikAdminViewModel
import com.example.pawcare.viewmodel.pemilik.ProfilViewModel
import com.example.pawcare.viewmodel.rekam_medis.RekamMedisViewModel
import com.example.pawcare.viewmodel.reservasi.ReservasiAdminViewModel
import com.example.pawcare.viewmodel.reservasi.ReservasiOwnerViewModel

@Composable
fun PawCareNavHost(appContainer: AppContainer) {
    val navController = rememberNavController()
    val factory = ViewModelFactory(appContainer)

    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val hewanViewModel: HewanViewModel = viewModel(factory = factory)
    val layananViewModel: LayananViewModel = viewModel(factory = factory)
    val profilViewModel: ProfilViewModel = viewModel(factory = factory)
    val pemilikAdminViewModel: PemilikAdminViewModel = viewModel(factory = factory)
    val reservasiOwnerViewModel: ReservasiOwnerViewModel = viewModel(factory = factory)
    val reservasiAdminViewModel: ReservasiAdminViewModel = viewModel(factory = factory)
    val rekamMedisViewModel: RekamMedisViewModel = viewModel(factory = factory)

    val navigateToLoginClearStack: () -> Unit = {
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // --- AUTH ---
        composable(Screen.Splash.route) {
            SplashScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = navigateToLoginClearStack,
                onNavigateToOwner = {
                    navController.navigate(Screen.BerandaOwner.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToAdmin = {
                    navController.navigate(Screen.ReservasiAdminList.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onLoginSuccessOwner = {
                    navController.navigate(Screen.BerandaOwner.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onLoginSuccessAdmin = {
                    navController.navigate(Screen.ReservasiAdminList.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- BERANDA & LAYANAN ---
        composable(Screen.BerandaOwner.route) {
            BerandaOwnerScreen(
                navController = navController,
                authViewModel = authViewModel,
                layananViewModel = layananViewModel,
                onNavigateToCreateReservasi = { layananId ->
                    navController.navigate(Screen.CreateReservasi.createRoute(layananId))
                }
            )
        }

        composable(Screen.LayananListAdmin.route) {
            LayananListAdminScreen(
                navController = navController,
                layananViewModel = layananViewModel,
                onNavigateToAddLayanan = { navController.navigate(Screen.AddLayanan.route) },
                onNavigateToEditLayanan = { id ->
                    navController.navigate(Screen.EditLayanan.createRoute(id))
                }
            )
        }

        composable(Screen.AddLayanan.route) {
            AddLayananScreen(
                layananViewModel = layananViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditLayanan.route,
            arguments = listOf(navArgument("layananId") { type = NavType.IntType })
        ) { backStackEntry ->
            val layananId = backStackEntry.arguments?.getInt("layananId") ?: -1
            EditLayananScreen(
                layananId = layananId,
                layananViewModel = layananViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- HEWAN ---
        composable(Screen.HewanList.route) {
            HewanListScreen(
                navController = navController,
                hewanViewModel = hewanViewModel,
                onNavigateToAddHewan = { navController.navigate(Screen.AddHewan.route) },
                onNavigateToDetail = { id ->
                    navController.navigate(Screen.HewanDetail.createRoute(id))
                }
            )
        }

        composable(Screen.AddHewan.route) {
            AddHewanScreen(
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.HewanDetail.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            HewanDetailScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.EditHewan.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.EditHewan.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            EditHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- PROFIL & PEMILIK ---
        composable(Screen.Profil.route) {
            ProfilScreen(
                navController = navController,
                authViewModel = authViewModel,
                profilViewModel = profilViewModel,
                onNavigateToEditProfil = { navController.navigate(Screen.EditProfil.route) },
                onLoggedOut = navigateToLoginClearStack
            )
        }

        composable(Screen.EditProfil.route) {
            EditProfilScreen(
                profilViewModel = profilViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.PemilikList.route) {
            PemilikListScreen(
                navController = navController,
                authViewModel = authViewModel,
                pemilikAdminViewModel = pemilikAdminViewModel,
                onNavigateToDetail = { id ->
                    navController.navigate(Screen.PemilikDetail.createRoute(id))
                },
                onLoggedOut = navigateToLoginClearStack
            )
        }

        composable(
            route = Screen.PemilikDetail.route,
            arguments = listOf(navArgument("pemilikId") { type = NavType.IntType })
        ) { backStackEntry ->
            val pemilikId = backStackEntry.arguments?.getInt("pemilikId") ?: -1
            PemilikDetailScreen(
                pemilikId = pemilikId,
                pemilikAdminViewModel = pemilikAdminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- RESERVASI OWNER ---
        composable(Screen.ReservasiOwnerList.route) {
            ReservasiOwnerListScreen(
                navController = navController,
                reservasiViewModel = reservasiOwnerViewModel,
                onNavigateToCreate = {
                    navController.navigate(Screen.CreateReservasi.createRoute(-1))
                },
                onNavigateToDetail = { id ->
                    navController.navigate(Screen.ReservasiOwnerDetail.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.CreateReservasi.route,
            arguments = listOf(
                navArgument("layananId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val layananId = backStackEntry.arguments?.getInt("layananId") ?: -1
            CreateReservasiScreen(
                initialLayananId = layananId,
                hewanViewModel = hewanViewModel,
                layananViewModel = layananViewModel,
                reservasiViewModel = reservasiOwnerViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ReservasiOwnerDetail.route,
            arguments = listOf(navArgument("reservasiId") { type = NavType.IntType })
        ) { backStackEntry ->
            val reservasiId = backStackEntry.arguments?.getInt("reservasiId") ?: -1
            ReservasiOwnerDetailScreen(
                reservasiId = reservasiId,
                reservasiViewModel = reservasiOwnerViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.EditReservasi.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.EditReservasi.route,
            arguments = listOf(navArgument("reservasiId") { type = NavType.IntType })
        ) { backStackEntry ->
            val reservasiId = backStackEntry.arguments?.getInt("reservasiId") ?: -1
            EditReservasiScreen(
                reservasiId = reservasiId,
                reservasiViewModel = reservasiOwnerViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- RESERVASI ADMIN ---
        composable(Screen.ReservasiAdminList.route) {
            ReservasiAdminListScreen(
                navController = navController,
                authViewModel = authViewModel,
                reservasiViewModel = reservasiAdminViewModel,
                onNavigateToDetail = { id ->
                    navController.navigate(Screen.ReservasiAdminDetail.createRoute(id))
                },
                onLoggedOut = navigateToLoginClearStack
            )
        }

        composable(
            route = Screen.ReservasiAdminDetail.route,
            arguments = listOf(navArgument("reservasiId") { type = NavType.IntType })
        ) { backStackEntry ->
            val reservasiId = backStackEntry.arguments?.getInt("reservasiId") ?: -1
            ReservasiAdminDetailScreen(
                reservasiId = reservasiId,
                reservasiViewModel = reservasiAdminViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddRekamMedis = { resId ->
                    navController.navigate(Screen.AddRekamMedis.createRoute(resId))
                }
            )
        }

        // --- REKAM MEDIS ---
        composable(Screen.RekamMedisList.route) {
            RekamMedisListScreen(
                navController = navController,
                authViewModel = authViewModel,
                rekamMedisViewModel = rekamMedisViewModel,
                onNavigateToDetail = { id ->
                    navController.navigate(Screen.RekamMedisDetail.createRoute(id))
                },
                onNavigateToAdd = { resId ->
                    navController.navigate(Screen.AddRekamMedis.createRoute(resId))
                }
            )
        }

        composable(
            route = Screen.RekamMedisDetail.route,
            arguments = listOf(navArgument("rekamMedisId") { type = NavType.IntType })
        ) { backStackEntry ->
            val rekamMedisId = backStackEntry.arguments?.getInt("rekamMedisId") ?: -1
            RekamMedisDetailScreen(
                rekamMedisId = rekamMedisId,
                authViewModel = authViewModel,
                rekamMedisViewModel = rekamMedisViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.EditRekamMedis.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.AddRekamMedis.route,
            arguments = listOf(
                navArgument("reservasiId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val reservasiId = backStackEntry.arguments?.getInt("reservasiId") ?: -1
            AddRekamMedisScreen(
                initialReservasiId = reservasiId,
                reservasiAdminViewModel = reservasiAdminViewModel,
                rekamMedisViewModel = rekamMedisViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditRekamMedis.route,
            arguments = listOf(navArgument("rekamMedisId") { type = NavType.IntType })
        ) { backStackEntry ->
            val rekamMedisId = backStackEntry.arguments?.getInt("rekamMedisId") ?: -1
            EditRekamMedisScreen(
                rekamMedisId = rekamMedisId,
                rekamMedisViewModel = rekamMedisViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}