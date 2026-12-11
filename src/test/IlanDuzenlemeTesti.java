package test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.awt.image.BufferedImage;
import java.util.List;

import javax.imageio.ImageIO;

import dao.IlanDAO;
import servis.IlanServisi;
import model.Ilan;
import model.Kategori;
import model.UrunDurumu;

public class IlanDuzenlemeTesti {

    public static void main(String[] args)
            throws Exception {

        if (args.length != 1) {
            System.out.println(
                "Test kullanicisinin ID degerini giriniz."
            );
            return;
        }

        int saticiId = Integer.parseInt(args[0]);

        IlanServisi servis = new IlanServisi();
        IlanDAO dao = new IlanDAO();

        Kategori kategori =
            servis.kategorileriGetir().get(0);

        // Otomatik test fotografi olustur
        Path fotograf = Files.createTempFile(
            "ilan_test_", ".png"
        );

        int ilanId = 0;

        try {

            BufferedImage resim = new BufferedImage(
                100, 100, BufferedImage.TYPE_INT_RGB
            );

            ImageIO.write(
                resim, "png", fotograf.toFile()
            );

            // Test ilani olustur
            ilanId = servis.ilanOlustur(
                saticiId,
                kategori.getKategoriId(),
                "Duzenleme test ilani",
                "Ilk aciklama",
                new BigDecimal("400.00"),
                UrunDurumu.AZ_KULLANILMIS,
                List.of(fotograf.toFile())
            );

            System.out.println("=== DUZENLEME TESTI ===");

            String eskiFotograf =
                servis.fotograflariGetir(ilanId)
                      .get(0).getDosyaYolu();

            boolean sonuc = servis.ilanGuncelle(
                ilanId,
                saticiId,
                kategori.getKategoriId(),
                "Guncellenmis test ilani",
                "Yeni aciklama",
                new BigDecimal("350.00"),
                UrunDurumu.IYI
            );

            System.out.println(
                "Guncelleme sonucu: " + sonuc
            );

            Ilan ilan = dao.ilanGetir(ilanId)
                           .orElseThrow();

            System.out.println(
                "Yeni baslik: " + ilan.getBaslik()
            );

            System.out.println(
                "Yeni fiyat: " + ilan.getFiyat()
            );

            String yeniFotograf =
                servis.fotograflariGetir(ilanId)
                      .get(0).getDosyaYolu();

            System.out.println(
                "Fotograf korundu mu: "
                + eskiFotograf.equals(yeniFotograf)
            );

            // Farkli kullanici ID'siyle dene
            int baskaKullanici =
                saticiId == 1 ? 2 : 1;

            boolean yetkisiz = servis.ilanGuncelle(
                ilanId,
                baskaKullanici,
                kategori.getKategoriId(),
                "Yetkisiz degisiklik",
                "Test aciklamasi",
                new BigDecimal("100.00"),
                UrunDurumu.IYI
            );

            System.out.println(
                "Yetkisiz guncelleme: " + yetkisiz
            );

            // Ilani yayindan kaldir
            boolean kaldirildi = servis.ilaniKaldir(
                ilanId, saticiId
            );

            System.out.println(
                "Ilan kaldirildi mi: " + kaldirildi
            );

            boolean aktif = dao.ilanGetir(ilanId)
                               .orElseThrow().aktifMi();

            System.out.println(
                "Ilan hala aktif mi: " + aktif
            );

        } finally {

            Files.deleteIfExists(fotograf);

            if (ilanId > 0) {
                servis.ilaniKaldir(ilanId, saticiId);
            }
        }
    }
}