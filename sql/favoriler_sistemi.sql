USE al_senin_olsun;

CREATE TABLE IF NOT EXISTS favoriler (

    favori_id INT AUTO_INCREMENT PRIMARY KEY,

    kullanici_id INT NOT NULL,

    ilan_id INT NOT NULL,

    eklenme_tarihi DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_kullanici_ilan
        UNIQUE (kullanici_id, ilan_id),

    CONSTRAINT fk_favori_kullanici
        FOREIGN KEY (kullanici_id)
        REFERENCES kullanicilar(kullanici_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_favori_ilan
        FOREIGN KEY (ilan_id)
        REFERENCES ilanlar(ilan_id)
        ON DELETE CASCADE
); 
