package test;

import java.math.BigDecimal;
import java.util.List;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import arayuz.IlanlarimEkrani;
import arayuz.IlanlarimEkrani.IlanBilgisi;
import arayuz.tema.ArayuzTemasi;

public class IlanlarimTesti {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ArayuzTemasi.uygula();

            JFileChooser secici = new JFileChooser();

            secici.setFileFilter(
                new FileNameExtensionFilter(
                    "Fotograflar", "jpg", "jpeg", "png"
                )
            );

            List<String> fotograflar =
                secici.showOpenDialog(null)
                    == JFileChooser.APPROVE_OPTION

                ? List.of(
                    secici.getSelectedFile()
                          .getAbsolutePath()
                )

                : List.of();

            List<String> kategoriler = List.of(
                "Kitap ve ders notları",
                "Elektronik",
                "Giyim ve aksesuar",
                "Yurt ve ev eşyaları",
                "Kırtasiye",
                "Spor malzemeleri",
                "Hobi ve sanat",
                "Müzik aletleri",
                "Diğer"
            );

            List<IlanBilgisi> ilanlar = List.of(

                new IlanBilgisi(
                    1,
                    "Bilimsel hesap makinesi",
                    new BigDecimal("400.00"),
                    "Elektronik",
                    "Az kullanılmış",
                    "Temiz kullanıldı. Kutusu mevcut.",
                    "AKTIF",
                    "İ. P.",
                    "Bilgisayar Mühendisliği",
                    fotograflar
                ),

                new IlanBilgisi(
                    2,
                    "Kampüs sırt çantası",
                    new BigDecimal("250.00"),
                    "Giyim ve aksesuar",
                    "İyi",
                    "Kullanışlı ve geniş bir çanta.",
                    "SATILDI",
                    "İ. P.",
                    "Bilgisayar Mühendisliği",
                    List.of()
                ),

                new IlanBilgisi(
                    3,
                    "Ders kitabı",
                    new BigDecimal("150.00"),
                    "Kitap ve ders notları",
                    "İyi",
                    "Sayfaları temiz.",
                    "KALDIRILDI",
                    "İ. P.",
                    "Bilgisayar Mühendisliği",
                    List.of()
                )
            );

            IlanlarimEkrani ekran =
                new IlanlarimEkrani(
                    null,
                    ilanlar,
                    kategoriler,

                    ilan -> {

                        System.out.println(
                            "Guncellenen ilan: "
                            + ilan.id()
                        );

                        System.out.println(
                            "Yeni fiyat: "
                            + ilan.fiyat()
                        );

                        return true;
                    },

                    ilanId -> {

                        System.out.println(
                            "Kaldirilan ilan: " + ilanId
                        );

                        return true;
                    }
                );

            ekran.setVisible(true);
        });
    }
}
