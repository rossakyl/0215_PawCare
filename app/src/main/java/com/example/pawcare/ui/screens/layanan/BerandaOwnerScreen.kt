package com.example.pawcare.ui.screens.layanan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.pawcare.data.model.layanan.LayananModel
import com.example.pawcare.ui.components.EmptyStateView
import com.example.pawcare.ui.components.ErrorStateView
import com.example.pawcare.ui.components.SearchBarField
import com.example.pawcare.ui.navigation.OwnerBottomBar
import com.example.pawcare.ui.navigation.Screen
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.auth.AuthViewModel
import com.example.pawcare.viewmodel.layanan.LayananViewModel
import java.text.NumberFormat
import java.util.Locale

internal fun formatRupiah(nominal: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    format.maximumFractionDigits = 0
    return format.format(nominal)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaOwnerScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    layananViewModel: LayananViewModel,
    onNavigateToCreateReservasi: (Int) -> Unit
) {
    val userName by authViewModel.userNameState.collectAsState()
    val layananListState by layananViewModel.layananListState.collectAsState()
    val searchQuery by layananViewModel.searchQuery.collectAsState()

    LaunchedEffect(Unit) {
        layananViewModel.loadLayanan()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Halo, ${userName?.ifBlank { "Pemilik Hewan" } ?: "Pemilik Hewan"}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Yuk jaga kesehatan anabul hari ini",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = {
            OwnerBottomBar(navController = navController, currentRoute = Screen.BerandaOwner.route)
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = "Cek Rutin & Vaksinasi",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pastikan anabul tetap sehat, aktif, dan terlindungi. Jadwalkan kunjungan klinik sekarang!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { onNavigateToCreateReservasi(-1) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.onPrimary,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                text = "Buat Reservasi",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Aksi Cepat (Quick Actions)
            item {
                Column {
                    Text(
                        text = "Aksi Cepat",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionCard(
                            label = "Hewan",
                            icon = Icons.Default.Pets,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                navController.navigate(Screen.HewanList.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                        QuickActionCard(
                            label = "Reservasi",
                            icon = Icons.Default.CalendarMonth,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                navController.navigate(Screen.ReservasiOwnerList.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                        QuickActionCard(
                            label = "Medis",
                            icon = Icons.Default.MedicalServices,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                navController.navigate(Screen.RekamMedisList.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                }
            }

            // Judul Section & SearchBar
            item {
                Column {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Layanan Klinik",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SearchBarField(
                        query = searchQuery,
                        onQueryChange = { layananViewModel.loadLayanan(it) },
                        placeholder = "Cari layanan atau kategori..."
                    )
                }
            }

            when (val state = layananListState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        ErrorStateView(
                            message = state.message,
                            onRetry = { layananViewModel.loadLayanan() }
                        )
                    }
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            EmptyStateView(
                                message = "Layanan tidak ditemukan",
                                subtitle = "Coba kata kunci lain atau muat ulang daftar layanan"
                            )
                        }
                    } else {
                        items(state.data, key = { it.id }) { layanan ->
                            LayananOwnerCard(
                                layanan = layanan,
                                onReservasiClick = { onNavigateToCreateReservasi(layanan.id) }
                            )
                        }
                    }
                }
                is UiState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun LayananOwnerCard(
    layanan: LayananModel,
    onReservasiClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = layanan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = layanan.kategori,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (!layanan.deskripsi.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = layanan.deskripsi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Estimasi Tarif",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatRupiah(layanan.estimasi_tarif),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = onReservasiClick,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Reservasi")
                }
            }
        }
    }
}