/**
 * Backend Google Apps Script untuk Aplikasi Android KDKMP Kodim 0322/Siak
 * Terhubung ke:
 * - Spreadsheet: 1ynUsU7upj3qJw9Pd0b0KVtII4ZgM5Lsbeofn-qnslPk
 * - Root Drive Folder: 11yoyDsWlg1Lwdhf5jLvoUQQUgQuS4GiV
 */

const SPREADSHEET_ID = '1ynUsU7upj3qJw9Pd0b0KVtII4ZgM5Lsbeofn-qnslPk';
const ROOT_DRIVE_FOLDER_ID = '11yoyDsWlg1Lwdhf5jLvoUQQUgQuS4GiV';
// Opsional: isi dengan API Key rahasia jika ingin membatasi akses dari aplikasi Android
const API_KEY = '';

function doGet(e) {
  return handleRequest_(e, 'GET');
}

function doPost(e) {
  return handleRequest_(e, 'POST');
}

function handleRequest_(e, method) {
  try {
    const params = (e && e.parameter) ? e.parameter : {};
    let body = {};
    if (method === 'POST' && e && e.postData && e.postData.contents) {
      body = JSON.parse(e.postData.contents);
    }

    const apiKey = params.key || body.key || '';
    if (API_KEY && apiKey !== API_KEY) {
      return jsonResponse_({ ok: false, error: 'Unauthorized: API key tidak valid' });
    }

    const action = params.action || body.action || 'dashboard';

    switch (action) {
      case 'dashboard':
        return jsonResponse_({ ok: true, data: getDashboardData_() });
      case 'kdkmp_list':
        return jsonResponse_({ ok: true, data: getKdkmpList_(params.koramil || '') });
      case 'kdkmp_detail':
        return jsonResponse_({
          ok: true,
          data: getKdkmpDetail_(params.nama || '', params.koramil || '')
        });
      case 'vendors':
        return jsonResponse_({ ok: true, data: getVendors_() });
      case 'update_manager':
        return jsonResponse_({ ok: true, data: updateManager_(body) });
      case 'update_sarpras1':
        return jsonResponse_({ ok: true, data: updateSarpras1_(body) });
      case 'update_sarpras2':
        return jsonResponse_({ ok: true, data: updateSarpras2_(body) });
      case 'update_distribusi':
        return jsonResponse_({ ok: true, data: updateDistribusi_(body) });
      case 'upload_file':
        return jsonResponse_({ ok: true, data: uploadFileToDrive_(body) });
      default:
        return jsonResponse_({ ok: false, error: 'Action tidak dikenal: ' + action });
    }
  } catch (err) {
    return jsonResponse_({ ok: false, error: err.message || String(err) });
  }
}

function jsonResponse_(obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}

function getSs_() {
  return SpreadsheetApp.openById(SPREADSHEET_ID);
}

// ==========================================
// 1. DASHBOARD
// ==========================================
function getDashboardData_() {
  const ss = getSs_();
  const sheet = ss.getSheetByName('Dashboard');
  const values = sheet.getDataRange().getValues();

  // Rekap Manager (baris 7 di sheet -> index 6)
  const totalKdkmp = Number(values[6][1]) || 79;
  const managerAda = Number(values[6][2]) || 0;
  const managerTidakAda = Number(values[6][3]) || 0;
  const opSudah = Number(values[6][4]) || 0;
  const opSiap = Number(values[6][5]) || 0;
  const opBelum = Number(values[6][6]) || 0;

  // Rekap per Koramil (baris 12..17 -> index 11..16)
  const rekapKoramil = [];
  for (let r = 11; r <= 16; r++) {
    if (!values[r] || !values[r][1]) continue;
    rekapKoramil.push({
      koramil: String(values[r][1]),
      managerAda: Number(values[r][2]) || 0,
      managerTidakAda: Number(values[r][3]) || 0,
      opSudah: Number(values[r][4]) || 0,
      opSiap: Number(values[r][5]) || 0,
      opBelum: Number(values[r][6]) || 0,
      jumlahKdkmp: Number(values[r][7]) || 0
    });
  }

  // Rekap Data Sarpras (baris 23 -> index 22)
  const sarprasSummary = {
    rak: Number(values[22][2]) || 0,
    mebel: Number(values[22][3]) || 0,
    cctv: Number(values[22][4]) || 0,
    mesinKasir: Number(values[22][5]) || 0,
    internet: Number(values[22][6]) || 0
  };

  return {
    totalKdkmp: totalKdkmp,
    managerAda: managerAda,
    managerTidakAda: managerTidakAda,
    opSudah: opSudah,
    opSiap: opSiap,
    opBelum: opBelum,
    sarprasSummary: sarprasSummary,
    rekapKoramil: rekapKoramil
  };
}

