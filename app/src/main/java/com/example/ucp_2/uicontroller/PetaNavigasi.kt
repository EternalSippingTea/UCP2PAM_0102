package com.example.ucp_2.uicontroller

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp_2.uicontroller.route.hewan.DestinasiDetail
import com.example.ucp_2.uicontroller.route.hewan.DestinasiEdit
import com.example.ucp_2.uicontroller.route.hewan.DestinasiEntry
import com.example.ucp_2.uicontroller.route.hewan.DestinasiHome
import com.example.ucp_2.uicontroller.route.auth.DestinasiLogin
import com.example.ucp_2.uicontroller.route.auth.DestinasiRegister
import com.example.ucp_2.view.hewan.DetailHewanScreen
import com.example.ucp_2.view.hewan.EditHewanScreen
import com.example.ucp_2.view.hewan.EntryHewanScreen
import com.example.ucp_2.view.hewan.HomeScreen
import com.example.ucp_2.view.hewan.LoadingScreen
import com.example.ucp_2.view.auth.LoginScreen
import com.example.ucp_2.view.auth.RegisterScreen
import com.example.ucp_2.viewmodel.PenyediaViewModel
import com.example.ucp_2.viewmodel.auth.SessionViewModel

@Composable
fun TernakApp(
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val sudahLogin by viewModel.sudahLogin.collectAsState()

    // Halaman awal ditentukan dari token di DataStore
    when (sudahLogin) {
        null -> LoadingScreen(modifier = Modifier.fillMaxSize())
        true -> HostNavigasi(startDestination = DestinasiHome.route, modifier = modifier)
        false -> HostNavigasi(startDestination = DestinasiLogin.route, modifier = modifier)
    }
}

@Composable
fun HostNavigasi(
    startDestination: String,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    // Kembali ke Home yang baru (data dimuat ulang) dan hapus halaman di atasnya
    val kembaliKeHome: () -> Unit = {
        navController.navigate(DestinasiHome.route) {
            popUpTo(DestinasiHome.route) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                navigateToRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }
        composable(DestinasiRegister.route) {
            RegisterScreen(
                navigateBack = { navController.navigateUp() }
            )
        }
        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) },
                navigateToItemDetail = {
                    navController.navigate("${DestinasiDetail.route}/$it")
                }
            )
        }
        composable(DestinasiEntry.route) {
            EntryHewanScreen(
                navigateBack = kembaliKeHome,
                onNavigateUp = { navController.navigateUp() }
            )
        }
        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailHewanScreen(
                navigateToEditItem = {
                    navController.navigate("${DestinasiEdit.route}/$it")
                },
                navigateBack = kembaliKeHome,
                onNavigateUp = { navController.navigateUp() }
            )
        }
        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditHewanScreen(
                navigateBack = kembaliKeHome,
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
