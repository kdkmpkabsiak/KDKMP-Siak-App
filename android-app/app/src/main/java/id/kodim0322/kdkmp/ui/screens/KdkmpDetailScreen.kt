package id.kodim0322.kdkmp.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.kodim0322.kdkmp.data.model.*
import id.kodim0322.kdkmp.ui.components.CleanCard
import id.kodim0322.kdkmp.ui.components.EmptyState
import id.kodim0322.kdkmp.ui.components.IconBadge
import id.kodim0322.kdkmp.ui.components.QuickOptionChips
import id.kodim0322.kdkmp.ui.components.SectionHeader
import id.kodim0322.kdkmp.ui.components.StatusPill
import id.kodim0322.kdkmp.ui.theme.KdkmpColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KdkmpDetailScreen(
    item: KdkmpItem,
    detail: KdkmpDetail?,
    isLoading: Boolean,
    isSaving: Boolean,
    statusMessage: String?,
    isErrorStatus: Boolean,
    loggedInKdkmpName: String?,
    loggedInManagerName: String?,
    onOpenLoginDialog: () -> Unit,
    onLogoutManager: () -> Unit,
    onDismissStatus: () -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    onSaveManager: (ManagerData) -> Unit,
    onSaveSarpras1: (Sarpras1Data) -> Unit,
    onSaveSarpras2: (Sarpras2Data) -> Unit,
    onSavePos: (PosData) -> Unit,
    onSaveDistribusi: (jenis: String, data: DistribusiData) -> Unit,
    onUploadFile: (kategori: String, uri: Uri) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Manager" to Icons.Rounded.ManageAccounts,
        "Sarpras" to Icons.Rounded.Inventory2,
        "Logistik" to Icons.Rounded.LocalShipping,
        "Drive" to Icons.Rounded.FolderOpen
    )
    val context = LocalContext.current

    Scaffold(
        containerColor = KdkmpColors.SurfaceBg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = KdkmpColors.CardBg,
                    titleContentColor = KdkmpColors.TextPrimary
                ),
                title = {
                    Column {
                        Text(
                            text = detail?.namaKdkmp?.ifBlank { item.namaKdkmp } ?: item.namaKdkmp,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val sub = buildString {
                            append(detail?.koramil?.ifBlank { item.koramil } ?: item.koramil)
                            val kec = detail?.kecamatan?.ifBlank { item.kecamatan } ?: item.kecamatan
                            if (kec.isNotBlank()) append(" • Kec. $kec")
                        }
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.bodySmall,
                            color = KdkmpColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh, enabled = !isLoading && !isSaving) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Muat ulang detail",
                            tint = KdkmpColors.Emerald
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val isMyUnit = (loggedInKdkmpName == item.namaKdkmp)
            if (!isMyUnit) {
                Surface(
                    color = KdkmpColors.WarningBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, null, tint = KdkmpColors.WarningFg, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Akses Edit Terbatas",
                                style = MaterialTheme.typography.titleSmall,
                                color = KdkmpColors.WarningFg,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (loggedInKdkmpName != null) "Anda login di unit '$loggedInKdkmpName'. Edit hanya diizinkan untuk unit ini." else "Belum login sebagai Manager unit ini. Tekan login untuk mengaktifkan akses edit.",
                                style = MaterialTheme.typography.bodySmall,
                                color = KdkmpColors.TextPrimary
                            )
                        }
                        Button(
                            onClick = onOpenLoginDialog,
                            colors = ButtonDefaults.buttonColors(containerColor = KdkmpColors.Emerald),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Login Unit", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            } else {
                Surface(
                    color = KdkmpColors.SuccessBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, null, tint = KdkmpColors.SuccessFg, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Akses Edit Aktif: Manager ${loggedInManagerName ?: ""} (${loggedInKdkmpName})",
                            style = MaterialTheme.typography.labelSmall,
                            color = KdkmpColors.SuccessFg,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Modern TabRow with icons
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = KdkmpColors.CardBg,
                contentColor = KdkmpColors.Emerald,
                divider = { HorizontalDivider(color = KdkmpColors.Border) }
            ) {
                tabs.forEachIndexed { idx, (title, icon) ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        selectedContentColor = KdkmpColors.Emerald,
                        unselectedContentColor = KdkmpColors.TextSecondary,
                        text = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(title, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    )
                }
            }

            if (isLoading || isSaving) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = KdkmpColors.Emerald,
                    trackColor = KdkmpColors.EmeraldSoft
                )
            }

            // Status Banner (persists cleanly after silent reload)
            AnimatedVisibility(visible = !statusMessage.isNullOrBlank()) {
                val bg = if (isErrorStatus) KdkmpColors.DangerBg else KdkmpColors.SuccessBg
                val fg = if (isErrorStatus) KdkmpColors.DangerFg else KdkmpColors.SuccessFg
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isErrorStatus) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircleOutline,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = statusMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = fg,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissStatus,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Tutup",
                                tint = fg,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (isLoading && detail == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = KdkmpColors.Emerald)
                        Text(
                            "Memuat data unit dari spreadsheet...",
                            style = MaterialTheme.typography.bodySmall,
                            color = KdkmpColors.TextSecondary
                        )
                    }
                }
                return@Column
            }

            val loaded = detail ?: return@Column
            when (selectedTab) {
                0 -> ManagerTab(
                    initial = loaded.manager ?: ManagerData(),
                    isSaving = isSaving,
                    onSave = onSaveManager,
                    onCall = { openDial(context, it) },
                    onWhatsApp = { openWhatsApp(context, it) },
                    onOpenMap = { openMap(context, it) }
                )
                1 -> SarprasTab(
                    initial1 = loaded.sarpras1 ?: Sarpras1Data(),
                    initial2 = loaded.sarpras2 ?: Sarpras2Data(),
                    isSaving = isSaving,
                    onSave1 = onSaveSarpras1,
                    onSave2 = onSaveSarpras2
                )
                2 -> LogistikTab(
                    detail = loaded,
                    isSaving = isSaving,
                    onSavePos = onSavePos,
                    onSaveDistribusi = onSaveDistribusi
                )
                3 -> DriveTab(
                    detail = loaded,
                    isUploading = isSaving,
                    onUpload = onUploadFile,
                    onOpenUrl = { url -> openUrl(context, url) }
                )
            }
        }
    }
}

