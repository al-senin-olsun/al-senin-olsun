USE al_senin_olsun;

CREATE TABLE IF NOT EXISTS satin_alma_talepleri (

    talep_id INT AUTO_INCREMENT PRIMARY KEY,

    ilan_id INT NOT NULL,

    alici_id INT NOT NULL,

    fiyat DECIMAL(10,2) NOT NULL,

    durum ENUM(
        'BEKLEMEDE',
        'ONAYLANDI',
        'REDDEDILDI',
        'IPTAL_EDILDI'
    ) NOT NULL DEFAULT 'BEKLEMEDE',

    olusturma_tarihi DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    guncelleme_tarihi DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    bekleyen_ilan_id INT GENERATED ALWAYS AS (
        CASE
            WHEN durum = 'BEKLEMEDE' THEN ilan_id
            ELSE NULL
        END
    ) STORED,

    UNIQUE (alici_id, bekleyen_ilan_id),

    UNIQUE (talep_id, ilan_id),

    CHECK (fiyat > 0),

    FOREIGN KEY (ilan_id)
        REFERENCES ilanlar(ilan_id),

    FOREIGN KEY (alici_id)
        REFERENCES kullanicilar(kullanici_id)
);


CREATE TABLE IF NOT EXISTS rezervasyonlar (

    rezervasyon_id INT AUTO_INCREMENT PRIMARY KEY,

    talep_id INT NOT NULL UNIQUE,

    ilan_id INT NOT NULL,

    durum ENUM(
        'AKTIF',
        'TAMAMLANDI',
        'IPTAL_EDILDI'
    ) NOT NULL DEFAULT 'AKTIF',

    olusturma_tarihi DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    guncelleme_tarihi DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    aktif_ilan_id INT GENERATED ALWAYS AS (
        CASE
            WHEN durum = 'AKTIF' THEN ilan_id
            ELSE NULL
        END
    ) STORED,

    UNIQUE (aktif_ilan_id),

    FOREIGN KEY (talep_id, ilan_id)
        REFERENCES satin_alma_talepleri(talep_id, ilan_id)
);