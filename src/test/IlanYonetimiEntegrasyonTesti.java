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
import model.IlanFotografi;

public class IlanYonetimiEntegrasyonTesti {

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
            "yonetim_test_", ".png"
        );

        int ilanId = 0;

        try {

            // Otomatik test fotografi
            BufferedImage resim = new BufferedImage(
                100, 100, BufferedImage.TYPE_INT_RGB
            );

            ImageIO.write(
                resim, "png", fotograf.toFile()
            );

            // 1. Yeni ilan olustur
            ilanId = servis.ilanOlustur(
                kullaniciId,
                kategori.getKategoriId(),
                "Yonetim test ilani",
                "Ilk aciklama",
                new BigDecimal("400.00"),
                UrunDurumu.IYI,
                List.of(fotograf.toFile())
            );

            final int testId = ilanId;

            kontrol(
                ilanId > 0,
                "Ilan olusturma"
            );

            List<String> eskiFotograflar =
                servis.fotograflariGetir(ilanId)
                    .stream()
                    .map(IlanFotografi::getDosyaYolu)
                    .toList();

            // 2. Ilani duzenle
            boolean guncellendi =
                servis.ilanGuncelle(
                    ilanId,
                    kullaniciId,
                    kategori.getKategoriId(),
                    "Guncellenmis yonetim testi",
                    "Yeni aciklama",
                    new BigDecimal("350.00"),
                    UrunDurumu.IYI
                );

            kontrol(
                guncellendi,
                "Ilan duzenleme"
            );

            // 3. Ana sayfaya gelen veriyi kontrol et
            IlanOzet ozet =
                servis.aktifIlanOzetleriGetir()
                    .stream()
                    .filter(o ->
                        o.getIlan().getIlanId() == testId
                    )
                    .findFirst()
                    .orElseThrow();

            kontrol(
                ozet.getIlan().getFiyat().compareTo(
                    new BigDecimal("350.00")
                ) == 0,
                "Ana sayfada guncel fiyat"
            );

            kontrol(
                ozet.getIlan().getBaslik().equals(
                    "Guncellenmis yonetim testi"
                ),
                "Ana sayfada guncel baslik"
            );

            // 4. Fotograflar korundu mu?
            List<String> yeniFotograflar =
                servis.fotograflariGetir(ilanId)
                    .stream()
                    .map(IlanFotografi::getDosyaYolu)
                    .toList();

            kontrol(
                eskiFotograflar.equals(yeniFotograflar)
                && !yeniFotograflar.isEmpty()
                && yeniFotograflar.stream().allMatch(
                    yol -> Files.isRegularFile(Path.of(yol))
                ),
                "Fotograflarin korunmasi"
            );

            // 5. Farkli kullanici ID'siyle dene
            int baskaKullanici =
                kullaniciId == 1 ? 2 : 1;

            boolean yetkisizGuncelleme =
                servis.ilanGuncelle(
                    ilanId,
                    baskaKullanici,
                    kategori.getKategoriId(),
                    "Yetkisiz degisiklik",
                    "Test",
                    new BigDecimal("100.00"),
                    UrunDurumu.IYI
                );

            kontrol(
                !yetkisizGuncelleme,
                "Yetkisiz duzenlemenin engellenmesi"
            );

            kontrol(
                !servis.ilaniKaldir(
                    ilanId, baskaKullanici
                ),
                "Yetkisiz kaldirmanin engellenmesi"
            );

            // 6. Ilani sahibi yayindan kaldirsin
            kontrol(
                servis.ilaniKaldir(ilanId, kullaniciId),
                "Ilani yayindan kaldirma"
            );

            // 7. Ana sayfada gorunmemeli
            boolean anaSayfadaVar =
                servis.aktifIlanOzetleriGetir()
                    .stream()
                    .anyMatch(o ->
                        o.getIlan().getIlanId() == testId
                    );

            kontrol(
                !anaSayfadaVar,
                "Ana sayfadan gizlenmesi"
            );

            // 8. Ilanlarim gecmisinde kalmali
            boolean gecmisteVar =
                servis.kullaniciIlanOzetleriGetir(
                    kullaniciId
                )
                .stream()
                .anyMatch(o ->
                    o.getIlan().getIlanId() == testId
                    && o.getIlan().getIlanDurumu()
                        .name().equals("KALDIRILDI")
                );

            kontrol(
                gecmisteVar,
                "Ilanlarim gecmisinde korunmasi"
            );

            // 9. Kaldirilmis ilan duzenlenememeli
            boolean tekrarDuzenlendi =
                servis.ilanGuncelle(
                    ilanId,
                    kullaniciId,
                    kategori.getKategoriId(),
                    "Tekrar duzenleme",
                    "Test",
                    new BigDecimal("200.00"),
                    UrunDurumu.IYI
                );

            kontrol(
                !tekrarDuzenlendi,
                "Kaldirilmis ilanin korunmasi"
            );

            System.out.println(
                "\nBUTUN ENTEGRASYON TESTLERI BASARILI!"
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

    private static void kontrol(
            boolean sonuc, String testAdi) {

        if (!sonuc) {

            throw new IllegalStateException(
                "BASARISIZ: " + testAdi
            );
        }

        System.out.println(
            "BASARILI: " + testAdi
        );
    }
}