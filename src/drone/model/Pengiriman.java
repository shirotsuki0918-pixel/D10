package drone.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pengiriman {
    private String idPengiriman;
    private Drone drone;
    private Paket paket;
    private List<Gangguan> daftarGangguan;
    private String statusPengiriman;
    private LocalDateTime waktuMulai;
    private LocalDateTime waktuSelesai;

    public Pengiriman(String idPengiriman, Drone drone, Paket paket) {
        this.idPengiriman = idPengiriman;
        this.drone = drone;
        this.paket = paket;
        this.daftarGangguan = new ArrayList<>();
        this.statusPengiriman = "Ditugaskan";
        this.waktuMulai = LocalDateTime.now();
    }

    public void mulaiPengantaran() {
        this.statusPengiriman = "Dalam Pengantaran";
    }

    public void catatGangguan(String idGangguan, String jenisGangguan, String keterangan) {
        this.daftarGangguan.add(new Gangguan(idGangguan, jenisGangguan, keterangan));
    }

    public void gantiDrone(Drone dronePengganti) {
        this.drone = dronePengganti;
        this.statusPengiriman = "Ditugaskan";
    }

    public void selesaikanPengiriman() {
        this.statusPengiriman = "Selesai";
        this.waktuSelesai = LocalDateTime.now();
    }

    public void gagalkanPengiriman() {
        this.statusPengiriman = "Gagal";
        this.waktuSelesai = LocalDateTime.now();
    }

    public String getIdPengiriman() {
        return this.idPengiriman;
    }

    public Drone getDrone() {
        return this.drone;
    }

    public Paket getPaket() {
        return this.paket;
    }

    public List<Gangguan> getDaftarGangguan() {
        return this.daftarGangguan;
    }

    public String getStatusPengiriman() {
        return this.statusPengiriman;
    }

    public LocalDateTime getWaktuMulai() {
        return this.waktuMulai;
    }

    public LocalDateTime getWaktuSelesai() {
        return this.waktuSelesai;
    }
}