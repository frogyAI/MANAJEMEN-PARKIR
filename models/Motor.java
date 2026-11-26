package models;

public class Motor extends Kendaraan {
    public Motor(String platNomor, String merk) {
        super(platNomor, merk);
    }

    @Override
    public double getTarifPerJam() {
        return 2000;
    }
}