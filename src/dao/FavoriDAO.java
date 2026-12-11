
package dao;

import veritabani.VeritabaniBaglantisi;

import java.sql.*;
import java.util.Set;
import java.util.LinkedHashSet;

public class FavoriDAO {

    // Ilani favorilere ekleme
    public boolean favoriEkle(
            int kullaniciId,
            int ilanId
    ) throws SQLException {

        String sql = """
            INSERT INTO favoriler (kullanici_id, ilan_id)
            SELECT ?, ilan_id
            FROM ilanlar
            WHERE ilan_id = ?
              AND ilan_durumu = 'AKTIF'
            """;

        try (
            Connection baglanti =
                    VeritabaniBaglantisi.baglan();

            PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)
        ) {

            sorgu.setInt(1, kullaniciId);
            sorgu.setInt(2, ilanId);

            return sorgu.executeUpdate() > 0;

        } catch (SQLIntegrityConstraintViolationException e) {

            // Ayni ilan zaten favorilerdeyse
            if (e.getErrorCode() == 1062) {
                return false;
            }

            throw e;
        }
    }

    // Ilani favorilerden kaldirma
    public boolean favoriKaldir(
            int kullaniciId,
            int ilanId
    ) throws SQLException {

        String sql = """
            DELETE FROM favoriler
            WHERE kullanici_id = ?
              AND ilan_id = ?
            """;

        try (
            Connection baglanti =
                    VeritabaniBaglantisi.baglan();

            PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)
        ) {

            sorgu.setInt(1, kullaniciId);
            sorgu.setInt(2, ilanId);

            return sorgu.executeUpdate() > 0;
        }
    }

    // Ilan favorilerde mi?
    public boolean favorideMi(
            int kullaniciId,
            int ilanId
    ) throws SQLException {

        String sql = """
            SELECT 1
            FROM favoriler
            WHERE kullanici_id = ?
              AND ilan_id = ?
            """;

        try (
            Connection baglanti =
                    VeritabaniBaglantisi.baglan();

            PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)
        ) {

            sorgu.setInt(1, kullaniciId);
            sorgu.setInt(2, ilanId);

            try (ResultSet sonuc = sorgu.executeQuery()) {

                return sonuc.next();
            }
        }
    }

    // Kullanicinin aktif favori ilanlarini getirme
    public Set<Integer> favoriIlanIdleriGetir(
            int kullaniciId
    ) throws SQLException {

        Set<Integer> favoriIdleri =
                new LinkedHashSet<>();

        String sql = """
            SELECT f.ilan_id
            FROM favoriler f
            INNER JOIN ilanlar i
                ON f.ilan_id = i.ilan_id
            WHERE f.kullanici_id = ?
              AND i.ilan_durumu = 'AKTIF'
            ORDER BY f.eklenme_tarihi DESC,
                     f.favori_id DESC
            """;

        try (
            Connection baglanti =
                    VeritabaniBaglantisi.baglan();

            PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)
        ) {

            sorgu.setInt(1, kullaniciId);

            try (ResultSet sonuc = sorgu.executeQuery()) {

                while (sonuc.next()) {

                    favoriIdleri.add(
                        sonuc.getInt("ilan_id")
                    );
                }
            }
        }

        return favoriIdleri;
    }
}
