# Al Senin Olsun

> Benim fazlam, senin ihtiyacın.

Bolu Abant İzzet Baysal Üniversitesi (BAİBÜ) öğrencileri için geliştirilen Java tabanlı ikinci el alışveriş masaüstü uygulamasıdır. Öğrenciler kullanmadıkları eşyaları ilan olarak paylaşabilir, diğer öğrencilerin ilanlarını inceleyebilir ve kampüste buluşarak alışveriş yapabilir.

## Özellikler

- Öğrenci numarası ve şifre ile kayıt ve giriş; fakülte ve bölüm seçimi.
- Fotoğraflı ilan oluşturma, kategoriye göre filtreleme, arama, ilan düzenleme ve yayından kaldırma.
- Favorilere ekleme ve kaldırma.
- Gelen/giden satın alma talepleri; kabul, ret ve iptal işlemleri.
- Kabul edilen talepler için rezervasyon; aynı ürüne birden fazla aktif rezervasyonun engellenmesi.
- Kampüs buluşma noktası, tarih ve saat planlama.
- Elden ödeme ve teslimatın alıcı ile satıcı tarafından ayrı ayrı onaylanması; iki onayla satışın tamamlanması.
- Profil, kalıcı bildirimler, okundu bilgisi ve satış sonrası 1–5 yıldızlı karşılıklı değerlendirme.

Öğrenci numarası biçim kontrolü yapılır; üniversitenin öğrenci bilgi sistemiyle doğrulama yapılmaz. Gerçek banka veya çevrimiçi ödeme entegrasyonu yoktur. Buluşma noktaları örnek kampüs noktalarıdır. Uygulama bir ders projesidir; ortak veritabanı hesabıyla çalışan masaüstü mimarisi üretim ortamı için bağımsız bir sunucu güvenlik katmanının yerini tutmaz.

## Teknolojiler

| Bileşen | Teknoloji |
|---|---|
| Programlama | Java 21 (JDK) |
| Arayüz | Java Swing, FlatLaf 3.7.2 |
| Veritabanı | MySQL 8.0.22 veya üstü (geliştirme: MySQL 8.0) |
| Bağlantı | JDBC, MySQL Connector/J |
| Geliştirme | Visual Studio Code, SQLTools |
| Sürüm kontrolü | Git ve GitHub |

## Proje yapısı

```text
al_senin_olsun/
├── src/
│   ├── Main.java
│   ├── arayuz/       # Swing ekranları, bileşenler ve tema
│   ├── model/        # Veri modelleri
│   ├── dao/          # Veritabanı işlemleri
│   ├── servis/       # İş kuralları ve doğrulamalar
│   ├── veritabani/   # JDBC bağlantısı
│   ├── yardimci/     # Yardımcı işlemler
│   └── test/         # Test sınıfları
├── sql/             # Şema, başlangıç verileri, yetkiler, trigger
├── lib/             # Yerel JDBC ve FlatLaf JAR dosyaları
├── database.properties.example
├── database.properties  # Yerel ayarlar; Git'e eklenmez
└── README.md
```

`uploads/` ilan fotoğrafları için, `bin/` derleme çıktıları için kullanılır. Bunlar ve yerel bağlantı ayarları Git dışında tutulur.

## Kurulum (Windows / PowerShell)

### 1. Ön koşullar ve kaynak kod

JDK 21 (veya Java 21 hedefini destekleyen daha yeni JDK), MySQL Server 8.0.22+ ve Git kurulu olmalıdır. MySQL hizmeti çalışmalı ve yerel portu (varsayılan 3306) bilinmelidir. VS Code ve Extension Pack for Java geliştirme için önerilir.

```powershell
java -version
javac -version
git clone https://github.com/al-senin-olsun/al-senin-olsun.git
cd al-senin-olsun
```

Kurulum ve çalıştırma komutlarını proje kökünde çalıştırın. Entegrasyon henüz main dalına alınmadıysa kurulum için teslim edilecek güncel dalı seçin.

### 2. Java kütüphaneleri

```powershell
New-Item -ItemType Directory -Force -Path lib
```

Geliştirmede kullanılan aşağıdaki JAR dosyalarını `lib/` içine yerleştirin. Git deposunda bulunmuyorlarsa resmi dağıtım kaynaklarından veya ders için verilen bağımlılık paketinden temin edin.

- `flatlaf-3.7.2.jar` — FlatLaf (Maven Central / FormDev)
- `mysql-connector-j-26.10.0.jar` — projede kullanılan MySQL Connector/J dosya adı (MySQL resmi dağıtımı / Maven Central)

Dosya adları geliştirme bilgisayarındaki mevcut dosyalardan alınmıştır. Farklı bir sürüm kullanılacaksa Java 21 ve MySQL sunucusuyla uyumluluğu kontrol edilmelidir.

### 3. MySQL veritabanını oluşturma

Bu adım yeni kurulum içindir. Aynı adlı mevcut veritabanınız varsa önce yedek alın; mevcut kurulum üzerinde otomatik olarak yeniden çalıştırmayın. MySQL root hesabı sadece yönetim ve kurulum için kullanılmalıdır.

PowerShell'de MySQL istemcisini açın:

```powershell
& "$env:ProgramFiles\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p --default-character-set=utf8mb4
```

MySQL farklı bir dizine kuruluysa istemci yolunu değiştirin. Port farklıysa `-P` ile belirtin. Root şifresini istem geldiğinde girin. Aşağıdaki `SOURCE` komutlarını artık **mysql>** isteminde sırayla çalıştırın. Bir hata çıkarsa sonraki adıma geçmeden düzeltin.

