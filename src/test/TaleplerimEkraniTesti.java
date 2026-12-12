package test;

import arayuz.TaleplerimEkrani;
import arayuz.TaleplerimEkrani.Durum;
import arayuz.TaleplerimEkrani.TalepBilgisi;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.math.BigDecimal;
import java.util.List;

public class TaleplerimEkraniTesti {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            } catch (Exception e) {
                System.out.println("FlatLaf acilamadi; varsayilan tema kullaniliyor.");
            }
            List<TalepBilgisi> talepler = args.length > 0 && args[0].equals("bos")
                ? List.of() : List.of(
                    new TalepBilgisi(1, "Bilimsel Hesap Makinesi", new BigDecimal("350.00"), "H. Ç.", Durum.BEKLEMEDE, true),
                    new TalepBilgisi(2, "Programlama Kitabı", new BigDecimal("180.00"), "A. B.", Durum.BEKLEMEDE, true),
                    new TalepBilgisi(3, "Masa Lambası", new BigDecimal("250.00"), "M. Y.", Durum.BEKLEMEDE, false),
                    new TalepBilgisi(4, "Sırt Çantası", new BigDecimal("400.00"), "S. K.", Durum.REDDEDILDI, false),
                    new TalepBilgisi(5, "Ders Notları", new BigDecimal("90.00"), "E. T.", Durum.BEKLEMEDE, false)
                );
            TaleplerimEkrani ekran = new TaleplerimEkrani(null, talepler, (id, durum) -> {
                System.out.println("Talep: " + id + " -> " + durum);
                // 5 numarali talep ile basarisiz islem durumu test edilir.
                return id != 5;
            });
            ekran.setVisible(true);
        });
    }
}
