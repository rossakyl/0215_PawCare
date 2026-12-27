package com.example.pawcare.ui.screens.pemilik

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.pawcare.data.model.pemilik.UserModel
import com.example.pawcare.ui.components.EmptyStateView
import com.example.pawcare.ui.components.ErrorStateView
import com.example.pawcare.ui.components.SearchBarField
import com.example.pawcare.ui.navigation.AdminBottomBar
import com.example.pawcare.ui.navigation.Screen
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.auth.AuthViewModel
import com.example.pawcare.viewmodel.pemilik.PemilikAdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PemilikListScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    pemilikAdminViewModel: PemilikAdminViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onLoggedOut: () -> Unit
) {
    val pemilikListState by pemilikAdminViewModel.pemilikListState.collectAsState()
    val searchQuery by pemilikAdminViewModel.searchQuery.collectAsState()

    LaunchedEffect(Unit) {
        pemilikAdminViewModel.loadPemilikList()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Pemilik Hewan") },
                actions = {
                    IconButton(onClick = { authViewModel.logout(onLoggedOut) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout Admin"
                        )
                    }
                }
            )
        },
        bottomBar = {
            AdminBottomBar(navController = navController, currentRoute = Screen.PemilikList.route)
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
                onQueryChange = { pemilikAdminViewModel.loadPemilikList(it) },
                placeholder = "Cari nama atau email pemilik..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val state = pemilikListState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    ErrorStateView(
                        message = state.message,
                        onRetry = { pemilikAdminViewModel.loadPemilikList() }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            message = "Belum ada pemilik terdaftar",
                            subtitle = "Data akun pemilik hewan yang mendaftar akan tampil di sini"
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.data, key = { it.id }) { pemilik ->
                                PemilikCardItem(
                                    pemilik = pemilik,
                                    onClick = { onNavigateToDetail(pemilik.id) }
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
private fun PemilikCardItem(
    pemilik: UserModel,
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pemilik.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = pemilik.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "No. HP: ${pemilik.no_hp?.ifBlank { "-" } ?: "-"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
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