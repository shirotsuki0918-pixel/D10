package drone.service;

import drone.model.*;
import java.io.*;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class FileStorageManager {

    public static void simpanDataDroneCSV(List<Drone> daftarDrone, String namaFile) {
        try {
            Path path = Paths.get(namaFile);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (PrintWriter writer = new PrintWriter(new FileWriter(namaFile))) {
                writer.println("id,jenis,levelBaterai,status");
                for (Drone d : daftarDrone) {
                    String jenis = d.getClass().getSimpleName();
                    writer.printf(Locale.US, "%s,%s,%.1f,%s%n",
                            d.getId(), jenis, d.getLevelBaterai(), d.getStatus());
                }
            }
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data drone ke CSV: " + e.getMessage());
        }
    }

    public static List<Drone> muatDataDroneCSV(String namaFile) {
        List<Drone> hasil = new ArrayList<>();
        File file = new File(namaFile);
        if (!file.exists()) {
            return hasil;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 4) {
                    continue;
                }
                String id = parts[0].trim();
                String jenis = parts[1].trim();
                double baterai = Double.parseDouble(parts[2].trim());
                String status = parts[3].trim();

                Drone d = "HeavyCargoDrone".equalsIgnoreCase(jenis)
                        ? new HeavyCargoDrone(id)
                        : new StandardDrone(id);
                d.setLevelBaterai(baterai);
                d.setStatus(status);
                hasil.add(d);
            }
        } catch (Exception e) {
            System.out.println("Gagal memuat data drone dari CSV: " + e.getMessage());
        }
        return hasil;
    }

    public static void simpanRiwayatCSV(List<Pengiriman> riwayat, String namaFile) {
        try {
            Path path = Paths.get(namaFile);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            try (PrintWriter writer = new PrintWriter(new FileWriter(namaFile))) {
                writer.println("idPengiriman,idPaket,pemesan,idDrone,statusPengiriman,waktuMulai,waktuSelesai,jumlahGangguan");
                for (Pengiriman p : riwayat) {
                    String mulai = p.getWaktuMulai() != null ? p.getWaktuMulai().format(fmt) : "-";
                    String selesai = p.getWaktuSelesai() != null ? p.getWaktuSelesai().format(fmt) : "-";
                    String idDrone = p.getDrone() != null ? p.getDrone().getId() : "-";
                    writer.printf("%s,%s,%s,%s,%s,%s,%s,%d%n",
                            p.getIdPengiriman(),
                            p.getPaket().getId(),
                            p.getPaket().getPemesan().getNama().replace(",", " "),
                            idDrone,
                            p.getStatusPengiriman(),
                            mulai,
                            selesai,
                            p.getDaftarGangguan().size());
                }
            }
        } catch (IOException e) {
            System.out.println("Gagal menyimpan riwayat pengiriman ke CSV: " + e.getMessage());
        }
    }
}