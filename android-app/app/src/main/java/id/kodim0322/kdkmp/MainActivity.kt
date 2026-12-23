package id.kodim0322.kdkmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import id.kodim0322.kdkmp.data.model.*
import id.kodim0322.kdkmp.data.remote.AppsScriptRepository
import id.kodim0322.kdkmp.ui.screens.DashboardScreen
import id.kodim0322.kdkmp.ui.screens.KdkmpDetailScreen
import id.kodim0322.kdkmp.ui.screens.KdkmpListScreen
import id.kodim0322.kdkmp.ui.screens.VendorsScreen
import id.kodim0322.kdkmp.ui.theme.KdkmpTheme
import kotlinx.coroutines.launch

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
    val context = androidx.compose.ui.platform.LocalContext.current
    var navIndex by remember { mutableIntStateOf(0) }

    var dashboard by remember { mutableStateOf<DashboardData?>(null) }
    var kdkmpList by remember { mutableStateOf<List<KdkmpItem>>(emptyList()) }
    var vendors by remember { mutableStateOf<List<VendorItem>>(emptyList()) }
    var selectedItem by remember { mutableStateOf<KdkmpItem?>(null) }
    var detail by remember { mutableStateOf<KdkmpDetail?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var detailStatus by remember { mutableStateOf<String?>(null) }

    fun loadInitial() {
        scope.launch {
            isLoading = true
            errorMsg = null
            repo.getDashboard().onSuccess { dashboard = it }.onFailure { errorMsg = it.message }
            repo.getKdkmpList().onSuccess { kdkmpList = it }
            repo.getVendors().onSuccess { vendors = it }
            isLoading = false
        }
    }

    fun loadDetail(item: KdkmpItem) {
        selectedItem = item
        detail = null
        detailStatus = null
        scope.launch {
            isLoading = true
            repo.getKdkmpDetail(item.namaKdkmp, item.koramil)
                .onSuccess { detail = it }
                .onFailure { detailStatus = "Gagal memuat detail: ${it.message}" }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadInitial()
    }

    val currentItem = selectedItem
    if (currentItem != null) {
        KdkmpDetailScreen(
            detail = detail,
            isLoading = isLoading,
            statusMessage = detailStatus,
            onBack = { selectedItem = null },
            onSaveManager = { mgr ->
                scope.launch {
                    isLoading = true
                    repo.updateManager(currentItem.namaKdkmp, mgr)
                        .onSuccess {
                            detailStatus = "Data Manager tersimpan & tersinkron!"
                            loadDetail(currentItem)
                        }
                        .onFailure { detailStatus = "Error: ${it.message}" }
                    isLoading = false
                }
            },
            onSaveSarpras1 = { srp ->
                scope.launch {
                    isLoading = true
                    repo.updateSarpras1(currentItem.namaKdkmp, srp)
                        .onSuccess {
                            detailStatus = "Data Sarpras tersimpan & tersinkron!"
                            loadDetail(currentItem)
                        }
                        .onFailure { detailStatus = "Error: ${it.message}" }
                    isLoading = false
                }
            },
            onUploadFile = { kategori, uri ->
                scope.launch {
                    isLoading = true
                    repo.uploadFile(
                        context = context,
                        koramil = currentItem.koramil,
                        namaKdkmp = currentItem.namaKdkmp,
                        kategori = kategori,
                        uri = uri
                    ).onSuccess { res ->
                        detailStatus = "Berhasil upload ${res.fileName} ke ${res.kategori}!"
                        repo.getKdkmpDetail(currentItem.namaKdkmp, currentItem.koramil)
                            .onSuccess { detail = it }
                    }.onFailure {
                        detailStatus = "Gagal upload: ${it.message}"
                    }
                    isLoading = false
                }
            }
        )
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = navIndex == 0,
                    onClick = { navIndex = 0 },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
                    label = { Text("Dashboard") }
                )
                NavigationBarItem(
                    selected = navIndex == 1,
                    onClick = { navIndex = 1 },
                    icon = { Icon(Icons.Default.Store, contentDescription = null) },
                    label = { Text("KDKMP") }
                )
                NavigationBarItem(
                    selected = navIndex == 2,
                    onClick = { navIndex = 2 },
                    icon = { Icon(Icons.Default.Business, contentDescription = null) },
                    label = { Text("Vendor") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (navIndex) {
                0 -> DashboardScreen(dashboard, isLoading, errorMsg, onRefresh = ::loadInitial)
                1 -> KdkmpListScreen(kdkmpList, isLoading, onSelect = ::loadDetail, onRefresh = ::loadInitial)
                2 -> VendorsScreen(vendors, isLoading, onRefresh = ::loadInitial)
            }
        }
    }
}
