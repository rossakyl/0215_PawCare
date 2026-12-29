package com.example.pawcare.ui.screens.reservasi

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.pawcare.data.model.reservasi.ReservasiModel
import com.example.pawcare.ui.components.EmptyStateView
import com.example.pawcare.ui.components.ErrorStateView
import com.example.pawcare.ui.components.SearchBarField
import com.example.pawcare.ui.components.StatusBadge
import com.example.pawcare.ui.navigation.OwnerBottomBar
import com.example.pawcare.ui.navigation.Screen
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.reservasi.ReservasiOwnerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservasiOwnerListScreen(
    navController: NavController,
    reservasiViewModel: ReservasiOwnerViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val reservasiListState by reservasiViewModel.reservasiListState.collectAsState()
    val searchQuery by reservasiViewModel.searchQuery.collectAsState()

    LaunchedEffect(Unit) {
        reservasiViewModel.loadReservasi()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Reservasi Saya") })
        },
        bottomBar = {
            OwnerBottomBar(navController = navController, currentRoute = Screen.ReservasiOwnerList.route)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreate,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Buat Reservasi",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            SearchBarField(
                query = searchQuery,
                onQueryChange = { reservasiViewModel.loadReservasi(it) },
                placeholder = "Cari hewan, layanan, atau status..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val state = reservasiListState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    ErrorStateView(
                        message = state.message,
                        onRetry = { reservasiViewModel.loadReservasi() }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            message = "Belum ada reservasi",
                            subtitle = "Tekan tombol + di kanan bawah untuk membuat jadwal kunjungan klinik"
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 80.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.data, key = { it.id }) { reservasi ->
                                ReservasiOwnerCard(
                                    reservasi = reservasi,
                                    onClick = { onNavigateToDetail(reservasi.id) }
                                )
                            }
                        }
                    }
                }
                is UiState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun ReservasiOwnerCard(
    reservasi: ReservasiModel,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = reservasi.nama_layanan ?: "Layanan #${reservasi.layanan_id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(status = reservasi.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Hewan: ${reservasi.nama_hewan ?: "-"} (${reservasi.jenis_hewan ?: "-"})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Jadwal: ${formatTanggalIndo(reservasi.tanggal)} • Pukul ${formatJamSingkat(reservasi.jam)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (reservasi.keluhan.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Keluhan: ${reservasi.keluhan}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}