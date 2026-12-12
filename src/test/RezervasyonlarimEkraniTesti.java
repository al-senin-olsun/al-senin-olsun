package test;

import arayuz.RezervasyonlarimEkrani;
import arayuz.RezervasyonlarimEkrani.RezervasyonBilgisi;
import arayuz.RezervasyonlarimEkrani.Durum;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.math.BigDecimal;
import java.util.List;

public class RezervasyonlarimEkraniTesti {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            } catch (Exception e) {
                System.out.println("Varsayilan tema kullaniliyor.");
            }
            List<RezervasyonBilgisi> kayitlar = args.length > 0 && args[0].equals("bos")
                ? List.of() : List.of(
                    new RezervasyonBilgisi(1, "Bilimsel Hesap Makinesi", new BigDecimal("350.00"), "H. Ç.", false, Durum.AKTIF),
                    new RezervasyonBilgisi(2, "Programlama Kitabı", new BigDecimal("180.00"), "A. B.", true, Durum.AKTIF),
                    new RezervasyonBilgisi(3, "Masa Lambası", new BigDecimal("250.00"), "M. Y.", false, Durum.TAMAMLANDI),
                    new RezervasyonBilgisi(4, "Sırt Çantası", new BigDecimal("400.00"), "S. K.", true, Durum.IPTAL_EDILDI));
            RezervasyonlarimEkrani ekran = new RezervasyonlarimEkrani(null, kayitlar);
            ekran.setTitle("Al Senin Olsun | Rezervasyonlarım (Test modu)");
            ekran.setVisible(true);
        });
    }
}
