package yardimci;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class SifreGuvenligi {

    private static final int ITERASYON = 600_000;
    private static final int SALT_UZUNLUGU = 16;
    private static final int HASH_UZUNLUGU = 256;

    private static final String ALGORITMA =
        "PBKDF2WithHmacSHA256";

    private static final SecureRandom RASTGELE =
        new SecureRandom();

    private SifreGuvenligi() {
    }

    // Yeni sifre ozeti olusturur
    public static String sifreHashle(char[] sifre) {

        byte[] salt = new byte[SALT_UZUNLUGU];

        RASTGELE.nextBytes(salt);

        byte[] hash = hashUret(sifre, salt);

        return ITERASYON + ":"
            + Base64.getEncoder().encodeToString(salt)
            + ":"
            + Base64.getEncoder().encodeToString(hash);
    }

    // Girilen sifreyi kayitli ozetle karsilastirir
    public static boolean sifreDogrula(
            char[] sifre, String kayitliHash) {

        if (sifre == null || kayitliHash == null) {
            return false;
        }

        String[] parcalar = kayitliHash.split(":");

        if (parcalar.length != 3) {
            return false;
        }

        try {

            int iterasyon = Integer.parseInt(parcalar[0]);

            if (iterasyon != ITERASYON) {
                return false;
            }

            byte[] salt = Base64.getDecoder()
                .decode(parcalar[1]);

            byte[] eskiHash = Base64.getDecoder()
                .decode(parcalar[2]);

            if (salt.length != SALT_UZUNLUGU
                    || eskiHash.length != HASH_UZUNLUGU / 8) {
                return false;
            }

            byte[] yeniHash = hashUret(sifre, salt);

            return MessageDigest.isEqual(
                eskiHash, yeniHash
            );

        } catch (IllegalArgumentException e) {

            return false;
        }
    }

    // PBKDF2 algoritmasi ile hash uretir
    private static byte[] hashUret(
            char[] sifre, byte[] salt) {

        PBEKeySpec ayarlar = new PBEKeySpec(
            sifre,
            salt,
            ITERASYON,
            HASH_UZUNLUGU
        );

        try {

            SecretKeyFactory fabrika =
                SecretKeyFactory.getInstance(ALGORITMA);

            return fabrika.generateSecret(ayarlar)
                .getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                "Sifre hashleme islemi basarisiz.", e
            );

        } finally {

            ayarlar.clearPassword();
        }
    }
}