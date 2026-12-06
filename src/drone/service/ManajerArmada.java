package drone.service;

import drone.exception.*;
import drone.model.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ManajerArmada {
    private List<Drone> daftarDrone;
    private PriorityQueue<Paket> antreanPaket;
    private List<Paket> semuaPaket;
    private List<Pengiriman> riwayatPengiriman;
    private List<String> logAktivitas;

    private static final String FILE_DRONE = "data/drone.csv";
    private static final String FILE_RIWAYAT = "data/riwayat.csv";
    private int counterPaket = 100;
    private int counterPengiriman = 200;
    private int counterGangguan = 1;

    public ManajerArmada() {
        this.daftarDrone = FileStorageManager.muatDataDroneCSV(FILE_DRONE);
        this.antreanPaket = new PriorityQueue<>();
        this.semuaPaket = new ArrayList<>();
        this.riwayatPengiriman = new ArrayList<>();
        this.logAktivitas = new ArrayList<>();

        if (this.daftarDrone.isEmpty()) {
            inisialisasiDataAwal();
        } else {
            catatLog("Memuat " + this.daftarDrone.size() + " unit drone dari " + FILE_DRONE);
        }
    }

    private void inisialisasiDataAwal() {
        tambahDrone(new StandardDrone("D-001"));
        tambahDrone(new StandardDrone("D-002"));
        tambahDrone(new HeavyCargoDrone("D-003"));
        tambahDrone(new HeavyCargoDrone("D-004"));
        catatLog("Inisialisasi 4 unit armada awal di pangkalan.");
    }

    private void catatLog(String pesan) {
        String jam = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        this.logAktivitas.add(0, jam + "  " + pesan);
    }

    public void tambahDrone(Drone drone) {
        for (Drone d : this.daftarDrone) {
            if (d.getId().equalsIgnoreCase(drone.getId())) {
                throw new InputTidakValidException("ID Drone " + drone.getId() + " sudah terdaftar.");
            }
        }
        this.daftarDrone.add(drone);
        FileStorageManager.simpanDataDroneCSV(this.daftarDrone, FILE_DRONE);
        catatLog("Drone baru " + drone.getId() + " (" + drone.getClass().getSimpleName() + ") didaftarkan.");
    }

    public void ubahDrone(String idDrone, double levelBateraiBaru, String statusBaru) {
        Drone target = cariDroneById(idDrone);
        target.setLevelBaterai(levelBateraiBaru);
        target.setStatus(statusBaru);
        FileStorageManager.simpanDataDroneCSV(this.daftarDrone, FILE_DRONE);
        catatLog("Data drone " + idDrone + " diperbarui (Baterai: " + levelBateraiBaru + "%, Status: " + statusBaru + ").");
    }

    public void hapusDrone(String idDrone) {
        Drone target = cariDroneById(idDrone);
        if ("Sibuk".equals(target.getStatus())) {
            throw new DroneTidakTersediaException("Drone " + idDrone + " sedang bertugas, tidak dapat dihapus.");
        }
        this.daftarDrone.remove(target);
        FileStorageManager.simpanDataDroneCSV(this.daftarDrone, FILE_DRONE);
        catatLog("Drone " + idDrone + " dihapus dari daftar armada.");
    }

    public Drone cariDroneById(String idDrone) {
        for (Drone d : this.daftarDrone) {
            if (d.getId().equalsIgnoreCase(idDrone)) {
                return d;
            }
        }
        throw new DroneTidakDitemukanException("Drone dengan ID '" + idDrone + "' tidak ditemukan.");
    }

    public Paket buatPermintaanPaket(String namaPemesan, String noTelp, String namaPenerima,
                                     String noTelpPenerima, double berat, String tujuan,
                                     double jarak, String prioritas) {
        String idPaket = "PKT-" + (++this.counterPaket);
        Pelanggan pelanggan = new Pelanggan("PLG-" + this.counterPaket, namaPemesan, noTelp);
        Paket paket = new Paket(idPaket, pelanggan, namaPenerima, noTelpPenerima, berat, tujuan, jarak, prioritas);
        this.antreanPaket.offer(paket);
        this.semuaPaket.add(paket);
        catatLog(idPaket + " (" + prioritas + ", " + berat + " kg, " + jarak + " km) untuk " + namaPenerima + " masuk antrean.");
        return paket;
    }

    public Paket lacakPaket(String idPaket) {
        for (Paket p : this.semuaPaket) {
            if (p.getId().equalsIgnoreCase(idPaket)) {
                return p;
            }
        }
        throw new DroneTidakDitemukanException("Paket dengan ID '" + idPaket + "' tidak ditemukan.");
    }

    public Drone cariDroneTerbaik(Paket paket) {
        Drone terbaik = null;
        for (Drone d : this.daftarDrone) {
            if (d.cekKelayakan(paket.getBerat(), paket.getJarak())) {
                if (terbaik == null) {
                    terbaik = d;
                } else if (d.getKapasitasMaks() < terbaik.getKapasitasMaks()) {
                    terbaik = d;
                } else if (d.getKapasitasMaks() == terbaik.getKapasitasMaks()
                        && d.getLevelBaterai() > terbaik.getLevelBaterai()) {
                    terbaik = d;
                }
            }
        }
        return terbaik;
    }

    public Pengiriman tugaskanPengiriman() {
        if (this.antreanPaket.isEmpty()) {
            throw new PengirimanException("Antrean paket kosong, tidak ada paket yang menunggu.");
        }
        Paket paket = this.antreanPaket.poll();
        Drone terbaik = cariDroneTerbaik(paket);

        if (terbaik == null) {
            this.antreanPaket.offer(paket);
            catatLog("Penugasan tertunda: Tidak ada drone layak untuk " + paket.getId() + " (BR-07).");
            return null;
        }

        terbaik.setStatus("Sibuk");
        paket.setStatus("Ditugaskan");
        String idPgr = "PGR-" + (++this.counterPengiriman);
        Pengiriman pengiriman = new Pengiriman(idPgr, terbaik, paket);
        this.riwayatPengiriman.add(pengiriman);

        FileStorageManager.simpanDataDroneCSV(this.daftarDrone, FILE_DRONE);
        FileStorageManager.simpanRiwayatCSV(this.riwayatPengiriman, FILE_RIWAYAT);
        catatLog(idPgr + " dimulai: " + terbaik.getId() + " berangkat membawa " + paket.getId() + ".");
        return pengiriman;
    }

    public List<String> simulasikanPenerbangan(String idPengiriman, boolean simulasikanRusak) {
        Pengiriman pengiriman = null;
        for (Pengiriman p : this.riwayatPengiriman) {
            if (p.getIdPengiriman().equalsIgnoreCase(idPengiriman)) {
                pengiriman = p;
                break;
            }
        }
        if (pengiriman == null) {
            throw new DroneTidakDitemukanException("Pengiriman " + idPengiriman + " tidak ditemukan.");
        }
        if (!"Ditugaskan".equals(pengiriman.getStatusPengiriman())) {
            throw new PengirimanException("Pengiriman " + idPengiriman + " sudah diproses sebelumnya.");
        }

        List<String> logSimulasi = new ArrayList<>();
        Drone drone = pengiriman.getDrone();
        Paket paket = pengiriman.getPaket();
        double jarak = paket.getJarak();
        double konsumsiSatuArah = drone.hitungKonsumsiBaterai(jarak);

        pengiriman.mulaiPengantaran();
        logSimulasi.add("Fase Berangkat: " + drone.getId() + " menuju " + paket.getTujuan() + " (" + jarak + " km).");

        drone.kurangiBaterai(konsumsiSatuArah);
        logSimulasi.add(String.format(Locale.US, "Konsumsi pengantaran: -%.1f%% (Sisa baterai: %.1f%%).",
                konsumsiSatuArah, drone.getLevelBaterai()));

        if (simulasikanRusak || drone.getLevelBaterai() < 15.0) {
            String jenis = simulasikanRusak ? "Drone Rusak" : "Baterai Kritis";
            String ket = simulasikanRusak
                    ? "Kerusakan teknis terdeteksi pada fase pengantaran, pendaratan darurat dilakukan."
                    : "Baterai turun di bawah 15% saat pengantaran (BR-06).";
            logSimulasi.add("GANGGUAN (" + jenis + ") pada " + drone.getId() + "!");
            alihkanTugas(pengiriman, jenis, ket, logSimulasi);
        } else {
            paket.setStatus("Terkirim");
            logSimulasi.add("Paket " + paket.getId() + " tiba di tujuan dan berstatus Terkirim.");

            drone.kurangiBaterai(konsumsiSatuArah);
            drone.setStatus("Tersedia");
            pengiriman.selesaikanPengiriman();
            logSimulasi.add(String.format(Locale.US, "Fase Pulang: %s kembali ke pangkalan (Sisa baterai: %.1f%%, Status: Tersedia).",
                    drone.getId(), drone.getLevelBaterai()));
            catatLog(pengiriman.getIdPengiriman() + " selesai: " + paket.getId() + " terkirim oleh " + drone.getId() + ".");
        }

        FileStorageManager.simpanDataDroneCSV(this.daftarDrone, FILE_DRONE);
        FileStorageManager.simpanRiwayatCSV(this.riwayatPengiriman, FILE_RIWAYAT);
        return logSimulasi;
    }

    public boolean alihkanTugas(Pengiriman pengiriman, String jenisGangguan, String keterangan, List<String> logSimulasi) {
        Drone droneLama = pengiriman.getDrone();
        Paket paket = pengiriman.getPaket();

        droneLama.setStatus("Bermasalah");
        String idGgn = "GGN-" + String.format("%03d", this.counterGangguan++);
        pengiriman.catatGangguan(idGgn, jenisGangguan, keterangan);

        Drone pengganti = cariDroneTerbaik(paket);
        if (pengganti != null) {
            pengganti.setStatus("Sibuk");
            pengiriman.gantiDrone(pengganti);
            String pesan = "Gangguan " + pengiriman.getIdPengiriman() + ": " + droneLama.getId()
                    + " (" + jenisGangguan + "), tugas dialihkan ke " + pengganti.getId() + ".";
            logSimulasi.add(pesan);
            catatLog(pesan);
            return true;
        } else {
            pengiriman.gagalkanPengiriman();
            paket.setStatus("Menunggu");
            this.antreanPaket.offer(paket);
            String pesan = "Pengalihan tertunda (BR-07): Tidak ada drone pengganti layak, "
                    + paket.getId() + " kembali ke antrean.";
            logSimulasi.add(pesan);
            catatLog(pesan);
            return false;
        }
    }

    public void isiUlangBaterai(String idDrone) {
        Drone d = cariDroneById(idDrone);
        if (!"Tersedia".equals(d.getStatus())) {
            throw new DroneTidakTersediaException("Pengisian ditolak (BR-10): Drone " + idDrone + " berstatus " + d.getStatus() + ".");
        }
        d.isiUlangBaterai();
        FileStorageManager.simpanDataDroneCSV(this.daftarDrone, FILE_DRONE);
        catatLog("Baterai " + idDrone + " diisi ulang hingga 100%.");
    }

    public void pulihkanDrone(String idDrone) {
        Drone d = cariDroneById(idDrone);
        d.pulihkanStatus();
        FileStorageManager.simpanDataDroneCSV(this.daftarDrone, FILE_DRONE);
        catatLog("Drone " + idDrone + " dipulihkan oleh Operator (Status: Tersedia).");
    }

    public List<Drone> getDaftarDrone() {
        return this.daftarDrone;
    }

    public List<Paket> getAntreanPaket() {
        List<Paket> sorted = new ArrayList<>(this.antreanPaket);
        Collections.sort(sorted);
        return sorted;
    }

    public List<Paket> getSemuaPaket() {
        return this.semuaPaket;
    }

    public List<Pengiriman> getRiwayatPengiriman() {
        return this.riwayatPengiriman;
    }

    public List<String> getLogAktivitas() {
        return this.logAktivitas;
    }
}