package test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import model.Kategori;
import model.Ilan;
import model.IlanFotografi;
import model.UrunDurumu;
import model.IlanDurumu;

public class IlanModelTesti {

    public static void main(String[] args) {

        Kategori kategori =
            new Kategori(2, "Elektronik");

        Ilan ilan = new Ilan(
            1,
            1,
            kategori.getKategoriId(),
            "Bilimsel hesap makinesi",
            "Temiz kullanılmış, çalışır durumda.",
            new BigDecimal("400.00"),
            UrunDurumu.AZ_KULLANILMIS,
            IlanDurumu.AKTIF,
            LocalDateTime.now(),
            LocalDateTime.now()
        );

        IlanFotografi fotograf = new IlanFotografi(
            1,
            ilan.getIlanId(),
            "uploads/ilanlar/ornek.jpg",
            1
        );

        System.out.println("=== ILAN MODEL TESTI ===");

        System.out.println("Baslik: " + ilan.getBaslik());
        System.out.println("Kategori: " + kategori);
        System.out.println("Fiyat: " + ilan.getFiyat() + " TL");

        System.out.println(
            "Urun durumu: " + ilan.getUrunDurumu()
        );

        System.out.println(
            "SQL durum degeri: " + ilan.getUrunDurumu().name()
        );

        System.out.println(
            "Ilan durumu: " + ilan.getIlanDurumu()
        );

        System.out.println("Aktif mi: " + ilan.aktifMi());

        System.out.println(
            "Kullanici 1 ilanin sahibi mi: "
            + ilan.sahibiMi(1)
        );

        System.out.println(
            "Kullanici 2 ilanin sahibi mi: "
            + ilan.sahibiMi(2)
        );

        System.out.println(
            "Kapak fotografi mi: "
            + fotograf.kapakFotografiMi()
        );
    }
}