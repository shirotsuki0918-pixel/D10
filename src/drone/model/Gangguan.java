package drone.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Gangguan {
    private String idGangguan;
    private String jenisGangguan;
    private LocalDateTime waktuKejadian;
    private String keterangan;

    public Gangguan(String idGangguan, String jenisGangguan, String keterangan) {
        this.idGangguan = idGangguan;
        this.jenisGangguan = jenisGangguan;
        this.waktuKejadian = LocalDateTime.now();
        this.keterangan = keterangan;
    }

    public String getInfoGangguan() {
        String jam = this.waktuKejadian.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        return "[" + jam + "] " + this.idGangguan + " - " + this.jenisGangguan + ": " + this.keterangan;
    }

    public String getIdGangguan() {
        return this.idGangguan;
    }

    public String getJenisGangguan() {
        return this.jenisGangguan;
    }

    public LocalDateTime getWaktuKejadian() {
        return this.waktuKejadian;
    }

    public String getKeterangan() {
        return this.keterangan;
    }
}