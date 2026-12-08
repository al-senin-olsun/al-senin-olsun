package test;

import java.time.LocalDateTime;
import javax.swing.SwingUtilities;

import arayuz.IlanOlusturmaEkrani;
import arayuz.tema.ArayuzTemasi;
import model.Kullanici;

public class IlanOlusturmaTesti {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ArayuzTemasi.uygula();

            Kullanici testKullanici = new Kullanici(
                1,
                "000000001",
                "Test",
                "Ogrenci",
                1,
                LocalDateTime.now()
            );

            IlanOlusturmaEkrani ekran =
                new IlanOlusturmaEkrani(
                    null, testKullanici
                );

            ekran.setVisible(true);
        });
    }
}