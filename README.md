# Sistem Manajemen Parkir - Penyimpanan CSV

## Fitur
- Kendaraan aktif disimpan otomatis ke `data/parkir_aktif.csv`.
- Saat aplikasi dijalankan, data kendaraan aktif dimuat kembali.
- Transaksi kendaraan keluar disimpan ke `data/riwayat_transaksi.csv`.
- Riwayat menyimpan waktu masuk/keluar, jenis kendaraan, durasi, tarif, total biaya, uang dibayar, dan kembalian.
- Menu laporan transaksi menampilkan jumlah transaksi dan total pendapatan.
- ID tiket dilanjutkan dari ID terbesar pada kedua file CSV.

## Struktur tambahan
```text
services/
  CsvStorage.java
  ParkirService.java

data/
  parkir_aktif.csv       # dibuat otomatis saat aplikasi pertama kali dijalankan
  riwayat_transaksi.csv  # dibuat otomatis saat aplikasi pertama kali dijalankan
```

## Cara menjalankan (Windows CMD)
Jalankan perintah dari folder `MANAJEMEN-PARKIR`:

```bash
javac app\\*.java models\\*.java services\\*.java interfaces\\*.java exception\\*.java
java app.Main
```

Folder `data` dibuat otomatis di direktori kerja tempat perintah `java app.Main` dijalankan. Jangan menghapus atau mengedit CSV ketika aplikasi sedang berjalan.

## Menu
1. Kendaraan Masuk
2. Kendaraan Keluar & Bayar
3. Laporan Parkir Aktif
4. Laporan Transaksi & Pendapatan
5. Keluar Aplikasi

## Catatan
- File CSV menggunakan UTF-8 dan format waktu ISO `LocalDateTime` agar presisi waktu tersimpan.
- Tampilan tanggal di terminal menggunakan format `dd-MM-yyyy HH:mm:ss`.
- Tarif kendaraan mengikuti method `getTarifPerJam()` pada masing-masing class kendaraan.
