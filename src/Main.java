import javax.swing.SwingUtilities;

import arayuz.GirisEkrani;
import arayuz.tema.ArayuzTemasi;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ArayuzTemasi.uygula();

            GirisEkrani girisEkrani =
                new GirisEkrani();

            girisEkrani.setVisible(true);
        });
    }
}