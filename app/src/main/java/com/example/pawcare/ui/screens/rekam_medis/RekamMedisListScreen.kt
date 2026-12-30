package com.example.pawcare.ui.screens.rekam_medis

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
import androidx.compose.material.icons.filled.ChevronRight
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
import com.example.pawcare.data.model.UserRole
import com.example.pawcare.data.model.rekam_medis.RekamMedisModel
import com.example.pawcare.ui.components.EmptyStateView
import com.example.pawcare.ui.components.ErrorStateView
import com.example.pawcare.ui.components.SearchBarField
import com.example.pawcare.ui.navigation.AdminBottomBar
import com.example.pawcare.ui.navigation.OwnerBottomBar
import com.example.pawcare.ui.navigation.Screen
import com.example.pawcare.ui.screens.reservasi.formatTanggalIndo
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.auth.AuthViewModel
import com.example.pawcare.viewmodel.rekam_medis.RekamMedisViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RekamMedisListScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    rekamMedisViewModel: RekamMedisViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToAdd: (Int) -> Unit
) {
    val role by authViewModel.roleState.collectAsState()
    val isAdmin = UserRole.fromString(role) == UserRole.ADMIN

    val rekamMedisListState by rekamMedisViewModel.rekamMedisListState.collectAsState()
    val searchQuery by rekamMedisViewModel.searchQuery.collectAsState()

    LaunchedEffect(Unit) {
        rekamMedisViewModel.loadRekamMedis()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Rekam Medis Hewan") })
        },
        bottomBar = {
            if (isAdmin) {
                AdminBottomBar(navController = navController, currentRoute = Screen.RekamMedisList.route)
            } else {
                OwnerBottomBar(navController = navController, currentRoute = Screen.RekamMedisList.route)
            }
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { onNavigateToAdd(-1) },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Rekam Medis",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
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
                onQueryChange = { rekamMedisViewModel.loadRekamMedis(it) },
                placeholder = "Cari hewan, layanan, atau diagnosa..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val state = rekamMedisListState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    ErrorStateView(
                        message = state.message,
                        onRetry = { rekamMedisViewModel.loadRekamMedis() }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            message = "Belum ada rekam medis",
                            subtitle = if (isAdmin) {
                                "Tekan tombol + untuk mencatat hasil pemeriksaan hewan"
                            } else {
                                "Riwayat pemeriksaan hewan Anda akan tampil di sini setelah selesai ditangani"
                            }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 80.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.data, key = { it.id }) { item ->
                                RekamMedisCardItem(
                                    item = item,
                                    showOwnerName = isAdmin,
                                    onClick = { onNavigateToDetail(item.id) }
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
private fun RekamMedisCardItem(
    item: RekamMedisModel,
    showOwnerName: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.nama_hewan ?: "Hewan"} • ${item.nama_layanan ?: "Pemeriksaan"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (showOwnerName && !item.nama_pemilik.isNullOrBlank()) {
                    Text(
                        text = "Pemilik: ${item.nama_pemilik}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Diagnosa: ${item.diagnosa}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tanggal: ${formatTanggalIndo(item.tanggal)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}