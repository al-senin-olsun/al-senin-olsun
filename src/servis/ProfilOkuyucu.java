package servis;

import veritabani.VeritabaniBaglantisi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Yalnizca oturumdaki kullanicinin mevcut profil bilgilerini okur.
public class ProfilOkuyucu {

    public record ProfilBilgisi(String ad, String soyad, String ogrenciNo,
            String fakulte, String bolum) { }

    public ProfilBilgisi getir(int kullaniciId) throws SQLException {
        if (kullaniciId <= 0) {
            throw new IllegalArgumentException("Gecersiz kullanici ID.");
        }
        String sql = """
            SELECT k.ad, k.soyad, k.ogrenci_no,
                   f.fakulte_adi, b.bolum_adi
            FROM kullanicilar k
            JOIN bolumler b ON k.bolum_id = b.bolum_id
            JOIN fakulteler f ON b.fakulte_id = f.fakulte_id
            WHERE k.kullanici_id = ?
            """;
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement sorgu = baglanti.prepareStatement(sql)) {
            sorgu.setInt(1, kullaniciId);
            try (ResultSet sonuc = sorgu.executeQuery()) {
                if (!sonuc.next()) {
                    throw new SQLException("Profil bilgileri bulunamadi.");
                }
                return new ProfilBilgisi(sonuc.getString("ad"),
                        sonuc.getString("soyad"), sonuc.getString("ogrenci_no"),
                        sonuc.getString("fakulte_adi"), sonuc.getString("bolum_adi"));
            }
        }
    }
}
