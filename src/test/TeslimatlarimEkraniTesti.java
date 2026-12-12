package test;

import arayuz.TeslimatlarimEkrani;
import arayuz.TeslimatlarimEkrani.TeslimatBilgisi;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class TeslimatlarimEkraniTesti {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf"); }
            catch (Exception e) { System.out.println("Varsayilan tema kullaniliyor."); }
            LocalDateTime gecmis = LocalDateTime.now().minusHours(2);
            List<TeslimatBilgisi> kayitlar = args.length > 0 && args[0].equals("bos") ? List.of() : List.of(
                new TeslimatBilgisi(1, "Bilimsel Hesap Makinesi", new BigDecimal("350.00"), "H. Ç.", false, "Kütüphane önü", gecmis, false, false),
                new TeslimatBilgisi(2, "Programlama Kitabı", new BigDecimal("180.00"), "A. B.", true, "Yemekhane girişi", gecmis, true, false),
                new TeslimatBilgisi(3, "Masa Lambası", new BigDecimal("250.00"), "M. Y.", false, "Merkezi kantin", gecmis, true, true),
                new TeslimatBilgisi(4, "Sırt Çantası", new BigDecimal("400.00"), "S. K.", false, "Kütüphane önü", LocalDateTime.now().plusDays(1), false, false),
                new TeslimatBilgisi(5, "Ders Notları", new BigDecimal("90.00"), "A. K.", true, "Kütüphane önü", gecmis, false, false)
            );
            new TeslimatlarimEkrani(null, kayitlar, id -> {
                System.out.println("Test onayi: " + id);
                return id != 5;
            }).setVisible(true);
        });
    }
}
