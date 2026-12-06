package drone.model;

public class HeavyCargoDrone extends Drone {
    public HeavyCargoDrone(String id) {
        super(id, 20.0, 3.0);
    }

    @Override
    public double hitungKonsumsiBaterai(double jarak) {
        return getKonsumsiPerKm() * jarak;
    }

    @Override
    public void info() {
        super.info();
        System.out.println("Jenis: HeavyCargoDrone (Maks 20 kg, Konsumsi 3%/km)");
    }
}