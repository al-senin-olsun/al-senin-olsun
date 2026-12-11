package test;

import arayuz.FavorilerEkrani;
import arayuz.FavorilerEkrani.FavoriIlan;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.math.BigDecimal;
import java.util.List;

public class FavorilerEkraniTesti {

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            List<FavoriIlan> favoriler = List.of(

                new FavoriIlan(
                    1,
                    "Bilimsel Hesap Makinesi",
                    new BigDecimal("350.00"),
                    "Elektronik",
                    "İyi",
                    "H. Ç.",
                    "Bilgisayar Mühendisliği",
                    ""
                ),

                new FavoriIlan(
                    2,
                    "Programlama Kitabı",
                    new BigDecimal("180.00"),
                    "Kitap ve ders notları",
                    "Az Kullanılmış",
                    "İ. P.",
                    "Bilgisayar Mühendisliği",
                    ""
                )
            );

            FavorilerEkrani ekran = new FavorilerEkrani(
                null,
                favoriler,

                ilanId -> JOptionPane.showMessageDialog(
                    null,
                    "İlan detay numarası: " + ilanId
                ),

                ilanId -> {
                    System.out.println(
                        "Favoriden kaldırıldı: " + ilanId
                    );
                    return true;
                }
            );

            ekran.setVisible(true);
        });
    }
}