// ==========================================
// 2. DAFTAR KDKMP (MERGE LOG_DRIVE + MANAGER + SARPRAS_1)
// ==========================================
function getKdkmpList_(filterKoramil) {
  const ss = getSs_();
  const logRows = ss.getSheetByName('Log_Drive_KDKMP').getDataRange().getValues();
  const managerMap = buildRowMapByKdkmp_(ss.getSheetByName('Data_Manager'), 3);
  const sarprasMap = buildRowMapByKdkmp_(ss.getSheetByName('Data_Sarpras_1'), 3);

  const list = [];
  for (let i = 1; i < logRows.length; i++) {
    const row = logRows[i];
    const nama = String(row[3] || '').trim();
    if (!nama) continue;
    const koramil = String(row[1] || '').trim();
    if (filterKoramil && koramil.toLowerCase().indexOf(filterKoramil.toLowerCase()) === -1) {
      continue;
    }

    const mgr = managerMap[nama.toLowerCase()];
    const srp = sarprasMap[nama.toLowerCase()];

    list.push({
      no: Number(row[0]) || i,
      koramil: koramil,
      kecamatan: String(row[2] || '').trim(),
      namaKdkmp: nama,
      idFolderKdkmp: String(row[4] || '').trim(),
      linkFolderKdkmp: String(row[5] || '').trim(),
      linkDokSarpras: String(row[6] || '').trim(),
      linkLaporan: String(row[7] || '').trim(),
      statusManager: mgr ? String(mgr.data[5] || '') : '',
      namaManager: mgr ? String(mgr.data[6] || '') : '',
      statusOperasional: srp ? String(srp.data[3] || '') : ''
    });
  }
  return list;
}

