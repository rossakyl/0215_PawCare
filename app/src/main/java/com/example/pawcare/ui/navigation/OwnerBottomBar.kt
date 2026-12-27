package com.example.pawcare.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

internal data class NavItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun OwnerBottomBar(
    navController: NavController,
    currentRoute: String?
) {
    val items = listOf(
        NavItem("Beranda", Screen.BerandaOwner.route, Icons.Default.Home),
        NavItem("Hewan", Screen.HewanList.route, Icons.Default.Pets),
        NavItem("Reservasi", Screen.ReservasiOwnerList.route, Icons.Default.CalendarMonth),
        NavItem("Medis", Screen.RekamMedisList.route, Icons.Default.MedicalServices),
        NavItem("Profil", Screen.Profil.route, Icons.Default.Person)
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