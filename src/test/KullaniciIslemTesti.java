package test;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import dao.FakulteDAO;
import dao.BolumDAO;
import model.Fakulte;
import model.Bolum;
import model.Kullanici;
import servis.KullaniciServisi;

public class KullaniciIslemTesti {

    public static void main(String[] args)
            throws SQLException {

        KullaniciServisi servis =
            new KullaniciServisi();

        FakulteDAO fakulteDAO = new FakulteDAO();
        BolumDAO bolumDAO = new BolumDAO();

        List<Fakulte> fakulteler =
            fakulteDAO.fakulteleriGetir();

        if (fakulteler.isEmpty()) {
            System.out.println("Fakülte bulunamadı.");
            return;
        }

        List<Bolum> bolumler =
            bolumDAO.fakulteyeGoreGetir(
                fakulteler.get(0).getFakulteId()
            );

        if (bolumler.isEmpty()) {
            System.out.println("Bölüm bulunamadı.");
            return;
        }

        int bolumId = bolumler.get(0).getBolumId();

        // 9 haneli ornek ogrenci numarasi
        String ogrenciNo = String.format(
            Locale.ROOT,
            "000%06d",
            new SecureRandom().nextInt(1_000_000)
        );

        char[] sifre = "Deneme123".toCharArray();
        char[] yanlisSifre = "Yanlis123".toCharArray();

        try {

            // TEST 1: Yeni kullanici kaydi
            System.out.println("=== KAYIT TESTI ===");

            boolean kayitBasarili = servis.kayitOl(
                ogrenciNo,
                "Test",
                "Ogrenci",
                bolumId,
                sifre,
                sifre
            );

            System.out.println(
                "Kayit sonucu: " + kayitBasarili
            );

            System.out.println(
                "Ogrenci no: " + ogrenciNo
            );

            // TEST 2: Dogru sifreyle giris
            System.out.println("\n=== GIRIS TESTI ===");

            Optional<Kullanici> kullanici =
                servis.girisYap(ogrenciNo, sifre);

            if (kullanici.isPresent()) {

                System.out.println(
                    "Giris basarili!"
                );

                System.out.println(
                    "Hos geldiniz: "
                    + kullanici.get().getGorunenAd()
                );

            } else {

                System.out.println("Giris basarisiz.");
            }

            // TEST 3: Yanlis sifre
            System.out.println(
                "\nYanlis sifreyle giris: "
                + servis.girisYap(
                    ogrenciNo, yanlisSifre
                ).isPresent()
            );

            // TEST 4: Ayni ogrenci tekrar kayit oluyor
            System.out.println("\n=== TEKRAR KAYIT TESTI ===");

            try {

                servis.kayitOl(
                    ogrenciNo,
                    "Test",
                    "Ogrenci",
                    bolumId,
                    sifre,
                    sifre
                );

                System.out.println(
                    "HATA: Tekrar kayit engellenmedi!"
                );

            } catch (IllegalArgumentException e) {

                System.out.println(e.getMessage());
            }

        } finally {

            Arrays.fill(sifre, '\0');
            Arrays.fill(yanlisSifre, '\0');
        }
    }
}