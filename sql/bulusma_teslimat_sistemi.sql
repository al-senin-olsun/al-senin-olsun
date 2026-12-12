USE al_senin_olsun;

CREATE TABLE IF NOT EXISTS bulusma_noktalari (
    nokta_id INT AUTO_INCREMENT PRIMARY KEY,
    nokta_adi VARCHAR(120) NOT NULL UNIQUE,
    aktif BOOLEAN NOT NULL DEFAULT TRUE
);

-- Ornek kampus noktalaridir; gercek konumlar teslimden once dogrulanmalidir.
INSERT IGNORE INTO bulusma_noktalari (nokta_adi) VALUES
    ('Kütüphane önü'), ('Yemekhane girişi'), ('Merkezi kantin');

CREATE TABLE IF NOT EXISTS bulusmalar (
    rezervasyon_id INT PRIMARY KEY,
    nokta_id INT NOT NULL,
    bulusma_zamani DATETIME NOT NULL,
    alici_onay_zamani DATETIME NULL,
    satici_onay_zamani DATETIME NULL,
    guncelleme_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (rezervasyon_id) REFERENCES rezervasyonlar(rezervasyon_id),
    FOREIGN KEY (nokta_id) REFERENCES bulusma_noktalari(nokta_id)
);
