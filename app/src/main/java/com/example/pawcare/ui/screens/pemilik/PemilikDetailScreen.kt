package com.example.pawcare.ui.screens.pemilik

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pawcare.ui.components.EmptyStateView
import com.example.pawcare.ui.components.ErrorStateView
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.pemilik.PemilikAdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PemilikDetailScreen(
    pemilikId: Int,
    pemilikAdminViewModel: PemilikAdminViewModel,
    onNavigateBack: () -> Unit
) {
    val detailState by pemilikAdminViewModel.pemilikDetailState.collectAsState()

    LaunchedEffect(pemilikId) {
        pemilikAdminViewModel.loadPemilikDetail(pemilikId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Pemilik & Hewan") },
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
        when (val state = detailState) {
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
                        onRetry = { pemilikAdminViewModel.loadPemilikDetail(pemilikId) }
                    )
                }
            }
            is UiState.Success -> {
                val pemilik = state.data
                val daftarHewan = pemilik.hewan.orEmpty()

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Informasi Pemilik",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                HorizontalDivider()
                                PemilikDetailRow("Nama", pemilik.nama)
                                PemilikDetailRow("Email", pemilik.email)
                                PemilikDetailRow("No. HP", pemilik.no_hp?.ifBlank { "-" } ?: "-")
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Daftar Hewan Peliharaan (${daftarHewan.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (daftarHewan.isEmpty()) {
                        item {
                            EmptyStateView(
                                message = "Belum ada hewan terdaftar",
                                subtitle = "Pemilik ini belum menambahkan data hewan"
                            )
                        }
                    } else {
                        items(daftarHewan, key = { it.id }) { hewan ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "${hewan.nama} (${hewan.jenis})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    val umur = hewan.umur?.let { "$it bln" } ?: "-"
                                    val berat = hewan.berat?.let { "$it kg" } ?: "-"
                                    Text(
                                        text = "Umur: $umur  •  Berat: $berat",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
            is UiState.Idle -> Unit
        }
    }
}

@Composable
private fun PemilikDetailRow(label: String, value: String) {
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