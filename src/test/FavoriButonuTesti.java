package test;

import arayuz.bilesen.FavoriButonu;
import arayuz.bilesen.IlanKarti;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class FavoriButonuTesti {

    public static void main(String[] args) {

        System.out.println("Test baslatildi.");

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            JFrame pencere = new JFrame("Favori Butonu Testi");

            pencere.setSize(420, 580);
            pencere.setLocationRelativeTo(null);
            pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JPanel panel = new JPanel(new BorderLayout(10, 10));

            panel.setBackground(new Color(0xFAF3E8));
            panel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            );

            JLabel durum = new JLabel("Favorilere eklenmemis");

            FavoriButonu buton = new FavoriButonu(false, yeniDurum -> {

                durum.setText(
                    yeniDurum
                        ? "Favorilere eklendi"
                        : "Favorilerden kaldirildi"
                );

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
                    pencere, "İlan detay testi"
                )
            );

            kart.favoriButonuEkle(buton);

            panel.add(kart, BorderLayout.CENTER);
            panel.add(durum, BorderLayout.SOUTH);

            pencere.setContentPane(panel);
            pencere.setVisible(true);
            pencere.toFront();

            System.out.println("Test penceresi acildi.");
        });
    }
}