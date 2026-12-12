package test;

import arayuz.BulusmalarimEkrani;
import arayuz.BulusmalarimEkrani.BulusmaBilgisi;
import arayuz.BulusmalarimEkrani.BulusmaPlani;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class BulusmalarimEkraniTesti {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            } catch (Exception e) {
                System.out.println("Varsayilan tema kullaniliyor.");
            }
            boolean bos = args.length > 0 && args[0].equals("bos");
            List<BulusmaBilgisi> kayitlar = bos ? List.of() : List.of(
                    new BulusmaBilgisi(1, "Bilimsel Hesap Makinesi", "H. Ç.", false),
                    new BulusmaBilgisi(2, "Programlama Kitabı", "A. B.", true));
            Map<Integer, BulusmaPlani> planlar = new HashMap<>();
            if (!bos) planlar.put(2, new BulusmaPlani("Yemekhane girişi",
                    LocalDate.now().plusDays(2).atTime(14, 0)));
            BulusmalarimEkrani ekran = new BulusmalarimEkrani(null, kayitlar,
                    List.of("Kütüphane önü", "Yemekhane girişi", "Merkezi kantin"), planlar,
                    (id, plan) -> {
                        planlar.put(id, plan);
                        System.out.println("Test plani: " + id + " - " + plan);
                        return true;
                    });
            ekran.setVisible(true);
        });
    }
}
