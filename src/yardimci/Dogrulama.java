package yardimci;

import java.util.Arrays;

public final class Dogrulama {

    private Dogrulama() {
    }

    // Ogrenci numarasi kontrolu
    public static boolean ogrenciNoGecerliMi(String ogrenciNo) {

        return ogrenciNo != null
            && ogrenciNo.matches("[0-9]{9}");
    }

    // Ad ve soyad kontrolu
    public static boolean isimGecerliMi(String isim) {

        return isim != null
            && !isim.isBlank()
            && isim.trim().length() <= 50;
    }

    // Sifre kurallarinin kontrolu
    public static boolean sifreGecerliMi(char[] sifre) {

        if (sifre == null || sifre.length < 8) {
            return false;
        }

        boolean harfVar = false;
        boolean rakamVar = false;

        for (char karakter : sifre) {

            if (Character.isLetter(karakter)) {
                harfVar = true;
            }

            if (Character.isDigit(karakter)) {
                rakamVar = true;
            }
        }

        return harfVar && rakamVar;
    }

    // Iki sifrenin ayni olup olmadiginin kontrolu
    public static boolean sifrelerEslesiyorMu(
            char[] sifre, char[] sifreTekrar) {

        return sifre != null
            && sifreTekrar != null
            && Arrays.equals(sifre, sifreTekrar);
    }
}
