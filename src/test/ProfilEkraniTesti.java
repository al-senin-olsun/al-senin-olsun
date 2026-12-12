package test;

import arayuz.ProfilEkrani;
import servis.ProfilOkuyucu.ProfilBilgisi;
import javax.swing.*;

public class ProfilEkraniTesti {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf"); }
            catch (Exception e) { System.out.println("Varsayilan tema kullaniliyor."); }
            ProfilBilgisi ornek = new ProfilBilgisi("Test", "Öğrenci", "000000001",
                    "Mühendislik Fakültesi", "Bilgisayar Mühendisliği");
            new ProfilEkrani(null, ornek,
                () -> JOptionPane.showMessageDialog(null, "İlanlarım bağlantısı çalıştı."),
                () -> JOptionPane.showMessageDialog(null, "Favorilerim bağlantısı çalıştı."))
                .setVisible(true);
        });
    }
}
