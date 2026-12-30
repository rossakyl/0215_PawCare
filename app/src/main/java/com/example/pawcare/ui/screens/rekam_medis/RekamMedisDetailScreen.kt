package com.example.pawcare.ui.screens.rekam_medis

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
import com.example.pawcare.data.model.UserRole
import com.example.pawcare.ui.components.ConfirmDeleteDialog
import com.example.pawcare.ui.components.EmptyStateView
import com.example.pawcare.ui.components.PawCareButton
import com.example.pawcare.ui.components.PawCareOutlinedButton
import com.example.pawcare.ui.screens.reservasi.formatTanggalIndo
import com.example.pawcare.util.TxtExportHelper
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.auth.AuthViewModel
import com.example.pawcare.viewmodel.rekam_medis.RekamMedisViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RekamMedisDetailScreen(
    rekamMedisId: Int,
    authViewModel: AuthViewModel,
    rekamMedisViewModel: RekamMedisViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    val context = LocalContext.current
    val role by authViewModel.roleState.collectAsState()
    val isAdmin = UserRole.fromString(role) == UserRole.ADMIN

    val listState by rekamMedisViewModel.rekamMedisListState.collectAsState()
    val actionState by rekamMedisViewModel.actionState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (rekamMedisViewModel.getRekamMedisById(rekamMedisId) == null) {
            rekamMedisViewModel.loadRekamMedis()
        }
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                rekamMedisViewModel.resetActionState()
                onNavigateBack()
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                rekamMedisViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    val item = (listState as? UiState.Success)?.data?.find { it.id == rekamMedisId }

    if (showDeleteDialog && item != null) {
        ConfirmDeleteDialog(
            title = "Hapus Rekam Medis",
            message = "Apakah Anda yakin ingin menghapus rekam medis #${item.id}?",
            onConfirm = {
                showDeleteDialog = false
                rekamMedisViewModel.deleteRekamMedis(item.id)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Rekam Medis") },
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
        if (item == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateView(message = "Data rekam medis tidak ditemukan")
            }
        } else {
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
                        Text(
                            text = "Rekam Medis #${item.id}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider()
                        MedisRow("ID Reservasi", "#${item.reservasi_id}")
                        HorizontalDivider()
                        MedisRow(
                            "Tanggal & Jam",
                            "${formatTanggalIndo(item.tanggal)} • ${item.jam?.take(5) ?: "-"}"
                        )
                        HorizontalDivider()
                        MedisRow("Pemilik", item.nama_pemilik ?: "-")
                        HorizontalDivider()
                        MedisRow("Hewan", "${item.nama_hewan ?: "-"} (${item.jenis_hewan ?: "-"})")
                        HorizontalDivider()
                        MedisRow("Layanan", item.nama_layanan ?: "-")
                        HorizontalDivider()
                        MedisBlock("Diagnosa", item.diagnosa)
                        HorizontalDivider()
                        MedisBlock("Tindakan", item.tindakan)
                        HorizontalDivider()
                        MedisBlock("Resep Obat", item.resep?.ifBlank { "-" } ?: "-")
                        HorizontalDivider()
                        MedisBlock("Catatan Dokter", item.catatan?.ifBlank { "-" } ?: "-")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                PawCareButton(
                    text = "Export ke File TXT",
                    onClick = {
                        val result = TxtExportHelper.exportRekamMedisToTxt(context, item)
                        result.onSuccess { msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }.onFailure { err ->
                            Toast.makeText(
                                context,
                                "Gagal export: ${err.localizedMessage}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(12.dp))

                    PawCareOutlinedButton(
                        text = "Edit Rekam Medis",
                        onClick = { onNavigateToEdit(item.id) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PawCareButton(
                        text = "Hapus Rekam Medis",
                        onClick = { showDeleteDialog = true },
                        containerColor = MaterialTheme.colorScheme.error,
                        isLoading = actionState is UiState.Loading,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun MedisRow(label: String, value: String) {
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

@Composable
private fun MedisBlock(label: String, content: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}