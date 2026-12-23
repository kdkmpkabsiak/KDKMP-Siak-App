package id.kodim0322.kdkmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.kodim0322.kdkmp.data.model.*
import id.kodim0322.kdkmp.data.remote.AppsScriptRepository
import id.kodim0322.kdkmp.ui.components.ManagerLoginDialog
import id.kodim0322.kdkmp.ui.theme.KdkmpColors
import id.kodim0322.kdkmp.ui.theme.KdkmpTheme
import id.kodim0322.kdkmp.ui.screens.DashboardScreen
import id.kodim0322.kdkmp.ui.screens.KdkmpDetailScreen
import id.kodim0322.kdkmp.ui.screens.KdkmpListScreen
import id.kodim0322.kdkmp.ui.screens.VendorsScreen
import id.kodim0322.kdkmp.ui.theme.KdkmpTheme
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = AppsScriptRepository()

        setContent {
            KdkmpTheme {
                MainApp(repo)
            }
        }
    }
}

@Composable
private fun MainApp(repo: AppsScriptRepository) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var navIndex by remember { mutableIntStateOf(0) }
    var koramilFilter by remember { mutableStateOf("Semua") }

    var dashboard by remember { mutableStateOf<DashboardData?>(null) }
    var kdkmpList by remember { mutableStateOf<List<KdkmpItem>>(emptyList()) }
    var vendors by remember { mutableStateOf<List<VendorItem>>(emptyList()) }
    var selectedItem by remember { mutableStateOf<KdkmpItem?>(null) }
    var detail by remember { mutableStateOf<KdkmpDetail?>(null) }

    // Manager Authentication state
    var loggedInKdkmpName by remember { mutableStateOf<String?>(null) }
    var loggedInManagerName by remember { mutableStateOf<String?>(null) }
    var showLoginDialog by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var lastSynced by remember { mutableStateOf<String?>(null) }
    var detailStatus by remember { mutableStateOf<String?>(null) }
    var detailStatusIsError by remember { mutableStateOf(false) }

    fun markSynced() {
        lastSynced = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    fun loadInitial() {
        scope.launch {
            isLoading = true
            errorMsg = null
            coroutineScope {
                val dashDef = async { repo.getDashboard() }
                val listDef = async { repo.getKdkmpList() }
                val vendorDef = async { repo.getVendors() }

                val dashRes = dashDef.await()
                val listRes = listDef.await()
                val vendorRes = vendorDef.await()

                var anySuccess = false
                dashRes.onSuccess { dashboard = it; anySuccess = true }.onFailure { errorMsg = it.message }
                listRes.onSuccess { kdkmpList = it; anySuccess = true }.onFailure { if (errorMsg == null) errorMsg = it.message }
                vendorRes.onSuccess { vendors = it; anySuccess = true }.onFailure { if (errorMsg == null) errorMsg = it.message }
                if (anySuccess) markSynced()
            }
            isLoading = false
        }
    }

    fun refreshSummarySilently() {
        scope.launch {
            coroutineScope {
                val dashDef = async { repo.getDashboard() }
                val listDef = async { repo.getKdkmpList() }
                dashDef.await().onSuccess { dashboard = it; markSynced() }
                listDef.await().onSuccess { kdkmpList = it }
            }
        }
    }

    fun loadDetail(item: KdkmpItem, silent: Boolean = false) {
        selectedItem = item
        if (!silent) {
            detail = null
            detailStatus = null
            detailStatusIsError = false
        }
        scope.launch {
            isLoading = true
            repo.getKdkmpDetail(item.namaKdkmp, item.koramil)
                .onSuccess { detail = it }
                .onFailure {
                    detailStatusIsError = true
                    detailStatus = "Gagal memuat detail: ${it.message}"
                }
            isLoading = false
        }
    }

    fun showSaveResult(successMsg: String, result: Result<*>, item: KdkmpItem) {
        result.onSuccess {
            detailStatusIsError = false
            detailStatus = successMsg
            loadDetail(item, silent = true)
            refreshSummarySilently()
        }.onFailure {
            detailStatusIsError = true
            detailStatus = "Gagal menyimpan: ${it.message}"
        }
    }

    fun checkEditAuth(item: KdkmpItem): Boolean {
        if (loggedInKdkmpName != item.namaKdkmp) {
            detailStatusIsError = true
            detailStatus = "Akses ditolak: Anda harus login sebagai Manager untuk unit ${item.namaKdkmp}."
            showLoginDialog = true
            return false
        }
        return true
    }

    LaunchedEffect(Unit) {
        loadInitial()
    }

    if (showLoginDialog) {
        ManagerLoginDialog(
            kdkmpList = kdkmpList,
            onDismiss = { showLoginDialog = false },
            onLoginSuccess = { kdkmp, mgr, koramil ->
                loggedInKdkmpName = kdkmp
                loggedInManagerName = mgr
                showLoginDialog = false
                detailStatusIsError = false
                detailStatus = "Berhasil login sebagai Manager $mgr di $kdkmp!"
            }
        )
    }

    val currentItem = selectedItem
    if (currentItem != null) {
        BackHandler { selectedItem = null }
        KdkmpDetailScreen(
            item = currentItem,
            detail = detail,
            isLoading = isLoading,
            isSaving = isSaving,
            statusMessage = detailStatus,
            isErrorStatus = detailStatusIsError,
            loggedInKdkmpName = loggedInKdkmpName,
            loggedInManagerName = loggedInManagerName,
            onOpenLoginDialog = { showLoginDialog = true },
            onLogoutManager = {
                loggedInKdkmpName = null
                loggedInManagerName = null
                detailStatusIsError = false
                detailStatus = "Berhasil logout manager."
            },
            onDismissStatus = { detailStatus = null },
            onRefresh = { loadDetail(currentItem, silent = true) },
            onBack = { selectedItem = null },
            onSaveManager = { mgr ->
                if (!checkEditAuth(currentItem)) return@KdkmpDetailScreen
                scope.launch {
                    isSaving = true
                    val res = repo.updateManager(currentItem.namaKdkmp, mgr)
                    showSaveResult("Data Manager tersimpan & tersinkron ke Sheets!", res, currentItem)
                    isSaving = false
                }
            },
            onSaveSarpras1 = { srp ->
                if (!checkEditAuth(currentItem)) return@KdkmpDetailScreen
                scope.launch {
                    isSaving = true
                    val res = repo.updateSarpras1(currentItem.namaKdkmp, srp)
                    showSaveResult("Data Sarpras 1 tersimpan & tersinkron ke Sheets!", res, currentItem)
                    isSaving = false
                }
            },
            onSaveSarpras2 = { srp2 ->
                if (!checkEditAuth(currentItem)) return@KdkmpDetailScreen
                scope.launch {
                    isSaving = true
                    val res = repo.updateSarpras2(currentItem.namaKdkmp, srp2)
                    showSaveResult("Data Sarpras 2 tersimpan & tersinkron ke Sheets!", res, currentItem)
                    isSaving = false
                }
            },
            onSavePos = { pos ->
                if (!checkEditAuth(currentItem)) return@KdkmpDetailScreen
                scope.launch {
                    isSaving = true
                    val res = repo.updatePos(currentItem.namaKdkmp, pos)
                    showSaveResult("Data POS tersimpan & tersinkron ke Sheets!", res, currentItem)
                    isSaving = false
                }
            },
            onSaveDistribusi = { jenis, dist ->
                if (!checkEditAuth(currentItem)) return@KdkmpDetailScreen
                scope.launch {
                    isSaving = true
                    val label = when (jenis) {
                        "lpg" -> "LPG 3KG"
                        "beras" -> "Beras SPHP"
                        "pupuk" -> "Pupuk"
                        else -> jenis.uppercase()
                    }
                    val res = repo.updateDistribusi(jenis, currentItem.namaKdkmp, dist)
                    showSaveResult("Data $label tersimpan & tersinkron ke Sheets!", res, currentItem)
                    isSaving = false
                }
            },
            onUploadFile = { kategori, uri ->
                if (!checkEditAuth(currentItem)) return@KdkmpDetailScreen
                scope.launch {
                    isSaving = true
                    repo.uploadFile(
                        context = context,
                        koramil = currentItem.koramil,
                        namaKdkmp = currentItem.namaKdkmp,
                        kategori = kategori,
                        uri = uri
                    ).onSuccess { res ->
                        detailStatusIsError = false
                        detailStatus = "Berhasil upload ${res.fileName} ke ${res.kategori}!"
                        loadDetail(currentItem, silent = true)
                    }.onFailure {
                        detailStatusIsError = true
                        detailStatus = "Gagal upload: ${it.message}"
                    }
                    isSaving = false
                }
            }
        )
        return
    }

    Scaffold(
        containerColor = KdkmpColors.SurfaceBg,
        bottomBar = {
            Column {
                HorizontalDivider(color = KdkmpColors.Border, thickness = 1.dp)
                NavigationBar(
                    containerColor = KdkmpColors.CardBg,
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        selected = navIndex == 0,
                        onClick = { navIndex = 0 },
                        icon = {
                            Icon(
                                if (navIndex == 0) Icons.Rounded.Assessment else Icons.Outlined.Assessment,
                                contentDescription = "Dashboard"
                            )
                        },
                        label = {
                            Text(
                                "Dashboard",
                                fontWeight = if (navIndex == 0) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = KdkmpColors.EmeraldDark,
                            selectedTextColor = KdkmpColors.EmeraldDark,
                            indicatorColor = KdkmpColors.EmeraldSoft,
                            unselectedIconColor = KdkmpColors.TextMuted,
                            unselectedTextColor = KdkmpColors.TextMuted
                        )
                    )
                    NavigationBarItem(
                        selected = navIndex == 1,
                        onClick = { navIndex = 1 },
                        icon = {
                            Icon(
                                if (navIndex == 1) Icons.Rounded.Store else Icons.Outlined.Store,
                                contentDescription = "KDKMP"
                            )
                        },
                        label = {
                            Text(
                                "KDKMP",
                                fontWeight = if (navIndex == 1) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = KdkmpColors.EmeraldDark,
                            selectedTextColor = KdkmpColors.EmeraldDark,
                            indicatorColor = KdkmpColors.EmeraldSoft,
                            unselectedIconColor = KdkmpColors.TextMuted,
                            unselectedTextColor = KdkmpColors.TextMuted
                        )
                    )
                    NavigationBarItem(
                        selected = navIndex == 2,
                        onClick = { navIndex = 2 },
                        icon = {
                            Icon(
                                if (navIndex == 2) Icons.Rounded.Business else Icons.Outlined.Business,
                                contentDescription = "Vendor"
                            )
                        },
                        label = {
                            Text(
                                "Vendor",
                                fontWeight = if (navIndex == 2) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = KdkmpColors.EmeraldDark,
                            selectedTextColor = KdkmpColors.EmeraldDark,
                            indicatorColor = KdkmpColors.EmeraldSoft,
                            unselectedIconColor = KdkmpColors.TextMuted,
                            unselectedTextColor = KdkmpColors.TextMuted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (navIndex) {
                0 -> DashboardScreen(
                    data = dashboard,
                    isLoading = isLoading,
                    error = errorMsg,
                    lastSynced = lastSynced,
                    loggedInKdkmpName = loggedInKdkmpName,
                    loggedInManagerName = loggedInManagerName,
                    onOpenLoginDialog = { showLoginDialog = true },
                    onLogoutManager = {
                        loggedInKdkmpName = null
                        loggedInManagerName = null
                    },
                    onRefresh = ::loadInitial,
                    onSelectKoramil = { koramil ->
                        koramilFilter = koramil
                        navIndex = 1
                    }
                )
                1 -> KdkmpListScreen(
                    items = kdkmpList,
                    isLoading = isLoading,
                    initialKoramilFilter = koramilFilter,
                    onKoramilFilterChange = { koramilFilter = it },
                    onSelect = { loadDetail(it, silent = false) },
                    onRefresh = ::loadInitial
                )
                2 -> VendorsScreen(
                    vendors = vendors,
                    isLoading = isLoading,
                    onRefresh = ::loadInitial
                )
            }
        }
    }
}