// ==========================================
// 3. DETAIL KDKMP + FILE DRIVE
// ==========================================
function getKdkmpDetail_(namaKdkmp, koramil) {
  if (!namaKdkmp) throw new Error('Parameter nama wajib diisi');
  const ss = getSs_();
  const key = namaKdkmp.trim().toLowerCase();

  const mgrEntry = buildRowMapByKdkmp_(ss.getSheetByName('Data_Manager'), 3)[key];
  const srp1Entry = buildRowMapByKdkmp_(ss.getSheetByName('Data_Sarpras_1'), 3)[key];
  const srp2Entry = buildRowMapByKdkmp_(ss.getSheetByName('Data_Sarpras_2'), 3)[key];
  const posEntry = buildRowMapByKdkmp_(ss.getSheetByName('Data_POS'), 3)[key];
  const lpgEntry = buildRowMapByKdkmp_(ss.getSheetByName('Data_LPG 3KG'), 3)[key];
  const berasEntry = buildRowMapByKdkmp_(ss.getSheetByName('Data_Beras SPHP'), 3)[key];
  const pupukEntry = buildRowMapByKdkmp_(ss.getSheetByName('Data_Pupuk'), 3)[key];
  const driveEntry = findLogDriveRow_(ss, namaKdkmp);

  const folders = driveEntry ? {
    idFolderKdkmp: driveEntry.idFolderKdkmp,
    linkFolderKdkmp: driveEntry.linkFolderKdkmp,
    linkDokSarpras: driveEntry.linkDokSarpras,
    linkLaporan: driveEntry.linkLaporan,
    filesSarpras: listFilesInFolderUrl_(driveEntry.linkDokSarpras),
    filesLaporan: listFilesInFolderUrl_(driveEntry.linkLaporan)
  } : null;

  return {
    namaKdkmp: namaKdkmp,
    koramil: koramil || (driveEntry ? driveEntry.koramil : ''),
    kecamatan: mgrEntry ? String(mgrEntry.data[1] || (driveEntry ? driveEntry.kecamatan : '')) : (driveEntry ? driveEntry.kecamatan : ''),
    manager: mgrEntry ? {
      bangunan: String(mgrEntry.data[3] || ''),
      statusManager: String(mgrEntry.data[5] || ''),
      namaManager: String(mgrEntry.data[6] || ''),
      noHpManager: String(mgrEntry.data[7] || ''),
      namaBabinsa: String(mgrEntry.data[9] || ''),
      noHpBabinsa: String(mgrEntry.data[10] || ''),
      koordinat: String(mgrEntry.data[12] || ''),
      keterangan: String(mgrEntry.data[13] || '')
    } : null,
    sarpras1: srp1Entry ? {
      statusOperasional: String(srp1Entry.data[3] || ''),
      rakStatus: String(srp1Entry.data[4] || ''),
      rakKet: String(srp1Entry.data[5] || ''),
      mebelStatus: String(srp1Entry.data[6] || ''),
      mebelKet: String(srp1Entry.data[7] || ''),
      cctvStatus: String(srp1Entry.data[8] || ''),
      cctvKet: String(srp1Entry.data[9] || ''),
      kasirStatus: String(srp1Entry.data[10] || ''),
      kasirKet: String(srp1Entry.data[11] || ''),
      internetStatus: String(srp1Entry.data[12] || ''),
      internetKet: String(srp1Entry.data[13] || ''),
      acStatus: String(srp1Entry.data[14] || ''),
      acKet: String(srp1Entry.data[15] || ''),
      listrikStatus: String(srp1Entry.data[16] || ''),
      listrikKet: String(srp1Entry.data[17] || ''),
      airStatus: String(srp1Entry.data[18] || ''),
      airKet: String(srp1Entry.data[19] || '')
    } : null,
    sarpras2: srp2Entry ? {
      truckStatus: String(srp2Entry.data[3] || ''),
      truckJumlah: String(srp2Entry.data[4] || ''),
      pickupStatus: String(srp2Entry.data[5] || ''),
      pickupJumlah: String(srp2Entry.data[6] || ''),
      aparStatus: String(srp2Entry.data[7] || ''),
      aparJumlah: String(srp2Entry.data[8] || ''),
      printerStatus: String(srp2Entry.data[9] || ''),
      printerJumlah: String(srp2Entry.data[10] || ''),
      palletStatus: String(srp2Entry.data[11] || ''),
      palletJumlah: String(srp2Entry.data[12] || ''),
      keterangan: String(srp2Entry.data[13] || '')
    } : null,
    pos: posEntry ? {
      status: String(posEntry.data[3] || ''),
      versi: String(posEntry.data[4] || ''),
      tanggalAktifasi: String(posEntry.data[5] || ''),
      keterangan: String(posEntry.data[6] || '')
    } : null,
    lpg: lpgEntry ? {
      status: String(lpgEntry.data[3] || ''),
      tahap1Jumlah: String(lpgEntry.data[4] || ''),
      tahap1Tanggal: String(lpgEntry.data[5] || ''),
      tahap2Jumlah: String(lpgEntry.data[6] || ''),
      tahap2Tanggal: String(lpgEntry.data[7] || ''),
      keterangan: String(lpgEntry.data[8] || '')
    } : null,
    beras: berasEntry ? {
      status: String(berasEntry.data[3] || ''),
      tahap1Jumlah: String(berasEntry.data[4] || ''),
      tahap1Tanggal: String(berasEntry.data[5] || ''),
      tahap2Jumlah: String(berasEntry.data[6] || ''),
      tahap2Tanggal: String(berasEntry.data[7] || ''),
      keterangan: String(berasEntry.data[8] || '')
    } : null,
    pupuk: pupukEntry ? {
      status: String(pupukEntry.data[3] || ''),
      tahap1Jumlah: String(pupukEntry.data[4] || ''),
      tahap1Tanggal: String(pupukEntry.data[5] || ''),
      tahap2Jumlah: String(pupukEntry.data[6] || ''),
      tahap2Tanggal: String(pupukEntry.data[7] || ''),
      keterangan: String(pupukEntry.data[8] || '')
    } : null,
    drive: folders
  };
}

