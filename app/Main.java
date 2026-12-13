package app;

import models.*;
import services.ParkirService;
import exception.KapasitasPenuhException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ParkirService service = new ParkirService(10);
        boolean berjalan = true;

        System.out.println("=== SELAMAT DATANG DI SISTEM PARKIR ===");

        while (berjalan) {
            System.out.println("\n+---------------------------------+");
            System.out.println("|         MENU PARKIR             |");
            System.out.println("+---------------------------------+");
            System.out.println("| 1. Kendaraan Masuk              |");
            System.out.println("| 2. Kendaraan Keluar & Bayar     |");
            System.out.println("| 3. Laporan Parkir Aktif         |");
            System.out.println("| 4. Laporan Transaksi & Pendapatan|");
            System.out.println("| 5. Keluar Aplikasi              |");
            System.out.println("+---------------------------------+");
            System.out.print("Pilih menu (1-5): ");

            String inputMenu = scanner.nextLine();
            int pilihan;
            try {
                pilihan = Integer.parseInt(inputMenu);
            } catch (NumberFormatException e) {
                System.out.println(">>> ERROR: Masukkan angka 1-5!");
                continue;
            }

            switch (pilihan) {
                case 1:
                    try {
                        System.out.print("Masukkan Plat Nomor : ");
                        String plat = scanner.nextLine().trim();
                        if (plat.isEmpty())
                            throw new IllegalArgumentException("Plat nomor tidak boleh kosong!");
                        System.out.print("Masukkan Merk       : ");
                        String merk = scanner.nextLine().trim();
                        if (merk.isEmpty())
                            throw new IllegalArgumentException("Merk tidak boleh kosong!");
                        System.out.print("Jenis Kendaraan (1=Motor, 2=Mobil, 3=Truk): ");
                        int jenis = Integer.parseInt(scanner.nextLine());
                        Kendaraan kendaraan;
                        switch (jenis) {
                            case 1:
                                kendaraan = new Motor(plat, merk);
                                break;
                            case 2:
                                kendaraan = new Mobil(plat, merk);
                                break;
                            case 3:
                                kendaraan = new Truk(plat, merk);
                                break;
                            default:
                                throw new IllegalArgumentException("Jenis kendaraan tidak valid!");
                        }
                        service.kendaraanMasuk(kendaraan);
                    } catch (NumberFormatException e) {
                        System.out.println(">>> ERROR: Input harus angka untuk jenis kendaraan!");
                    } catch (IllegalArgumentException e) {
                        System.out.println(">>> VALIDASI: " + e.getMessage());
                    } catch (KapasitasPenuhException e) {
                        System.out.println(">>> " + e.getMessage());
                    }
                    break;
                case 2:
                    service.prosesKendaraanKeluar(scanner);
                    break;
                case 3:
                    service.tampilkanLaporan();
                    break;
                case 4:
                    service.tampilkanLaporanKeuangan();
                    break;
                case 5:
                    berjalan = false;
                    System.out.println(">>> Terima kasih! Aplikasi ditutup.");
                    break;
                default:
                    System.out.println(">>> Pilihan tidak valid.");
            }
        }
        scanner.close();
    }
}
