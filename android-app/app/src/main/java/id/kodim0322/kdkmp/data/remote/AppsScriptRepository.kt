package id.kodim0322.kdkmp.data.remote

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import id.kodim0322.kdkmp.BuildConfig
import id.kodim0322.kdkmp.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class AppsScriptRepository(
    private val baseUrl: String = BuildConfig.APPS_SCRIPT_URL,
    private val apiKey: String = BuildConfig.API_KEY
) {
    private val gson = Gson()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private fun parseResponseBody(bodyStr: String, httpCode: Int): String {
        val trimmed = bodyStr.trim()
        if (trimmed.startsWith("<")) {
            throw IllegalStateException(
                "Server mengembalikan halaman HTML (HTTP $httpCode). Pastikan URL Web App Apps Script sudah di-deploy dengan akses Anyone."
            )
        }
        return trimmed
    }

    private suspend inline fun <reified T> get(
        action: String,
        params: Map<String, String> = emptyMap()
    ): Result<T> = withContext(Dispatchers.IO) {
        try {
            val base = baseUrl.toHttpUrlOrNull()
                ?: return@withContext Result.failure(IllegalStateException("URL Apps Script tidak valid"))
            val urlBuilder = base.newBuilder().addQueryParameter("action", action)
            if (apiKey.isNotBlank()) urlBuilder.addQueryParameter("key", apiKey)
            params.forEach { (k, v) -> urlBuilder.addQueryParameter(k, v) }

            val request = Request.Builder().url(urlBuilder.build()).get().build()
            val bodyStr = client.newCall(request).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("HTTP ${resp.code}")
                }
                parseResponseBody(raw, resp.code)
            }

            val type = TypeToken.getParameterized(ApiResponse::class.java, T::class.java).type
            val parsed: ApiResponse<T> = gson.fromJson(bodyStr, type)
            if (!parsed.ok || parsed.data == null) {
                Result.failure(IllegalStateException(parsed.error ?: "Gagal mengambil data"))
            } else {
                Result.success(parsed.data)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend inline fun <reified T> getList(
        action: String,
        params: Map<String, String> = emptyMap()
    ): Result<List<T>> = withContext(Dispatchers.IO) {
        try {
            val base = baseUrl.toHttpUrlOrNull()
                ?: return@withContext Result.failure(IllegalStateException("URL Apps Script tidak valid"))
            val urlBuilder = base.newBuilder().addQueryParameter("action", action)
            if (apiKey.isNotBlank()) urlBuilder.addQueryParameter("key", apiKey)
            params.forEach { (k, v) -> urlBuilder.addQueryParameter(k, v) }

            val request = Request.Builder().url(urlBuilder.build()).get().build()
            val bodyStr = client.newCall(request).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("HTTP ${resp.code}")
                }
                parseResponseBody(raw, resp.code)
            }

            val listType = TypeToken.getParameterized(List::class.java, T::class.java).type
            val respType = TypeToken.getParameterized(ApiResponse::class.java, listType).type
            val parsed: ApiResponse<List<T>> = gson.fromJson(bodyStr, respType)
            if (!parsed.ok || parsed.data == null) {
                Result.failure(IllegalStateException(parsed.error ?: "Gagal mengambil daftar"))
            } else {
                Result.success(parsed.data)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend inline fun <reified T> post(
        payload: Map<String, Any?>
    ): Result<T> = withContext(Dispatchers.IO) {
        try {
            val enriched = payload.toMutableMap()
            if (apiKey.isNotBlank()) enriched["key"] = apiKey
            val json = gson.toJson(enriched)

            val request = Request.Builder()
                .url(baseUrl)
                .post(json.toRequestBody(jsonMediaType))
                .build()

            val bodyStr = client.newCall(request).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("HTTP ${resp.code}")
                }
                parseResponseBody(raw, resp.code)
            }

            val type = TypeToken.getParameterized(ApiResponse::class.java, T::class.java).type
            val parsed: ApiResponse<T> = gson.fromJson(bodyStr, type)
            if (!parsed.ok || parsed.data == null) {
                Result.failure(IllegalStateException(parsed.error ?: "Gagal menyimpan data"))
            } else {
                Result.success(parsed.data)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDashboard(): Result<DashboardData> = get("dashboard")

    suspend fun getKdkmpList(koramil: String = ""): Result<List<KdkmpItem>> =
        getList("kdkmp_list", if (koramil.isBlank()) emptyMap() else mapOf("koramil" to koramil))

    suspend fun getKdkmpDetail(nama: String, koramil: String): Result<KdkmpDetail> =
        get("kdkmp_detail", mapOf("nama" to nama, "koramil" to koramil))

    suspend fun getVendors(): Result<List<VendorItem>> = getList("vendors")

    suspend fun updateManager(namaKdkmp: String, data: ManagerData): Result<Map<String, Any>> =
        post(
            mapOf(
                "action" to "update_manager",
                "namaKdkmp" to namaKdkmp,
                "bangunan" to data.bangunan,
                "statusManager" to data.statusManager,
                "namaManager" to data.namaManager,
                "noHpManager" to data.noHpManager,
                "namaBabinsa" to data.namaBabinsa,
                "noHpBabinsa" to data.noHpBabinsa,
                "koordinat" to data.koordinat,
                "keterangan" to data.keterangan
            )
        )

    suspend fun updateSarpras1(namaKdkmp: String, data: Sarpras1Data): Result<Map<String, Any>> =
        post(
            mapOf(
                "action" to "update_sarpras1",
                "namaKdkmp" to namaKdkmp,
                "statusOperasional" to data.statusOperasional,
                "rakStatus" to data.rakStatus, "rakKet" to data.rakKet,
                "mebelStatus" to data.mebelStatus, "mebelKet" to data.mebelKet,
                "cctvStatus" to data.cctvStatus, "cctvKet" to data.cctvKet,
                "kasirStatus" to data.kasirStatus, "kasirKet" to data.kasirKet,
                "internetStatus" to data.internetStatus, "internetKet" to data.internetKet,
                "acStatus" to data.acStatus, "acKet" to data.acKet,
                "listrikStatus" to data.listrikStatus, "listrikKet" to data.listrikKet,
                "airStatus" to data.airStatus, "airKet" to data.airKet
            )
        )

    suspend fun updateSarpras2(namaKdkmp: String, data: Sarpras2Data): Result<Map<String, Any>> =
        post(
            mapOf(
                "action" to "update_sarpras2",
                "namaKdkmp" to namaKdkmp,
                "truckStatus" to data.truckStatus, "truckJumlah" to data.truckJumlah,
                "pickupStatus" to data.pickupStatus, "pickupJumlah" to data.pickupJumlah,
                "aparStatus" to data.aparStatus, "aparJumlah" to data.aparJumlah,
                "printerStatus" to data.printerStatus, "printerJumlah" to data.printerJumlah,
                "palletStatus" to data.palletStatus, "palletJumlah" to data.palletJumlah,
                "keterangan" to data.keterangan
            )
        )

    suspend fun updatePos(namaKdkmp: String, data: PosData): Result<Map<String, Any>> =
        post(
            mapOf(
                "action" to "update_distribusi",
                "jenis" to "pos",
                "namaKdkmp" to namaKdkmp,
                "status" to data.status,
                "versi" to data.versi,
                "tanggalAktifasi" to data.tanggalAktifasi,
                "keterangan" to data.keterangan
            )
        )

    suspend fun updateDistribusi(
        jenis: String,
        namaKdkmp: String,
        data: DistribusiData
    ): Result<Map<String, Any>> =
        post(
            mapOf(
                "action" to "update_distribusi",
                "jenis" to jenis,
                "namaKdkmp" to namaKdkmp,
                "status" to data.status,
                "tahap1Jumlah" to data.tahap1Jumlah,
                "tahap1Tanggal" to data.tahap1Tanggal,
                "tahap2Jumlah" to data.tahap2Jumlah,
                "tahap2Tanggal" to data.tahap2Tanggal,
                "keterangan" to data.keterangan
            )
        )

    suspend fun uploadFile(
        context: Context,
        koramil: String,
        namaKdkmp: String,
        kategori: String,
        uri: Uri
    ): Result<UploadResult> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val mimeType = resolver.getType(uri) ?: "application/octet-stream"
            val fileName = resolveFileName(context, uri)
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(IllegalStateException("File tidak bisa dibaca"))
            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)

            post<UploadResult>(
                mapOf(
                    "action" to "upload_file",
                    "koramil" to koramil,
                    "namaKdkmp" to namaKdkmp,
                    "kategori" to kategori,
                    "fileName" to fileName,
                    "mimeType" to mimeType,
                    "base64Data" to base64
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun resolveFileName(context: Context, uri: Uri): String {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                return cursor.getString(idx)
            }
        }
        return "dokumen_${System.currentTimeMillis()}"
    }
}
