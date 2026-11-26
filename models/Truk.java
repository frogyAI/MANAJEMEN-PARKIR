package models;

public class Truk extends Kendaraan {
    public Truk(String platNomor, String merk) {
        super(platNomor, merk);
    }

    @Override
    public double getTarifPerJam() {
        return 10000;
    }
}