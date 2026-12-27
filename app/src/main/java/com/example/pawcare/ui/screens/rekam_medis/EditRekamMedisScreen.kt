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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.pawcare.ui.components.PawCareButton
import com.example.pawcare.ui.components.PawCareTextField
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.rekam_medis.RekamMedisViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRekamMedisScreen(
    rekamMedisId: Int,
    rekamMedisViewModel: RekamMedisViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val listState by rekamMedisViewModel.rekamMedisListState.collectAsState()
    val actionState by rekamMedisViewModel.actionState.collectAsState()

    val item = (listState as? UiState.Success)?.data?.find { it.id == rekamMedisId }

    var diagnosa by remember { mutableStateOf("") }
    var tindakan by remember { mutableStateOf("") }
    var resep by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(item) {
        if (item != null && !initialized) {
            diagnosa = item.diagnosa
            tindakan = item.tindakan
            resep = item.resep ?: ""
            catatan = item.catatan ?: ""
            initialized = true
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Rekam Medis") },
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
            PawCareTextField(
                value = diagnosa,
                onValueChange = { diagnosa = it },
                label = "Diagnosa Dokter *",
                singleLine = false,
                minLines = 2
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = tindakan,
                onValueChange = { tindakan = it },
                label = "Tindakan Medis *",
                singleLine = false,
                minLines = 2
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = resep,
                onValueChange = { resep = it },
                label = "Resep Obat (Opsional)",
                singleLine = false,
                minLines = 2
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = "Catatan Tambahan (Opsional)",
                singleLine = false,
                minLines = 2
            )

            Spacer(modifier = Modifier.height(28.dp))

            PawCareButton(
                text = "Simpan Perubahan",
                onClick = {
                    rekamMedisViewModel.updateRekamMedis(
                        id = rekamMedisId,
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