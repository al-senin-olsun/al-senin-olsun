package test;

import arayuz.DegerlendirmelerimEkrani;
import arayuz.DegerlendirmelerimEkrani.Degerlendirme;
import arayuz.DegerlendirmelerimEkrani.SatisBilgisi;
import javax.swing.*;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class DegerlendirmelerimEkraniTesti {
    public static void main(String[] args) {
        kontrol();
        if (args.length > 0 && args[0].equals("--kontrol")) return;
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf"); }
            catch (Exception e) { System.out.println("Varsayilan tema kullaniliyor."); }
            List<SatisBilgisi> ornekler = List.of(
                new SatisBilgisi(1, "Bilimsel Hesap Makinesi", "H. Ç.", false, null),
                new SatisBilgisi(2, "Programlama Kitabı", "A. B.", true, null),
                new SatisBilgisi(3, "Ders Notları", "S. K.", false, null),
                new SatisBilgisi(4, "Masa Lambası", "M. Y.", false, new Degerlendirme(4, "Teslimat sorunsuzdu."))
            );
            Set<Integer> degerlendirilenler = new HashSet<>(Set.of(4));
            new DegerlendirmelerimEkrani(null, ornekler, (id, degerlendirme) -> {
                // Ders Notlari kaydi kasitli olarak basarisiz test edilir.
                if (id == 3 || (id != 1 && id != 2)) return false;
                if (!degerlendirilenler.add(id)) return false;
                System.out.println("Test degerlendirmesi kaydedildi: " + id + " | " + degerlendirme.puan() + "/5");
                return true;
            }).setVisible(true);
        });
    }

    private static void kontrol() {
        beklenenHata(() -> new Degerlendirme(0, ""));
        beklenenHata(() -> new Degerlendirme(6, ""));
        beklenenHata(() -> new Degerlendirme(3, "a".repeat(501)));
        if (!new Degerlendirme(5, " ").yorum().isEmpty()) throw new AssertionError("Bos yorum");
        if (new Degerlendirme(1, "a".repeat(500)).yorum().length() != 500) throw new AssertionError("Yorum siniri");
        System.out.println("Puan ve yorum kontrolleri: 5/5");
    }

    private static void beklenenHata(Runnable islem) {
        try { islem.run(); }
        catch (IllegalArgumentException e) { return; }
        throw new AssertionError("Gecersiz deger kabul edildi");
    }
}
