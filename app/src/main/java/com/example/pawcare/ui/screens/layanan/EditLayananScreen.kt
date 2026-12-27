package com.example.pawcare.ui.screens.layanan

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pawcare.ui.components.PawCareButton
import com.example.pawcare.ui.components.PawCareTextField
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.layanan.LayananViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditLayananScreen(
    layananId: Int,
    layananViewModel: LayananViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val layananListState by layananViewModel.layananListState.collectAsState()
    val actionState by layananViewModel.actionState.collectAsState()

    val layanan = (layananListState as? UiState.Success)?.data?.find { it.id == layananId }

    var nama by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var tarifText by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(layanan) {
        if (layanan != null && !initialized) {
            nama = layanan.nama
            kategori = layanan.kategori
            deskripsi = layanan.deskripsi ?: ""
            tarifText = layanan.estimasi_tarif.toLong().toString()
            initialized = true
        }
    }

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
                title = { Text("Edit Layanan") },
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
                label = "Nama Layanan *"
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = kategori,
                onValueChange = { kategori = it },
                label = "Kategori Layanan *"
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = tarifText,
                onValueChange = { tarifText = it.filter { c -> c.isDigit() } },
                label = "Estimasi Tarif (Rp) *",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = "Deskripsi (Opsional)",
                singleLine = false,
                minLines = 3
            )

            Spacer(modifier = Modifier.height(28.dp))

            PawCareButton(
                text = "Simpan Perubahan",
                onClick = {
                    val tarif = tarifText.toDoubleOrNull() ?: 0.0
                    layananViewModel.updateLayanan(layananId, nama, kategori, deskripsi, tarif)
                },
                isLoading = actionState is UiState.Loading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}