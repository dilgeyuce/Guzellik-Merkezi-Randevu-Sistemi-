import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/** Ziyaretçi sayfaları. */
public class Site {
    private final Depo depo;
    public Site(Depo depo) { this.depo = depo; }

    public void anaSayfa(HttpExchange x) throws IOException {
        Map<String, String> q = Main.form(x);
        String govde = Files.readString(Path.of("web", "sayfa.html"));
        int i = 0;
        for (int fiyat : depo.fiyatlar().values()) govde = govde.replace("{{F" + i++ + "}}", "" + fiyat);
        govde = govde.replace("{{RANDEVU}}", randevuBolumu(q));
        Main.gonder(x, 200, "text/html",
                Main.sayfa("AURA Güzellik Merkezi", govde + "<script src=\"/betik.js\"></script>"));
    }

    private String randevuBolumu(Map<String, String> q) {
        String mesaj = q.containsKey("ok") ? "<p class=\"msg ok\">Randevu talebiniz alındı. Teşekkürler!</p>"
                : q.containsKey("hata") ? "<p class=\"msg err\">" + Main.kacis(q.get("hata")) + "</p>" : "";
        StringBuilder hizmet = new StringBuilder(), saat = new StringBuilder();
        depo.fiyatlar().forEach((ad, f) ->
                hizmet.append("<option value=\"%s\">%s - %d ₺</option>".formatted(ad, ad, f)));
        for (int s = 9; s <= 17; s++) saat.append("<option>%02d:00</option>".formatted(s));
        return """
            <section class="sec" id="randevu"><p class="tag">Online</p><h2 class="t">Randevu Al</h2>
            <div class="kutu">%s<form method="post" action="/randevu.java"><div class="izgara">
            <label>Ad Soyad<input name="ad" required maxlength="60"></label>
            <label>Telefon<input name="tel" type="tel" required placeholder="05xx xxx xx xx"></label>
            <label>Hizmet<select name="hizmet" id="islem" required><option value="">Seçin</option>%s</select></label>
            <label>Tarih<input name="tarih" type="date" required min="%s"></label>
            <label>Saat<select name="saat" required>%s</select></label>
            </div><p>Hafta içi 09:00–18:00, cumartesi 10:00–18:00.</p>
            <button class="btn">Randevu Oluştur</button></form></div></section>
            """.formatted(mesaj, hizmet, LocalDate.now(), saat);
    }

    public void randevuAl(HttpExchange x) throws IOException {
        if (!x.getRequestMethod().equals("POST")) {
            Main.yonlendir(x, "/index.java#randevu");
            return;
        }
        Map<String, String> f = Main.form(x);
        String sonuc = "ok=1";
        try {
            depo.ekle(f.getOrDefault("ad", ""), f.getOrDefault("tel", ""), f.getOrDefault("hizmet", ""),
                    f.getOrDefault("tarih", ""), f.getOrDefault("saat", ""));
        } catch (IllegalArgumentException e) {
            sonuc = "hata=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
        Main.yonlendir(x, "/index.java?" + sonuc + "#randevu");
    }
}
