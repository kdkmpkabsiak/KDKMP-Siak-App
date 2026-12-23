# Aplikasi Android KDKMP Kodim 0322/Siak + Google Apps Script

Project ini menghubungkan aplikasi Android (Kotlin + Jetpack Compose) dengan:
- **Google Sheets**: `1ynUsU7upj3qJw9Pd0b0KVtII4ZgM5Lsbeofn-qnslPk`
- **Google Drive Root**: `11yoyDsWlg1Lwdhf5jLvoUQQUgQuS4GiV` (`Koramil > Nama_KDKMP > Dokumentasi_Sarpras & Laporan`)

## 1. Deploy Google Apps Script (`apps-script/`)
1. Buka Google Sheets KDKMP Anda, klik menu **Extensions > Apps Script** (atau buat project baru di [script.google.com](https://script.google.com)).
2. Salin isi `apps-script/Code.gs` ke editor Apps Script.
3. (Opsional) Aktifkan tampilan `appsscript.json` di *Project Settings* dan salin isi `apps-script/appsscript.json`.
4. Klik **Deploy > New deployment**:
   - Type: **Web app**
   - Execute as: **Me** (`USER_DEPLOYING`)
   - Who has access: **Anyone** (`ANYONE_ANONYMOUS`)
5. Salin **Web app URL** yang muncul (`https://script.google.com/macros/s/.../exec`).

## 2. Konfigurasi & Build Aplikasi Android (`android-app/`)
1. Buka folder `android-app/` menggunakan **Android Studio**.
2. Buka file `app/build.gradle.kts`, lalu ganti nilai `APPS_SCRIPT_URL` dengan Web App URL dari langkah 1.
3. Klik **Sync Now** dan jalankan di emulator atau perangkat Android (**Build > Build APK(s)** untuk menghasilkan APK).

## Fitur Utama
- **Dashboard Live**: Sinkron langsung dengan tab `Dashboard` (Total 79 KDKMP, Manager, Operasional, Sarpras, Rekap per Koramil).
- **Data KDKMP**: Filter per Koramil (01–06), cari nama KDKMP/Kecamatan/Manager, lihat & edit `Data_Manager` serta `Data_Sarpras_1` langsung ke Google Sheets.
- **Upload Dokumentasi Sarpras & Laporan**: Pilih foto/PDF/dokumen dari HP, lalu upload otomatis masuk ke folder `Koramil > Nama_KDKMP > Dokumentasi_Sarpras` atau `Laporan` di Google Drive.
