package com.example.pawcare.ui.screens.reservasi

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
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
import com.example.pawcare.viewmodel.reservasi.ReservasiOwnerViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditReservasiScreen(
    reservasiId: Int,
    reservasiViewModel: ReservasiOwnerViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val reservasiListState by reservasiViewModel.reservasiListState.collectAsState()
    val actionState by reservasiViewModel.actionState.collectAsState()

    val reservasi = (reservasiListState as? UiState.Success)?.data?.find { it.id == reservasiId }

    var tanggal by remember { mutableStateOf("") }
    var jam by remember { mutableStateOf("") }
    var keluhan by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val jamPresets = listOf("09:00", "10:00", "11:00", "13:00", "14:00", "15:00", "16:00")

    LaunchedEffect(reservasi) {
        if (reservasi != null && !initialized) {
            tanggal = reservasi.tanggal
            jam = reservasi.jam.take(5)
            keluhan = reservasi.keluhan
            initialized = true
        }
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                reservasiViewModel.resetActionState()
                onNavigateBack()
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                reservasiViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        tanggal = sdf.format(Date(millis))
                    }
                    showDatePicker = false
                }) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Reservasi") },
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
            Box(modifier = Modifier.fillMaxWidth()) {
                PawCareTextField(
                    value = tanggal,
                    onValueChange = {},
                    label = "Tanggal Kunjungan *",
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(imageVector = Icons.Default.DateRange, contentDescription = "Pilih Tanggal")
                        }
                    }
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showDatePicker = true }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Jam Kunjungan *",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                jamPresets.forEach { slot ->
                    FilterChip(
                        selected = jam == slot,
                        onClick = { jam = slot },
                        label = { Text(slot) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = keluhan,
                onValueChange = { keluhan = it },
                label = "Keluhan *",
                singleLine = false,
                minLines = 3
            )

            Spacer(modifier = Modifier.height(28.dp))

            PawCareButton(
                text = "Simpan Perubahan",
                onClick = {
                    reservasiViewModel.updateReservasi(reservasiId, tanggal, jam, keluhan)
                },
                isLoading = actionState is UiState.Loading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}