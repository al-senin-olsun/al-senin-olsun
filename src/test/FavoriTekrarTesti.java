package test;

import servis.FavoriServisi;
import servis.IlanServisi;
import model.UrunDurumu;

import java.io.File;
import java.math.BigDecimal;
import java.util.List;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class FavoriTekrarTesti {

    private static int basariliTest = 0;

    public static void main(String[] args) throws Exception {

        if (args.length != 2) {
            System.out.println(
                "Kullanim: kullaniciId kategoriId"
            );
            return;
        }

        int kullaniciId = Integer.parseInt(args[0]);
        int kategoriId = Integer.parseInt(args[1]);

        FavoriServisi servis = new FavoriServisi();
        IlanServisi ilanServisi = new IlanServisi();

        File fotograf = File.createTempFile(
            "favori-tekrar-", ".png"
        );

        int ilanId = 0;

        try {

            BufferedImage resim = new BufferedImage(
                100, 100, BufferedImage.TYPE_INT_RGB
            );

            ImageIO.write(resim, "png", fotograf);

            ilanId = ilanServisi.ilanOlustur(
                kullaniciId,
                kategoriId,
                "Favori Tekrar Testi",
                "Otomatik test ilanidir.",
                new BigDecimal("100.00"),
                UrunDurumu.IYI,
                List.of(fotograf)
            );

            kontrol(
                !servis.favorideMi(kullaniciId, ilanId),
                "Baslangicta favoride degil"
            );

            kontrol(
                servis.favoriDurumunuDegistir(
                    kullaniciId, ilanId, false
                ),
                "Olmayan favoriyi kaldirma"
            );

            kontrol(
                servis.favoriDurumunuDegistir(
                    kullaniciId, ilanId, true
                ),
                "Ilk favori ekleme"
            );

            kontrol(
                servis.favoriDurumunuDegistir(
                    kullaniciId, ilanId, true
                ),
                "Tekrar favori ekleme istegi"
            );

            kontrol(
                !servis.favoriEkle(kullaniciId, ilanId),
                "Mukerrer kaydin engellenmesi"
            );

            kontrol(
                servis.favoriIlanIdleriGetir(kullaniciId)
                    .contains(ilanId),
                "Favorinin listede bulunmasi"
            );

            kontrol(
                new FavoriServisi()
                    .favorideMi(kullaniciId, ilanId),
                "Favorinin veritabaninda korunmasi"
            );

            kontrol(
                servis.favoriDurumunuDegistir(
                    kullaniciId, ilanId, false
                ),
                "Favoriden kaldirma"
            );

            kontrol(
                servis.favoriDurumunuDegistir(
                    kullaniciId, ilanId, false
                ),
                "Tekrar kaldirma istegi"
            );

            kontrol(
                !servis.favorideMi(kullaniciId, ilanId),
                "Favorinin tamamen kaldirilmasi"
            );

            System.out.println("-------------------------");

            System.out.println(
                "BASARILI TEST: " + basariliTest + "/10"
            );

        } finally {

            try {

                if (ilanId > 0) {

                    servis.favoriKaldir(
                        kullaniciId, ilanId
                    );

                    ilanServisi.ilaniKaldir(
                        ilanId, kullaniciId
                    );
                }

            } finally {
                fotograf.delete();
            }
        }
    }

    private static void kontrol(
            boolean sonuc,
            String testAdi
    ) {

        if (!sonuc) {
            throw new AssertionError(
                "BASARISIZ: " + testAdi
            );
        }

        basariliTest++;

        System.out.println("[OK] " + testAdi);
    }
}