package drone.model;

import drone.exception.InputTidakValidException;
import java.util.Set;

public abstract class Drone {
    private String id;
    private double kapasitasMaks;
    private double levelBaterai;
    private double konsumsiPerKm;
    private String status;

    private static final Set<String> VALID_STATUS = Set.of("Tersedia", "Sibuk", "Bermasalah");

    public Drone(String id, double kapasitasMaks, double konsumsiPerKm) {
        if (id == null || id.trim().isEmpty()) {
            throw new InputTidakValidException("ID Drone tidak boleh kosong.");
        }
        if (kapasitasMaks <= 0 || konsumsiPerKm <= 0) {
            throw new InputTidakValidException("Kapasitas dan konsumsi baterai harus lebih dari 0.");
        }
        this.id = id.trim();
        this.kapasitasMaks = kapasitasMaks;
        this.konsumsiPerKm = konsumsiPerKm;
        this.levelBaterai = 100.0;
        this.status = "Tersedia";
    }

    public abstract double hitungKonsumsiBaterai(double jarak);

    public double hitungKebutuhanBateraiTotal(double jarak) {
        return (2.0 * hitungKonsumsiBaterai(jarak)) + 10.0;
    }

    public boolean cekKelayakan(double berat, double jarak) {
        if (!"Tersedia".equals(this.status)) {
            return false;
        }
        if (this.levelBaterai < 30.0) {
            return false;
        }
        if (berat <= 0 || berat > this.kapasitasMaks) {
            return false;
        }
        return this.levelBaterai >= hitungKebutuhanBateraiTotal(jarak);
    }

    public void kurangiBaterai(double jumlah) {
        if (jumlah < 0) {
            throw new InputTidakValidException("Pengurangan baterai tidak boleh negatif.");
        }
        this.levelBaterai = Math.max(0.0, this.levelBaterai - jumlah);
    }

    public void isiUlangBaterai() {
        this.levelBaterai = 100.0;
    }

    public void pulihkanStatus() {
        this.status = "Tersedia";
    }

    public void info() {
        System.out.println("ID: " + this.id + " | Kapasitas: " + this.kapasitasMaks
                + " kg | Baterai: " + this.levelBaterai + "% | Status: " + this.status);
    }

    public String getId() {
        return this.id;
    }

    public double getKapasitasMaks() {
        return this.kapasitasMaks;
    }

    public double getLevelBaterai() {
        return this.levelBaterai;
    }

    public double getKonsumsiPerKm() {
        return this.konsumsiPerKm;
    }

    public String getStatus() {
        return this.status;
    }

    public void setLevelBaterai(double levelBaterai) {
        if (levelBaterai < 0.0 || levelBaterai > 100.0) {
            throw new InputTidakValidException("Level baterai harus berada di antara 0 - 100%.");
        }
        this.levelBaterai = levelBaterai;
    }

    public void setStatus(String status) {
        if (!VALID_STATUS.contains(status)) {
            throw new InputTidakValidException("Status drone tidak valid: " + status);
        }
        this.status = status;
    }
}