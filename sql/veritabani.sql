-- ==========================================
-- AL SENIN OLSUN
-- Veritabani Olusturma Dosyasi
-- ==========================================

CREATE DATABASE IF NOT EXISTS al_senin_olsun
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE al_senin_olsun;

-- ==========================================
-- 1. Fakulteler Tablosu
-- ==========================================

CREATE TABLE IF NOT EXISTS fakulteler (
    fakulte_id INT AUTO_INCREMENT PRIMARY KEY,
    fakulte_adi VARCHAR(150) NOT NULL UNIQUE
);

-- ==========================================
-- 2. Bolumler Tablosu
-- ==========================================

CREATE TABLE IF NOT EXISTS bolumler (
    bolum_id INT AUTO_INCREMENT PRIMARY KEY,
    fakulte_id INT NOT NULL,
    bolum_adi VARCHAR(150) NOT NULL,

    CONSTRAINT fk_bolum_fakulte
        FOREIGN KEY (fakulte_id)
        REFERENCES fakulteler(fakulte_id),

    CONSTRAINT uq_fakulte_bolum
        UNIQUE (fakulte_id, bolum_adi)
);

-- ==========================================
-- 3. Kullanicilar Tablosu
-- ==========================================

CREATE TABLE IF NOT EXISTS kullanicilar (
    kullanici_id INT AUTO_INCREMENT PRIMARY KEY,
    ogrenci_no VARCHAR(20) NOT NULL UNIQUE,
    ad VARCHAR(50) NOT NULL,
    soyad VARCHAR(50) NOT NULL,
    bolum_id INT NOT NULL,
    sifre_hash VARCHAR(255) NOT NULL,
    kayit_tarihi DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_kullanici_bolum
        FOREIGN KEY (bolum_id)
        REFERENCES bolumler(bolum_id)
);