@Composable
private fun ManagerTab(
    initial: ManagerData,
    isSaving: Boolean,
    onSave: (ManagerData) -> Unit,
    onCall: (String) -> Unit,
    onWhatsApp: (String) -> Unit,
    onOpenMap: (String) -> Unit
) {
    var bangunan by remember(initial) { mutableStateOf(initial.bangunan) }
    var statusMgr by remember(initial) { mutableStateOf(initial.statusManager) }
    var namaMgr by remember(initial) { mutableStateOf(initial.namaManager) }
    var hpMgr by remember(initial) { mutableStateOf(initial.noHpManager) }
    var namaBabinsa by remember(initial) { mutableStateOf(initial.namaBabinsa) }
    var hpBabinsa by remember(initial) { mutableStateOf(initial.noHpBabinsa) }
    var koordinat by remember(initial) { mutableStateOf(initial.koordinat) }
    var ket by remember(initial) { mutableStateOf(initial.keterangan) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Status & Bangunan
        CleanCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Status & Bangunan", icon = Icons.Rounded.Domain)
                Text(
                    "Status Manager",
                    style = MaterialTheme.typography.labelMedium,
                    color = KdkmpColors.TextSecondary
                )
                QuickOptionChips(
                    options = listOf("Ada", "Tidak Ada"),
                    selected = statusMgr,
                    onSelect = { statusMgr = it }
                )
                ModernField(
                    value = bangunan,
                    onValueChange = { bangunan = it },
                    label = "Bangunan",
                    leadingIcon = Icons.Rounded.HomeWork
                )
            }
        }

        // Manager
        CleanCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Data Manager", icon = Icons.Rounded.Person)
                ModernField(
                    value = namaMgr,
                    onValueChange = { namaMgr = it },
                    label = "Nama Manager",
                    leadingIcon = Icons.Rounded.Badge
                )
                ModernField(
                    value = hpMgr,
                    onValueChange = { hpMgr = it },
                    label = "No HP Manager",
                    leadingIcon = Icons.Rounded.Phone,
                    trailingContent = if (hpMgr.isNotBlank()) {
                        {
                            Row {
                                IconButton(onClick = { onCall(hpMgr) }) {
                                    Icon(Icons.Rounded.Call, "Telepon", tint = KdkmpColors.Emerald, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onWhatsApp(hpMgr) }) {
                                    Icon(Icons.Rounded.Chat, "WhatsApp", tint = KdkmpColors.SuccessFg, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    } else null
                )
            }
        }

        // Babinsa
        CleanCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Pendamping Babinsa", icon = Icons.Rounded.Shield)
                ModernField(
                    value = namaBabinsa,
                    onValueChange = { namaBabinsa = it },
                    label = "Nama Babinsa",
                    leadingIcon = Icons.Rounded.PersonOutline
                )
                ModernField(
                    value = hpBabinsa,
                    onValueChange = { hpBabinsa = it },
                    label = "No HP Babinsa",
                    leadingIcon = Icons.Rounded.Phone,
                    trailingContent = if (hpBabinsa.isNotBlank()) {
                        {
                            Row {
                                IconButton(onClick = { onCall(hpBabinsa) }) {
                                    Icon(Icons.Rounded.Call, "Telepon", tint = KdkmpColors.Emerald, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onWhatsApp(hpBabinsa) }) {
                                    Icon(Icons.Rounded.Chat, "WhatsApp", tint = KdkmpColors.SuccessFg, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    } else null
                )
            }
        }

        // Lokasi & Keterangan
        CleanCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Lokasi & Catatan", icon = Icons.Rounded.LocationOn)
                ModernField(
                    value = koordinat,
                    onValueChange = { koordinat = it },
                    label = "Koordinat (Lat, Lng)",
                    leadingIcon = Icons.Rounded.MyLocation,
                    trailingContent = if (koordinat.isNotBlank()) {
                        {
                            IconButton(onClick = { onOpenMap(koordinat) }) {
                                Icon(Icons.Rounded.Map, "Buka Peta", tint = KdkmpColors.InfoFg, modifier = Modifier.size(18.dp))
                            }
                        }
                    } else null
                )
                ModernField(
                    value = ket,
                    onValueChange = { ket = it },
                    label = "Keterangan",
                    leadingIcon = Icons.Rounded.Notes,
                    singleLine = false
                )
            }
        }

        SaveButton(
            text = if (isSaving) "Menyimpan..." else "Simpan Data Manager ke Sheets",
            enabled = !isSaving,
            onClick = {
                onSave(
                    initial.copy(
                        bangunan = bangunan,
                        statusManager = statusMgr,
                        namaManager = namaMgr,
                        noHpManager = hpMgr,
                        namaBabinsa = namaBabinsa,
                        noHpBabinsa = hpBabinsa,
                        koordinat = koordinat,
                        keterangan = ket
                    )
                )
            }
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SarprasTab(
    initial1: Sarpras1Data,
    initial2: Sarpras2Data,
    isSaving: Boolean,
    onSave1: (Sarpras1Data) -> Unit,
    onSave2: (Sarpras2Data) -> Unit
) {
    var section by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Segmented toggle for Sarpras 1 vs Sarpras 2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = section == 0,
                onClick = { section = 0 },
                label = { Text("Sarpras 1 (Utama)") },
                leadingIcon = { Icon(Icons.Rounded.Inventory2, null, Modifier.size(16.dp)) },
                shape = RoundedCornerShape(10.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = KdkmpColors.Emerald,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = section == 1,
                onClick = { section = 1 },
                label = { Text("Sarpras 2 (Armada)") },
                leadingIcon = { Icon(Icons.Rounded.LocalShipping, null, Modifier.size(16.dp)) },
                shape = RoundedCornerShape(10.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = KdkmpColors.Emerald,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
        }

        if (section == 0) {
            Sarpras1Form(initial1, isSaving, onSave1)
        } else {
            Sarpras2Form(initial2, isSaving, onSave2)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun Sarpras1Form(
    initial: Sarpras1Data,
    isSaving: Boolean,
    onSave: (Sarpras1Data) -> Unit
) {
    var statusOp by remember(initial) { mutableStateOf(initial.statusOperasional) }
    var rakStatus by remember(initial) { mutableStateOf(initial.rakStatus) }
    var rakKet by remember(initial) { mutableStateOf(initial.rakKet) }
    var mebelStatus by remember(initial) { mutableStateOf(initial.mebelStatus) }
    var mebelKet by remember(initial) { mutableStateOf(initial.mebelKet) }
    var cctvStatus by remember(initial) { mutableStateOf(initial.cctvStatus) }
    var cctvKet by remember(initial) { mutableStateOf(initial.cctvKet) }
    var kasirStatus by remember(initial) { mutableStateOf(initial.kasirStatus) }
    var kasirKet by remember(initial) { mutableStateOf(initial.kasirKet) }
    var internetStatus by remember(initial) { mutableStateOf(initial.internetStatus) }
    var internetKet by remember(initial) { mutableStateOf(initial.internetKet) }
    var acStatus by remember(initial) { mutableStateOf(initial.acStatus) }
    var acKet by remember(initial) { mutableStateOf(initial.acKet) }
    var listrikStatus by remember(initial) { mutableStateOf(initial.listrikStatus) }
    var listrikKet by remember(initial) { mutableStateOf(initial.listrikKet) }
    var airStatus by remember(initial) { mutableStateOf(initial.airStatus) }
    var airKet by remember(initial) { mutableStateOf(initial.airKet) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CleanCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionHeader("Status Operasional", icon = Icons.Rounded.Store)
                QuickOptionChips(
                    options = listOf("Sudah", "Siap", "Belum"),
                    selected = statusOp,
                    onSelect = { statusOp = it }
                )
                ModernField(statusOp, { statusOp = it }, "Status Operasional", Icons.Rounded.Flag)
            }
        }

        SarprasItemEditor("Rak", Icons.Rounded.ViewModule, rakStatus, { rakStatus = it }, rakKet, { rakKet = it })
        SarprasItemEditor("Mebel", Icons.Rounded.Chair, mebelStatus, { mebelStatus = it }, mebelKet, { mebelKet = it })
        SarprasItemEditor("CCTV", Icons.Rounded.Videocam, cctvStatus, { cctvStatus = it }, cctvKet, { cctvKet = it })
        SarprasItemEditor("Mesin Kasir", Icons.Rounded.PointOfSale, kasirStatus, { kasirStatus = it }, kasirKet, { kasirKet = it })
        SarprasItemEditor("Internet", Icons.Rounded.Wifi, internetStatus, { internetStatus = it }, internetKet, { internetKet = it })
        SarprasItemEditor("AC", Icons.Rounded.AcUnit, acStatus, { acStatus = it }, acKet, { acKet = it })
        SarprasItemEditor("Listrik / Daya", Icons.Rounded.Bolt, listrikStatus, { listrikStatus = it }, listrikKet, { listrikKet = it }, showQuickChips = false)
        SarprasItemEditor("Air", Icons.Rounded.WaterDrop, airStatus, { airStatus = it }, airKet, { airKet = it })

        SaveButton(
            text = if (isSaving) "Menyimpan..." else "Simpan Sarpras 1 ke Sheets",
            enabled = !isSaving,
            onClick = {
                onSave(
                    initial.copy(
                        statusOperasional = statusOp,
                        rakStatus = rakStatus, rakKet = rakKet,
                        mebelStatus = mebelStatus, mebelKet = mebelKet,
                        cctvStatus = cctvStatus, cctvKet = cctvKet,
                        kasirStatus = kasirStatus, kasirKet = kasirKet,
                        internetStatus = internetStatus, internetKet = internetKet,
                        acStatus = acStatus, acKet = acKet,
                        listrikStatus = listrikStatus, listrikKet = listrikKet,
                        airStatus = airStatus, airKet = airKet
                    )
                )
            }
        )
    }
}

@Composable
private fun Sarpras2Form(
    initial: Sarpras2Data,
    isSaving: Boolean,
    onSave: (Sarpras2Data) -> Unit
) {
    var truckStatus by remember(initial) { mutableStateOf(initial.truckStatus) }
    var truckJumlah by remember(initial) { mutableStateOf(initial.truckJumlah) }
    var pickupStatus by remember(initial) { mutableStateOf(initial.pickupStatus) }
    var pickupJumlah by remember(initial) { mutableStateOf(initial.pickupJumlah) }
    var aparStatus by remember(initial) { mutableStateOf(initial.aparStatus) }
    var aparJumlah by remember(initial) { mutableStateOf(initial.aparJumlah) }
    var printerStatus by remember(initial) { mutableStateOf(initial.printerStatus) }
    var printerJumlah by remember(initial) { mutableStateOf(initial.printerJumlah) }
    var palletStatus by remember(initial) { mutableStateOf(initial.palletStatus) }
    var palletJumlah by remember(initial) { mutableStateOf(initial.palletJumlah) }
    var ket by remember(initial) { mutableStateOf(initial.keterangan) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SarprasItemEditor("Truck", Icons.Rounded.LocalShipping, truckStatus, { truckStatus = it }, truckJumlah, { truckJumlah = it }, secondLabel = "Jumlah Unit")
        SarprasItemEditor("Pickup", Icons.Rounded.AirportShuttle, pickupStatus, { pickupStatus = it }, pickupJumlah, { pickupJumlah = it }, secondLabel = "Jumlah Unit")
        SarprasItemEditor("APAR", Icons.Rounded.FireExtinguisher, aparStatus, { aparStatus = it }, aparJumlah, { aparJumlah = it }, secondLabel = "Jumlah Unit")
        SarprasItemEditor("Printer", Icons.Rounded.Print, printerStatus, { printerStatus = it }, printerJumlah, { printerJumlah = it }, secondLabel = "Jumlah Unit")
        SarprasItemEditor("Pallet", Icons.Rounded.Layers, palletStatus, { palletStatus = it }, palletJumlah, { palletJumlah = it }, secondLabel = "Jumlah Unit")

        CleanCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionHeader("Catatan Sarpras 2", icon = Icons.Rounded.Notes)
                ModernField(ket, { ket = it }, "Keterangan", Icons.Rounded.EditNote, singleLine = false)
            }
        }

        SaveButton(
            text = if (isSaving) "Menyimpan..." else "Simpan Sarpras 2 ke Sheets",
            enabled = !isSaving,
            onClick = {
                onSave(
                    initial.copy(
                        truckStatus = truckStatus, truckJumlah = truckJumlah,
                        pickupStatus = pickupStatus, pickupJumlah = pickupJumlah,
                        aparStatus = aparStatus, aparJumlah = aparJumlah,
                        printerStatus = printerStatus, printerJumlah = printerJumlah,
                        palletStatus = palletStatus, palletJumlah = palletJumlah,
                        keterangan = ket
                    )
                )
            }
        )
    }
}

@Composable
private fun SarprasItemEditor(
    title: String,
    icon: ImageVector,
    status: String,
    onStatusChange: (String) -> Unit,
    secondValue: String,
    onSecondChange: (String) -> Unit,
    secondLabel: String = "Keterangan",
    showQuickChips: Boolean = true
) {
    CleanCard {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconBadge(icon = icon, size = 32)
                    Text(title, style = MaterialTheme.typography.titleSmall, color = KdkmpColors.TextPrimary)
                }
                StatusPill(text = status.ifBlank { "-" })
            }

            if (showQuickChips) {
                QuickOptionChips(
                    options = listOf("Ada", "Tidak Ada"),
                    selected = status,
                    onSelect = onStatusChange
                )
            } else {
                ModernField(status, onStatusChange, "Status / Daya $title", icon)
            }

            ModernField(secondValue, onSecondChange, secondLabel, Icons.Rounded.Notes)
        }
    }
}

