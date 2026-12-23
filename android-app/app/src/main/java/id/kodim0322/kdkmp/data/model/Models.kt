package id.kodim0322.kdkmp.data.model

data class ApiResponse<T>(
    val ok: Boolean = false,
    val data: T? = null,
    val error: String? = null
)

data class DashboardData(
    val totalKdkmp: Int = 0,
    val managerAda: Int = 0,
    val managerTidakAda: Int = 0,
    val opSudah: Int = 0,
    val opSiap: Int = 0,
    val opBelum: Int = 0,
    val sarprasSummary: SarprasSummary = SarprasSummary(),
    val rekapKoramil: List<KoramilRekap> = emptyList()
)

data class SarprasSummary(
    val rak: Int = 0,
    val mebel: Int = 0,
    val cctv: Int = 0,
    val mesinKasir: Int = 0,
    val internet: Int = 0
)

data class KoramilRekap(
    val koramil: String = "",
    val managerAda: Int = 0,
    val managerTidakAda: Int = 0,
    val opSudah: Int = 0,
    val opSiap: Int = 0,
    val opBelum: Int = 0,
    val jumlahKdkmp: Int = 0
)

data class KdkmpItem(
    val no: Int = 0,
    val koramil: String = "",
    val kecamatan: String = "",
    val namaKdkmp: String = "",
    val idFolderKdkmp: String = "",
    val linkFolderKdkmp: String = "",
    val linkDokSarpras: String = "",
    val linkLaporan: String = "",
    val statusManager: String = "",
    val namaManager: String = "",
    val statusOperasional: String = ""
)

data class KdkmpDetail(
    val namaKdkmp: String = "",
    val koramil: String = "",
    val kecamatan: String = "",
    val manager: ManagerData? = null,
    val sarpras1: Sarpras1Data? = null,
    val sarpras2: Sarpras2Data? = null,
    val pos: PosData? = null,
    val lpg: DistribusiData? = null,
    val beras: DistribusiData? = null,
    val pupuk: DistribusiData? = null,
    val drive: DriveFolderInfo? = null
)

data class ManagerData(
    val bangunan: String = "",
    val statusManager: String = "",
    val namaManager: String = "",
    val noHpManager: String = "",
    val namaBabinsa: String = "",
    val noHpBabinsa: String = "",
    val koordinat: String = "",
    val keterangan: String = ""
)

data class Sarpras1Data(
    val statusOperasional: String = "",
    val rakStatus: String = "",
    val rakKet: String = "",
    val mebelStatus: String = "",
    val mebelKet: String = "",
    val cctvStatus: String = "",
    val cctvKet: String = "",
    val kasirStatus: String = "",
    val kasirKet: String = "",
    val internetStatus: String = "",
    val internetKet: String = "",
    val acStatus: String = "",
    val acKet: String = "",
    val listrikStatus: String = "",
    val listrikKet: String = "",
    val airStatus: String = "",
    val airKet: String = ""
)

data class Sarpras2Data(
    val truckStatus: String = "",
    val truckJumlah: String = "",
    val pickupStatus: String = "",
    val pickupJumlah: String = "",
    val aparStatus: String = "",
    val aparJumlah: String = "",
    val printerStatus: String = "",
    val printerJumlah: String = "",
    val palletStatus: String = "",
    val palletJumlah: String = "",
    val keterangan: String = ""
)

data class PosData(
    val status: String = "",
    val versi: String = "",
    val tanggalAktifasi: String = "",
    val keterangan: String = ""
)

data class DistribusiData(
    val status: String = "",
    val tahap1Jumlah: String = "",
    val tahap1Tanggal: String = "",
    val tahap2Jumlah: String = "",
    val tahap2Tanggal: String = "",
    val keterangan: String = ""
)

data class DriveFolderInfo(
    val idFolderKdkmp: String = "",
    val linkFolderKdkmp: String = "",
    val linkDokSarpras: String = "",
    val linkLaporan: String = "",
    val filesSarpras: List<DriveFileItem> = emptyList(),
    val filesLaporan: List<DriveFileItem> = emptyList()
)

data class DriveFileItem(
    val id: String = "",
    val name: String = "",
    val mimeType: String = "",
    val url: String = "",
    val updatedAt: String = ""
)

data class UploadResult(
    val fileId: String = "",
    val fileName: String = "",
    val webViewLink: String = "",
    val folderUrl: String = "",
    val kategori: String = ""
)

data class VendorItem(
    val no: Int = 0,
    val kategori: String = "",
    val vendor: String = "",
    val pic: String = "",
    val noHp: String = "",
    val status: String = ""
)