// ==========================================
// 4. UPDATE DATA KE SPREADSHEET
// ==========================================
function updateManager_(body) {
  const ss = getSs_();
  const sheet = ss.getSheetByName('Data_Manager');
  const entry = buildRowMapByKdkmp_(sheet, 3)[String(body.namaKdkmp || '').trim().toLowerCase()];
  if (!entry) throw new Error('KDKMP tidak ditemukan di Data_Manager');

  const r = entry.rowIndex;
  if (body.bangunan !== undefined) sheet.getRange(r, 4).setValue(body.bangunan);
  if (body.statusManager !== undefined) sheet.getRange(r, 6).setValue(body.statusManager);
  if (body.namaManager !== undefined) sheet.getRange(r, 7).setValue(body.namaManager);
  if (body.noHpManager !== undefined) sheet.getRange(r, 8).setValue(body.noHpManager);
  if (body.namaBabinsa !== undefined) sheet.getRange(r, 10).setValue(body.namaBabinsa);
  if (body.noHpBabinsa !== undefined) sheet.getRange(r, 11).setValue(body.noHpBabinsa);
  if (body.koordinat !== undefined) sheet.getRange(r, 13).setValue(body.koordinat);
  if (body.keterangan !== undefined) sheet.getRange(r, 14).setValue(body.keterangan);

  return { updatedRow: r, namaKdkmp: body.namaKdkmp };
}

function updateSarpras1_(body) {
  const ss = getSs_();
  const sheet = ss.getSheetByName('Data_Sarpras_1');
  const entry = buildRowMapByKdkmp_(sheet, 3)[String(body.namaKdkmp || '').trim().toLowerCase()];
  if (!entry) throw new Error('KDKMP tidak ditemukan di Data_Sarpras_1');

  const r = entry.rowIndex;
  const cols = [
    [4, body.statusOperasional],
    [5, body.rakStatus], [6, body.rakKet],
    [7, body.mebelStatus], [8, body.mebelKet],
    [9, body.cctvStatus], [10, body.cctvKet],
    [11, body.kasirStatus], [12, body.kasirKet],
    [13, body.internetStatus], [14, body.internetKet],
    [15, body.acStatus], [16, body.acKet],
    [17, body.listrikStatus], [18, body.listrikKet],
    [19, body.airStatus], [20, body.airKet]
  ];
  cols.forEach(function (pair) {
    if (pair[1] !== undefined) sheet.getRange(r, pair[0]).setValue(pair[1]);
  });

  return { updatedRow: r, namaKdkmp: body.namaKdkmp };
}