@Composable
private fun LogistikTab(
    detail: KdkmpDetail,
    isSaving: Boolean,
    onSavePos: (PosData) -> Unit,
    onSaveDistribusi: (String, DistribusiData) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PosEditorCard(
            initial = detail.pos ?: PosData(),
            isSaving = isSaving,
            onSave = onSavePos
        )
        DistribusiEditorCard(
            title = "LPG 3KG",
            icon = Icons.Rounded.PropaneTank,
            initial = detail.lpg ?: DistribusiData(),
            isSaving = isSaving,
            onSave = { onSaveDistribusi("lpg", it) }
        )
        DistribusiEditorCard(
            title = "Beras SPHP",
            icon = Icons.Rounded.Grain,
            initial = detail.beras ?: DistribusiData(),
            isSaving = isSaving,
            onSave = { onSaveDistribusi("beras", it) }
        )
        DistribusiEditorCard(
            title = "Pupuk",
            icon = Icons.Rounded.Eco,
            initial = detail.pupuk ?: DistribusiData(),
            isSaving = isSaving,
            onSave = { onSaveDistribusi("pupuk", it) }
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun PosEditorCard(
    initial: PosData,
    isSaving: Boolean,
    onSave: (PosData) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var status by remember(initial) { mutableStateOf(initial.status) }
    var versi by remember(initial) { mutableStateOf(initial.versi) }
    var tgl by remember(initial) { mutableStateOf(initial.tanggalAktifasi) }
    var ket by remember(initial) { mutableStateOf(initial.keterangan) }

    CleanCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconBadge(icon = Icons.Rounded.PointOfSale, tint = KdkmpColors.InfoFg, bgColor = KdkmpColors.InfoBg)
                    Column {
                        Text("Aplikasi POS", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Versi: ${initial.versi.ifBlank { "-" }} • ${initial.tanggalAktifasi.ifBlank { "-" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = KdkmpColors.TextSecondary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusPill(text = initial.status.ifBlank { "-" })
                    Icon(
                        if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = KdkmpColors.TextMuted
                    )
                }
            }

            if (initial.keterangan.isNotBlank() && !expanded) {
                Text(
                    "Ket: ${initial.keterangan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = KdkmpColors.TextSecondary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = KdkmpColors.Border)
                    QuickOptionChips(
                        options = listOf("Aktif", "Belum", "Proses"),
                        selected = status,
                        onSelect = { status = it }
                    )
                    ModernField(status, { status = it }, "Status POS", Icons.Rounded.Flag)
                    ModernField(versi, { versi = it }, "Versi POS", Icons.Rounded.Tag)
                    ModernField(tgl, { tgl = it }, "Tanggal Aktifasi", Icons.Rounded.Event)
                    ModernField(ket, { ket = it }, "Keterangan", Icons.Rounded.Notes, singleLine = false)
                    SaveButton(
                        text = if (isSaving) "Menyimpan..." else "Simpan Data POS",
                        enabled = !isSaving,
                        onClick = {
                            onSave(
                                PosData(
                                    status = status,
                                    versi = versi,
                                    tanggalAktifasi = tgl,
                                    keterangan = ket
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DistribusiEditorCard(
    title: String,
    icon: ImageVector,
    initial: DistribusiData,
    isSaving: Boolean,
    onSave: (DistribusiData) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var status by remember(initial) { mutableStateOf(initial.status) }
    var t1Jml by remember(initial) { mutableStateOf(initial.tahap1Jumlah) }
    var t1Tgl by remember(initial) { mutableStateOf(initial.tahap1Tanggal) }
    var t2Jml by remember(initial) { mutableStateOf(initial.tahap2Jumlah) }
    var t2Tgl by remember(initial) { mutableStateOf(initial.tahap2Tanggal) }
    var ket by remember(initial) { mutableStateOf(initial.keterangan) }

    CleanCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconBadge(icon = icon)
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "T1: ${initial.tahap1Jumlah.ifBlank { "-" }} • T2: ${initial.tahap2Jumlah.ifBlank { "-" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = KdkmpColors.TextSecondary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusPill(text = initial.status.ifBlank { "-" })
                    Icon(
                        if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = KdkmpColors.TextMuted
                    )
                }
            }

            if (!expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Tahap 1: ${initial.tahap1Jumlah.ifBlank { "-" }} (${initial.tahap1Tanggal.ifBlank { "-" }})",
                        style = MaterialTheme.typography.bodySmall,
                        color = KdkmpColors.TextSecondary
                    )
                    Text(
                        "Tahap 2: ${initial.tahap2Jumlah.ifBlank { "-" }} (${initial.tahap2Tanggal.ifBlank { "-" }})",
                        style = MaterialTheme.typography.bodySmall,
                        color = KdkmpColors.TextSecondary
                    )
                    if (initial.keterangan.isNotBlank()) {
                        Text(
                            "Ket: ${initial.keterangan}",
                            style = MaterialTheme.typography.bodySmall,
                            color = KdkmpColors.TextSecondary
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = KdkmpColors.Border)
                    QuickOptionChips(
                        options = listOf("Sudah", "Proses", "Belum"),
                        selected = status,
                        onSelect = { status = it }
                    )
                    ModernField(status, { status = it }, "Status $title", Icons.Rounded.Flag)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ModernField(t1Jml, { t1Jml = it }, "T1 Jumlah", Icons.Rounded.Numbers, modifier = Modifier.weight(1f))
                        ModernField(t1Tgl, { t1Tgl = it }, "T1 Tanggal", Icons.Rounded.Event, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ModernField(t2Jml, { t2Jml = it }, "T2 Jumlah", Icons.Rounded.Numbers, modifier = Modifier.weight(1f))
                        ModernField(t2Tgl, { t2Tgl = it }, "T2 Tanggal", Icons.Rounded.Event, modifier = Modifier.weight(1f))
                    }
                    ModernField(ket, { ket = it }, "Keterangan", Icons.Rounded.Notes, singleLine = false)
                    SaveButton(
                        text = if (isSaving) "Menyimpan..." else "Simpan Data $title",
                        enabled = !isSaving,
                        onClick = {
                            onSave(
                                DistribusiData(
                                    status = status,
                                    tahap1Jumlah = t1Jml,
                                    tahap1Tanggal = t1Tgl,
                                    tahap2Jumlah = t2Jml,
                                    tahap2Tanggal = t2Tgl,
                                    keterangan = ket
                                )
                            )
                        }
                    )
                }
            }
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
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Upload Panel
        CleanCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "Upload ke Google Drive",
                    subtitle = "${detail.koramil} › ${detail.namaKdkmp}",
                    icon = Icons.Rounded.CloudUpload
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedKategori == "Dokumentasi_Sarpras",
                        onClick = { selectedKategori = "Dokumentasi_Sarpras" },
                        label = { Text("Dok. Sarpras", maxLines = 1) },
                        leadingIcon = { Icon(Icons.Rounded.PhotoLibrary, null, Modifier.size(16.dp)) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KdkmpColors.EmeraldSoft,
                            selectedLabelColor = KdkmpColors.EmeraldDark,
                            selectedLeadingIconColor = KdkmpColors.EmeraldDark
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedKategori == "Laporan",
                        onClick = { selectedKategori = "Laporan" },
                        label = { Text("Laporan", maxLines = 1) },
                        leadingIcon = { Icon(Icons.Rounded.Description, null, Modifier.size(16.dp)) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KdkmpColors.EmeraldSoft,
                            selectedLabelColor = KdkmpColors.EmeraldDark,
                            selectedLeadingIconColor = KdkmpColors.EmeraldDark
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = { picker.launch("*/*") },
                    enabled = !isUploading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Mengunggah ke Drive...")
                    } else {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pilih & Upload File")
                    }
                }
            }
        }

        val drive = detail.drive
        if (drive != null) {
            // Folder shortcuts
            CleanCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeader("Tautan Folder Drive", icon = Icons.Rounded.FolderOpen)
                    if (drive.linkFolderKdkmp.isNotBlank()) {
                        OutlinedButton(
                            onClick = { onOpenUrl(drive.linkFolderKdkmp) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Folder, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Buka Folder Utama KDKMP")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (drive.linkDokSarpras.isNotBlank()) {
                            OutlinedButton(
                                onClick = { onOpenUrl(drive.linkDokSarpras) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sarpras", maxLines = 1)
                            }
                        }
                        if (drive.linkLaporan.isNotBlank()) {
                            OutlinedButton(
                                onClick = { onOpenUrl(drive.linkLaporan) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Description, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Laporan", maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Files Sarpras
            SectionHeader(
                title = "Dokumentasi Sarpras (${drive.filesSarpras.size})",
                icon = Icons.Rounded.PhotoLibrary
            )
            if (drive.filesSarpras.isEmpty()) {
                CleanCard {
                    EmptyState(
                        icon = Icons.Rounded.ImageNotSupported,
                        title = "Belum ada dokumentasi",
                        subtitle = "Unggah foto atau dokumen sarpras melalui tombol di atas."
                    )
                }
            } else {
                drive.filesSarpras.forEach { f ->
                    DriveFileRow(f, onClick = { onOpenUrl(f.url) })
                }
            }

            // Files Laporan
            SectionHeader(
                title = "File Laporan (${drive.filesLaporan.size})",
                icon = Icons.Rounded.Description
            )
            if (drive.filesLaporan.isEmpty()) {
                CleanCard {
                    EmptyState(
                        icon = Icons.Rounded.FolderOff,
                        title = "Belum ada laporan",
                        subtitle = "Unggah file PDF atau dokumen laporan melalui tombol di atas."
                    )
                }
            } else {
                drive.filesLaporan.forEach { f ->
                    DriveFileRow(f, onClick = { onOpenUrl(f.url) })
                }
            }
        } else {
            CleanCard {
                EmptyState(
                    icon = Icons.Rounded.CloudOff,
                    title = "Folder Drive belum tersedia",
                    subtitle = "Saat file pertama diunggah, folder akan otomatis dibuat di Google Drive."
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DriveFileRow(f: DriveFileItem, onClick: () -> Unit) {
    val mime = f.mimeType.lowercase()
    val (icon, tint, bg) = when {
        mime.contains("image") -> Triple(Icons.Rounded.Image, KdkmpColors.Emerald, KdkmpColors.EmeraldSoft)
        mime.contains("pdf") -> Triple(Icons.Rounded.PictureAsPdf, KdkmpColors.DangerFg, KdkmpColors.DangerBg)
        mime.contains("sheet") || mime.contains("excel") -> Triple(Icons.Rounded.TableChart, KdkmpColors.SuccessFg, KdkmpColors.SuccessBg)
        else -> Triple(Icons.Rounded.InsertDriveFile, KdkmpColors.InfoFg, KdkmpColors.InfoBg)
    }

    CleanCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBadge(icon = icon, tint = tint, bgColor = bg, size = 38)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = f.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = KdkmpColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (f.updatedAt.isNotBlank()) {
                    Text(
                        text = f.updatedAt,
                        style = MaterialTheme.typography.bodySmall,
                        color = KdkmpColors.TextMuted
                    )
                }
            }
            Icon(
                Icons.Rounded.OpenInNew,
                contentDescription = "Buka",
                tint = KdkmpColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ModernField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier.fillMaxWidth(),
    singleLine: Boolean = true,
    trailingContent: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                leadingIcon,
                contentDescription = null,
                tint = KdkmpColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = trailingContent,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = KdkmpColors.Emerald,
            unfocusedBorderColor = KdkmpColors.Border,
            focusedLabelColor = KdkmpColors.Emerald
        ),
        modifier = modifier
    )
}

@Composable
private fun SaveButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

private fun openUrl(context: Context, url: String) {
    if (url.isBlank()) return
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun openDial(context: Context, phone: String) {
    val clean = phone.replace(Regex("[^+0-9]"), "")
    if (clean.isBlank()) return
    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))) }
}

private fun openWhatsApp(context: Context, phone: String) {
    var clean = phone.replace(Regex("[^0-9]"), "")
    if (clean.startsWith("0")) clean = "62" + clean.drop(1)
    if (clean.isBlank()) return
    openUrl(context, "https://wa.me/$clean")
}

private fun openMap(context: Context, coord: String) {
    val q = Uri.encode(coord.trim())
    openUrl(context, "https://www.google.com/maps/search/?api=1&query=$q")
}
