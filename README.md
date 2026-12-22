# AURA Güzellik Merkezi

Bir güzellik salonu için tanıtım sitesi, online randevu formu ve yönetici paneli. Tamamı düz Java ile yazıldı: Java'nın kendi `HttpServer` sınıfını kullanır, harici kütüphane, veritabanı veya derleme aracı gerektirmez.

![Ana sayfa](docs/ekran/ana-sayfa.jpg)

## Özellikler

**Site**
- Hizmet tanıtımı, yorumlar, sık sorulan sorular ve iletişim bölümleri
- Online randevu formu
- Açık ve koyu tema, mobil menü
- İstanbul saatine göre "Şu an açığız / kapalıyız" göstergesi

**Randevu kuralları**
- Hafta içi 09:00–18:00, cumartesi 10:00–18:00; pazar kapalı
- Dolu veya geçmiş bir saate randevu alınamaz
- Telefon numarası biçimi denetlenir

**Yönetici paneli**
- Randevuları listeleme, arama, onaylama, iptal etme ve silme
- Bugünkü randevu, onay bekleyen ve onaylanan gelir özeti
- Hizmet fiyatlarını güncelleme

## Ekran görüntüleri

| Hizmetler | Randevu formu |
|---|---|
| ![Hizmetler](docs/ekran/hizmetler.jpg) | ![Randevu formu](docs/ekran/randevu.jpg) |

![Yönetici paneli](docs/ekran/panel.png)

Paneldeki kayıtlar örnek veridir.

## Çalıştırma

Java 17 veya üstü (JDK) gerekir. Proje klasöründe:

```shell
javac -encoding UTF-8 *.java
java "-Dfile.encoding=UTF-8" Main
```

- Site: <http://localhost:8080/index.java>
- Panel: <http://localhost:8080/admin.java>

Sunucu yalnızca çalıştığı bilgisayardan erişime açıktır (`127.0.0.1`). Durdurmak için `Ctrl+C`.

### Yönetici girişi

Varsayılan bilgiler yalnızca yerel deneme içindir: `admin` / `aura123`. Değiştirmek için sunucuyu başlatmadan önce ortam değişkenlerini ayarlayın.

PowerShell:

```powershell
$env:AURA_KULLANICI = "yonetici"
$env:AURA_SIFRE = "guclu-bir-sifre"
java "-Dfile.encoding=UTF-8" Main
```

Linux ve macOS:

```bash
AURA_KULLANICI=yonetici AURA_SIFRE=guclu-bir-sifre java -Dfile.encoding=UTF-8 Main
```

## Proje yapısı

| Dosya | Görevi |
|---|---|
| `Main.java` | Web sunucusu, yönlendirme ve ortak yardımcılar |
| `Site.java` | Ana sayfa ve randevu formu |
| `Panel.java` | Yönetici girişi ve paneli |
| `Depo.java` | Randevu kuralları, dosyaya okuma ve yazma |
| `Randevu.java` | Tek bir randevu kaydı |
| `web/` | Sayfa içeriği, stil, tarayıcı betiği ve fotoğraflar |

Randevular ve fiyatlar, ilk çalıştırmada oluşan `veri/` klasöründe TSV dosyalarında tutulur. Müşteri adı ve telefonu içerdiği için bu klasör `.gitignore` ile depo dışında bırakılmıştır.

## Bilinen sınırlar

- Yayına hazır bir sistem değildir: HTTPS ve giriş denemesi sınırı yoktur, aynı anda tek yönetici oturumu açık kalır.
- Müşteriler randevularını siteden iptal edemez; iptal işlemi panelden yapılır.
- Sitedeki adres, telefon ve yorumlar örnek içeriktir.

## Geliştirenler

- Dilge Yüce
- Esmanur Arslan
