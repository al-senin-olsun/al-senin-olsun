USE al_senin_olsun;
CREATE TABLE IF NOT EXISTS bildirimler (
    bildirim_id INT AUTO_INCREMENT PRIMARY KEY,
    kullanici_id INT NOT NULL,
    baslik VARCHAR(120) NOT NULL,
    mesaj VARCHAR(500) NOT NULL,
    olusturma_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    okundu BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar(kullanici_id),
    INDEX idx_bildirim_kullanici (kullanici_id, okundu, bildirim_id)
);
CREATE TABLE IF NOT EXISTS degerlendirmeler (
    degerlendirme_id INT AUTO_INCREMENT PRIMARY KEY,
    rezervasyon_id INT NOT NULL,
    degerlendiren_id INT NOT NULL,
    degerlendirilen_id INT NOT NULL,
    puan TINYINT NOT NULL CHECK (puan BETWEEN 1 AND 5),
    yorum VARCHAR(500) NOT NULL DEFAULT '',
    olusturma_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (rezervasyon_id, degerlendiren_id),
    CHECK (degerlendiren_id <> degerlendirilen_id),
    FOREIGN KEY (rezervasyon_id) REFERENCES rezervasyonlar(rezervasyon_id),
    FOREIGN KEY (degerlendiren_id) REFERENCES kullanicilar(kullanici_id),
    FOREIGN KEY (degerlendirilen_id) REFERENCES kullanicilar(kullanici_id)
);
