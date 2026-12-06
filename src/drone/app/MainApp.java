package drone.app;

import com.sun.net.httpserver.HttpServer;
import drone.service.ManajerArmada;
import drone.web.ApiController;
import java.net.InetSocketAddress;

public class MainApp {
    public static void main(String[] args) throws Exception {
        ManajerArmada manajer = new ManajerArmada();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        ApiController controller = new ApiController(manajer);
        controller.registerRoutes(server);
        server.setExecutor(null);
        server.start();

        System.out.println("=== DRONE DELIVERY MANAGEMENT SYSTEM (D10) ===");
        System.out.println("Server berjalan pada: http://localhost:8080");
        System.out.println("Tekan Ctrl+C untuk menghentikan aplikasi.");
    }
}