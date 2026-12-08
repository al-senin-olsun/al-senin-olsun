package model;

import java.time.LocalDateTime;
import java.util.Locale;

public class Kullanici {

    private final int kullaniciId;
    private final String ogrenciNo;
    private final String ad;
    private final String soyad;
    private final int bolumId;
    private final LocalDateTime kayitTarihi;

    public Kullanici(int kullaniciId,
                     String ogrenciNo,
                     String ad,
                     String soyad,
                     int bolumId,
                     LocalDateTime kayitTarihi) {

        this.kullaniciId = kullaniciId;
        this.ogrenciNo = ogrenciNo;
        this.ad = ad;
        this.soyad = soyad;
        this.bolumId = bolumId;
        this.kayitTarihi = kayitTarihi;
    }

    public int getKullaniciId() {
        return kullaniciId;
    }

    public String getOgrenciNo() {
        return ogrenciNo;
    }

    public String getAd() {
        return ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public int getBolumId() {
        return bolumId;
    }

    public LocalDateTime getKayitTarihi() {
        return kayitTarihi;
    }

    public String getTamAd() {
        return ad + " " + soyad;
    }

    public String getGorunenAd() {

        if (soyad == null || soyad.isBlank()) {
            return ad;
        }

        return ad + " " +
            soyad.substring(0, 1)
                .toUpperCase(Locale.forLanguageTag("tr-TR"))
            + ".";
    }
}