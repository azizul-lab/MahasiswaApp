
package com.example.mahasiswaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mahasiswaapp.data.Mahasiswa
import com.example.mahasiswaapp.viewmodel.MahasiswaViewModel

// ═══════════════════════════════════════════════════════════════
//  MahasiswaScreen – Layar utama CRUD Data Mahasiswa
// ═══════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MahasiswaScreen(viewModel: MahasiswaViewModel) {

    val mahasiswaList by viewModel.mahasiswaList.collectAsStateWithLifecycle()
    val searchQuery   by viewModel.searchQuery.collectAsStateWithLifecycle()
    val errorMessage  by viewModel.errorMessage.collectAsStateWithLifecycle()

    var showAddDialog    by remember { mutableStateOf(false) }
    var editingMahasiswa by remember { mutableStateOf<Mahasiswa?>(null) }
    var deletingId       by remember { mutableStateOf<Long?>(null) }

    // Snackbar untuk error
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("🎓 Data Mahasiswa", fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick        = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Mahasiswa")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            // ── Search Bar ────────────────────────────────────────
            OutlinedTextField(
                value         = searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder   = { Text("Cari nama atau NIM...") },
                leadingIcon   = { Icon(Icons.Default.Search, null) },
                trailingIcon  = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, "Hapus pencarian")
                        }
                    }
                },
                modifier      = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine    = true
            )

            // ── Summary ───────────────────────────────────────────
            if (mahasiswaList.isNotEmpty()) {
                val avgIpk = mahasiswaList.map { it.ipk }.average()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors   = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier              = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total: ${mahasiswaList.size} mahasiswa",
                            style = MaterialTheme.typography.bodyMedium)
                        Text("Rata-rata IPK: ${"%.2f".format(avgIpk)}",
                            style      = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // ── List / Empty State ────────────────────────────────
            if (mahasiswaList.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.PersonOff, null,
                            modifier = Modifier.size(72.dp),
                            tint     = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            if (searchQuery.isBlank()) "Belum ada data mahasiswa"
                            else "Mahasiswa tidak ditemukan",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                        if (searchQuery.isBlank()) {
                            Text("Tap + untuk menambah data",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier            = Modifier.fillMaxSize(),
                    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(mahasiswaList, key = { it.id }) { mahasiswa ->
                        MahasiswaCard(
                            mahasiswa = mahasiswa,
                            onEdit    = { editingMahasiswa = mahasiswa },
                            onDelete  = { deletingId = mahasiswa.id }
                        )
                    }
                    item { Spacer(Modifier.height(88.dp)) }
                }
            }
        }
    }

    // ── Dialog Tambah ─────────────────────────────────────────
    if (showAddDialog) {
        InputMahasiswaDialog(
            title     = "Tambah Mahasiswa",
            onDismiss = { showAddDialog = false },
            onConfirm = { nim, nama, jurusan, ipk ->
                val success = viewModel.addMahasiswa(nim, nama, jurusan, ipk)
                if (success) showAddDialog = false
            }
        )
    }

    // ── Dialog Edit ───────────────────────────────────────────
    editingMahasiswa?.let { mhs ->
        InputMahasiswaDialog(
            title          = "Edit Mahasiswa",
            initialNim     = mhs.nim,
            initialNama    = mhs.nama,
            initialJurusan = mhs.jurusan,
            initialIpk     = mhs.ipk.toString(),
            onDismiss      = { editingMahasiswa = null },
            onConfirm      = { nim, nama, jurusan, ipk ->
                val success = viewModel.updateMahasiswa(
                    mhs.copy(nim = nim, nama = nama, jurusan = jurusan, ipk = ipk)
                )
                if (success) editingMahasiswa = null
            }
        )
    }

    // ── Dialog Konfirmasi Hapus ───────────────────────────────
    deletingId?.let { id ->
        val nama = mahasiswaList.find { it.id == id }?.nama ?: ""
        AlertDialog(
            onDismissRequest = { deletingId = null },
            icon    = { Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error) },
            title   = { Text("Hapus Data?") },
            text    = { Text("Data mahasiswa \"$nama\" akan dihapus permanen. Yakin?") },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteMahasiswa(id); deletingId = null },
                    colors  = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { deletingId = null }) { Text("Batal") }
            }
        )
    }
}

