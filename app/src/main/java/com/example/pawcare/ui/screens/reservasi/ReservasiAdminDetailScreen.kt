package com.example.pawcare.ui.screens.reservasi

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pawcare.data.model.StatusReservasi
import com.example.pawcare.ui.components.EmptyStateView
import com.example.pawcare.ui.components.PawCareButton
import com.example.pawcare.ui.components.StatusBadge
import com.example.pawcare.ui.screens.layanan.formatRupiah
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.reservasi.ReservasiAdminViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReservasiAdminDetailScreen(
    reservasiId: Int,
    reservasiViewModel: ReservasiAdminViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToAddRekamMedis: (Int) -> Unit
) {
    val context = LocalContext.current
    val reservasiListState by reservasiViewModel.reservasiListState.collectAsState()
    val actionState by reservasiViewModel.actionState.collectAsState()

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
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                reservasiViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    val reservasi = (reservasiListState as? UiState.Success)?.data?.find { it.id == reservasiId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail & Validasi Reservasi") },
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
            val currentStatus = StatusReservasi.fromString(reservasi.status)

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
                        ReservasiInfoRow("Pemilik", reservasi.nama_pemilik ?: "-")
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
                        ReservasiInfoRow("Tanggal", formatTanggalIndo(reservasi.tanggal))
                        HorizontalDivider()
                        ReservasiInfoRow("Jam", reservasi.jam.take(5))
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

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Ubah Status Reservasi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusReservasi.entries.forEach { statusOption ->
                        FilterChip(
                            selected = currentStatus == statusOption,
                            enabled = actionState !is UiState.Loading,
                            onClick = {
                                if (currentStatus != statusOption) {
                                    reservasiViewModel.updateStatusReservasi(
                                        reservasi.id,
                                        statusOption.label
                                    )
                                }
                            },
                            label = { Text(statusOption.label) }
                        )
                    }
                }

                if (currentStatus == StatusReservasi.SELESAI || currentStatus == StatusReservasi.DISETUJUI) {
                    Spacer(modifier = Modifier.height(24.dp))
                    PawCareButton(
                        text = "Input Rekam Medis",
                        onClick = { onNavigateToAddRekamMedis(reservasi.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}