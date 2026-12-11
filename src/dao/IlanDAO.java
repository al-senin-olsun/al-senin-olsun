package dao;

import java.sql.*;
import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.Ilan;
import model.IlanFotografi;
import model.IlanDurumu;
import model.UrunDurumu;

import veritabani.VeritabaniBaglantisi;

import model.IlanOzet;
import java.util.Locale;

public class IlanDAO {

    // 1. Yeni ilan ve fotograf kaydi
    public int ilanEkle(
            int saticiId,
            int kategoriId,
            String baslik,
            String aciklama,
            BigDecimal fiyat,
            UrunDurumu urunDurumu,
            List<String> fotografYollari)
            throws SQLException {

        if (fotografYollari == null
                || fotografYollari.isEmpty()
                || fotografYollari.size() > 3) {

            throw new IllegalArgumentException(
                "En az 1, en fazla 3 fotograf olmalidir."
            );
        }

        String ilanSql = """
            INSERT INTO ilanlar
            (satici_id, kategori_id, baslik,
             aciklama, fiyat, urun_durumu)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        String fotografSql = """
            INSERT INTO ilan_fotograflari
            (ilan_id, dosya_yolu, sira)
            VALUES (?, ?, ?)
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan()) {

            baglanti.setAutoCommit(false);

            try {

                int ilanId;

                try (PreparedStatement sorgu =
                        baglanti.prepareStatement(
                            ilanSql,
                            Statement.RETURN_GENERATED_KEYS
                        )) {

                    sorgu.setInt(1, saticiId);
                    sorgu.setInt(2, kategoriId);
                    sorgu.setString(3, baslik);
                    sorgu.setString(4, aciklama);
                    sorgu.setBigDecimal(5, fiyat);
                    sorgu.setString(6, urunDurumu.name());

                    sorgu.executeUpdate();

                    try (ResultSet sonuc =
                            sorgu.getGeneratedKeys()) {

                        if (!sonuc.next()) {

                            throw new SQLException(
                                "Ilan ID olusturulamadi."
                            );
                        }

                        ilanId = sonuc.getInt(1);
                    }
                }

                // Fotograflari kaydet
                try (PreparedStatement sorgu =
                        baglanti.prepareStatement(
                            fotografSql
                        )) {

                    for (int i = 0;
                            i < fotografYollari.size();
                            i++) {

                        sorgu.setInt(1, ilanId);

                        sorgu.setString(
                            2, fotografYollari.get(i)
                        );

                        sorgu.setInt(3, i + 1);

                        sorgu.addBatch();
                    }

                    sorgu.executeBatch();
                }

                baglanti.commit();

                return ilanId;

            } catch (SQLException | RuntimeException e) {

                try {
                    baglanti.rollback();
                } catch (SQLException rollbackHatasi) {
                    e.addSuppressed(rollbackHatasi);
                }

                throw e;
            }
        }
    }

    // 2. Ana sayfa icin aktif ilanlar
    public List<Ilan> aktifIlanlariGetir()
            throws SQLException {

        List<Ilan> ilanlar = new ArrayList<>();

        String sql = """
            SELECT *
            FROM ilanlar
            WHERE ilan_durumu = 'AKTIF'
            ORDER BY olusturma_tarihi DESC,
                     ilan_id DESC
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan();

             PreparedStatement sorgu =
                    baglanti.prepareStatement(sql);

             ResultSet sonuc = sorgu.executeQuery()) {

            while (sonuc.next()) {

                ilanlar.add(ilanOlustur(sonuc));
            }
        }

        return ilanlar;
    }

    // 3. Kullanicinin kendi ilanlari
    public List<Ilan> kullaniciIlanlariniGetir(
            int kullaniciId) throws SQLException {

        List<Ilan> ilanlar = new ArrayList<>();

        String sql = """
            SELECT *
            FROM ilanlar
            WHERE satici_id = ?
            ORDER BY olusturma_tarihi DESC,
                     ilan_id DESC
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan();

             PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)) {

            sorgu.setInt(1, kullaniciId);

            try (ResultSet sonuc =
                    sorgu.executeQuery()) {

                while (sonuc.next()) {

                    ilanlar.add(ilanOlustur(sonuc));
                }
            }
        }

        return ilanlar;
    }

    // 4. Belirli bir ilani getir
    public Optional<Ilan> ilanGetir(int ilanId)
            throws SQLException {

        String sql = """
            SELECT *
            FROM ilanlar
            WHERE ilan_id = ?
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan();

             PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)) {

            sorgu.setInt(1, ilanId);

            try (ResultSet sonuc =
                    sorgu.executeQuery()) {

                if (sonuc.next()) {

                    return Optional.of(
                        ilanOlustur(sonuc)
                    );
                }
            }
        }

        return Optional.empty();
    }

    // 5. Ilanin fotograflarini getir
    public List<IlanFotografi> fotograflariGetir(
            int ilanId) throws SQLException {

        List<IlanFotografi> fotograflar =
            new ArrayList<>();

        String sql = """
            SELECT fotograf_id, ilan_id,
                   dosya_yolu, sira
            FROM ilan_fotograflari
            WHERE ilan_id = ?
            ORDER BY sira
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan();

             PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)) {

            sorgu.setInt(1, ilanId);

            try (ResultSet sonuc =
                    sorgu.executeQuery()) {

                while (sonuc.next()) {

                    IlanFotografi fotograf =
                        new IlanFotografi(
                            sonuc.getInt("fotograf_id"),
                            sonuc.getInt("ilan_id"),
                            sonuc.getString("dosya_yolu"),
                            sonuc.getInt("sira")
                        );

                    fotograflar.add(fotograf);
                }
            }
        }

        return fotograflar;
    }

    // 6. Ilani yayindan kaldir
    public boolean ilaniKaldir(
            int ilanId,
            int kullaniciId) throws SQLException {

        String sql = """
            UPDATE ilanlar
            SET ilan_durumu = 'KALDIRILDI'
            WHERE ilan_id = ?
              AND satici_id = ?
              AND ilan_durumu = 'AKTIF'
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan();

             PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)) {

            sorgu.setInt(1, ilanId);
            sorgu.setInt(2, kullaniciId);

            return sorgu.executeUpdate() == 1;
        }
    }
// Ilan bilgilerini guncelle
public boolean ilanGuncelle(
        int ilanId,
        int kullaniciId,
        int kategoriId,
        String baslik,
        String aciklama,
        BigDecimal fiyat,
        UrunDurumu urunDurumu)
        throws SQLException {

    String sql = """
        UPDATE ilanlar
        SET kategori_id = ?,
            baslik = ?,
            aciklama = ?,
            fiyat = ?,
            urun_durumu = ?
        WHERE ilan_id = ?
          AND satici_id = ?
          AND ilan_durumu = 'AKTIF'
        """;

    try (Connection baglanti =
                VeritabaniBaglantisi.baglan();

         PreparedStatement sorgu =
                baglanti.prepareStatement(sql)) {

        sorgu.setInt(1, kategoriId);
        sorgu.setString(2, baslik);
        sorgu.setString(3, aciklama);
        sorgu.setBigDecimal(4, fiyat);
        sorgu.setString(5, urunDurumu.name());
        sorgu.setInt(6, ilanId);
        sorgu.setInt(7, kullaniciId);

        return sorgu.executeUpdate() == 1;
    }
}
// Ana sayfada gosterilecek ilan ozetleri
public List<IlanOzet> aktifIlanOzetleriGetir()
        throws SQLException {

    return ilanOzetleriniGetir(null);
}

// Kullanicinin kendi ilan ozetleri
public List<IlanOzet> kullaniciIlanOzetleriGetir(
        int kullaniciId) throws SQLException {

    return ilanOzetleriniGetir(kullaniciId);
}

// Ortak ilan listeleme sorgusu
private List<IlanOzet> ilanOzetleriniGetir(
        Integer kullaniciId) throws SQLException {

    List<IlanOzet> ilanlar = new ArrayList<>();

    String sql = """
        SELECT i.*,
               k.kategori_adi,
               LEFT(TRIM(u.ad), 1) AS ad_ilk,
               LEFT(TRIM(u.soyad), 1) AS soyad_ilk,
               b.bolum_adi,
               f.dosya_yolu AS kapak_fotografi

        FROM ilanlar i

        INNER JOIN kategoriler k
            ON i.kategori_id = k.kategori_id

        INNER JOIN kullanicilar u
            ON i.satici_id = u.kullanici_id

        INNER JOIN bolumler b
            ON u.bolum_id = b.bolum_id

        LEFT JOIN ilan_fotograflari f
            ON i.ilan_id = f.ilan_id
            AND f.sira = 1
        """;

    if (kullaniciId == null) {

        sql += " WHERE i.ilan_durumu = 'AKTIF'";

    } else {

        sql += " WHERE i.satici_id = ?";
    }

    sql += """
         ORDER BY i.olusturma_tarihi DESC,
                  i.ilan_id DESC
        """;

    try (Connection baglanti =
                VeritabaniBaglantisi.baglan();

         PreparedStatement sorgu =
                baglanti.prepareStatement(sql)) {

        if (kullaniciId != null) {
            sorgu.setInt(1, kullaniciId);
        }

        try (ResultSet sonuc =
                sorgu.executeQuery()) {

            while (sonuc.next()) {

                Ilan ilan = ilanOlustur(sonuc);

                Locale turkce =
                    Locale.forLanguageTag("tr-TR");

                String basHarfler =
                    sonuc.getString("ad_ilk")
                        .toUpperCase(turkce)
                    + ". "
                    + sonuc.getString("soyad_ilk")
                        .toUpperCase(turkce)
                    + ".";

                IlanOzet ozet = new IlanOzet(
                    ilan,
                    sonuc.getString("kategori_adi"),
                    basHarfler,
                    sonuc.getString("bolum_adi"),
                    sonuc.getString("kapak_fotografi")
                );

                ilanlar.add(ozet);
            }
        }
    }

    return ilanlar;
}
    // SQL sonucunu Java nesnesine donusturur
    private Ilan ilanOlustur(ResultSet sonuc)
            throws SQLException {

        return new Ilan(

            sonuc.getInt("ilan_id"),

            sonuc.getInt("satici_id"),

            sonuc.getInt("kategori_id"),

            sonuc.getString("baslik"),

            sonuc.getString("aciklama"),

            sonuc.getBigDecimal("fiyat"),

            UrunDurumu.valueOf(
                sonuc.getString("urun_durumu")
            ),

            IlanDurumu.valueOf(
                sonuc.getString("ilan_durumu")
            ),

            sonuc.getTimestamp("olusturma_tarihi")
                .toLocalDateTime(),

            sonuc.getTimestamp("guncelleme_tarihi")
                .toLocalDateTime()
        );
    }
}