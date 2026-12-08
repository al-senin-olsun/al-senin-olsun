package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Bolum;
import veritabani.VeritabaniBaglantisi;

public class BolumDAO {

    public List<Bolum> fakulteyeGoreGetir(int fakulteId)
            throws SQLException {

        List<Bolum> bolumler = new ArrayList<>();

        String sql = """
            SELECT bolum_id, fakulte_id, bolum_adi
            FROM bolumler
            WHERE fakulte_id = ?
            ORDER BY bolum_adi
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan();

             PreparedStatement sorgu =
                    baglanti.prepareStatement(sql)) {

            sorgu.setInt(1, fakulteId);

            try (ResultSet sonuc = sorgu.executeQuery()) {

                while (sonuc.next()) {

                    Bolum bolum = new Bolum(
                        sonuc.getInt("bolum_id"),
                        sonuc.getInt("fakulte_id"),
                        sonuc.getString("bolum_adi")
                    );

                    bolumler.add(bolum);
                }
            }
        }

        return bolumler;
    }
}