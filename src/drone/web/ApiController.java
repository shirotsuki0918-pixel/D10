package drone.web;

import com.sun.net.httpserver.*;
import drone.exception.PengirimanException;
import drone.model.*;
import drone.service.ManajerArmada;

import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class ApiController {
    private final ManajerArmada manajer;

    public ApiController(ManajerArmada manajer) {
        this.manajer = manajer;
    }

    public void registerRoutes(HttpServer server) {
        server.createContext("/", exchange -> {
            byte[] html = Files.readAllBytes(Paths.get("web/index.html"));
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, html.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(html);
            }
        });

        server.createContext("/api/state", exchange -> {
            sendJson(exchange, 200, buildStateJson());
        });

        server.createContext("/api/drone/tambah", exchange -> {
            try {
                Map<String, String> params = parseForm(exchange);
                String id = params.get("id");
                String jenis = params.get("jenis");
                double baterai = Double.parseDouble(params.getOrDefault("baterai", "100"));
                Drone d = "HeavyCargoDrone".equals(jenis) ? new HeavyCargoDrone(id) : new StandardDrone(id);
                d.setLevelBaterai(baterai);
                manajer.tambahDrone(d);
                sendJson(exchange, 200, "{\"ok\":true,\"pesan\":\"Drone " + esc(id) + " berhasil ditambahkan.\"}");
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"ok\":false,\"pesan\":\"" + esc(e.getMessage()) + "\"}");
            }
        });

        server.createContext("/api/drone/aksi", exchange -> {
            try {
                Map<String, String> params = parseForm(exchange);
                String aksi = params.get("aksi");
                String id = params.get("id");
                if ("isiUlang".equals(aksi)) {
                    manajer.isiUlangBaterai(id);
                } else if ("pulihkan".equals(aksi)) {
                    manajer.pulihkanDrone(id);
                } else if ("hapus".equals(aksi)) {
                    manajer.hapusDrone(id);
                }
                sendJson(exchange, 200, "{\"ok\":true,\"pesan\":\"Aksi " + esc(aksi) + " pada " + esc(id) + " berhasil.\"}");
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"ok\":false,\"pesan\":\"" + esc(e.getMessage()) + "\"}");
            }
        });

        server.createContext("/api/paket/buat", exchange -> {
            try {
                Map<String, String> params = parseForm(exchange);
                Paket p = manajer.buatPermintaanPaket(
                        params.get("nama"),
                        params.get("telp"),
                        params.get("namaPenerima"),
                        params.get("telpPenerima"),
                        Double.parseDouble(params.get("berat")),
                        params.get("tujuan"),
                        Double.parseDouble(params.get("jarak")),
                        params.get("prioritas")
                );
                sendJson(exchange, 200, "{\"ok\":true,\"pesan\":\"Permintaan berhasil dibuat dengan ID " + p.getId() + ".\"}");
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"ok\":false,\"pesan\":\"" + esc(e.getMessage()) + "\"}");
            }
        });

        server.createContext("/api/pengiriman/tugaskan", exchange -> {
            try {
                Pengiriman pgr = manajer.tugaskanPengiriman();
                if (pgr == null) {
                    sendJson(exchange, 200, "{\"ok\":false,\"pesan\":\"Tidak ada drone layak (BR-07). Paket tetap di antrean.\"}");
                } else {
                    sendJson(exchange, 200, "{\"ok\":true,\"pesan\":\"" + pgr.getIdPengiriman() + " ditugaskan ke " + pgr.getDrone().getId() + ".\"}");
                }
            } catch (PengirimanException e) {
                sendJson(exchange, 400, "{\"ok\":false,\"pesan\":\"" + esc(e.getMessage()) + "\"}");
            }
        });

        server.createContext("/api/pengiriman/simulasi", exchange -> {
            try {
                Map<String, String> params = parseForm(exchange);
                String idPgr = params.get("id");
                boolean rusak = "true".equalsIgnoreCase(params.get("rusak"));
                List<String> log = manajer.simulasikanPenerbangan(idPgr, rusak);
                sendJson(exchange, 200, "{\"ok\":true,\"pesan\":\"" + esc(String.join(" | ", log)) + "\"}");
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"ok\":false,\"pesan\":\"" + esc(e.getMessage()) + "\"}");
            }
        });
    }

    private String buildStateJson() {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"drones\":[");
        List<Drone> drones = manajer.getDaftarDrone();
        for (int i = 0; i < drones.size(); i++) {
            Drone d = drones.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US,
                    "{\"id\":\"%s\",\"jenis\":\"%s\",\"kapasitas\":%.1f,\"konsumsi\":%.1f,\"baterai\":%.1f,\"status\":\"%s\"}",
                    esc(d.getId()), d.getClass().getSimpleName(), d.getKapasitasMaks(), d.getKonsumsiPerKm(), d.getLevelBaterai(), esc(d.getStatus())));
        }
        sb.append("],\"antrean\":[");
        List<Paket> antrean = manajer.getAntreanPaket();
        for (int i = 0; i < antrean.size(); i++) {
            Paket p = antrean.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US,
                    "{\"id\":\"%s\",\"pemesan\":\"%s\",\"penerima\":\"%s\",\"telpPenerima\":\"%s\",\"berat\":%.1f,\"tujuan\":\"%s\",\"jarak\":%.1f,\"prioritas\":\"%s\",\"status\":\"%s\"}",
                    esc(p.getId()), esc(p.getPemesan().getNama()), esc(p.getNamaPenerima()), esc(p.getNoTelpPenerima()),
                    p.getBerat(), esc(p.getTujuan()), p.getJarak(), esc(p.getPrioritas()), esc(p.getStatus())));
        }
        sb.append("],\"semuaPaket\":[");
        List<Paket> semua = manajer.getSemuaPaket();
        for (int i = 0; i < semua.size(); i++) {
            Paket p = semua.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US,
                    "{\"id\":\"%s\",\"pemesan\":\"%s\",\"penerima\":\"%s\",\"telpPenerima\":\"%s\",\"berat\":%.1f,\"tujuan\":\"%s\",\"jarak\":%.1f,\"prioritas\":\"%s\",\"status\":\"%s\"}",
                    esc(p.getId()), esc(p.getPemesan().getNama()), esc(p.getNamaPenerima()), esc(p.getNoTelpPenerima()),
                    p.getBerat(), esc(p.getTujuan()), p.getJarak(), esc(p.getPrioritas()), esc(p.getStatus())));
        }
        sb.append("],\"pengiriman\":[");
        List<Pengiriman> pgrList = manajer.getRiwayatPengiriman();
        for (int i = 0; i < pgrList.size(); i++) {
            Pengiriman pg = pgrList.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US,
                    "{\"id\":\"%s\",\"idPaket\":\"%s\",\"pemesan\":\"%s\",\"tujuan\":\"%s\",\"berat\":%.1f,\"jarak\":%.1f,\"idDrone\":\"%s\",\"status\":\"%s\",\"gangguan\":%d}",
                    esc(pg.getIdPengiriman()), esc(pg.getPaket().getId()), esc(pg.getPaket().getPemesan().getNama()),
                    esc(pg.getPaket().getTujuan()), pg.getPaket().getBerat(), pg.getPaket().getJarak(),
                    esc(pg.getDrone().getId()), esc(pg.getStatusPengiriman()), pg.getDaftarGangguan().size()));
        }
        sb.append("],\"logs\":[");
        List<String> logs = manajer.getLogAktivitas();
        for (int i = 0; i < logs.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(esc(logs.get(i))).append("\"");
        }
        sb.append("]}");
        return sb.toString();
    }

    private Map<String, String> parseForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private void sendJson(HttpExchange exchange, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}