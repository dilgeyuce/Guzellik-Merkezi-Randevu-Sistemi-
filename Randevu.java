/** Tek bir randevu kaydı. */
public record Randevu(String id, String ad, String tel, String hizmet, String tarih,
                      String saat, int ucret, String durum) {
    public Randevu durumDegistir(String yeni) {
        return new Randevu(id, ad, tel, hizmet, tarih, saat, ucret, yeni);
    }
    public String satir() {
        return String.join("\t", id, ad, tel, hizmet, tarih, saat, String.valueOf(ucret), durum);
    }
    public static Randevu oku(String s) {
        String[] p = s.split("\t", -1);
        return new Randevu(p[0], p[1], p[2], p[3], p[4], p[5], Integer.parseInt(p[6]), p[7]);
    }
}
