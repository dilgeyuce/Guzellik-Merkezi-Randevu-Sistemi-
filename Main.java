import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Web sunucusu. Çalıştırma: javac -encoding UTF-8 *.java  &&  java Main */
public class Main {
    public static void main(String[] args) throws IOException {
        Depo depo = new Depo();
        Site site = new Site(depo);
        Panel panel = new Panel(depo);
        HttpServer sunucu = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        sunucu.createContext("/", x -> {
            try {
                String yol = x.getRequestURI().getPath();
                switch (yol) {
                    case "/" -> yonlendir(x, "/index.java");
                    case "/index.java" -> site.anaSayfa(x);
                    case "/randevu.java" -> site.randevuAl(x);
                    case "/admin.java" -> panel.goster(x);
                    case "/stil.css" -> gonder(x, 200, "text/css", Files.readString(Path.of("web", "stil.css")));
                    case "/betik.js" -> gonder(x, 200, "text/javascript", Files.readString(Path.of("web", "betik.js")));
                    default -> {
                        Path resim = Path.of("web", yol.matches("/resim/[a-z-]+\\.jpg") ? yol.substring(1) : "yok");
                        if (Files.exists(resim)) gonder(x, 200, "image/jpeg", Files.readAllBytes(resim));
                        else gonder(x, 404, "text/plain", "Sayfa bulunamadı");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                gonder(x, 500, "text/plain", "Bir hata oluştu");
            } finally {
                x.close();
            }
        });
        sunucu.start();
        System.out.println("Site:  http://localhost:8080/index.java");
        System.out.println("Panel: http://localhost:8080/admin.java");
    }

    static void gonder(HttpExchange x, int kod, String tur, String metin) throws IOException {
        gonder(x, kod, tur + "; charset=utf-8", metin.getBytes(StandardCharsets.UTF_8));
    }

    static void gonder(HttpExchange x, int kod, String tur, byte[] b) throws IOException {
        x.getResponseHeaders().set("Content-Type", tur);
        x.sendResponseHeaders(kod, b.length);
        x.getResponseBody().write(b);
    }

    static void yonlendir(HttpExchange x, String adres) throws IOException {
        x.getResponseHeaders().set("Location", adres);
        x.sendResponseHeaders(303, -1);
    }

    /** POST gövdesini veya adres satırındaki parametreleri okur. */
    static Map<String, String> form(HttpExchange x) throws IOException {
        String ham = x.getRequestMethod().equals("POST")
                ? new String(x.getRequestBody().readNBytes(10_000), StandardCharsets.UTF_8)
                : x.getRequestURI().getRawQuery();
        Map<String, String> m = new HashMap<>();
        if (ham == null) return m;
        for (String cift : ham.split("&")) {
            String[] p = cift.split("=", 2);
            if (p.length == 2)
                m.put(URLDecoder.decode(p[0], StandardCharsets.UTF_8), URLDecoder.decode(p[1], StandardCharsets.UTF_8));
        }
        return m;
    }

    static String kacis(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    static String sayfa(String baslik, String govde) {
        return """
            <!DOCTYPE html><html lang="tr"><head><meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>%s</title>
            <link href="https://fonts.googleapis.com/css2?family=Great+Vibes&family=Playfair+Display:wght@400;600;700&family=Montserrat:wght@300;400;600&family=Dancing+Script:wght@600&display=swap" rel="stylesheet">
            <link rel="stylesheet" href="/stil.css"></head><body>%s</body></html>
            """.formatted(baslik, govde);
    }
}
