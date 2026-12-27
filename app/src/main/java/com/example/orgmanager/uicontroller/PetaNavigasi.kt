package com.example.orgmanager.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.orgmanager.SinergiApplication
import com.example.orgmanager.view.AdminDashboardScreen
import com.example.orgmanager.view.DetailNotulensiScreen
import com.example.orgmanager.view.EditKegiatanScreen
import com.example.orgmanager.view.EntryKegiatanScreen
import com.example.orgmanager.view.LoginScreen
import com.example.orgmanager.view.MemberHomeScreen
import com.example.orgmanager.view.RegisterScreen

@Composable
fun PetaNavigasi(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val sessionManager = remember(context) {
        (context.applicationContext as SinergiApplication).container.sessionManager
    }
    val session by sessionManager.session.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val startDestination = remember {
        if (sessionManager.getToken().isNullOrBlank()) {
            DestinasiLogin.route
        } else if (session.user?.role == "ADMIN") {
            DestinasiAdminDashboard.route
        } else {
            DestinasiMemberHome.route
        }
    }

    // Proteksi route: jika session hilang/expired, paksa kembali ke layar Login
    LaunchedEffect(session.isLoggedIn, currentRoute) {
        val isPublicRoute = currentRoute == DestinasiLogin.route || currentRoute == DestinasiRegister.route
        if (!session.isLoggedIn && currentRoute != null && !isPublicRoute) {
            navController.navigate(DestinasiLogin.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = { role ->
                    val target = if (role == "ADMIN") {
                        DestinasiAdminDashboard.route
                    } else {
                        DestinasiMemberHome.route
                    }
                    navController.navigate(target) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(DestinasiMemberHome.route) { entry ->
            val needRefresh by entry.savedStateHandle
                .getStateFlow("refresh_dashboard", false)
                .collectAsState()

            MemberHomeScreen(
                needRefresh = needRefresh,
                onRefreshConsumed = { entry.savedStateHandle["refresh_dashboard"] = false },
                onNavigateToDetailNotulensi = { id ->
                    navController.navigate("${DestinasiDetailNotulensi.route}/$id")
                },
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiAdminDashboard.route) { entry ->
            val needRefresh by entry.savedStateHandle
                .getStateFlow("refresh_dashboard", false)
                .collectAsState()

            AdminDashboardScreen(
                needRefresh = needRefresh,
                onRefreshConsumed = { entry.savedStateHandle["refresh_dashboard"] = false },
                onNavigateToEntryKegiatan = {
                    navController.navigate(DestinasiEntryKegiatan.route)
                },
                onNavigateToEditKegiatan = { eventId ->
                    navController.navigate("${DestinasiEditKegiatan.route}/$eventId")
                },
                onNavigateToDetailNotulensi = { notulensiId ->
                    navController.navigate("${DestinasiDetailNotulensi.route}/$notulensiId")
                },
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiEntryKegiatan.route) {
            EntryKegiatanScreen(
                onNavigateBack = { navController.popBackStack() },
                onSavedSuccess = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_dashboard", true)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiEditKegiatan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditKegiatan.eventIdArg) { type = NavType.StringType })
        ) {
            EditKegiatanScreen(
                onNavigateBack = { navController.popBackStack() },
                onSavedSuccess = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_dashboard", true)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiDetailNotulensi.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailNotulensi.notulensiIdArg) { type = NavType.StringType })
        ) {
            DetailNotulensiScreen(
                isAdmin = session.user?.role == "ADMIN",
                onNavigateBack = { navController.popBackStack() },
                onDeletedSuccess = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_dashboard", true)
                    navController.popBackStack()
                }
            )
        }
    }
}
