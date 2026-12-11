package test;

import java.awt.*;
import java.math.BigDecimal;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import arayuz.bilesen.IlanKarti;
import arayuz.tema.ArayuzTemasi;
import arayuz.tema.RenkPaleti;

public class IlanKartiTesti {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ArayuzTemasi.uygula();

            JFileChooser secici = new JFileChooser();

            secici.setAcceptAllFileFilterUsed(false);

            secici.setFileFilter(
                new FileNameExtensionFilter(
                    "Fotograflar", "jpg", "jpeg", "png"
                )
            );

            String fotografYolu = null;

            if (secici.showOpenDialog(null)
                    == JFileChooser.APPROVE_OPTION) {

                fotografYolu = secici
                    .getSelectedFile()
                    .getAbsolutePath();
            }

            JFrame pencere = new JFrame(
                "Al Senin Olsun | İlan Kartı Testi"
            );

            pencere.setSize(700, 550);
            pencere.setLocationRelativeTo(null);

            pencere.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            JPanel panel = new JPanel(
                new FlowLayout(
                    FlowLayout.CENTER, 20, 25
                )
            );

            panel.setBackground(RenkPaleti.KREM);

            IlanKarti kart1 = new IlanKarti(
                "Bilimsel hesap makinesi",
                new BigDecimal("400.00"),
                "Elektronik",
                "Az kullanılmış",
                "H. Ç.",
                "Bilgisayar Mühendisliği",
                fotografYolu,
                () -> JOptionPane.showMessageDialog(
                    pencere,
                    "Hesap makinesi ilanı seçildi."
                )
            );

            IlanKarti kart2 = new IlanKarti(
                "Kampüs sırt çantası",
                new BigDecimal("250.00"),
                "Giyim ve aksesuar",
                "İyi",
                "İ. P.",
                "Bilgisayar Mühendisliği",
                null,
                () -> JOptionPane.showMessageDialog(
                    pencere,
                    "Sırt çantası ilanı seçildi."
                )
            );

            panel.add(kart1);
            panel.add(kart2);

            pencere.setContentPane(panel);

            pencere.setVisible(true);
        });
    }
}
