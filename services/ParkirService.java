package services;

import models.*;
import exception.KapasitasPenuhException;
import java.util.ArrayList;
import java.util.Scanner;

public class ParkirService {
    private ArrayList<TiketParkir> daftarParkir;
    private int kapasitasMaksimal;
    private int idCounter;

    public ParkirService(int kapasitasMaksimal) {
        this.daftarParkir = new ArrayList<>();
        this.kapasitasMaksimal = kapasitasMaksimal;
        this.idCounter = 1;
    }

    // 1 & 2 & 3. KENDARAAN MASUK -> Input Plat -> Simpan Waktu Masuk otomatis
    public void kendaraanMasuk(Kendaraan kendaraan) throws KapasitasPenuhException {
        if (daftarParkir.size() >= kapasitasMaksimal) {
            throw new KapasitasPenuhException("Area parkir sudah penuh!");
        }

        // Cek plat sudah terdaftar atau belum (mencegah double input)
        if (cariKendaraan(kendaraan.getPlatNomor()) != null) {
            throw new IllegalArgumentException("Kendaraan dengan plat " + kendaraan.getPlatNomor() + " sudah parkir!");
        }

        TiketParkir tiket = new TiketParkir(idCounter++, kendaraan); // Waktu masuk otomatis disimpan
        daftarParkir.add(tiket);
        System.out.println("\n>>> Kendaraan BERHASIL MASUK.");
        System.out.println(">>> ID Tiket   : " + tiket.getIdTiket());
        System.out.println(">>> Plat Nomor : " + kendaraan.getPlatNomor());
        System.out.println(">>> Waktu Masuk: " + tiket.getWaktuMasuk().format(TiketParkir.FORMAT));
    }

    // Overloading: cari berdasarkan plat
    public TiketParkir cariKendaraan(String platNomor) {
        for (TiketParkir tiket : daftarParkir) {
            if (tiket.getKendaraan().getPlatNomor().equalsIgnoreCase(platNomor)) {
                return tiket;
            }
        }
        return null;
    }

    // Overloading: cari berdasarkan ID
    public TiketParkir cariKendaraan(int idTiket) {
        for (TiketParkir tiket : daftarParkir) {
            if (tiket.getIdTiket() == idTiket) {
                return tiket;
            }
        }
        return null;
    }

    // 4, 5, 6, 7, 8. KELUAR -> Hitung Otomatis -> Verifikasi -> Cetak Struk ->
    // Keluar
    public void prosesKendaraanKeluar(Scanner scanner) {
        System.out.print("Masukkan Plat Nomor (atau ID Tiket): ");
        String input = scanner.nextLine().trim();

        TiketParkir tiket = null;

        // Coba cari berdasarkan plat, jika tidak ada coba parse sebagai ID
        tiket = cariKendaraan(input);
        if (tiket == null) {
            try {
                int id = Integer.parseInt(input);
                tiket = cariKendaraan(id);
            } catch (NumberFormatException ignored) {
            }
        }

        if (tiket == null) {
            System.out.println(">>> ERROR: Kendaraan tidak ditemukan!");
            return;
        }

        // Hitung tarif otomatis (waktu keluar disimpan, durasi & biaya dihitung)
        tiket.setWaktuKeluar();
        System.out.println("\n>>> Kendaraan ditemukan.");
        System.out.println(">>> Durasi Parkir : " + tiket.getDurasiJam() + " jam");
        System.out.println(">>> Total Biaya   : Rp " + tiket.getTotalBiaya());

        // VERIFIKASI
        System.out.print(">>> Lanjutkan pembayaran? (Y/N): ");
        String konfirmasi = scanner.nextLine().trim();
        if (!konfirmasi.equalsIgnoreCase("Y")) {
            System.out.println(">>> Pembayaran dibatalkan. Kendaraan masih parkir.");
            // Reset waktu keluar agar tidak terpakai
            return;
        }

        // Input uang bayar
        System.out.print(">>> Masukkan Uang Bayar: Rp ");
        double uangBayar;
        try {
            uangBayar = Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println(">>> ERROR: Uang bayar harus berupa angka!");
            return;
        }

        if (uangBayar < tiket.getTotalBiaya()) {
            System.out.println(">>> ERROR: Uang tidak cukup! Total: Rp " + tiket.getTotalBiaya());
            return;
        }

        // CETAK STRUK
        tiket.cetakStruk(uangBayar);

        // KENDARAAN KELUAR (hapus dari daftar parkir aktif)
        daftarParkir.remove(tiket);
        System.out.println(">>> Kendaraan " + tiket.getKendaraan().getPlatNomor() + " sudah keluar dari area parkir.");
    }

    // Laporan sederhana
    public void tampilkanLaporan() {
        System.out.println("\n=== LAPORAN PARKIR AKTIF ===");
        System.out.println("Terisi: " + daftarParkir.size() + " / " + kapasitasMaksimal);
        if (daftarParkir.isEmpty()) {
            System.out.println("(Tidak ada kendaraan parkir)");
        } else {
            for (TiketParkir t : daftarParkir) {
                System.out.println("- ID " + t.getIdTiket() + " | " + t.getKendaraan().getPlatNomor() +
                        " | " + t.getKendaraan().getClass().getSimpleName() +
                        " | Masuk: " + t.getWaktuMasuk().format(TiketParkir.FORMAT));
            }
        }
        System.out.println("============================");
    }
}