package com.example.pawcare.ui.screens.hewan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.pawcare.data.model.hewan.HewanModel
import com.example.pawcare.ui.components.EmptyStateView
import com.example.pawcare.ui.components.ErrorStateView
import com.example.pawcare.ui.components.SearchBarField
import com.example.pawcare.ui.navigation.OwnerBottomBar
import com.example.pawcare.ui.navigation.Screen
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.hewan.HewanViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    navController: NavController,
    hewanViewModel: HewanViewModel,
    onNavigateToAddHewan: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val hewanListState by hewanViewModel.hewanListState.collectAsState()
    val searchQuery by hewanViewModel.searchQuery.collectAsState()

    LaunchedEffect(Unit) {
        hewanViewModel.loadHewan()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Hewan Peliharaan Saya") })
        },
        bottomBar = {
            OwnerBottomBar(navController = navController, currentRoute = Screen.HewanList.route)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddHewan,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah Hewan",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            SearchBarField(
                query = searchQuery,
                onQueryChange = { hewanViewModel.loadHewan(it) },
                placeholder = "Cari nama atau jenis hewan..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val state = hewanListState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    ErrorStateView(
                        message = state.message,
                        onRetry = { hewanViewModel.loadHewan() }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            message = "Belum ada data hewan",
                            subtitle = "Tekan tombol + di kanan bawah untuk menambahkan hewan peliharaan"
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 80.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.data, key = { it.id }) { hewan ->
                                HewanCardItem(
                                    hewan = hewan,
                                    onClick = { onNavigateToDetail(hewan.id) }
                                )
                            }
                        }
                    }
                }
                is UiState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun HewanCardItem(
    hewan: HewanModel,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!hewan.foto.isNullOrBlank()) {
                val imageModel: Any = if (hewan.foto.startsWith("http")) hewan.foto else File(hewan.foto)
                AsyncImage(
                    model = imageModel,
                    contentDescription = hewan.nama,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Pets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = hewan.jenis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                val umurText = hewan.umur?.let { "$it bln" } ?: "-"
                val beratText = hewan.berat?.let { "$it kg" } ?: "-"
                Text(
                    text = "Umur: $umurText  •  Berat: $beratText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}