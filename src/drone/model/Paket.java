package drone.model;

import drone.exception.InputTidakValidException;
import java.time.LocalDateTime;
import java.util.Set;

public class Paket implements Comparable<Paket> {
    private String id;
    private Pelanggan pemesan;
    private String namaPenerima;
    private String noTelpPenerima;
    private double berat;
    private String tujuan;
    private double jarak;
    private String prioritas;
    private String status;
    private LocalDateTime waktuMasuk;

    private static final Set<String> VALID_PRIORITAS = Set.of("Express", "Reguler");
    private static final Set<String> VALID_STATUS = Set.of("Menunggu", "Ditugaskan", "Terkirim");

    public Paket(String id, Pelanggan pemesan, String namaPenerima, String noTelpPenerima,
                 double berat, String tujuan, double jarak, String prioritas) {
        if (namaPenerima == null || namaPenerima.trim().isEmpty()) {
            throw new InputTidakValidException("Nama penerima wajib diisi.");
        }
        if (noTelpPenerima == null || noTelpPenerima.trim().isEmpty()) {
            throw new InputTidakValidException("No. telepon penerima wajib diisi.");
        }
        if (berat <= 0 || berat > 20.0) {
            throw new InputTidakValidException("Berat paket harus > 0 kg dan maksimal 20 kg (BR-02).");
        }
        if (jarak <= 0) {
            throw new InputTidakValidException("Jarak pengiriman harus lebih dari 0 km.");
        }
        if (tujuan == null || tujuan.trim().isEmpty()) {
            throw new InputTidakValidException("Alamat tujuan pengiriman wajib diisi.");
        }
        if (!VALID_PRIORITAS.contains(prioritas)) {
            throw new InputTidakValidException("Prioritas harus bernilai 'Express' atau 'Reguler'.");
        }
        this.id = id;
        this.pemesan = pemesan;
        this.namaPenerima = namaPenerima.trim();
        this.noTelpPenerima = noTelpPenerima.trim();
        this.berat = berat;
        this.tujuan = tujuan.trim();
        this.jarak = jarak;
        this.prioritas = prioritas;
        this.status = "Menunggu";
        this.waktuMasuk = LocalDateTime.now();
    }

    @Override
    public int compareTo(Paket lain) {
        int skorIni = "Express".equals(this.prioritas) ? 1 : 2;
        int skorLain = "Express".equals(lain.prioritas) ? 1 : 2;
        if (skorIni != skorLain) {
            return Integer.compare(skorIni, skorLain);
        }
        return this.waktuMasuk.compareTo(lain.waktuMasuk);
    }

    public String getId() {
        return this.id;
    }

    public Pelanggan getPemesan() {
        return this.pemesan;
    }

    public String getNamaPenerima() {
        return this.namaPenerima;
    }

    public String getNoTelpPenerima() {
        return this.noTelpPenerima;
    }

    public double getBerat() {
        return this.berat;
    }

    public String getTujuan() {
        return this.tujuan;
    }

    public double getJarak() {
        return this.jarak;
    }

    public String getPrioritas() {
        return this.prioritas;
    }

    public String getStatus() {
        return this.status;
    }

    public LocalDateTime getWaktuMasuk() {
        return this.waktuMasuk;
    }

    public void setStatus(String status) {
        if (!VALID_STATUS.contains(status)) {
            throw new InputTidakValidException("Status paket tidak valid: " + status);
        }
        this.status = status;
    }
}