```sql
SOURCE sql/veritabani.sql;
SOURCE sql/baslangic_verileri.sql;
SOURCE sql/ilan_sistemi.sql;
SOURCE sql/favoriler_sistemi.sql;
SOURCE sql/satin_alma_sistemi.sql;
SOURCE sql/bulusma_teslimat_sistemi.sql;
SOURCE sql/bildirim_degerlendirme_sistemi.sql;
SOURCE sql/ilan_rezervasyon_korumasi.sql;
```

Son dosyada `DELIMITER` ve trigger tanımı bulunduğu için MySQL komut satırı istemcisi tercih edilmiştir.

### 4. Uygulama kullanıcısı ve yetkiler

Yeni kurulumda uygulama için ayrı `aso_app` hesabı kullanılır. Aşağıdaki örnekteki `KENDI_GUCLU_SIFRENIZ` ifadesini kendi güçlü, benzersiz parolanızla değiştirin. Parolayı Git'e, ekran görüntüsüne veya README'ye yazmayın. Hesap zaten varsa mevcut parolası değişmez; kendi yetkili hesabınızın parolasını kullanın.

MySQL istemcisinde:

```sql
CREATE USER IF NOT EXISTS 'aso_app'@'localhost' IDENTIFIED BY 'KENDI_GUCLU_SIFRENIZ';
GRANT SELECT ON al_senin_olsun.fakulteler TO 'aso_app'@'localhost';
GRANT SELECT ON al_senin_olsun.bolumler TO 'aso_app'@'localhost';
GRANT SELECT, INSERT ON al_senin_olsun.kullanicilar TO 'aso_app'@'localhost';

SOURCE sql/ilan_yetkileri.sql;
SOURCE sql/favoriler_yetkileri.sql;
SOURCE sql/satin_alma_yetkileri.sql;
SOURCE sql/bulusma_teslimat_yetkileri.sql;
SOURCE sql/bildirim_degerlendirme_yetkileri.sql;

SHOW TABLES FROM al_senin_olsun;
SHOW TRIGGERS FROM al_senin_olsun;
SHOW GRANTS FOR 'aso_app'@'localhost';
EXIT;
```

Beklenen: 13 tablo ve `trg_ilan_rezervasyon_korumasi` adlı trigger. Uygulama kullanıcısına root veya genel yönetim yetkileri verilmemelidir.

### 5. Java bağlantı ayarları

PowerShell'e döndükten sonra, yerel ayar dosyası henüz yoksa:

```powershell
Copy-Item database.properties.example database.properties
```

`database.properties` dosyasını açın. Örnek dosyadaki anahtar adlarını koruyarak JDBC adresini, kullanıcı adını ve şifreyi kendi kurulumunuza göre düzenleyin:

- Sunucu: `localhost`, port: `3306` (veya kendi portunuz)
- Veritabanı: `al_senin_olsun`
- Kullanıcı: `aso_app`
- Şifre: 4. adımda belirlediğiniz parola

Bu dosya yalnızca yerel bilgisayarda kalmalıdır. Root hesabıyla uygulamayı çalıştırmayın.

### 6. Derleme ve çalıştırma

PowerShell'de proje kökünden:

```powershell
New-Item -ItemType Directory -Force -Path bin
$dosyalar = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 21 -encoding UTF-8 -cp "lib/*" -d bin $dosyalar
if ($LASTEXITCODE -eq 0) {
    java -cp "bin;lib/*" Main
}
```

İlk giriş için kayıt ekranından yeni bir hesap oluşturun. Öğrenci numarası 9 rakam, şifre en az 8 karakter ve harf-rakam içermelidir. Satın alma akışını denemek için iki ayrı test hesabı kullanabilirsiniz. İlan fotoğrafları yerel dosyalardır; farklı bilgisayara otomatik taşınmazlar.

## Testler

Geliştirme sırasında ekip tarafından bildirilen sonuçlar:

| Kontrol | Sonuç |
|---|---|
| Uçtan uca alışveriş akışı | 17/17 başarılı |
| Bildirim ve değerlendirme entegrasyon testi | 32/32 başarılı |
| Ayrı boş veritabanında şema kurulumu | 13 tablo ve 1 trigger oluşturuldu |

Şema kurulumu testinde uygulama hesabı ve yetki betikleri ayrı tutulmuştur. Yeni makinede tüm kurulum adımları ve ilk kayıt/giriş ayrıca doğrulanmalıdır.

Entegrasyon testleri veritabanında test kayıtları oluşturabilir ve mevcut bildirimleri değiştirebilir. Gerçek kullanıcı verisi yerine yalnızca geliştirme/test ortamında çalıştırın.

## Ekip ve görev dağılımı

| Geliştirici | Temel sorumluluk |
|---|---|
| Hatice Çalışkaner | SQL şeması, model, DAO, servisler, iş kuralları, güvenlik kontrolleri, SQL–GUI entegrasyonu ve testler |
| İrem Palantöken | Java Swing arayüzleri, kullanıcı deneyimi, tema, ekran bağlantıları ve görsel düzenlemeler |

Proje ortak GitHub deposunda özellik branch'leri, commit'ler, Pull Request ve entegrasyon branch'leri kullanılarak geliştirilmiştir.

## Gizlilik ve sürüm kontrolü

Gerçek bağlantı parolaları, kişisel kullanıcı bilgileri, yerel fotoğraflar ve derleme çıktıları depoya eklenmemelidir. `database.properties.example` sadece örnek ayarları içermelidir. `.gitignore` kuralları tek başına daha önce commit edilmiş bir sırrı Git geçmişinden kaldırmaz.
