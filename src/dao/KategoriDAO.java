package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import model.Kategori;
import veritabani.VeritabaniBaglantisi;

public class KategoriDAO {

    // Butun kategorileri veritabanindan getirir
    public List<Kategori> kategorileriGetir()
            throws SQLException {

        List<Kategori> kategoriler = new ArrayList<>();

        String sql = """
            SELECT kategori_id, kategori_adi
            FROM kategoriler
            ORDER BY kategori_id
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan();

             PreparedStatement sorgu =
                    baglanti.prepareStatement(sql);

             ResultSet sonuc = sorgu.executeQuery()) {

            while (sonuc.next()) {

                Kategori kategori = new Kategori(
                    sonuc.getInt("kategori_id"),
                    sonuc.getString("kategori_adi")
                );

                kategoriler.add(kategori);
            }
        }

        return kategoriler;
    }

    // Kategori veritabaninda var mi?
    public boolean kategoriVarMi(int kategoriId)
            throws SQLException {

        String sql = """
            SELECT kategori_id
            FROM kategoriler
            WHERE kategori_id = ?
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan();

             PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)) {

            sorgu.setInt(1, kategoriId);

            try (ResultSet sonuc = sorgu.executeQuery()) {

                return sonuc.next();
            }
        }
    }
}