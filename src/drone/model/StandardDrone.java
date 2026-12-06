package drone.model;

public class StandardDrone extends Drone {
    public StandardDrone(String id) {
        super(id, 5.0, 2.0);
    }

    @Override
    public double hitungKonsumsiBaterai(double jarak) {
        return getKonsumsiPerKm() * jarak;
    }

    @Override
    public void info() {
        super.info();
        System.out.println("Jenis: StandardDrone (Maks 5 kg, Konsumsi 2%/km)");
    }
}