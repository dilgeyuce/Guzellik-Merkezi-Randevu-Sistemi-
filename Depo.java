import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.util.*;

/** Randevuları ve fiyatları dosyada saklar. */
public class Depo {
    private final Path randevuDosyasi = Path.of("veri", "randevular.tsv");
    private final Path fiyatDosyasi = Path.of("veri", "fiyatlar.tsv");
    private final List<Randevu> liste = new ArrayList<>();
    private final Map<String, Integer> fiyatlar = new LinkedHashMap<>();
    private static final ZoneId BOLGE = ZoneId.of("Europe/Istanbul");

    public Depo() throws IOException {
        Files.createDirectories(Path.of("veri"));
        fiyatlar.put("Microblading", 1500);
        fiyatlar.put("Cilt Bakımı", 2000);
        fiyatlar.put("Protez Tırnak", 1300);
        if (Files.exists(fiyatDosyasi))
            for (String s : Files.readAllLines(fiyatDosyasi)) {
                String[] p = s.split("\t");
                fiyatlar.put(p[0], Integer.parseInt(p[1]));
            }
        if (Files.exists(randevuDosyasi))
            for (String s : Files.readAllLines(randevuDosyasi)) liste.add(Randevu.oku(s));
    }

    public synchronized Map<String, Integer> fiyatlar() { return new LinkedHashMap<>(fiyatlar); }
    public synchronized List<Randevu> tumu() {
        List<Randevu> k = new ArrayList<>(liste);
        k.sort(Comparator.comparing((Randevu r) -> r.tarih() + r.saat()));
        return k;
    }

    public synchronized void ekle(String ad, String tel, String hizmet, String tarih, String saat)
            throws IOException {
        ad = ad.replaceAll("\\s+", " ").trim();
        tel = tel.replaceAll("[\\s()-]", "");
        if (ad.length() < 3 || ad.length() > 60) hata("Adınızı ve soyadınızı yazın.");
        if (!tel.matches("(\\+?90|0)?5\\d{9}")) hata("Telefonu 05xx xxx xx xx biçiminde girin.");
        if (!fiyatlar.containsKey(hizmet)) hata("Bir hizmet seçin.");
        LocalDate gun;
        LocalTime zaman;
        try {
            gun = LocalDate.parse(tarih);
            zaman = LocalTime.parse(saat);
        } catch (Exception e) {
            throw new IllegalArgumentException("Tarih ve saat seçin.");
        }
        if (gun.getDayOfWeek() == DayOfWeek.SUNDAY) hata("Pazar günleri kapalıyız.");
        int ilk = gun.getDayOfWeek() == DayOfWeek.SATURDAY ? 10 : 9;
        if (zaman.getMinute() != 0 || zaman.getHour() < ilk || zaman.getHour() > 17)
            hata("Bu saat çalışma saatlerimizin dışında.");
        if (!LocalDateTime.of(gun, zaman).isAfter(LocalDateTime.now(BOLGE))) hata("Geçmiş bir saat seçilemez.");
        for (Randevu r : liste)
            if (r.tarih().equals(tarih) && r.saat().equals(saat) && !r.durum().equals("İptal"))
                hata("Bu saat dolu, başka bir saat seçin.");
        liste.add(new Randevu(UUID.randomUUID().toString(), ad, tel, hizmet, tarih, saat,
                fiyatlar.get(hizmet), "Bekliyor"));
        kaydet();
    }

    public synchronized void islem(String id, String eylem) throws IOException {
        for (int i = 0; i < liste.size(); i++) {
            if (!liste.get(i).id().equals(id)) continue;
            switch (eylem) {
                case "onayla" -> liste.set(i, liste.get(i).durumDegistir("Onaylandı"));
                case "iptal" -> liste.set(i, liste.get(i).durumDegistir("İptal"));
                case "sil" -> liste.remove(i);
                default -> { }
            }
            break;
        }
        kaydet();
    }

    public synchronized void fiyatGuncelle(String hizmet, int fiyat) throws IOException {
        if (!fiyatlar.containsKey(hizmet) || fiyat <= 0) return;
        fiyatlar.put(hizmet, fiyat);
        Files.write(fiyatDosyasi, fiyatlar.entrySet().stream().map(e -> e.getKey() + "\t" + e.getValue()).toList());
    }

    private void kaydet() throws IOException {
        Files.write(randevuDosyasi, liste.stream().map(Randevu::satir).toList());
    }
    private static void hata(String m) { throw new IllegalArgumentException(m); }
}
