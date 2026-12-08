package arayuz.tema;

import java.awt.Font;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

public final class ArayuzTemasi {

    private ArayuzTemasi() {
    }

    public static void uygula() {

        if (!FlatLightLaf.setup()) {
            throw new IllegalStateException(
                "FlatLaf temasi baslatilamadi."
            );
        }

        // Genel yazi tipi
        UIManager.put(
            "defaultFont",
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        // Genel renkler
        UIManager.put("Panel.background",
            RenkPaleti.KREM);

        UIManager.put("Label.foreground",
            RenkPaleti.KOYU_KAHVERENGI);

        UIManager.put("Component.focusColor",
            RenkPaleti.KAHVERENGI);

        UIManager.put("Component.borderColor",
            RenkPaleti.BEJ);

        // Yuvarlak koseler
        UIManager.put("Button.arc", 16);
        UIManager.put("Component.arc", 14);
        UIManager.put("TextComponent.arc", 14);

        // Metin alanlari
        UIManager.put("TextField.background",
            RenkPaleti.BEYAZ);

        UIManager.put("PasswordField.background",
            RenkPaleti.BEYAZ);

        UIManager.put(
            "PasswordField.showRevealButton", true
        );

        // Buton renkleri
        UIManager.put("Button.background",
            RenkPaleti.KOYU_KAHVERENGI);

        UIManager.put("Button.foreground",
            RenkPaleti.BEYAZ);
    }
}