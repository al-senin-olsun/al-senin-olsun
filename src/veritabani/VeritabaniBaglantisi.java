package veritabani;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class VeritabaniBaglantisi {

    private VeritabaniBaglantisi() {
    }

    public static Connection baglan() throws SQLException {

        Properties ayarlar = new Properties();

        try (Reader dosya = Files.newBufferedReader(
                Path.of("database.properties"),
                StandardCharsets.UTF_8)) {

            ayarlar.load(dosya);

        } catch (IOException e) {
            throw new SQLException(
                "Veritabani ayar dosyasi okunamadi.", e
            );
        }

        String url = ayarlar.getProperty("db.url");
        String kullanici = ayarlar.getProperty("db.user");
        String sifre = ayarlar.getProperty("db.password");

        if (url == null || kullanici == null || sifre == null) {
            throw new SQLException(
                "Veritabani baglanti ayarlari eksik."
            );
        }

        return DriverManager.getConnection(
            url, kullanici, sifre
        );
    }
}