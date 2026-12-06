package drone.model;

import drone.exception.InputTidakValidException;

public class Pelanggan {
    private String idPelanggan;
    private String nama;
    private String noTelepon;

    public Pelanggan(String idPelanggan, String nama, String noTelepon) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new InputTidakValidException("Nama pelanggan wajib diisi.");
        }
        this.idPelanggan = idPelanggan;
        this.nama = nama.trim();
        this.noTelepon = (noTelepon == null || noTelepon.trim().isEmpty()) ? "-" : noTelepon.trim();
    }

    public String getIdPelanggan() {
        return this.idPelanggan;
    }

    public String getNama() {
        return this.nama;
    }

    public String getNoTelepon() {
        return this.noTelepon;
    }
}