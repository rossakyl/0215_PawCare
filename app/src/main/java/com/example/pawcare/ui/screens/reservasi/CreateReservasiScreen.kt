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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.pawcare.ui.components.PawCareButton
import com.example.pawcare.ui.components.PawCareTextField
import com.example.pawcare.ui.screens.layanan.formatRupiah
import com.example.pawcare.util.UiState
import com.example.pawcare.viewmodel.hewan.HewanViewModel
import com.example.pawcare.viewmodel.layanan.LayananViewModel
import com.example.pawcare.viewmodel.reservasi.ReservasiOwnerViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateReservasiScreen(
    initialLayananId: Int,
    hewanViewModel: HewanViewModel,
    layananViewModel: LayananViewModel,
    reservasiViewModel: ReservasiOwnerViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val hewanListState by hewanViewModel.hewanListState.collectAsState()
    val layananListState by layananViewModel.layananListState.collectAsState()
    val actionState by reservasiViewModel.actionState.collectAsState()

    val daftarHewan = (hewanListState as? UiState.Success)?.data.orEmpty()
    val daftarLayanan = (layananListState as? UiState.Success)?.data.orEmpty()

    var selectedHewanId by remember { mutableIntStateOf(-1) }
    var selectedLayananId by remember { mutableIntStateOf(initialLayananId) }
    var tanggal by remember { mutableStateOf("") }
    var jam by remember { mutableStateOf("") }
    var keluhan by remember { mutableStateOf("") }

    var hewanExpanded by remember { mutableStateOf(false) }
    var layananExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val jamPresets = listOf("09:00", "10:00", "11:00", "13:00", "14:00", "15:00", "16:00")

    LaunchedEffect(Unit) {
        if (daftarHewan.isEmpty()) hewanViewModel.loadHewan()
        if (daftarLayanan.isEmpty()) layananViewModel.loadLayanan()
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
                        // [BARU] Reset jam jika slot terpilih sudah lewat pada tanggal baru (hari ini)
                        if (jam.isNotBlank() && isSlotPassed(tanggal, jam)) {
                            jam = ""
                        }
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

    val selectedHewan = daftarHewan.find { it.id == selectedHewanId }
    val selectedLayanan = daftarLayanan.find { it.id == selectedLayananId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buat Reservasi Baru") },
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
            ExposedDropdownMenuBox(
                expanded = hewanExpanded,
                onExpandedChange = { hewanExpanded = !hewanExpanded }
            ) {
                PawCareTextField(
                    value = selectedHewan?.let { "${it.nama} (${it.jenis})" } ?: "",
                    onValueChange = {},
                    label = "Pilih Hewan Peliharaan *",
                    placeholder = if (daftarHewan.isEmpty()) "Belum ada data hewan" else "Pilih hewan",
                    readOnly = true,
                    trailingIcon = {
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                    },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = hewanExpanded,
                    onDismissRequest = { hewanExpanded = false }
                ) {
                    if (daftarHewan.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Tambahkan hewan di tab Hewan terlebih dahulu") },
                            onClick = { hewanExpanded = false }
                        )
                    } else {
                        daftarHewan.forEach { hewan ->
                            DropdownMenuItem(
                                text = { Text("${hewan.nama} (${hewan.jenis})") },
                                onClick = {
                                    selectedHewanId = hewan.id
                                    hewanExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ExposedDropdownMenuBox(
                expanded = layananExpanded,
                onExpandedChange = { layananExpanded = !layananExpanded }
            ) {
                PawCareTextField(
                    value = selectedLayanan?.let { "${it.nama} - ${formatRupiah(it.estimasi_tarif)}" } ?: "",
                    onValueChange = {},
                    label = "Pilih Layanan Klinik *",
                    placeholder = "Pilih layanan",
                    readOnly = true,
                    trailingIcon = {
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                    },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = layananExpanded,
                    onDismissRequest = { layananExpanded = false }
                ) {
                    daftarLayanan.forEach { layanan ->
                        DropdownMenuItem(
                            text = { Text("${layanan.nama} (${formatRupiah(layanan.estimasi_tarif)})") },
                            onClick = {
                                selectedLayananId = layanan.id
                                layananExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                PawCareTextField(
                    value = if (tanggal.isNotBlank()) formatTanggalIndo(tanggal) else "", // Tampilkan format rapi (mis. 29 Des 2026)
                    onValueChange = {},
                    label = "Tanggal Kunjungan *",
                    placeholder = "Pilih tanggal kunjungan",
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
                text = "Pilih Jam Kunjungan *",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                jamPresets.forEach { slot ->
                    val passed = isSlotPassed(tanggal, slot)
                    FilterChip(
                        selected = jam == slot,
                        onClick = { jam = slot },
                        enabled = !passed, // Nonaktifkan slot yang sudah lewat
                        label = { Text(slot) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            PawCareTextField(
                value = keluhan,
                onValueChange = { keluhan = it },
                label = "Keluhan / Catatan Kondisi Hewan *",
                placeholder = "Jelaskan gejala atau kebutuhan perawatan hewan...",
                singleLine = false,
                minLines = 3
            )

            Spacer(modifier = Modifier.height(28.dp))

            PawCareButton(
                text = "Kirim Reservasi",
                onClick = {
                    if (jam.isBlank()) {
                        Toast.makeText(context, "Pilih jam kunjungan yang tersedia", Toast.LENGTH_SHORT).show()
                        return@PawCareButton
                    }
                    reservasiViewModel.createReservasi(
                        hewanId = selectedHewanId,
                        layananId = selectedLayananId,
                        tanggal = tanggal,
                        jam = jam,
                        keluhan = keluhan
                    )
                },
                isLoading = actionState is UiState.Loading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}