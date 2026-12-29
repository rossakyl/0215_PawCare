package com.example.pawcare.ui.screens.hewan

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pawcare.ui.components.PawCareButton
import com.example.pawcare.ui.components.PawCareTextField
import com.example.pawcare.util.ImageStorageHelper
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.hewan.HewanViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    hewanId: Int,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val hewanListState by hewanViewModel.hewanListState.collectAsState()
    val actionState by hewanViewModel.actionState.collectAsState()

    val hewan = (hewanListState as? UiState.Success)?.data?.find { it.id == hewanId }

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var umurText by remember { mutableStateOf("") }
    var beratText by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf<String?>(null) }
    var initialized by remember { mutableStateOf(false) }
    var namaError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(hewan) {
        if (hewan != null && !initialized) {
            nama = hewan.nama
            jenis = hewan.jenis
            umurText = hewan.umur?.toString() ?: ""
            beratText = hewan.berat?.toString() ?: ""
            photoPath = hewan.foto
            initialized = true
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val path = ImageStorageHelper.saveImageToInternalStorage(context, uri)
            if (path != null) {
                photoPath = path
            } else {
                Toast.makeText(context, "Gagal memperbarui foto", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                hewanViewModel.resetActionState()
                onNavigateBack()
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                hewanViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Data Hewan") },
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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (!photoPath.isNullOrBlank()) {
                    val imageModel: Any = if (photoPath!!.startsWith("http")) photoPath!! else File(photoPath!!)
                    AsyncImage(
                        model = imageModel,
                        contentDescription = "Foto Hewan",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "Ubah Foto",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Ubah Foto",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            PawCareTextField(
                value = nama,
                onValueChange = { input ->
                    // Hanya mengizinkan huruf dan spasi (angka/simbol ditolak)
                    if (input.all { it.isLetter() || it.isWhitespace() }) {
                        nama = input
                        namaError = null
                    } else {
                        namaError = "Nama hewan hanya boleh berisi huruf dan spasi"
                    }
                },
                label = "Nama Hewan *",
                placeholder = "Contoh: Mochi (tanpa angka/simbol)",
                errorMessage = namaError
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = "Jenis Hewan *"
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = umurText,
                onValueChange = { umurText = it.filter { c -> c.isDigit() } },
                label = "Umur (Bulan)",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = beratText,
                onValueChange = { beratText = it },
                label = "Berat Badan (kg)",
                keyboardType = KeyboardType.Decimal
            )

            Spacer(modifier = Modifier.height(28.dp))

            PawCareButton(
                text = "Simpan Perubahan",
                onClick = {
                    val trimmedNama = nama.trim()
                    if (trimmedNama.isBlank() || !trimmedNama.matches(Regex("^[a-zA-Z\\s]+$"))) {
                        namaError = "Nama hewan wajib diisi dan hanya boleh berisi huruf"
                        return@PawCareButton
                    }

                    val umur = umurText.toIntOrNull()
                    val berat = beratText.replace(",", ".").toDoubleOrNull()
                    hewanViewModel.updateHewan(hewanId, nama, jenis, umur, berat, photoPath)
                },
                isLoading = actionState is UiState.Loading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}