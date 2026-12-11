package test;

import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.imageio.ImageIO;

import servis.IlanServisi;
import model.IlanOzet;
import model.Kategori;
import model.UrunDurumu;

public class IlanListelemeTesti {

    public static void main(String[] args)
            throws Exception {

        if (args.length != 1) {

            System.out.println(
                "Test kullanicisinin ID degerini giriniz."
            );

            return;
        }

        int kullaniciId = Integer.parseInt(args[0]);

        IlanServisi servis = new IlanServisi();

        Kategori kategori =
            servis.kategorileriGetir().get(0);

        Path fotograf = Files.createTempFile(
            "listeleme_test_", ".png"
        );

        int ilanId = 0;

        try {

            BufferedImage resim = new BufferedImage(
                100, 100, BufferedImage.TYPE_INT_RGB
            );

            ImageIO.write(
                resim, "png", fotograf.toFile()
            );

            ilanId = servis.ilanOlustur(
                kullaniciId,
                kategori.getKategoriId(),
                "Listeleme test ilani",
                "Sistem testi icin olusturuldu.",
                new BigDecimal("250.00"),
                UrunDurumu.IYI,
                List.of(fotograf.toFile())
            );

            System.out.println(
                "=== ILAN LISTELEME TESTI ==="
            );

            for (IlanOzet ozet :
                    servis.aktifIlanOzetleriGetir()) {

                if (ozet.getIlan().getIlanId()
                        != ilanId) {
                    continue;
                }

                System.out.println(
                    "Baslik: "
                    + ozet.getIlan().getBaslik()
                );

                System.out.println(
                    "Fiyat: "
                    + ozet.getIlan().getFiyat() + " TL"
                );

                System.out.println(
                    "Kategori: " + ozet.getKategoriAdi()
                );

                System.out.println(
                    "Satici: "
                    + ozet.getSaticiBasHarfleri()
                );

                System.out.println(
                    "Bolum: " + ozet.getBolumAdi()
                );

                System.out.println(
                    "Kapak fotografi: "
                    + ozet.getKapakFotografi()
                );

                System.out.println(
                    "Fotograf mevcut mu: "
                    + (ozet.getKapakFotografi() != null
                    && Files.isRegularFile(
                        Path.of(ozet.getKapakFotografi())
                    ))
                );
            }

            final int testIlanId = ilanId;

            boolean anaSayfadaVar =
                servis.aktifIlanOzetleriGetir()
                    .stream()
                    .anyMatch(o ->
                        o.getIlan().getIlanId()
                        == testIlanId
                    );

            System.out.println(
                "Ana sayfada var mi: " + anaSayfadaVar
            );

            servis.ilaniKaldir(ilanId, kullaniciId);

            boolean halaAktif =
                servis.aktifIlanOzetleriGetir()
                    .stream()
                    .anyMatch(o ->
                        o.getIlan().getIlanId()
                        == testIlanId
                    );

            boolean gecmisteVar =
                servis.kullaniciIlanOzetleriGetir(
                    kullaniciId
                ).stream().anyMatch(o ->
                    o.getIlan().getIlanId()
                    == testIlanId
                );

            System.out.println(
                "Kaldirildiktan sonra ana sayfada: "
                + halaAktif
            );

            System.out.println(
                "Ilanlarim gecmisinde: " + gecmisteVar
            );

        } finally {

            try {

                if (ilanId > 0) {
                    servis.ilaniKaldir(
                        ilanId, kullaniciId
                    );
                }

            } finally {

                Files.deleteIfExists(fotograf);
            }
        }
    }
}