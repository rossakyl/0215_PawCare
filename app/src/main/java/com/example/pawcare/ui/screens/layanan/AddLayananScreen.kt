package com.example.pawcare.ui.screens.layanan

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pawcare.ui.components.PawCareButton
import com.example.pawcare.ui.components.PawCareTextField
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.layanan.LayananViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddLayananScreen(
    layananViewModel: LayananViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var nama by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var tarifText by remember { mutableStateOf("") }

    val kategoriPresets = listOf("Pemeriksaan", "Vaksinasi", "Grooming", "Sterilisasi", "Rawat Inap")
    val actionState by layananViewModel.actionState.collectAsState()

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                layananViewModel.resetActionState()
                onNavigateBack()
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                layananViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Layanan") },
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
                value = nama,
                onValueChange = { nama = it },
                label = "Nama Layanan *",
                placeholder = "Contoh: Vaksinasi Rabies"
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = kategori,
                onValueChange = { kategori = it },
                label = "Kategori Layanan *",
                placeholder = "Contoh: Vaksinasi"
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                kategoriPresets.forEach { item ->
                    FilterChip(
                        selected = kategori.equals(item, ignoreCase = true),
                        onClick = { kategori = item },
                        label = { Text(item) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = tarifText,
                onValueChange = { tarifText = it.filter { c -> c.isDigit() } },
                label = "Estimasi Tarif (Rp) *",
                placeholder = "Contoh: 150000",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = "Deskripsi (Opsional)",
                placeholder = "Keterangan singkat layanan...",
                singleLine = false,
                minLines = 3
            )

            Spacer(modifier = Modifier.height(28.dp))

            PawCareButton(
                text = "Simpan Layanan",
                onClick = {
                    val tarif = tarifText.toDoubleOrNull() ?: 0.0
                    layananViewModel.createLayanan(nama, kategori, deskripsi, tarif)
                },
                isLoading = actionState is UiState.Loading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}