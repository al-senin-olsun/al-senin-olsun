package servis;

import java.sql.SQLException;
import java.util.Optional;

import dao.KullaniciDAO;
import model.Kullanici;
import yardimci.Dogrulama;
import yardimci.SifreGuvenligi;

public class KullaniciServisi {

    private final KullaniciDAO kullaniciDAO =
        new KullaniciDAO();

    // Kullanici kayit islemi
    public boolean kayitOl(
            String ogrenciNo,
            String ad,
            String soyad,
            int bolumId,
            char[] sifre,
            char[] sifreTekrar) throws SQLException {

        // Ogrenci numarasi kontrolu
        if (!Dogrulama.ogrenciNoGecerliMi(ogrenciNo)) {
            throw new IllegalArgumentException(
                "Öğrenci numarası 9 haneli olmalıdır."
            );
        }

        // Ad ve soyad kontrolu
        if (!Dogrulama.isimGecerliMi(ad)
                || !Dogrulama.isimGecerliMi(soyad)) {

            throw new IllegalArgumentException(
                "Ad ve soyad bilgilerini doğru giriniz."
            );
        }

        // Bolum kontrolu
        if (bolumId <= 0) {
            throw new IllegalArgumentException(
                "Lütfen bölümünüzü seçiniz."
            );
        }

        // Sifre kontrolu
        if (!Dogrulama.sifreGecerliMi(sifre)) {
            throw new IllegalArgumentException(
                "Şifre en az 8 karakter olmalı, "
                + "harf ve rakam içermelidir."
            );
        }

        // Sifre tekrar kontrolu
        if (!Dogrulama.sifrelerEslesiyorMu(
                sifre, sifreTekrar)) {

            throw new IllegalArgumentException(
                "Girilen şifreler eşleşmiyor."
            );
        }

        // Sifreyi guvenli sekilde hashle
        String sifreHash =
            SifreGuvenligi.sifreHashle(sifre);

        // Kullaniciyi veritabanina ekle
        try {

            return kullaniciDAO.kullaniciEkle(
                ogrenciNo,
                ad.trim(),
                soyad.trim(),
                bolumId,
                sifreHash
            );

        } catch (SQLException e) {

            // Tekrar eden ogrenci numarasi
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(
                    "Bu öğrenci numarası zaten kayıtlı."
                );
            }

            // Veritabaninda bulunmayan bolum
            if (e.getErrorCode() == 1452) {
                throw new IllegalArgumentException(
                    "Geçersiz bölüm seçimi."
                );
            }

            throw e;
        }
    }

    // Kullanici giris islemi
    public Optional<Kullanici> girisYap(
            String ogrenciNo,
            char[] sifre) throws SQLException {

        if (!Dogrulama.ogrenciNoGecerliMi(ogrenciNo)
                || sifre == null
                || sifre.length == 0) {

            return Optional.empty();
        }

        Optional<KullaniciDAO.GirisKaydi> kayit =
            kullaniciDAO.girisBilgileriniGetir(ogrenciNo);

        if (kayit.isEmpty()) {
            return Optional.empty();
        }

        KullaniciDAO.GirisKaydi girisKaydi =
            kayit.get();

        boolean sifreDogru =
            SifreGuvenligi.sifreDogrula(
                sifre,
                girisKaydi.sifreHash()
            );

        if (!sifreDogru) {
            return Optional.empty();
        }

        return Optional.of(girisKaydi.kullanici());
    }
}