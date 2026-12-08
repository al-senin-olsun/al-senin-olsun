package test;

import java.util.Arrays;

import yardimci.Dogrulama;
import yardimci.SifreGuvenligi;

public class KullaniciGuvenlikTesti {

    public static void main(String[] args) {

        System.out.println("=== DOGRULAMA TESTLERI ===");

        System.out.println(
            "Gecerli ogrenci no: " +
            Dogrulama.ogrenciNoGecerliMi("000000001")
        );

        System.out.println(
            "Gecersiz ogrenci no: " +
            Dogrulama.ogrenciNoGecerliMi("12345")
        );

        char[] sifre = "Deneme123".toCharArray();
        char[] yanlisSifre = "Yanlis123".toCharArray();

        try {

            System.out.println(
                "Sifre kurallara uygun mu: " +
                Dogrulama.sifreGecerliMi(sifre)
            );

            System.out.println(
                "\n=== SIFRE GUVENLIGI TESTLERI ==="
            );

            String hash1 =
                SifreGuvenligi.sifreHashle(sifre);

            String hash2 =
                SifreGuvenligi.sifreHashle(sifre);

            System.out.println("Hash 1: " + hash1);
            System.out.println("Hash 2: " + hash2);

            System.out.println(
                "\nHashler farkli mi: " +
                !hash1.equals(hash2)
            );

            System.out.println(
                "Dogru sifre sonucu: " +
                SifreGuvenligi.sifreDogrula(sifre, hash1)
            );

            System.out.println(
                "Yanlis sifre sonucu: " +
                SifreGuvenligi.sifreDogrula(
                    yanlisSifre, hash1
                )
            );

        } finally {

            Arrays.fill(sifre, '\0');
            Arrays.fill(yanlisSifre, '\0');
        }
    }
}