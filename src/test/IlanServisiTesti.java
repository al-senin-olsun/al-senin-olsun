package test;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

import servis.IlanServisi;
import model.Kategori;
import model.Ilan;
import model.IlanFotografi;
import model.UrunDurumu;

public class IlanServisiTesti {

    public static void main(String[] args)
            throws Exception {

        if (args.length != 1) {

            System.out.println(
                "Test kullanicisinin ID degerini giriniz."
            );

            return;
        }

        int saticiId = Integer.parseInt(args[0]);

        IlanServisi servis = new IlanServisi();

        List<Kategori> kategoriler =
            servis.kategorileriGetir();

        if (kategoriler.isEmpty()) {
            System.out.println("Kategori bulunamadi.");
            return;
        }

        Kategori kategori = kategoriler.get(0);

        JFileChooser secici = new JFileChooser();

        secici.setMultiSelectionEnabled(true);
        secici.setAcceptAllFileFilterUsed(false);

        secici.setFileFilter(
            new FileNameExtensionFilter(
                "Fotograflar", "jpg", "jpeg", "png"
            )
        );

        if (secici.showOpenDialog(null)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        List<File> fotograflar =
            List.of(secici.getSelectedFiles());

        int ilanId = servis.ilanOlustur(
            saticiId,
            kategori.getKategoriId(),
            "Test urunu",
            "Bu ilan sistem testi icin olusturuldu.",
            new BigDecimal("150.00"),
            UrunDurumu.AZ_KULLANILMIS,
            fotograflar
        );

        System.out.println("=== ILAN KAYIT TESTI ===");

        System.out.println("Ilan ID: " + ilanId);

        System.out.println("Ilan basariyla kaydedildi.");

        List<IlanFotografi> kayitliFotograflar =
            servis.fotograflariGetir(ilanId);

        System.out.println(
            "Fotograf sayisi: "
            + kayitliFotograflar.size()
        );

        for (IlanFotografi fotograf : kayitliFotograflar) {

            System.out.println(
                fotograf.getDosyaYolu()
            );

            System.out.println(
                "Dosya mevcut mu: "
                + Files.isRegularFile(
                    Path.of(fotograf.getDosyaYolu())
                )
            );
        }

        System.out.println("\n=== AKTIF ILANLAR ===");

        for (Ilan ilan : servis.aktifIlanlariGetir()) {

            System.out.println(
                ilan.getBaslik()
                + " - "
                + ilan.getFiyat()
                + " TL"
            );
        }
    }
}