package com.example.pawcare.ui.screens.auth

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pawcare.ui.components.PawCareButton
import com.example.pawcare.ui.components.PawCareTextField
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.auth.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var konfirmasiPassword by remember { mutableStateOf("") }

    // State pesan error lokal untuk validasi Nama & Email
    var namaError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    val registerState by authViewModel.registerState.collectAsState()

    LaunchedEffect(registerState) {
        if (registerState is UiState.Success) {
            val msg = (registerState as UiState.Success).data
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            authViewModel.resetRegisterState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Akun Pemilik") },
                navigationIcon = {
                    IconButton(onClick = {
                        authViewModel.resetRegisterState()
                        onNavigateBack()
                    }) {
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
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PawCareTextField(
                value = nama,
                onValueChange = { input ->
                    // Hanya mengizinkan huruf dan spasi (angka tidak bisa diketik)
                    if (input.all { it.isLetter() || it.isWhitespace() }) {
                        nama = input
                        namaError = null
                    } else {
                        namaError = "Nama lengkap hanya boleh berisi huruf dan spasi"
                    }
                },
                label = "Nama Lengkap",
                placeholder = "Minimal 3 karakter (tanpa angka)",
                errorMessage = namaError
            )
            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = null // Reset error saat user mengetik ulang
                },
                label = "Email",
                placeholder = "contoh@gmail.com",
                keyboardType = KeyboardType.Email,
                errorMessage = emailError
            )
            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = noHp,
                onValueChange = { noHp = it },
                label = "Nomor HP (Opsional)",
                placeholder = "081234567890",
                keyboardType = KeyboardType.Phone
            )
            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                placeholder = "Minimal 6 karakter",
                isPassword = true
            )
            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = konfirmasiPassword,
                onValueChange = { konfirmasiPassword = it },
                label = "Konfirmasi Password",
                placeholder = "Ulangi password",
                isPassword = true
            )

            if (registerState is UiState.Error) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = (registerState as UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            PawCareButton(
                text = "Daftar",
                onClick = {
                    // Validasi Nama & Email sebelum memanggil authViewModel.register
                    val trimmedNama = nama.trim()
                    val trimmedEmail = email.trim().lowercase()

                    var isValid = true

                    if (trimmedNama.length < 3 || !trimmedNama.matches(Regex("^[a-zA-Z\\s]+$"))) {
                        namaError = "Nama minimal 3 karakter dan tidak boleh mengandung angka"
                        isValid = false
                    }

                    if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() || !trimmedEmail.endsWith("@gmail.com")) {
                        emailError = "Email harus menggunakan domain @gmail.com"
                        isValid = false
                    }

                    if (isValid) {
                        authViewModel.register(trimmedNama, trimmedEmail, noHp.trim(), password, konfirmasiPassword)
                    }
                },
                isLoading = registerState is UiState.Loading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Sudah punya akun?", style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = {
                    authViewModel.resetRegisterState()
                    onNavigateBack()
                }) {
                    Text("Masuk")
                }
            }
        }
    }
}