package com.example.pawcare.ui.screens.rekam_medis

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.pawcare.ui.components.PawCareButton
import com.example.pawcare.ui.components.PawCareTextField
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.rekam_medis.RekamMedisViewModel
import com.example.pawcare.viewmodel.reservasi.ReservasiAdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRekamMedisScreen(
    initialReservasiId: Int,
    reservasiAdminViewModel: ReservasiAdminViewModel,
    rekamMedisViewModel: RekamMedisViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val reservasiListState by reservasiAdminViewModel.reservasiListState.collectAsState()
    val actionState by rekamMedisViewModel.actionState.collectAsState()

    val daftarReservasi = (reservasiListState as? UiState.Success)?.data.orEmpty()

    var selectedReservasiId by remember { mutableIntStateOf(initialReservasiId) }
    var diagnosa by remember { mutableStateOf("") }
    var tindakan by remember { mutableStateOf("") }
    var resep by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (daftarReservasi.isEmpty()) {
            reservasiAdminViewModel.loadReservasi()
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

    val selectedReservasi = daftarReservasi.find { it.id == selectedReservasiId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Input Rekam Medis") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = !dropdownExpanded }
            ) {
                val labelText = when {
                    selectedReservasi != null ->
                        "#${selectedReservasi.id} - ${selectedReservasi.nama_hewan ?: "Hewan"} (${selectedReservasi.nama_pemilik ?: "-"})"
                    selectedReservasiId > 0 -> "Reservasi #$selectedReservasiId"
                    else -> ""
                }

                PawCareTextField(
                    value = labelText,
                    onValueChange = {},
                    label = "Pilih Reservasi *",
                    placeholder = "Pilih jadwal reservasi pasien",
                    readOnly = true,
                    trailingIcon = {
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                    },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )

                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    daftarReservasi.forEach { res ->
                        DropdownMenuItem(
                            text = {
                                Text("#${res.id} • ${res.nama_hewan ?: "Hewan"} (${res.nama_layanan ?: "-"})")
                            },
                            onClick = {
                                selectedReservasiId = res.id
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = diagnosa,
                onValueChange = { diagnosa = it },
                label = "Diagnosa Dokter *",
                placeholder = "Hasil diagnosa pemeriksaan...",
                singleLine = false,
                minLines = 2
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = tindakan,
                onValueChange = { tindakan = it },
                label = "Tindakan Medis *",
                placeholder = "Tindakan / perawatan yang diberikan...",
                singleLine = false,
                minLines = 2
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = resep,
                onValueChange = { resep = it },
                label = "Resep Obat (Opsional)",
                placeholder = "Nama obat dan aturan pakai...",
                singleLine = false,
                minLines = 2
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = "Catatan Tambahan (Opsional)",
                placeholder = "Saran perawatan di rumah / jadwal kontrol...",
                singleLine = false,
                minLines = 2
            )

            Spacer(modifier = Modifier.height(28.dp))

            PawCareButton(
                text = "Simpan Rekam Medis",
                onClick = {
                    rekamMedisViewModel.createRekamMedis(
                        reservasiId = selectedReservasiId,
                        diagnosa = diagnosa,
                        tindakan = tindakan,
                        resep = resep,
                        catatan = catatan
                    )
                },
                isLoading = actionState is UiState.Loading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}