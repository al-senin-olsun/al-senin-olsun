package test;

import arayuz.BildirimlerimEkrani;
import arayuz.BildirimlerimEkrani.BildirimBilgisi;
import javax.swing.*;
import java.time.LocalDateTime;
import java.util.List;

public class BildirimlerimEkraniTesti {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf"); }
            catch (Exception e) { System.out.println("Varsayilan tema kullaniliyor."); }
            LocalDateTime simdi = LocalDateTime.now();
            List<BildirimBilgisi> ornekler = List.of(
                new BildirimBilgisi(1, "Talep kabul edildi", "Hesap makinesi talebin kabul edildi. (Örnek)", simdi, false),
                new BildirimBilgisi(2, "Buluşma planlandı", "Kütüphane önünde buluşma planlandı. (Örnek)", simdi.minusHours(1), false),
                new BildirimBilgisi(3, "Teslimat tamamlandı", "Kitap teslimatı tamamlandı. (Örnek)", simdi.minusDays(1), true)
            );
            new BildirimlerimEkrani(null, ornekler, id -> {
                System.out.println("Okundu: " + id);
                return true;
            }).setVisible(true);
        });
    }
}
