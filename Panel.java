import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

/** Yönetici paneli: giriş, randevu yönetimi, arama, istatistik, fiyat güncelleme. */
public class Panel {
    // Ortam değişkeniyle değiştirilebilir; yoksa yerel deneme değerleri geçerlidir.
    private static final String KULLANICI = System.getenv().getOrDefault("AURA_KULLANICI", "admin");
    private static final String SIFRE = System.getenv().getOrDefault("AURA_SIFRE", "aura123");
    private final Depo depo;
    private String oturum;

    public Panel(Depo depo) { this.depo = depo; }

    public void goster(HttpExchange x) throws IOException {
        Map<String, String> f = Main.form(x);
        boolean post = x.getRequestMethod().equals("POST");
        String eylem = f.getOrDefault("eylem", "");
        String cerez = x.getRequestHeaders().getFirst("Cookie");
        boolean girdi = oturum != null && cerez != null && cerez.contains("oturum=" + oturum);

        if (!girdi) {
            if (post && KULLANICI.equals(f.get("kullanici")) && SIFRE.equals(f.get("sifre"))) {
                oturum = UUID.randomUUID().toString();
                x.getResponseHeaders().set("Set-Cookie", "oturum=" + oturum + "; HttpOnly; SameSite=Strict; Path=/");
                Main.yonlendir(x, "/admin.java");
            } else girisFormu(x, post);
            return;
        }
        if (post) {
            if (eylem.equals("cikis")) oturum = null;
            else if (eylem.equals("fiyat")) {
                try {
                    depo.fiyatGuncelle(f.get("hizmet"), Integer.parseInt(f.get("fiyat")));
                } catch (NumberFormatException ignored) { }
            } else depo.islem(f.get("id"), eylem);
            Main.yonlendir(x, "/admin.java");
            return;
        }
        liste(x, f.getOrDefault("ara", "").toLowerCase(Locale.forLanguageTag("tr")));
    }

    private void girisFormu(HttpExchange x, boolean hatali) throws IOException {
        String govde = """
            <section class="sec"><h2 class="t">Yönetici Girişi</h2><div class="kutu">%s
            <form method="post" action="/admin.java" class="izgara">
            <input name="kullanici" placeholder="Kullanıcı adı" required>
            <input name="sifre" type="password" placeholder="Şifre" required>
            <button class="btn">Giriş Yap</button></form></div></section>
            """.formatted(hatali ? "<p class=\"msg err\">Bilgiler hatalı.</p>" : "");
        Main.gonder(x, 200, "text/html", Main.sayfa("Giriş", govde));
    }

    private static String dugme(String id, String eylem, String yazi) {
        return "<form method=\"post\" style=\"display:inline\"><input type=\"hidden\" name=\"id\" value=\"" + id
                + "\"><button name=\"eylem\" value=\"" + eylem + "\">" + yazi + "</button></form> ";
    }

    private void liste(HttpExchange x, String ara) throws IOException {
        List<Randevu> tumu = depo.tumu();
        String bugun = LocalDate.now().toString();
        long bugunku = tumu.stream().filter(r -> r.tarih().equals(bugun) && !r.durum().equals("İptal")).count();
        long bekleyen = tumu.stream().filter(r -> r.durum().equals("Bekliyor")).count();
        int gelir = tumu.stream().filter(r -> r.durum().equals("Onaylandı")).mapToInt(Randevu::ucret).sum();

        StringBuilder satirlar = new StringBuilder();
        for (Randevu r : tumu) {
            String metin = (r.ad() + " " + r.tel() + " " + r.hizmet() + " " + r.tarih() + " " + r.durum())
                    .toLowerCase(Locale.forLanguageTag("tr"));
            if (!metin.contains(ara)) continue;
            satirlar.append("<tr><td>%s %s</td><td>%s</td><td>%s</td><td>%s</td><td>%d ₺</td><td>%s</td><td>%s%s%s</td></tr>"
                    .formatted(r.tarih(), r.saat(), Main.kacis(r.ad()), Main.kacis(r.tel()), r.hizmet(), r.ucret(),
                            r.durum(), r.durum().equals("Bekliyor") ? dugme(r.id(), "onayla", "Onayla") : "",
                            r.durum().equals("İptal") ? "" : dugme(r.id(), "iptal", "İptal"),
                            dugme(r.id(), "sil", "Sil")));
        }
        StringBuilder fiyat = new StringBuilder();
        depo.fiyatlar().forEach((ad, f) -> fiyat.append("""
            <form method="post" class="satir"><b>%s</b><input type="hidden" name="hizmet" value="%s">
            <input type="number" name="fiyat" min="1" value="%d"><button class="btn" name="eylem" value="fiyat">Kaydet</button></form>
            """.formatted(ad, ad, f)));

        String govde = """
            <section class="sec"><h2 class="t">Yönetici Paneli</h2>
            <p>Bugün: <b>%d</b> randevu · Onay bekleyen: <b>%d</b> · Onaylanan gelir: <b>%d ₺</b></p>
            <form class="satir" action="/admin.java"><input name="ara" placeholder="Ad, telefon, tarih..."><button class="btn">Ara</button>
            <a href="/index.java">Siteye dön</a></form>
            <div class="tablo"><table><tr><th>Zaman</th><th>Müşteri</th><th>Telefon</th><th>Hizmet</th><th>Ücret</th><th>Durum</th><th>İşlem</th></tr>%s</table></div>
            <h3>Fiyatlar</h3>%s
            <form method="post"><button class="btn" name="eylem" value="cikis">Çıkış Yap</button></form></section>
            """.formatted(bugunku, bekleyen, gelir, satirlar, fiyat);
        Main.gonder(x, 200, "text/html", Main.sayfa("Yönetici Paneli", govde));
    }
}
