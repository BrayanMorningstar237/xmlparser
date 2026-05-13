import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Maps traffic requests to our customized WebHandler class
        server.createContext("/", new WebHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("=================================================");
        System.out.println(" Modularized Custom XML Server Initialized");
        System.out.println(" Point your browser at: http://localhost:" + PORT);
        System.out.println("=================================================");
    }
}
