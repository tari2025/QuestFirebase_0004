package com.example.myfirebase.view.controlNavigasi

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myfirebase.view.EntrySiswaScreen
import com.example.myfirebase.view.HomeScreen
import com.example.myfirebase.view.DetailSiswaScreen
import com.example.myfirebase.view.EditSiswaScreen
import com.example.myfirebase.view.route.DestinasiDetail
import com.example.myfirebase.view.route.DestinasiEdit
import com.example.myfirebase.view.route.DestinasiEntry
import com.example.myfirebase.view.route.DestinasiHome

@Composable
fun DataSiswaApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    HostNavigasi(
        navController = navController,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {

    // Kembali ke Home dan memuat ulang data
    val kembaliKeHome: () -> Unit = {
        navController.navigate(DestinasiHome.route) {
            popUpTo(DestinasiHome.route) {
                inclusive = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = DestinasiHome.route,
        modifier = modifier
    ) {

        // Halaman Home
        composable(DestinasiHome.route) {

            HomeScreen(
                navigateToItemEntry = {
                    navController.navigate(DestinasiEntry.route)
                },

                navigateToItemUpdate = { id ->
                    navController.navigate(
                        "${DestinasiDetail.route}/$id"
                    )
                }
            )
        }

        // Halaman Tambah Siswa
        composable(DestinasiEntry.route) {

            EntrySiswaScreen(
                navigateBack = kembaliKeHome
            )
        }

        // Halaman Detail Siswa
        composable(
            route = "${DestinasiDetail.route}/{${DestinasiDetail.itemIdArg}}",
            arguments = listOf(
                navArgument(DestinasiDetail.itemIdArg) {
                    type = NavType.StringType
                }
            )
        ) {

            DetailSiswaScreen(
                navigateToEditItem = { id ->
                    navController.navigate(
                        "${DestinasiEdit.route}/$id"
                    )
                },
                navigateBack = kembaliKeHome
            )
        }

        // Halaman Edit Siswa
        composable(
            route = "${DestinasiEdit.route}/{${DestinasiEdit.itemIdArg}}",
            arguments = listOf(
                navArgument(DestinasiEdit.itemIdArg) {
                    type = NavType.StringType
                }
            )
        ) {

            EditSiswaScreen(
                navigateBack = kembaliKeHome,
                onNavigateUp = {
                    navController.popBackStack()
                }
            )
        }
    }
}