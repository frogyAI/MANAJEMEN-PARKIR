package services;

import models.*;
import exception.KapasitasPenuhException;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

public class ParkirService {
    private ArrayList<TiketParkir> daftarParkir;
    private ArrayList<TiketParkir> riwayatTransaksi;
    private int kapasitasMaksimal;
    private int idCounter;
    private CsvStorage storage;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public ParkirService(int kapasitasMaksimal) {
        this.daftarParkir = new ArrayList<>();
        this.riwayatTransaksi = new ArrayList<>();
        this.kapasitasMaksimal = kapasitasMaksimal;
        this.storage = new CsvStorage();
        this.idCounter = 1;
        muatData();
    }

    private void muatData() {
        try {
            daftarParkir = storage.loadParkirAktif();
            riwayatTransaksi = storage.loadRiwayat();
            int idTerbesar = 0;
            for (TiketParkir tiket : daftarParkir)
                idTerbesar = Math.max(idTerbesar, tiket.getIdTiket());
            for (TiketParkir tiket : riwayatTransaksi)
                idTerbesar = Math.max(idTerbesar, tiket.getIdTiket());
            idCounter = idTerbesar + 1;
            System.out.println(">>> Data CSV berhasil dimuat: " + daftarParkir.size()
                    + " kendaraan aktif, " + riwayatTransaksi.size() + " transaksi selesai.");
        } catch (IOException e) {
            throw new IllegalStateException("Gagal memuat database CSV: " + e.getMessage(), e);
        }
    }

    private void simpanData() {
        try {
            storage.simpanSemua(daftarParkir, riwayatTransaksi);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menyimpan database CSV: " + e.getMessage(), e);
        }
    }

    // 1. Kendaraan masuk dan langsung disimpan ke CSV.
    public void kendaraanMasuk(Kendaraan kendaraan) throws KapasitasPenuhException {
        if (daftarParkir.size() >= kapasitasMaksimal) {
            throw new KapasitasPenuhException("Area parkir sudah penuh!");
        }
        if (cariKendaraan(kendaraan.getPlatNomor()) != null) {
            throw new IllegalArgumentException("Kendaraan dengan plat " + kendaraan.getPlatNomor() + " sudah parkir!");
        }

        TiketParkir tiket = new TiketParkir(idCounter++, kendaraan);
        daftarParkir.add(tiket);
        simpanData();
        System.out.println("\n>>> Kendaraan BERHASIL MASUK.");
        System.out.println(">>> ID Tiket   : " + tiket.getIdTiket());
        System.out.println(">>> Plat Nomor : " + kendaraan.getPlatNomor());
        System.out.println(">>> Waktu Masuk: " + tiket.getWaktuMasuk().format(FORMAT));
        System.out.println(">>> Data tersimpan ke data/parkir_aktif.csv");
    }

    public TiketParkir cariKendaraan(String platNomor) {
        for (TiketParkir tiket : daftarParkir) {
            if (tiket.getKendaraan().getPlatNomor().equalsIgnoreCase(platNomor))
                return tiket;
        }
        return null;
    }

    public TiketParkir cariKendaraan(int idTiket) {
        for (TiketParkir tiket : daftarParkir) {
            if (tiket.getIdTiket() == idTiket)
                return tiket;
        }
        return null;
    }

    // 2. Kendaraan keluar, pembayaran disimpan sebagai transaksi selesai.
    public void prosesKendaraanKeluar(Scanner scanner) {
        System.out.print("Masukkan Plat Nomor (atau ID Tiket): ");
        String input = scanner.nextLine().trim();
        TiketParkir tiket = cariKendaraan(input);
        if (tiket == null) {
            try {
                tiket = cariKendaraan(Integer.parseInt(input));
            } catch (NumberFormatException ignored) {
            }
        }
        if (tiket == null) {
            System.out.println(">>> ERROR: Kendaraan tidak ditemukan!");
            return;
        }

        tiket.setWaktuKeluar();
        System.out.println("\n>>> Kendaraan ditemukan.");
        System.out.println(">>> Durasi Parkir : " + tiket.getDurasiJam() + " jam");
        System.out.println(">>> Total Biaya   : Rp " + tiket.getTotalBiaya());
        System.out.print(">>> Lanjutkan pembayaran? (Y/N): ");
        String konfirmasi = scanner.nextLine().trim();
        if (!konfirmasi.equalsIgnoreCase("Y")) {
            tiket.batalkanProsesKeluar();
            System.out.println(">>> Pembayaran dibatalkan. Kendaraan masih parkir.");
            return;
        }

        System.out.print(">>> Masukkan Uang Bayar: Rp ");
        double uangBayar;
        try {
            uangBayar = Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            tiket.batalkanProsesKeluar();
            System.out.println(">>> ERROR: Uang bayar harus berupa angka!");
            return;
        }
        if (uangBayar < tiket.getTotalBiaya()) {
            tiket.batalkanProsesKeluar();
            System.out.println(">>> ERROR: Uang tidak cukup! Silakan ulangi proses kendaraan keluar.");
            return;
        }

        tiket.prosesPembayaran(uangBayar);
        tiket.cetakStruk(uangBayar);
        daftarParkir.remove(tiket);
        riwayatTransaksi.add(tiket);
        simpanData();
        System.out.println(">>> Kendaraan " + tiket.getKendaraan().getPlatNomor() + " sudah keluar dari area parkir.");
        System.out.println(">>> Transaksi tersimpan ke data/riwayat_transaksi.csv");
    }

    // 3. Laporan kendaraan yang masih berada di area parkir.
    public void tampilkanLaporan() {
        System.out.println("\n=== LAPORAN PARKIR AKTIF ===");
        System.out.println("Terisi: " + daftarParkir.size() + " / " + kapasitasMaksimal);
        if (daftarParkir.isEmpty()) {
            System.out.println("(Tidak ada kendaraan parkir)");
        } else {
            for (TiketParkir t : daftarParkir) {
                System.out.println("- ID " + t.getIdTiket() + " | " + t.getKendaraan().getPlatNomor()
                        + " | " + t.getKendaraan().getClass().getSimpleName()
                        + " | Masuk: " + t.getWaktuMasuk().format(FORMAT));
            }
        }
        System.out.println("============================");
    }

    // 5. Riwayat transaksi dan ringkasan pendapatan.
    public void tampilkanLaporanKeuangan() {
        double totalPendapatan = 0;
        for (TiketParkir tiket : riwayatTransaksi)
            totalPendapatan += tiket.getTotalBiaya();

        System.out.println("\n====== LAPORAN TRANSAKSI & PENDAPATAN ======");
        System.out.println("Jumlah transaksi selesai : " + riwayatTransaksi.size());
        System.out.println("Total pendapatan         : Rp " + totalPendapatan);
        if (riwayatTransaksi.isEmpty()) {
            System.out.println("(Belum ada transaksi selesai)");
        } else {
            System.out.println("-------------------------------------------");
            for (TiketParkir t : riwayatTransaksi) {
                System.out.println("ID " + t.getIdTiket() + " | " + t.getKendaraan().getPlatNomor()
                        + " | " + t.getKendaraan().getClass().getSimpleName()
                        + " | Keluar: " + t.getWaktuKeluar().format(FORMAT)
                        + " | Biaya: Rp " + t.getTotalBiaya()
                        + " | Bayar: Rp " + t.getUangDibayar()
                        + " | Kembali: Rp " + t.getKembalian());
            }
        }
        System.out.println("===========================================");
    }
}
