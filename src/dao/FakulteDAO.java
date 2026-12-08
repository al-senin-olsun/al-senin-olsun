package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Fakulte;
import veritabani.VeritabaniBaglantisi;

public class FakulteDAO {

    public List<Fakulte> fakulteleriGetir()
            throws SQLException {

        List<Fakulte> fakulteler = new ArrayList<>();

        String sql = """
            SELECT fakulte_id, fakulte_adi
            FROM fakulteler
            ORDER BY fakulte_adi
            """;

        try (Connection baglanti =
                    VeritabaniBaglantisi.baglan();

             PreparedStatement sorgu =
                    baglanti.prepareStatement(sql);

             ResultSet sonuc = sorgu.executeQuery()) {

            while (sonuc.next()) {

                Fakulte fakulte = new Fakulte(
                    sonuc.getInt("fakulte_id"),
                    sonuc.getString("fakulte_adi")
                );

                fakulteler.add(fakulte);
            }
        }

        return fakulteler;
    }
}
