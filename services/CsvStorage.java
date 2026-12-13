package services;

import models.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Mengelola penyimpanan kendaraan aktif dan riwayat transaksi dalam file CSV. */
public class CsvStorage {
    private final Path folderData = Path.of("data");
    private final Path fileAktif = folderData.resolve("parkir_aktif.csv");
    private final Path fileRiwayat = folderData.resolve("riwayat_transaksi.csv");

    public ArrayList<TiketParkir> loadParkirAktif() throws IOException {
        ArrayList<TiketParkir> hasil = new ArrayList<>();
        pastikanFile(fileAktif, "id,plat,merk,jenis,waktuMasuk");

        try (BufferedReader reader = Files.newBufferedReader(fileAktif)) {
            String baris = reader.readLine(); // Lewati header.
            int nomorBaris = 1;
            while ((baris = reader.readLine()) != null) {
                nomorBaris++;
                if (baris.isBlank()) continue;
                try {
                    List<String> kolom = parseCsv(baris);
                    int id = Integer.parseInt(kolom.get(0));
                    Kendaraan kendaraan = buatKendaraan(kolom.get(1), kolom.get(2), kolom.get(3));
                    LocalDateTime masuk = LocalDateTime.parse(kolom.get(4));
                    hasil.add(new TiketParkir(id, kendaraan, masuk));
                } catch (RuntimeException e) {
                    throw new IOException("Data parkir aktif tidak valid pada baris " + nomorBaris + ": " + e.getMessage(), e);
                }
            }
        }
        return hasil;
    }

    public ArrayList<TiketParkir> loadRiwayat() throws IOException {
        ArrayList<TiketParkir> hasil = new ArrayList<>();
        pastikanFile(fileRiwayat,
                "id,plat,merk,jenis,waktuMasuk,waktuKeluar,durasiJam,tarifPerJam,totalBiaya,uangDibayar,kembalian");

        try (BufferedReader reader = Files.newBufferedReader(fileRiwayat)) {
            String baris = reader.readLine(); // Lewati header.
            int nomorBaris = 1;
            while ((baris = reader.readLine()) != null) {
                nomorBaris++;
                if (baris.isBlank()) continue;
                try {
                    List<String> kolom = parseCsv(baris);
                    int id = Integer.parseInt(kolom.get(0));
                    Kendaraan kendaraan = buatKendaraan(kolom.get(1), kolom.get(2), kolom.get(3));
                    LocalDateTime masuk = LocalDateTime.parse(kolom.get(4));
                    LocalDateTime keluar = LocalDateTime.parse(kolom.get(5));
                    long durasi = Long.parseLong(kolom.get(6));
                    double biaya = Double.parseDouble(kolom.get(8));
                    double dibayar = Double.parseDouble(kolom.get(9));
                    hasil.add(new TiketParkir(id, kendaraan, masuk, keluar, durasi, biaya, dibayar));
                } catch (RuntimeException e) {
                    throw new IOException("Data riwayat tidak valid pada baris " + nomorBaris + ": " + e.getMessage(), e);
                }
            }
        }
        return hasil;
    }

    public void simpanSemua(List<TiketParkir> parkirAktif, List<TiketParkir> riwayat) throws IOException {
        Files.createDirectories(folderData);

        try (BufferedWriter writer = Files.newBufferedWriter(fileAktif,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("id,plat,merk,jenis,waktuMasuk");
            writer.newLine();
            for (TiketParkir tiket : parkirAktif) {
                Kendaraan k = tiket.getKendaraan();
                tulisBaris(writer, tiket.getIdTiket(), k.getPlatNomor(), k.getMerk(),
                        k.getClass().getSimpleName(), tiket.getWaktuMasuk().toString());
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(fileRiwayat,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("id,plat,merk,jenis,waktuMasuk,waktuKeluar,durasiJam,tarifPerJam,totalBiaya,uangDibayar,kembalian");
            writer.newLine();
            for (TiketParkir tiket : riwayat) {
                Kendaraan k = tiket.getKendaraan();
                tulisBaris(writer, tiket.getIdTiket(), k.getPlatNomor(), k.getMerk(),
                        k.getClass().getSimpleName(), tiket.getWaktuMasuk().toString(),
                        tiket.getWaktuKeluar().toString(), tiket.getDurasiJam(),
                        k.getTarifPerJam(), tiket.getTotalBiaya(), tiket.getUangDibayar(), tiket.getKembalian());
            }
        }
    }

    private void pastikanFile(Path file, String header) throws IOException {
        Files.createDirectories(folderData);
        if (Files.notExists(file)) {
            Files.writeString(file, header + System.lineSeparator(), StandardOpenOption.CREATE_NEW);
        }
    }

    private Kendaraan buatKendaraan(String plat, String merk, String jenis) {
        switch (jenis) {
            case "Motor": return new Motor(plat, merk);
            case "Mobil": return new Mobil(plat, merk);
            case "Truk": return new Truk(plat, merk);
            default: throw new IllegalArgumentException("Jenis kendaraan tidak dikenal: " + jenis);
        }
    }

    private void tulisBaris(BufferedWriter writer, Object... nilai) throws IOException {
        for (int i = 0; i < nilai.length; i++) {
            if (i > 0) writer.write(',');
            writer.write(escapeCsv(String.valueOf(nilai[i])));
        }
        writer.newLine();
    }

    private String escapeCsv(String nilai) {
        String aman = nilai.replace("\"", "\"\"");
        if (aman.contains(",") || aman.contains("\"") || aman.contains("\n") || aman.contains("\r")) {
            return "\"" + aman + "\"";
        }
        return aman;
    }

    // Parser CSV sederhana yang mendukung koma dan tanda kutip di dalam kolom.
    private List<String> parseCsv(String baris) {
        List<String> hasil = new ArrayList<>();
        StringBuilder kolom = new StringBuilder();
        boolean diDalamKutip = false;
        for (int i = 0; i < baris.length(); i++) {
            char c = baris.charAt(i);
            if (c == '"') {
                if (diDalamKutip && i + 1 < baris.length() && baris.charAt(i + 1) == '"') {
                    kolom.append('"');
                    i++;
                } else {
                    diDalamKutip = !diDalamKutip;
                }
            } else if (c == ',' && !diDalamKutip) {
                hasil.add(kolom.toString());
                kolom.setLength(0);
            } else {
                kolom.append(c);
            }
        }
        if (diDalamKutip) throw new IllegalArgumentException("Tanda kutip CSV tidak berpasangan");
        hasil.add(kolom.toString());
        return hasil;
    }
}