function updateSarpras2_(body) {
  const ss = getSs_();
  const sheet = ss.getSheetByName('Data_Sarpras_2');
  const entry = buildRowMapByKdkmp_(sheet, 3)[String(body.namaKdkmp || '').trim().toLowerCase()];
  if (!entry) throw new Error('KDKMP tidak ditemukan di Data_Sarpras_2');

  const r = entry.rowIndex;
  const cols = [
    [4, body.truckStatus], [5, body.truckJumlah],
    [6, body.pickupStatus], [7, body.pickupJumlah],
    [8, body.aparStatus], [9, body.aparJumlah],
    [10, body.printerStatus], [11, body.printerJumlah],
    [12, body.palletStatus], [13, body.palletJumlah],
    [14, body.keterangan]
  ];
  cols.forEach(function (pair) {
    if (pair[1] !== undefined) sheet.getRange(r, pair[0]).setValue(pair[1]);
  });

  return { updatedRow: r, namaKdkmp: body.namaKdkmp };
}

function updateDistribusi_(body) {
  const tabMap = {
    'pos': 'Data_POS',
    'lpg': 'Data_LPG 3KG',
    'beras': 'Data_Beras SPHP',
    'pupuk': 'Data_Pupuk'
  };
  const sheetName = tabMap[body.jenis];
  if (!sheetName) throw new Error('Jenis distribusi tidak valid: ' + body.jenis);

  const ss = getSs_();
  const sheet = ss.getSheetByName(sheetName);
  const entry = buildRowMapByKdkmp_(sheet, 3)[String(body.namaKdkmp || '').trim().toLowerCase()];
  if (!entry) throw new Error('KDKMP tidak ditemukan di ' + sheetName);

  const r = entry.rowIndex;
  if (body.jenis === 'pos') {
    if (body.status !== undefined) sheet.getRange(r, 4).setValue(body.status);
    if (body.versi !== undefined) sheet.getRange(r, 5).setValue(body.versi);
    if (body.tanggalAktifasi !== undefined) sheet.getRange(r, 6).setValue(body.tanggalAktifasi);
    if (body.keterangan !== undefined) sheet.getRange(r, 7).setValue(body.keterangan);
  } else {
    if (body.status !== undefined) sheet.getRange(r, 4).setValue(body.status);
    if (body.tahap1Jumlah !== undefined) sheet.getRange(r, 5).setValue(body.tahap1Jumlah);
    if (body.tahap1Tanggal !== undefined) sheet.getRange(r, 6).setValue(body.tahap1Tanggal);
    if (body.tahap2Jumlah !== undefined) sheet.getRange(r, 7).setValue(body.tahap2Jumlah);
    if (body.tahap2Tanggal !== undefined) sheet.getRange(r, 8).setValue(body.tahap2Tanggal);
    if (body.keterangan !== undefined) sheet.getRange(r, 9).setValue(body.keterangan);
  }

  return { updatedRow: r, sheetName: sheetName, namaKdkmp: body.namaKdkmp };
}

// ==========================================
// 5. UPLOAD DOKUMENTASI SARPRAS / LAPORAN KE DRIVE
// ==========================================
function uploadFileToDrive_(body) {
  const koramil = String(body.koramil || '').trim();
  const namaKdkmp = String(body.namaKdkmp || '').trim();
  const kategori = body.kategori === 'Laporan' ? 'Laporan' : 'Dokumentasi_Sarpras';
  const fileName = String(body.fileName || ('upload_' + Date.now() + '.jpg'));
  const mimeType = String(body.mimeType || 'image/jpeg');
  const base64Data = String(body.base64Data || '');

  if (!namaKdkmp || !base64Data) {
    throw new Error('namaKdkmp dan base64Data wajib diisi');
  }

  const ss = getSs_();
  let targetFolder = null;
  const driveEntry = findLogDriveRow_(ss, namaKdkmp);

  if (driveEntry) {
    const url = kategori === 'Laporan' ? driveEntry.linkLaporan : driveEntry.linkDokSarpras;
    const folderId = extractFolderId_(url);
    if (folderId) {
      targetFolder = DriveApp.getFolderById(folderId);
    }
  }

  // Fallback: pastikan hierarki Root > Koramil > Nama_KDKMP > Dokumentasi_Sarpras / Laporan ada
  if (!targetFolder) {
    const rootFolder = DriveApp.getFolderById(ROOT_DRIVE_FOLDER_ID);
    const koramilFolder = getOrCreateSubFolder_(rootFolder, koramil || 'Lainnya');
    const kdkmpFolder = getOrCreateSubFolder_(koramilFolder, namaKdkmp);
    const sarprasFolder = getOrCreateSubFolder_(kdkmpFolder, 'Dokumentasi_Sarpras');
    const laporanFolder = getOrCreateSubFolder_(kdkmpFolder, 'Laporan');
    targetFolder = kategori === 'Laporan' ? laporanFolder : sarprasFolder;
  }

  const bytes = Utilities.base64Decode(base64Data);
  const blob = Utilities.newBlob(bytes, mimeType, fileName);
  const file = targetFolder.createFile(blob);

  return {
    fileId: file.getId(),
    fileName: file.getName(),
    webViewLink: file.getUrl(),
    folderUrl: targetFolder.getUrl(),
    kategori: kategori
  };
}

