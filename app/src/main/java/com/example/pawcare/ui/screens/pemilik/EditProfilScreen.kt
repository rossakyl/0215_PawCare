package com.example.pawcare.ui.screens.pemilik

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
import com.example.pawcare.viewmodel.pemilik.ProfilViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfilScreen(
    profilViewModel: ProfilViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val profilState by profilViewModel.profilState.collectAsState()
    val actionState by profilViewModel.actionState.collectAsState()

    val currentUser = (profilState as? UiState.Success)?.data
    var nama by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser) {
        if (currentUser != null && !initialized) {
            nama = currentUser.nama
            noHp = currentUser.no_hp ?: ""
            initialized = true
        }
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                profilViewModel.resetActionState()
                onNavigateBack()
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                profilViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profil") },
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
                label = "Nama Lengkap *"
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = currentUser?.email ?: "",
                onValueChange = {},
                label = "Email",
                readOnly = true,
                enabled = false
            )

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = noHp,
                onValueChange = { noHp = it.filter { c -> c.isDigit() } },
                label = "Nomor HP",
                placeholder = "081234567890",
                keyboardType = KeyboardType.Phone
            )

            Spacer(modifier = Modifier.height(28.dp))

            PawCareButton(
                text = "Simpan Perubahan",
                onClick = { profilViewModel.updateProfil(nama, noHp) },
                isLoading = actionState is UiState.Loading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}