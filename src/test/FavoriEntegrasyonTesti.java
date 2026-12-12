
package test;

import servis.FavoriServisi;
import servis.IlanServisi;
import model.UrunDurumu;

import java.io.File;
import java.math.BigDecimal;
import java.util.List;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class FavoriEntegrasyonTesti {

    private static int basariliTest = 0;

    public static void main(String[] args) throws Exception {

        if (args.length != 3) {
            System.out.println(
                "Kullanim: kullanici1 kullanici2 kategoriId"
            );
            return;
        }

        int kullanici1 = Integer.parseInt(args[0]);
        int kullanici2 = Integer.parseInt(args[1]);
        int kategoriId = Integer.parseInt(args[2]);

        if (kullanici1 == kullanici2) {
            throw new IllegalArgumentException(
                "Iki farkli kullanici secilmelidir."
            );
        }

        FavoriServisi favoriServisi = new FavoriServisi();
        IlanServisi ilanServisi = new IlanServisi();

        File fotograf = File.createTempFile(
            "favori-test-", ".png"
        );

        int ilanId = 0;

        try {

            BufferedImage resim = new BufferedImage(
                100, 100, BufferedImage.TYPE_INT_RGB
            );

            ImageIO.write(resim, "png", fotograf);

            ilanId = ilanServisi.ilanOlustur(
                kullanici1,
                kategoriId,
                "Favoriler Entegrasyon Testi",
                "Otomatik test icin olusturulmustur.",
                new BigDecimal("150.00"),
                UrunDurumu.IYI,
                List.of(fotograf)
            );

            System.out.println("Test ilani ID: " + ilanId);
            System.out.println("-------------------------");

            kontrol(
                !favoriServisi.favorideMi(kullanici1, ilanId),
                "Baslangicta favoride degil"
            );

            kontrol(
                favoriServisi.favoriEkle(kullanici1, ilanId),
                "Favorilere ekleme"
            );

            kontrol(
                favoriServisi.favorideMi(kullanici1, ilanId),
                "Favori durumu kontrolu"
            );

            kontrol(
                !favoriServisi.favoriEkle(kullanici1, ilanId),
                "Tekrarli favori kaydinin engellenmesi"
            );

            kontrol(
                favoriServisi.favoriIlanIdleriGetir(kullanici1)
                    .contains(ilanId),
                "Favorileri listeleme"
            );

            kontrol(
                !favoriServisi.favorideMi(kullanici2, ilanId),
                "Kullanicilarin favorilerinin ayri tutulmasi"
            );

            kontrol(
                favoriServisi.favoriEkle(kullanici2, ilanId),
                "Ikinci kullanicinin favori eklemesi"
            );

            kontrol(
                favoriServisi.favoriKaldir(kullanici1, ilanId),
                "Favorilerden kaldirma"
            );

            kontrol(
                favoriServisi.favorideMi(kullanici2, ilanId),
                "Diger kullanicinin favorisinn korunmasi"
            );

            kontrol(
                favoriServisi.favoriDurumunuDegistir(
                    kullanici1, ilanId, true
                ),
                "Kalp butonu ile favoriye ekleme"
            );

            kontrol(
                new FavoriServisi()
                    .favorideMi(kullanici1, ilanId),
                "Favorinin veritabaninda kalici olmasi"
            );

            kontrol(
                favoriServisi.favoriDurumunuDegistir(
                    kullanici1, ilanId, false
                ),
                "Kalp butonu ile favoriden kaldirma"
            );

            kontrol(
                !favoriServisi.favorideMi(kullanici1, ilanId),
                "Favorinin kaldirildiginin dogrulanmasi"
            );

            kontrol(
                ilanServisi.ilaniKaldir(ilanId, kullanici1),
                "Test ilaninin yayindan kaldirilmasi"
            );

            kontrol(
                !favoriServisi.favoriIlanIdleriGetir(kullanici2)
                    .contains(ilanId),
                "Kaldirilan ilanin favorilerde gizlenmesi"
            );

            kontrol(
                !favoriServisi.favoriEkle(kullanici1, ilanId),
                "Pasif ilanin favoriye eklenememesi"
            );

            kontrol(
                !favoriServisi.favoriDurumunuDegistir(
                    kullanici2, ilanId, true
                ),
                "Pasif ilan icin kalp isleminin reddedilmesi"
            );

            System.out.println("-------------------------");
            System.out.println(
                "BASARILI TEST: " + basariliTest + "/17"
            );

        } finally {

            try {

                if (ilanId > 0) {

                    favoriServisi.favoriKaldir(
                        kullanici1, ilanId
                    );

                    favoriServisi.favoriKaldir(
                        kullanici2, ilanId
                    );

                    ilanServisi.ilaniKaldir(
                        ilanId, kullanici1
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

        System.out.println(
            "[OK] " + testAdi
        );
    }
}
