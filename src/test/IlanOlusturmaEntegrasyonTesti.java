package test;

import java.time.LocalDateTime;

import javax.swing.SwingUtilities;

import model.Kullanici;
import arayuz.IlanOlusturmaEkrani;
import arayuz.tema.ArayuzTemasi;

public class IlanOlusturmaEntegrasyonTesti {

    public static void main(String[] args) {

        if (args.length != 1) {

            System.out.println(
                "Test kullanicisinin ID degerini giriniz."
            );

            return;
        }

        int kullaniciId = Integer.parseInt(args[0]);

        SwingUtilities.invokeLater(() -> {

            ArayuzTemasi.uygula();

            Kullanici kullanici = new Kullanici(
                kullaniciId,
                "000000001",
                "Test",
                "Ogrenci",
                1,
                LocalDateTime.now()
            );

            IlanOlusturmaEkrani ekran =
                new IlanOlusturmaEkrani(
                    null,
                    kullanici
                );

            ekran.setVisible(true);
        });
    }
}