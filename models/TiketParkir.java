package models;

import interfaces.Pembayaran;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;

public class TiketParkir implements Pembayaran {
    private int idTiket;
    private Kendaraan kendaraan;
    private LocalDateTime waktuMasuk;
    private LocalDateTime waktuKeluar;
    private long durasiJam;
    private double totalBiaya;
    private double uangDibayar;

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    // Membuat tiket baru.
    public TiketParkir(int idTiket, Kendaraan kendaraan) {
        this(idTiket, kendaraan, LocalDateTime.now());
    }

    // Membuat tiket dengan waktu masuk yang dibaca dari CSV.
    public TiketParkir(int idTiket, Kendaraan kendaraan, LocalDateTime waktuMasuk) {
        this.idTiket = idTiket;
        this.kendaraan = kendaraan;
        this.waktuMasuk = waktuMasuk;
    }

    // Memulihkan transaksi selesai dari CSV.
    public TiketParkir(int idTiket, Kendaraan kendaraan, LocalDateTime waktuMasuk,
            LocalDateTime waktuKeluar, long durasiJam, double totalBiaya,
            double uangDibayar) {
        this(idTiket, kendaraan, waktuMasuk);
        this.waktuKeluar = waktuKeluar;
        this.durasiJam = durasiJam;
        this.totalBiaya = totalBiaya;
        this.uangDibayar = uangDibayar;
    }

    public void setWaktuKeluar() {
        this.waktuKeluar = LocalDateTime.now();
        long menit = Duration.between(waktuMasuk, waktuKeluar).toMinutes();
        this.durasiJam = (long) Math.ceil(menit / 60.0);
        if (this.durasiJam < 1)
            this.durasiJam = 1;
        this.totalBiaya = kendaraan.getTarifPerJam() * durasiJam;
    }

    public void batalkanProsesKeluar() {
        this.waktuKeluar = null;
        this.durasiJam = 0;
        this.totalBiaya = 0;
        this.uangDibayar = 0;
    }

    @Override
    public void prosesPembayaran(double uangDibayar) {
        this.uangDibayar = uangDibayar;
    }

    public void cetakStruk(double uangDibayar) {
        System.out.println("\n=================================");
        System.out.println("         STRUK PARKIR            ");
        System.out.println("=================================");
        System.out.println("ID Tiket      : " + idTiket);
        System.out.println("Plat Nomor    : " + kendaraan.getPlatNomor());
        System.out.println("Merk          : " + kendaraan.getMerk());
        System.out.println("Jenis         : " + kendaraan.getClass().getSimpleName());
        System.out.println("Tarif/Jam     : Rp " + kendaraan.getTarifPerJam());
        System.out.println("---------------------------------");
        System.out.println("Waktu Masuk   : " + waktuMasuk.format(FORMAT));
        System.out.println("Waktu Keluar  : " + waktuKeluar.format(FORMAT));
        System.out.println("Durasi Parkir : " + durasiJam + " jam");
        System.out.println("---------------------------------");
        System.out.println("Total Biaya   : Rp " + totalBiaya);
        System.out.println("Uang Bayar    : Rp " + uangDibayar);
        System.out.println("Kembalian     : Rp " + getKembalian());
        System.out.println("=================================");
        System.out.println("  Terima kasih telah memarkir!   ");
        System.out.println("=================================\n");
    }

    public int getIdTiket() {
        return idTiket;
    }

    public Kendaraan getKendaraan() {
        return kendaraan;
    }

    public LocalDateTime getWaktuMasuk() {
        return waktuMasuk;
    }

    public LocalDateTime getWaktuKeluar() {
        return waktuKeluar;
    }

    public long getDurasiJam() {
        return durasiJam;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public double getUangDibayar() {
        return uangDibayar;
    }

    public double getKembalian() {
        return uangDibayar - totalBiaya;
    }
}
