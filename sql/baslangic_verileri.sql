-- ==========================================
-- AL SENIN OLSUN
-- Baslangic Verileri
-- ==========================================

USE al_senin_olsun;

-- 1. Fakultelerin eklenmesi

INSERT INTO fakulteler (fakulte_adi) VALUES
('Diş Hekimliği Fakültesi'),
('Eğitim Fakültesi'),
('Fen Edebiyat Fakültesi'),
('Gerede Uygulamalı Bilimler Fakültesi'),
('Güzel Sanatlar Fakültesi'),
('Hukuk Fakültesi'),
('İktisadi ve İdari Bilimler Fakültesi'),
('İlahiyat Fakültesi'),
('İletişim Fakültesi'),
('Mimarlık Fakültesi'),
('Mühendislik Fakültesi'),
('Sağlık Bilimleri Fakültesi'),
('Spor Bilimleri Fakültesi'),
('Tıp Fakültesi'),
('Turizm Fakültesi'),
('Ziraat Fakültesi')
ON DUPLICATE KEY UPDATE fakulte_id = fakulte_id;
-- 2. Fakulte ID'lerinin alinmasi

SET @dis = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Diş Hekimliği Fakültesi');

SET @egitim = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Eğitim Fakültesi');

SET @fen = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Fen Edebiyat Fakültesi');

SET @gerede = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Gerede Uygulamalı Bilimler Fakültesi');

SET @sanat = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Güzel Sanatlar Fakültesi');

SET @hukuk = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Hukuk Fakültesi');

SET @iibf = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'İktisadi ve İdari Bilimler Fakültesi');

SET @ilahiyat = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'İlahiyat Fakültesi');

SET @iletisim = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'İletişim Fakültesi');

SET @mimarlik = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Mimarlık Fakültesi');

SET @muhendislik = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Mühendislik Fakültesi');

SET @saglik = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Sağlık Bilimleri Fakültesi');

SET @spor = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Spor Bilimleri Fakültesi');

SET @tip = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Tıp Fakültesi');

SET @turizm = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Turizm Fakültesi');

SET @ziraat = (SELECT fakulte_id FROM fakulteler
WHERE fakulte_adi = 'Ziraat Fakültesi');
-- 3. Bolumlerin ve lisans programlarinin eklenmesi

INSERT INTO bolumler (fakulte_id, bolum_adi) VALUES

-- Dis Hekimligi Fakultesi
(@dis, 'Diş Hekimliği'),

-- Egitim Fakultesi
(@egitim, 'Bilgisayar ve Öğretim Teknolojileri Öğretmenliği'),
(@egitim, 'Fen Bilgisi Öğretmenliği'),
(@egitim, 'İlköğretim Matematik Öğretmenliği'),
(@egitim, 'İngilizce Öğretmenliği'),
(@egitim, 'Müzik Öğretmenliği'),
(@egitim, 'Okul Öncesi Öğretmenliği'),
(@egitim, 'Özel Eğitim Öğretmenliği'),
(@egitim, 'Rehberlik ve Psikolojik Danışmanlık'),
(@egitim, 'Resim-İş Öğretmenliği'),
(@egitim, 'Sınıf Öğretmenliği'),
(@egitim, 'Sosyal Bilgiler Öğretmenliği'),
(@egitim, 'Türkçe Öğretmenliği'),

-- Fen Edebiyat Fakultesi
(@fen, 'Biyoloji'),
(@fen, 'Fizik'),
(@fen, 'İngiliz Dili ve Edebiyatı'),
(@fen, 'İngilizce Mütercim ve Tercümanlık'),
(@fen, 'Kimya'),
(@fen, 'Matematik'),
(@fen, 'Psikoloji'),
(@fen, 'Sosyoloji'),
(@fen, 'Tarih'),
(@fen, 'Türk Dili ve Edebiyatı'),

-- Gerede Uygulamali Bilimler Fakultesi
(@gerede, 'Finans ve Bankacılık'),
(@gerede, 'Pazarlama'),
(@gerede, 'Uluslararası Ticaret ve Lojistik'),

-- Guzel Sanatlar Fakultesi
(@sanat, 'Geleneksel Türk Sanatları'),
(@sanat, 'Grafik Sanatlar'),
(@sanat, 'Müzikoloji'),
(@sanat, 'Resim'),
(@sanat, 'Seramik'),

-- Hukuk Fakultesi
(@hukuk, 'Hukuk'),

-- Iktisadi ve Idari Bilimler Fakultesi
(@iibf, 'Ekonometri'),
(@iibf, 'İktisat'),
(@iibf, 'İşletme'),
(@iibf, 'Kamu Yönetimi'),
(@iibf, 'Maliye'),
(@iibf, 'Uluslararası İlişkiler'),

-- Ilahiyat Fakultesi
(@ilahiyat, 'İlahiyat'),
(@ilahiyat, 'İlahiyat (Arapça)'),

-- Iletisim Fakultesi
(@iletisim, 'Gazetecilik'),
(@iletisim, 'Görsel İletişim Tasarımı'),
(@iletisim, 'Halkla İlişkiler ve Tanıtım'),
(@iletisim, 'Radyo, Televizyon ve Sinema'),

-- Mimarlik Fakultesi
(@mimarlik, 'Mimarlık'),
(@mimarlik, 'Şehir ve Bölge Planlama'),

-- Muhendislik Fakultesi
(@muhendislik, 'Bilgisayar Mühendisliği'),
(@muhendislik, 'Çevre Mühendisliği'),
(@muhendislik, 'Elektrik-Elektronik Mühendisliği'),
(@muhendislik, 'Endüstri Mühendisliği'),
(@muhendislik, 'Gıda Mühendisliği'),
(@muhendislik, 'İnşaat Mühendisliği'),
(@muhendislik, 'Kimya Mühendisliği'),
(@muhendislik, 'Makine Mühendisliği'),

-- Saglik Bilimleri Fakultesi
(@saglik, 'Beslenme ve Diyetetik'),
(@saglik, 'Fizyoterapi ve Rehabilitasyon'),
(@saglik, 'Hemşirelik'),

-- Spor Bilimleri Fakultesi
(@spor, 'Antrenörlük Eğitimi'),
(@spor, 'Beden Eğitimi ve Spor Öğretmenliği'),
(@spor, 'Spor Yöneticiliği'),

-- Tip Fakultesi
(@tip, 'Tıp'),

-- Turizm Fakultesi
(@turizm, 'Gastronomi ve Mutfak Sanatları'),
(@turizm, 'Turizm İşletmeciliği'),
(@turizm, 'Turizm Rehberliği'),

-- Ziraat Fakultesi
(@ziraat, 'Bahçe Bitkileri'),
(@ziraat, 'Bitki Koruma'),
(@ziraat, 'Kanatlı Hayvan Yetiştiriciliği'),
(@ziraat, 'Tarla Bitkileri'),
(@ziraat, 'Tohum Bilimi ve Teknolojisi'),
(@ziraat, 'Yaban Hayatı Ekolojisi ve Yönetimi')

ON DUPLICATE KEY UPDATE bolum_id = bolum_id;

