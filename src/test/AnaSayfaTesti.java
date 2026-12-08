package test;

import java.time.LocalDateTime;
import javax.swing.SwingUtilities;

import arayuz.AnaSayfa;
import arayuz.tema.ArayuzTemasi;
import model.Kullanici;

public class AnaSayfaTesti {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ArayuzTemasi.uygula();

            Kullanici testKullanici = new Kullanici(
                1,
                "000000001",
                "İrem",
                "Test",
                1,
                LocalDateTime.now()
            );

            AnaSayfa anaSayfa =
                new AnaSayfa(testKullanici);

            anaSayfa.setVisible(true);
        });
    }
}
