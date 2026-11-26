package models;

public class Mobil extends Kendaraan {
    public Mobil(String platNomor, String merk) {
        super(platNomor, merk);
    }

    @Override
    public double getTarifPerJam() {
        return 5000;
    }
}