// ═══════════════════════════════════════════════════════════════
//  MahasiswaCard – Kartu data mahasiswa
// ═══════════════════════════════════════════════════════════════
@Composable
fun MahasiswaCard(
    mahasiswa: Mahasiswa,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    // Warna badge IPK
    val ipkColor = when {
        mahasiswa.ipk >= 3.5 -> MaterialTheme.colorScheme.tertiary
        mahasiswa.ipk >= 3.0 -> MaterialTheme.colorScheme.primary
        mahasiswa.ipk >= 2.5 -> MaterialTheme.colorScheme.secondary
        else                 -> MaterialTheme.colorScheme.error
    }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier          = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar inisial
            Surface(
                modifier = Modifier.size(48.dp),
                shape    = MaterialTheme.shapes.medium,
                color    = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text       = mahasiswa.nama.take(1).uppercase(),
                        style      = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Info mahasiswa
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = mahasiswa.nama,
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text  = mahasiswa.nim,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Text(
                    text  = mahasiswa.jurusan,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            // IPK Badge
            Surface(
                color = ipkColor.copy(alpha = 0.15f),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text      = "${"%.2f".format(mahasiswa.ipk)}",
                    modifier  = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style     = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color     = ipkColor
                )
            }

            // Tombol aksi
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Edit, "Edit",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, "Hapus",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  InputMahasiswaDialog – Dialog untuk tambah / edit
// ═══════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputMahasiswaDialog(
    title: String,
    initialNim: String     = "",
    initialNama: String    = "",
    initialJurusan: String = "",
    initialIpk: String     = "",
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Double) -> Unit
) {
    var nim      by remember { mutableStateOf(initialNim) }
    var nama     by remember { mutableStateOf(initialNama) }
    var jurusan  by remember { mutableStateOf(initialJurusan) }
    var ipkStr   by remember { mutableStateOf(initialIpk) }

    var nimError     by remember { mutableStateOf(false) }
    var namaError    by remember { mutableStateOf(false) }
    var jurusanError by remember { mutableStateOf(false) }
    var ipkError     by remember { mutableStateOf(false) }

    // Pilihan jurusan
    val jurusanOptions = listOf(
        "Sistem Informasi", "Teknik Informatika", "Ilmu Komputer",
        "Teknik Elektro", "Manajemen Informatika"
    )
    var jurusanExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                // ── NIM ───────────────────────────────────────────
                OutlinedTextField(
                    value          = nim,
                    onValueChange  = { nim = it; nimError = false },
                    label          = { Text("NIM *") },
                    isError        = nimError,
                    supportingText = if (nimError) {{ Text("NIM tidak boleh kosong") }} else null,
                    modifier       = Modifier.fillMaxWidth(),
                    singleLine     = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                // ── Nama ──────────────────────────────────────────
                OutlinedTextField(
                    value          = nama,
                    onValueChange  = { nama = it; namaError = false },
                    label          = { Text("Nama Lengkap *") },
                    isError        = namaError,
                    supportingText = if (namaError) {{ Text("Nama tidak boleh kosong") }} else null,
                    modifier       = Modifier.fillMaxWidth(),
                    singleLine     = true
                )

                // ── Jurusan (Dropdown) ────────────────────────────
                ExposedDropdownMenuBox(
                    expanded         = jurusanExpanded,
                    onExpandedChange = { jurusanExpanded = it }
                ) {
                    OutlinedTextField(
                        value             = jurusan,
                        onValueChange     = { jurusan = it; jurusanError = false },
                        label             = { Text("Jurusan *") },
                        isError           = jurusanError,
                        supportingText    = if (jurusanError) {{ Text("Jurusan tidak boleh kosong") }} else null,
                        trailingIcon      = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jurusanExpanded) },
                        modifier          = Modifier.fillMaxWidth().menuAnchor(),
                        singleLine        = true
                    )
                    ExposedDropdownMenu(
                        expanded         = jurusanExpanded,
                        onDismissRequest = { jurusanExpanded = false }
                    ) {
                        jurusanOptions.forEach { option ->
                            DropdownMenuItem(
                                text    = { Text(option) },
                                onClick = {
                                    jurusan         = option
                                    jurusanExpanded = false
                                    jurusanError    = false
                                }
                            )
                        }
                    }
                }

                // ── IPK ───────────────────────────────────────────
                OutlinedTextField(
                    value          = ipkStr,
                    onValueChange  = { ipkStr = it; ipkError = false },
                    label          = { Text("IPK (0.00 - 4.00) *") },
                    isError        = ipkError,
                    supportingText = if (ipkError) {{ Text("IPK harus antara 0.00 - 4.00") }} else null,
                    modifier       = Modifier.fillMaxWidth(),
                    singleLine     = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                // Validasi
                nimError     = nim.isBlank()
                namaError    = nama.isBlank()
                jurusanError = jurusan.isBlank()
                val ipkVal   = ipkStr.toDoubleOrNull()
                ipkError     = ipkVal == null || ipkVal < 0.0 || ipkVal > 4.0

                if (!nimError && !namaError && !jurusanError && !ipkError) {
                    onConfirm(nim.trim(), nama.trim(), jurusan.trim(), ipkVal!!)
                }
            }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
