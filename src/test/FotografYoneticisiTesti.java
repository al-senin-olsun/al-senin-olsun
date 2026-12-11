package test;

import java.io.File;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

import yardimci.FotografYoneticisi;

public class FotografYoneticisiTesti {

    public static void main(String[] args)
            throws Exception {

        JFileChooser secici = new JFileChooser();

        secici.setMultiSelectionEnabled(true);
        secici.setFileFilter(
            new FileNameExtensionFilter(
                "Fotograflar", "jpg", "jpeg", "png"
            )
        );

        if (secici.showOpenDialog(null)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        List<File> fotograflar =
            List.of(secici.getSelectedFiles());

        FotografYoneticisi yonetici =
            new FotografYoneticisi();

        List<String> yollar =
            yonetici.fotograflariKaydet(fotograflar);

        System.out.println("=== FOTOGRAF TESTI ===");

        for (String yol : yollar) {
            System.out.println(yol);
        }

        System.out.println(
            "Kaydedilen fotograf: " + yollar.size()
        );
    }
}