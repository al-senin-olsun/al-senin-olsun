package arayuz.bilesen;

import arayuz.tema.RenkPaleti;
import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Ana sayfa ve favoriler ekraninin ortak ilan karti. */
public class IlanKarti extends JPanel {
    private final JPanel altPanel = new JPanel(new BorderLayout(8, 0));
    private final JButton detayButonu;
    private final Font temelFont;

    public IlanKarti(String baslik, BigDecimal fiyat, String kategori,
                    String urunDurumu, String saticiBasHarfleri, String bolum,
                    String fotografYolu, Runnable detayIslemi) {
        super(new BorderLayout(0, 12));
        temelFont = UIManager.getFont("Label.font") != null
                ? UIManager.getFont("Label.font") : new Font("SansSerif", Font.PLAIN, 13);
        setBackground(RenkPaleti.BEYAZ);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RenkPaleti.BEJ),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        add(new FotografPaneli(fotografYolu), BorderLayout.NORTH);

        JPanel bilgiler = new JPanel();
        bilgiler.setOpaque(false);
        bilgiler.setLayout(new BoxLayout(bilgiler, BoxLayout.Y_AXIS));
        ekle(bilgiler, etiket(kategori, 12, false, RenkPaleti.KAHVERENGI));
        bilgiler.add(Box.createVerticalStrut(5));
        ekle(bilgiler, etiket(baslik, 16, true, RenkPaleti.KOYU_KAHVERENGI));
        bilgiler.add(Box.createVerticalStrut(5));
        NumberFormat bicim = NumberFormat.getNumberInstance(Locale.forLanguageTag("tr-TR"));
        bicim.setMinimumFractionDigits(2);
        bicim.setMaximumFractionDigits(2);
        ekle(bilgiler, etiket(fiyat == null ? "Fiyat belirtilmemiş" : bicim.format(fiyat) + " TL",
                21, true, RenkPaleti.KOYU_KAHVERENGI));
        bilgiler.add(Box.createVerticalStrut(5));
        ekle(bilgiler, etiket(urunDurumu, 13, false, RenkPaleti.KOYU_KAHVERENGI));
        bilgiler.add(Box.createVerticalStrut(10));

        JPanel satici = new JPanel(new BorderLayout(9, 0));
        satici.setOpaque(false);
        String harfler = temiz(saticiBasHarfleri);
        JLabel simge = new JLabel(harfler.isEmpty() ? "?" : harfler, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int d = Math.min(getWidth(), getHeight()) - 2;
                g2.setColor(RenkPaleti.BEJ);
                g2.fillOval((getWidth()-d)/2, (getHeight()-d)/2, d, d);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        simge.setOpaque(false);
        simge.setForeground(RenkPaleti.KOYU_KAHVERENGI);
        simge.setFont(temelFont.deriveFont(Font.BOLD, 11f));
        simge.setPreferredSize(new Dimension(38, 38));
        simge.setToolTipText(harfler);
        satici.add(simge, BorderLayout.WEST);
        JPanel saticiMetni = new JPanel(new GridLayout(2, 1, 0, 2));
        saticiMetni.setOpaque(false);
        saticiMetni.add(etiket(harfler.isEmpty() ? "Satıcı" : harfler, 13, true, RenkPaleti.KOYU_KAHVERENGI));
        saticiMetni.add(etiket(bolum, 11, false, RenkPaleti.KAHVERENGI));
        satici.add(saticiMetni, BorderLayout.CENTER);
        satici.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Satıcı satırı kendi doğal yüksekliğini korur; sıkışarak kaybolmaz.
        Dimension sd = satici.getPreferredSize();
        satici.setMaximumSize(new Dimension(Integer.MAX_VALUE, sd.height));
        bilgiler.add(satici);
        bilgiler.add(Box.createVerticalGlue());
        add(bilgiler, BorderLayout.CENTER);

        detayButonu = new JButton("İlanı incele");
        detayButonu.setBackground(RenkPaleti.KOYU_KAHVERENGI);
        detayButonu.setForeground(RenkPaleti.BEYAZ);
        detayButonu.setFont(temelFont.deriveFont(13f));
        detayButonu.setPreferredSize(new Dimension(130, 40));
        detayButonu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        detayButonu.addActionListener(e -> { if (detayIslemi != null) detayIslemi.run(); });
        altPanel.setOpaque(false);
        altPanel.add(detayButonu, BorderLayout.CENTER);
        add(altPanel, BorderLayout.SOUTH);
    }

    public void favoriButonuEkle(FavoriButonu favoriButonu) {
        if (favoriButonu == null) return;
        Component eski = ((BorderLayout) altPanel.getLayout()).getLayoutComponent(BorderLayout.EAST);
        if (eski != null) altPanel.remove(eski);
        favoriButonu.setPreferredSize(new Dimension(44, 40));
        altPanel.add(favoriButonu, BorderLayout.EAST);
        revalidate();
        repaint();
    }

    private JLabel etiket(String metin, int boyut, boolean kalin, Color renk) {
        String deger = temiz(metin);
        JLabel l = new JLabel(deger.isEmpty() ? " " : deger);
        // Uzun metinler HTML olarak yorumlanmaz; tam metin fareyle okunabilir.
        l.putClientProperty("html.disable", Boolean.TRUE);
        l.setFont(temelFont.deriveFont(kalin ? Font.BOLD : Font.PLAIN, (float)boyut));
        l.setForeground(renk);
        l.setToolTipText(deger);
        return l;
    }

    private static void ekle(JPanel panel, JLabel l) {
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, l.getPreferredSize().height));
        panel.add(l);
    }

    private static String temiz(String metin) {
        return metin == null ? "" : metin.strip();
    }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(270, d.height);
    }

    private final class FotografPaneli extends JPanel {
        private BufferedImage fotograf;
        FotografPaneli(String yol) {
            setBackground(RenkPaleti.KREM);
            setPreferredSize(new Dimension(240, 150));
            if (yol != null && !yol.isBlank()) {
                try { fotograf = ImageIO.read(new File(yol)); }
                catch (IOException | RuntimeException ex) { fotograf = null; }
            }
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            if (fotograf != null) {
                double oran = Math.min((double)getWidth()/fotograf.getWidth(),
                                       (double)getHeight()/fotograf.getHeight());
                int w = Math.max(1, (int)Math.round(fotograf.getWidth()*oran));
                int h = Math.max(1, (int)Math.round(fotograf.getHeight()*oran));
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(fotograf, (getWidth()-w)/2, (getHeight()-h)/2, w, h, null);
            } else {
                g2.setColor(RenkPaleti.KAHVERENGI);
                g2.setFont(temelFont.deriveFont(12f));
                String metin = "Fotoğraf bulunamadı";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(metin, Math.max(4,(getWidth()-fm.stringWidth(metin))/2),
                        (getHeight()-fm.getHeight())/2+fm.getAscent());
            }
            g2.dispose();
        }
    }
}
