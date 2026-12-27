package com.example.pawcare.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

@Composable
fun AdminBottomBar(
    navController: NavController,
    currentRoute: String?
) {
    val items = listOf(
        NavItem("Reservasi", Screen.ReservasiAdminList.route, Icons.Default.CalendarMonth),
        NavItem("Medis", Screen.RekamMedisList.route, Icons.Default.MedicalServices),
        NavItem("Layanan", Screen.LayananListAdmin.route, Icons.Default.LocalHospital),
        NavItem("Pemilik", Screen.PemilikList.route, Icons.Default.People)
    )

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}