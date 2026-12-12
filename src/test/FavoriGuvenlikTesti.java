package test;

import servis.FavoriServisi;

public class FavoriGuvenlikTesti {

    private static int basariliTest = 0;

    public static void main(String[] args) {

        FavoriServisi servis = new FavoriServisi();

        kontrol("Gecersiz kullanici ile favori ekleme",
            () -> servis.favoriEkle(0, 1));

        kontrol("Gecersiz ilan ile favori ekleme",
            () -> servis.favoriEkle(1, 0));

        kontrol("Gecersiz kullanici ile favori kaldirma",
            () -> servis.favoriKaldir(-1, 1));

        kontrol("Gecersiz ilan ile favori kaldirma",
            () -> servis.favoriKaldir(1, -1));

        kontrol("Gecersiz kullanici ile favori sorgulama",
            () -> servis.favorideMi(0, 1));

        kontrol("Gecersiz ilan ile favori sorgulama",
            () -> servis.favorideMi(1, 0));

        kontrol("Gecersiz kullanicinin favorilerini listeleme",
            () -> servis.favoriIlanIdleriGetir(0));

        kontrol("Gecersiz kullanici ile kalp islemi",
            () -> servis.favoriDurumunuDegistir(0, 1, true));

        kontrol("Gecersiz ilan ile kalp islemi",
            () -> servis.favoriDurumunuDegistir(1, -1, false));

        System.out.println("-------------------------");
        System.out.println("BASARILI TEST: " + basariliTest + "/9");
    }

    @FunctionalInterface
    interface TestIslemi {

        void calistir() throws Exception;
    }

    private static void kontrol(
            String testAdi,
            TestIslemi islem
    ) {

        try {

            islem.calistir();

            throw new AssertionError(
                "BASARISIZ: " + testAdi
            );

        } catch (IllegalArgumentException e) {

            basariliTest++;
            System.out.println("[OK] " + testAdi);

        } catch (Exception e) {

            throw new AssertionError(
                "BEKLENMEYEN HATA: " + testAdi, e
            );
        }
    }
}