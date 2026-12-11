package arayuz.bilesen;

import javax.swing.*;
import java.awt.*;
import java.util.function.Predicate;

public class FavoriButonu extends JButton {

    private static final Color KREM =
            new Color(0xFAF3E8);

    private static final Color KAHVERENGI =
            new Color(0x96704E);

    private static final Color KIRMIZI =
            new Color(0xB64040);

    private boolean favoride;

    private final Predicate<Boolean> favoriIslemi;

    public FavoriButonu(
            boolean favoride,
            Predicate<Boolean> favoriIslemi
    ) {

        this.favoride = favoride;
        this.favoriIslemi = favoriIslemi;

        setFont(new Font("Dialog", Font.PLAIN, 26));
        setBackground(KREM);

        setPreferredSize(new Dimension(44, 44));
        setMargin(new Insets(0, 0, 0, 0));

        setFocusPainted(false);
        setBorderPainted(false);

        setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
        ));

        gorunumuGuncelle();

        addActionListener(e -> favoriDurumunuDegistir());
    }

    private void favoriDurumunuDegistir() {

        boolean yeniDurum = !favoride;

        if (favoriIslemi.test(yeniDurum)) {

            favoride = yeniDurum;
            gorunumuGuncelle();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Favori işlemi gerçekleştirilemedi.",
                    "Hata",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void gorunumuGuncelle() {

        if (favoride) {

            setText("\u2665");
            setForeground(KIRMIZI);
            setToolTipText("Favoriden kaldır");

        } else {

            setText("\u2661");
            setForeground(KAHVERENGI);
            setToolTipText("Favorilere ekle");
        }

        getAccessibleContext().setAccessibleName(
                getToolTipText()
        );
    }

    public boolean isFavoride() {
        return favoride;
    }

    public void setFavoride(boolean favoride) {

        this.favoride = favoride;
        gorunumuGuncelle();
    }
}