package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import model.Kullanici;
import veritabani.VeritabaniBaglantisi;

public class KullaniciDAO {

    // Giris islemi icin gerekli bilgiler
    public record GirisKaydi(
        Kullanici kullanici,
        String sifreHash
    ) {}

    // Yeni ogrenciyi veritabanina kaydeder
    public boolean kullaniciEkle(
            String ogrenciNo,
            String ad,
            String soyad,
            int bolumId,
            String sifreHash) throws SQLException {

        String sql = """
            INSERT INTO kullanicilar
            (ogrenci_no, ad, soyad, bolum_id, sifre_hash)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan();

             PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)) {

            sorgu.setString(1, ogrenciNo);
            sorgu.setString(2, ad);
            sorgu.setString(3, soyad);
            sorgu.setInt(4, bolumId);
            sorgu.setString(5, sifreHash);

            return sorgu.executeUpdate() == 1;
        }
    }

    // Ogrenci numarasina gore giris bilgilerini getirir
    public Optional<GirisKaydi> girisBilgileriniGetir(
            String ogrenciNo) throws SQLException {

        String sql = """
            SELECT kullanici_id, ogrenci_no, ad, soyad,
                   bolum_id, sifre_hash, kayit_tarihi
            FROM kullanicilar
            WHERE ogrenci_no = ?
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan();

             PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)) {

            sorgu.setString(1, ogrenciNo);

            try (ResultSet sonuc = sorgu.executeQuery()) {

                if (sonuc.next()) {

                    Kullanici kullanici = new Kullanici(
                        sonuc.getInt("kullanici_id"),
                        sonuc.getString("ogrenci_no"),
                        sonuc.getString("ad"),
                        sonuc.getString("soyad"),
                        sonuc.getInt("bolum_id"),
                        sonuc.getTimestamp("kayit_tarihi")
                            .toLocalDateTime()
                    );

                    return Optional.of(
                        new GirisKaydi(
                            kullanici,
                            sonuc.getString("sifre_hash")
                        )
                    );
                }
            }
        }

        return Optional.empty();
    }
}
