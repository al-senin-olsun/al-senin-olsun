package arayuz.tema;

import java.awt.Font;
import javax.swing.UIManager;
import com.formdev.flatlaf.FlatLightLaf;

public final class ArayuzTemasi {
    private ArayuzTemasi() {
    }

    public static void uygula() {
        if (!FlatLightLaf.setup()) {
            throw new IllegalStateException("FlatLaf temasi baslatilamadi.");
        }

        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Panel.background", RenkPaleti.KREM);
        UIManager.put("Label.foreground", RenkPaleti.KOYU_KAHVERENGI);
        UIManager.put("Component.borderColor", RenkPaleti.BEJ);

        // Odak gostergesi korunur; varsayilan mavi yerine marka renkleri kullanilir.
        UIManager.put("Component.focusColor", RenkPaleti.KAHVERENGI);
        UIManager.put("Component.focusedBorderColor", RenkPaleti.KAHVERENGI);
        UIManager.put("Button.focusedBorderColor", RenkPaleti.BEJ);
        UIManager.put("Button.default.focusedBorderColor", RenkPaleti.KAHVERENGI);
        UIManager.put("Button.default.focusColor", RenkPaleti.KAHVERENGI);

        // Varsayilan giris butonunun odak disindaki kenarligi ve gradyani.
        UIManager.put("Button.default.borderColor", RenkPaleti.KAHVERENGI);
        UIManager.put("Button.default.startBorderColor", RenkPaleti.KAHVERENGI);
        UIManager.put("Button.default.endBorderColor", RenkPaleti.KAHVERENGI);
        UIManager.put("Button.default.hoverBorderColor", RenkPaleti.KOYU_KAHVERENGI);
        UIManager.put("Button.toolbar.focusColor", RenkPaleti.KAHVERENGI);

        UIManager.put("Button.arc", 16);
        UIManager.put("Component.arc", 14);
        UIManager.put("TextComponent.arc", 14);
        UIManager.put("TextField.background", RenkPaleti.BEYAZ);
        UIManager.put("PasswordField.background", RenkPaleti.BEYAZ);
        UIManager.put("PasswordField.showRevealButton", true);
        UIManager.put("Button.background", RenkPaleti.KOYU_KAHVERENGI);
        UIManager.put("Button.foreground", RenkPaleti.BEYAZ);
    }
}
