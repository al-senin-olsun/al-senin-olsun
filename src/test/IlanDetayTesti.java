package test;

import java.awt.*;
import java.math.BigDecimal;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import arayuz.IlanDetayEkrani;
import arayuz.bilesen.IlanKarti;
import arayuz.tema.ArayuzTemasi;
import arayuz.tema.RenkPaleti;

public class IlanDetayTesti {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ArayuzTemasi.uygula();

            JFileChooser secici =
                new JFileChooser();

            secici.setMultiSelectionEnabled(true);

            secici.setAcceptAllFileFilterUsed(false);

            secici.setFileFilter(
                new FileNameExtensionFilter(
                    "Fotograflar", "jpg", "jpeg", "png"
                )
            );

            List<String> fotograflar =
                new ArrayList<>();

            if (secici.showOpenDialog(null)
                    == JFileChooser.APPROVE_OPTION) {

                File[] secilenler =
                    secici.getSelectedFiles();

                if (secilenler.length > 3) {

                    JOptionPane.showMessageDialog(
                        null,
                        "En fazla 3 fotoğraf seçebilirsin."
                    );

                    return;
                }

                for (File dosya : secilenler) {

                    fotograflar.add(
                        dosya.getAbsolutePath()
                    );
                }
            }

            String kapakFotografi =
                fotograflar.isEmpty()
                ? null
                : fotograflar.get(0);

            JFrame pencere = new JFrame(
                "Al Senin Olsun | Detay Testi"
            );

            pencere.setSize(500, 550);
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

            IlanKarti kart = new IlanKarti(
                "Bilimsel hesap makinesi",
                new BigDecimal("400.00"),
                "Elektronik",
                "Az kullanılmış",
                "A. K.",
                "Bilgisayar Mühendisliği",
                kapakFotografi,

                () -> {

                    IlanDetayEkrani detay =
                        new IlanDetayEkrani(
                            pencere,
                            "Bilimsel hesap makinesi",
                            new BigDecimal("400.00"),
                            "Elektronik",
                            "Az kullanılmış",
                            "Temiz kullanıldı. Kutusu mevcut. "
                            + "Hiçbir sorunu bulunmamaktadır.",
                            "A. K.",
                            "Bilgisayar Mühendisliği",
                            fotograflar
                        );

                    detay.setVisible(true);
                }
            );

            panel.add(kart);

            pencere.setContentPane(panel);
            pencere.setVisible(true);
        });
    }
}
