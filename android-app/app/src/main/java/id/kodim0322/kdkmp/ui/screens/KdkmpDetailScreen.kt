package id.kodim0322.kdkmp.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.kodim0322.kdkmp.data.model.KdkmpDetail
import id.kodim0322.kdkmp.data.model.ManagerData
import id.kodim0322.kdkmp.data.model.Sarpras1Data

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KdkmpDetailScreen(
    detail: KdkmpDetail?,
    isLoading: Boolean,
    statusMessage: String?,
    onBack: () -> Unit,
    onSaveManager: (ManagerData) -> Unit,
    onSaveSarpras1: (Sarpras1Data) -> Unit,
    onUploadFile: (kategori: String, uri: Uri) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Manager", "Sarpras", "Logistik", "Drive")
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(detail?.namaKdkmp ?: "Memuat...", fontWeight = FontWeight.Bold)
                        if (detail != null) {
                            Text(
                                "${detail.koramil} • ${detail.kecamatan}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title) }
                    )
                }
            }

            if (statusMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Text(statusMessage, modifier = Modifier.padding(10.dp))
                }
            }

            if (isLoading && detail == null) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(modifier = Modifier.padding(24.dp))
                }
                return@Column
            }

            if (detail != null) {
                when (selectedTab) {
                    0 -> ManagerTab(detail.manager ?: ManagerData(), isLoading, onSaveManager)
                    1 -> SarprasTab(detail.sarpras1 ?: Sarpras1Data(), isLoading, onSaveSarpras1)
                    2 -> LogistikTab(detail)
                    3 -> DriveTab(
                        detail = detail,
                        isUploading = isLoading,
                        onUpload = onUploadFile,
                        onOpenUrl = { url ->
                            if (url.isNotBlank()) {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ManagerTab(
    initial: ManagerData,
    isLoading: Boolean,
    onSave: (ManagerData) -> Unit
) {
    var statusMgr by remember(initial) { mutableStateOf(initial.statusManager) }
    var namaMgr by remember(initial) { mutableStateOf(initial.namaManager) }
    var hpMgr by remember(initial) { mutableStateOf(initial.noHpManager) }
    var namaBabinsa by remember(initial) { mutableStateOf(initial.namaBabinsa) }
    var hpBabinsa by remember(initial) { mutableStateOf(initial.noHpBabinsa) }
    var koordinat by remember(initial) { mutableStateOf(initial.koordinat) }
    var ket by remember(initial) { mutableStateOf(initial.keterangan) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(statusMgr, { statusMgr = it }, label = { Text("Status Manager (Ada/Tidak Ada)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(namaMgr, { namaMgr = it }, label = { Text("Nama Manager") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(hpMgr, { hpMgr = it }, label = { Text("No HP Manager") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(namaBabinsa, { namaBabinsa = it }, label = { Text("Nama Babinsa") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(hpBabinsa, { hpBabinsa = it }, label = { Text("No HP Babinsa") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(koordinat, { koordinat = it }, label = { Text("Koordinat") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(ket, { ket = it }, label = { Text("Keterangan") }, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                onSave(
                    initial.copy(
                        statusManager = statusMgr,
                        namaManager = namaMgr,
                        noHpManager = hpMgr,
                        namaBabinsa = namaBabinsa,
                        noHpBabinsa = hpBabinsa,
                        koordinat = koordinat,
                        keterangan = ket
                    )
                )
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoading) "Menyimpan..." else "Simpan ke Google Sheets")
        }
    }
}

@Composable
private fun SarprasTab(
    initial: Sarpras1Data,
    isLoading: Boolean,
    onSave: (Sarpras1Data) -> Unit
) {
    var statusOp by remember(initial) { mutableStateOf(initial.statusOperasional) }
    var rak by remember(initial) { mutableStateOf(initial.rakStatus) }
    var rakKet by remember(initial) { mutableStateOf(initial.rakKet) }
    var mebel by remember(initial) { mutableStateOf(initial.mebelStatus) }
    var cctv by remember(initial) { mutableStateOf(initial.cctvStatus) }
    var kasir by remember(initial) { mutableStateOf(initial.kasirStatus) }
    var internet by remember(initial) { mutableStateOf(initial.internetStatus) }
    var ac by remember(initial) { mutableStateOf(initial.acStatus) }
    var listrik by remember(initial) { mutableStateOf(initial.listrikStatus) }
    var air by remember(initial) { mutableStateOf(initial.airStatus) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(statusOp, { statusOp = it }, label = { Text("Status Operasional (Sudah/Siap/Belum)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(rak, { rak = it }, label = { Text("Rak (Ada/Tidak Ada)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(rakKet, { rakKet = it }, label = { Text("Keterangan Rak") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(mebel, { mebel = it }, label = { Text("Mebel (Ada/Tidak Ada)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(cctv, { cctv = it }, label = { Text("CCTV (Ada/Tidak Ada)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(kasir, { kasir = it }, label = { Text("Mesin Kasir (Ada/Tidak Ada)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(internet, { internet = it }, label = { Text("Internet (Ada/Tidak Ada)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(ac, { ac = it }, label = { Text("AC (Ada/Tidak Ada)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(listrik, { listrik = it }, label = { Text("Daya Listrik") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(air, { air = it }, label = { Text("Air (Ada/Tidak Ada)") }, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                onSave(
                    initial.copy(
                        statusOperasional = statusOp,
                        rakStatus = rak,
                        rakKet = rakKet,
                        mebelStatus = mebel,
                        cctvStatus = cctv,
                        kasirStatus = kasir,
                        internetStatus = internet,
                        acStatus = ac,
                        listrikStatus = listrik,
                        airStatus = air
                    )
                )
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoading) "Menyimpan..." else "Simpan Sarpras ke Sheets")
        }
    }
}

@Composable
private fun LogistikTab(detail: KdkmpDetail) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        InfoCard("POS", "Status: ${detail.pos?.status ?: "-"}\nVersi: ${detail.pos?.versi ?: "-"}\nTgl Aktifasi: ${detail.pos?.tanggalAktifasi ?: "-"}")
        InfoCard("LPG 3KG", "Status: ${detail.lpg?.status ?: "-"}\nTahap 1: ${detail.lpg?.tahap1Jumlah ?: "-"} (${detail.lpg?.tahap1Tanggal ?: "-"})\nKet: ${detail.lpg?.keterangan ?: "-"}")
        InfoCard("Beras SPHP", "Status: ${detail.beras?.status ?: "-"}\nTahap 1: ${detail.beras?.tahap1Jumlah ?: "-"} (${detail.beras?.tahap1Tanggal ?: "-"})\nKet: ${detail.beras?.keterangan ?: "-"}")
        InfoCard("Pupuk", "Status: ${detail.pupuk?.status ?: "-"}\nTahap 1: ${detail.pupuk?.tahap1Jumlah ?: "-"} (${detail.pupuk?.tahap1Tanggal ?: "-"})\nKet: ${detail.pupuk?.keterangan ?: "-"}")
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun DriveTab(
    detail: KdkmpDetail,
    isUploading: Boolean,
    onUpload: (String, Uri) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    var selectedKategori by remember { mutableStateOf("Dokumentasi_Sarpras") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onUpload(selectedKategori, uri)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Folder Target: ${detail.koramil} > ${detail.namaKdkmp}", fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedKategori == "Dokumentasi_Sarpras",
                onClick = { selectedKategori = "Dokumentasi_Sarpras" },
                label = { Text("Dokumentasi Sarpras") }
            )
            FilterChip(
                selected = selectedKategori == "Laporan",
                onClick = { selectedKategori = "Laporan" },
                label = { Text("Laporan") }
            )
        }

        Button(
            onClick = { picker.launch("*/*") },
            enabled = !isUploading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.CloudUpload, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (isUploading) "Mengunggah ke Drive..." else "Pilih & Upload ke $selectedKategori")
        }

        detail.drive?.let { drive ->
            OutlinedButton(
                onClick = { onOpenUrl(drive.linkFolderKdkmp) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Buka Folder KDKMP di Google Drive")
            }

            Text("File Dokumentasi Sarpras (${drive.filesSarpras.size})", fontWeight = FontWeight.Bold)
            drive.filesSarpras.forEach { f ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onOpenUrl(f.url) }) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(f.name, fontWeight = FontWeight.Medium)
                        Text(f.updatedAt, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Text("File Laporan (${drive.filesLaporan.size})", fontWeight = FontWeight.Bold)
            drive.filesLaporan.forEach { f ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onOpenUrl(f.url) }) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(f.name, fontWeight = FontWeight.Medium)
                        Text(f.updatedAt, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
