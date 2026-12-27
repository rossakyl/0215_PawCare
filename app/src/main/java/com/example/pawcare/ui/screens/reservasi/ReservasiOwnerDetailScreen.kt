package com.example.pawcare.ui.screens.reservasi

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pawcare.data.model.StatusReservasi
import com.example.pawcare.ui.components.ConfirmDeleteDialog
import com.example.pawcare.ui.components.EmptyStateView
import com.example.pawcare.ui.components.PawCareButton
import com.example.pawcare.ui.components.PawCareOutlinedButton
import com.example.pawcare.ui.components.StatusBadge
import com.example.pawcare.ui.screens.layanan.formatRupiah
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.reservasi.ReservasiOwnerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservasiOwnerDetailScreen(
    reservasiId: Int,
    reservasiViewModel: ReservasiOwnerViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    val context = LocalContext.current
    val reservasiListState by reservasiViewModel.reservasiListState.collectAsState()
    val actionState by reservasiViewModel.actionState.collectAsState()
    var showCancelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (reservasiViewModel.getReservasiById(reservasiId) == null) {
            reservasiViewModel.loadReservasi()
        }
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                reservasiViewModel.resetActionState()
                onNavigateBack()
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                reservasiViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    val reservasi = (reservasiListState as? UiState.Success)?.data?.find { it.id == reservasiId }

    if (showCancelDialog && reservasi != null) {
        ConfirmDeleteDialog(
            title = "Batalkan Reservasi",
            message = "Apakah Anda yakin ingin membatalkan reservasi #${reservasi.id}?",
            confirmText = "Ya, Batalkan",
            onConfirm = {
                showCancelDialog = false
                reservasiViewModel.deleteReservasi(reservasi.id)
            },
            onDismiss = { showCancelDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Reservasi") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (reservasi == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateView(message = "Data reservasi tidak ditemukan")
            }
        } else {
            val isMenunggu = StatusReservasi.fromString(reservasi.status) == StatusReservasi.MENUNGGU

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Reservasi #${reservasi.id}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            StatusBadge(status = reservasi.status)
                        }
                        HorizontalDivider()
                        ReservasiInfoRow("Hewan", "${reservasi.nama_hewan ?: "-"} (${reservasi.jenis_hewan ?: "-"})")
                        HorizontalDivider()
                        ReservasiInfoRow("Layanan", reservasi.nama_layanan ?: "-")
                        HorizontalDivider()
                        ReservasiInfoRow(
                            "Estimasi Tarif",
                            reservasi.estimasi_tarif?.let { formatRupiah(it) } ?: "-"
                        )
                        HorizontalDivider()
                        ReservasiInfoRow("Tanggal", reservasi.tanggal)
                        HorizontalDivider()
                        ReservasiInfoRow("Jam", reservasi.jam)
                        HorizontalDivider()
                        Column {
                            Text(
                                text = "Keluhan",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = reservasi.keluhan,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                if (isMenunggu) {
                    Spacer(modifier = Modifier.height(24.dp))

                    PawCareButton(
                        text = "Ubah Jadwal / Keluhan",
                        onClick = { onNavigateToEdit(reservasi.id) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PawCareOutlinedButton(
                        text = "Batalkan Reservasi",
                        onClick = { showCancelDialog = true },
                        enabled = actionState !is UiState.Loading,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
internal fun ReservasiInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}