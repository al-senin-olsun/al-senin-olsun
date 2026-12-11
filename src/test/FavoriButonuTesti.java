package test;

import arayuz.bilesen.FavoriButonu;
import arayuz.bilesen.IlanKarti;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class FavoriButonuTesti {

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            JFrame pencere = new JFrame(
                    "Favori Butonu Testi"
            );

            pencere.setSize(400, 570);
            pencere.setLocationRelativeTo(null);

            pencere.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE
            );

            JPanel anaPanel = new JPanel(
                    new BorderLayout(10, 10)
            );

            anaPanel.setBackground(
                    new Color(0xFAF3E8)
            );

            anaPanel.setBorder(
                    BorderFactory.createEmptyBorder(
                            20, 20, 20, 20
                    )
            );

            JLabel durumEtiketi = new JLabel(
                    "Favorilere eklenmemiş"
            );

            FavoriButonu favoriButonu =
                    new FavoriButonu(false, yeniDurum -> {

                if (yeniDurum) {

                    durumEtiketi.setText(
                            "Favorilere eklendi"
                    );

                    System.out.println(
                            "Favorilere eklendi."
                    );

                } else {

                    durumEtiketi.setText(
                            "Favorilerden kaldırıldı"
                    );

                    System.out.println(
                            "Favorilerden kaldırıldı."
                    );
                }

                return true;
            });

            IlanKarti kart = new IlanKarti(
                    "Bilimsel Hesap Makinesi",
                    new BigDecimal("350.00"),
                    "Elektronik",
                    "İyi",
                    "H. Ç.",
                    "Bilgisayar Mühendisliği",
                    "",
                    () -> JOptionPane.showMessageDialog(
                            pencere,
                            "İlan detay ekranı"
                    )
            );

            JPanel ustPanel = new JPanel(
                    new FlowLayout(FlowLayout.RIGHT)
            );

            ustPanel.setOpaque(false);
            ustPanel.add(favoriButonu);

            anaPanel.add(ustPanel, BorderLayout.NORTH);
            anaPanel.add(kart, BorderLayout.CENTER);
            anaPanel.add(durumEtiketi, BorderLayout.SOUTH);

            pencere.setContentPane(anaPanel);
            pencere.setVisible(true);
        });
    }
}
