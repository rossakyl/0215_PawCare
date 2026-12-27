package com.example.pawcare.ui.screens.pemilik

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.pawcare.ui.components.ConfirmDeleteDialog
import com.example.pawcare.ui.components.ErrorStateView
import com.example.pawcare.ui.components.PawCareButton
import com.example.pawcare.ui.components.PawCareOutlinedButton
import com.example.pawcare.ui.navigation.OwnerBottomBar
import com.example.pawcare.ui.navigation.Screen
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.auth.AuthViewModel
import com.example.pawcare.viewmodel.pemilik.ProfilViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    profilViewModel: ProfilViewModel,
    onNavigateToEditProfil: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val context = LocalContext.current
    val profilState by profilViewModel.profilState.collectAsState()
    val actionState by profilViewModel.actionState.collectAsState()
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        profilViewModel.loadProfil()
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                profilViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    if (showDeleteAccountDialog) {
        ConfirmDeleteDialog(
            title = "Hapus Akun Permanen",
            message = "Semua data profil dan hewan Anda akan dihapus. Tindakan ini tidak dapat dibatalkan. Lanjutkan?",
            confirmText = "Hapus Akun",
            onConfirm = {
                showDeleteAccountDialog = false
                profilViewModel.deleteProfil {
                    Toast.makeText(context, "Akun berhasil dihapus", Toast.LENGTH_SHORT).show()
                    profilViewModel.resetActionState()
                    onLoggedOut()
                }
            },
            onDismiss = { showDeleteAccountDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Profil Saya") })
        },
        bottomBar = {
            OwnerBottomBar(navController = navController, currentRoute = Screen.Profil.route)
        }
    ) { innerPadding ->
        when (val state = profilState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorStateView(
                        message = state.message,
                        onRetry = { profilViewModel.loadProfil() }
                    )
                }
            }
            is UiState.Success -> {
                val user = state.data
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
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = user.nama,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ProfilInfoRow("Nama Lengkap", user.nama)
                            HorizontalDivider()
                            ProfilInfoRow("Email", user.email)
                            HorizontalDivider()
                            ProfilInfoRow("Nomor HP", user.no_hp?.ifBlank { "-" } ?: "-")
                            HorizontalDivider()
                            ProfilInfoRow("Peran Akun", user.role.uppercase())
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    PawCareButton(
                        text = "Edit Profil",
                        onClick = onNavigateToEditProfil,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PawCareOutlinedButton(
                        text = "Keluar (Logout)",
                        onClick = { authViewModel.logout(onLoggedOut) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PawCareButton(
                        text = "Hapus Akun",
                        onClick = { showDeleteAccountDialog = true },
                        containerColor = MaterialTheme.colorScheme.error,
                        isLoading = actionState is UiState.Loading,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            is UiState.Idle -> Unit
        }
    }
}

@Composable
private fun ProfilInfoRow(label: String, value: String) {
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