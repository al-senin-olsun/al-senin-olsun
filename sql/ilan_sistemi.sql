-- ==========================================
-- AL SENIN OLSUN
-- Urun ve Ilan Sistemi
-- ==========================================

USE al_senin_olsun;

-- 1. Kategoriler tablosu

CREATE TABLE IF NOT EXISTS kategoriler (

    kategori_id INT AUTO_INCREMENT PRIMARY KEY,

    kategori_adi VARCHAR(100) NOT NULL UNIQUE

);

-- 2. Ilanlar tablosu

CREATE TABLE IF NOT EXISTS ilanlar (

    ilan_id INT AUTO_INCREMENT PRIMARY KEY,

    satici_id INT NOT NULL,

    kategori_id INT NOT NULL,

    baslik VARCHAR(100) NOT NULL,

    aciklama VARCHAR(2000) NOT NULL,

    fiyat DECIMAL(10,2) NOT NULL,

    urun_durumu ENUM(
        'SIFIR',
        'AZ_KULLANILMIS',
        'IYI',
        'YIPRANMIS'
    ) NOT NULL,

    ilan_durumu ENUM(
        'AKTIF',
        'SATILDI',
        'KALDIRILDI'
    ) NOT NULL DEFAULT 'AKTIF',

    olusturma_tarihi DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    guncelleme_tarihi DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_ilan_satici
        FOREIGN KEY (satici_id)
        REFERENCES kullanicilar(kullanici_id),

    CONSTRAINT fk_ilan_kategori
        FOREIGN KEY (kategori_id)
        REFERENCES kategoriler(kategori_id),

    CONSTRAINT chk_ilan_fiyat
        CHECK (fiyat > 0),

    CONSTRAINT chk_ilan_baslik
        CHECK (CHAR_LENGTH(TRIM(baslik)) > 0),

    CONSTRAINT chk_ilan_aciklama
        CHECK (CHAR_LENGTH(TRIM(aciklama)) > 0),

    INDEX idx_ilan_durum_tarih
        (ilan_durumu, olusturma_tarihi),

    INDEX idx_ilan_kategori_durum
        (kategori_id, ilan_durumu)

);

-- 3. Ilan fotograflari tablosu

CREATE TABLE IF NOT EXISTS ilan_fotograflari (

    fotograf_id INT AUTO_INCREMENT PRIMARY KEY,

    ilan_id INT NOT NULL,

    dosya_yolu VARCHAR(500) NOT NULL,

    sira TINYINT NOT NULL,

    CONSTRAINT fk_fotograf_ilan
        FOREIGN KEY (ilan_id)
        REFERENCES ilanlar(ilan_id),

    CONSTRAINT chk_fotograf_sira
        CHECK (sira BETWEEN 1 AND 3),

    CONSTRAINT uq_ilan_fotograf_sira
        UNIQUE (ilan_id, sira)

);

-- 4. Kategorilerin eklenmesi

INSERT INTO kategoriler (kategori_adi) VALUES
('Kitap ve ders notları'),
('Elektronik'),
('Giyim ve aksesuar'),
('Yurt ve ev eşyaları'),
('Kırtasiye'),
('Spor malzemeleri'),
('Hobi ve sanat'),
('Müzik aletleri'),
('Diğer')

ON DUPLICATE KEY UPDATE kategori_id = kategori_id;