// ==========================================
// 6. VENDOR LIST
// ==========================================
function getVendors_() {
  const ss = getSs_();
  const rows = ss.getSheetByName('Data_Vendor').getDataRange().getValues();
  const list = [];
  for (let i = 4; i < rows.length; i++) {
    const row = rows[i];
    if (!row[1]) continue;
    list.push({
      no: Number(row[0]) || (i - 3),
      kategori: String(row[1] || ''),
      vendor: String(row[2] || ''),
      pic: String(row[3] || ''),
      noHp: String(row[4] || ''),
      status: String(row[6] || '')
    });
  }
  return list;
}

// ==========================================
// HELPERS
// ==========================================
function buildRowMapByKdkmp_(sheet, colOneBased) {
  const map = {};
  if (!sheet) return map;
  const rows = sheet.getDataRange().getValues();
  for (let i = 0; i < rows.length; i++) {
    const val = String(rows[i][colOneBased - 1] || '').trim();
    if (!val || val === 'Nama KDKMP') continue;
    map[val.toLowerCase()] = {
      rowIndex: i + 1,
      data: rows[i]
    };
  }
  return map;
}

function findLogDriveRow_(ss, namaKdkmp) {
  const rows = ss.getSheetByName('Log_Drive_KDKMP').getDataRange().getValues();
  const target = namaKdkmp.trim().toLowerCase();
  for (let i = 1; i < rows.length; i++) {
    const nama = String(rows[i][3] || '').trim();
    if (nama.toLowerCase() === target) {
      return {
        rowIndex: i + 1,
        koramil: String(rows[i][1] || ''),
        kecamatan: String(rows[i][2] || ''),
        namaKdkmp: nama,
        idFolderKdkmp: String(rows[i][4] || ''),
        linkFolderKdkmp: String(rows[i][5] || ''),
        linkDokSarpras: String(rows[i][6] || ''),
        linkLaporan: String(rows[i][7] || '')
      };
    }
  }
  return null;
}

function extractFolderId_(url) {
  if (!url) return '';
  const m = String(url).match(/folders\/([a-zA-Z0-9_-]+)/);
  return m ? m[1] : '';
}

function getOrCreateSubFolder_(parent, name) {
  const it = parent.getFoldersByName(name);
  if (it.hasNext()) return it.next();
  return parent.createFolder(name);
}

function listFilesInFolderUrl_(url) {
  const id = extractFolderId_(url);
  if (!id) return [];
  const folder = DriveApp.getFolderById(id);
  const files = folder.getFiles();
  const result = [];
  while (files.hasNext()) {
    const f = files.next();
    result.push({
      id: f.getId(),
      name: f.getName(),
      mimeType: f.getMimeType(),
      url: f.getUrl(),
      updatedAt: Utilities.formatDate(f.getLastUpdated(), 'Asia/Jakarta', 'yyyy-MM-dd HH:mm')
    });
  }
  return result;
}
