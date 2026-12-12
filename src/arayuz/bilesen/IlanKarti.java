package arayuz.bilesen;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.*;
import javax.imageio.ImageIO;

import arayuz.tema.RenkPaleti;

public class IlanKarti extends JPanel {

    public IlanKarti(
            String baslik,
            BigDecimal fiyat,
            String kategori,
            String urunDurumu,
            String saticiBasHarfleri,
            String bolum,
            String fotografYolu,
            Runnable detayIslemi) {

        setLayout(new BorderLayout(0, 12));

        setBackground(RenkPaleti.BEYAZ);

        setPreferredSize(new Dimension(280, 380));

        setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    RenkPaleti.BEJ
                ),
                BorderFactory.createEmptyBorder(
                    12, 12, 12, 12
                )
            )
        );

        // Urun fotografi
        JLabel fotograf = fotografOlustur(
            fotografYolu
        );

        add(fotograf, BorderLayout.NORTH);

        // Urun bilgileri
        JPanel bilgiler = new JPanel();

        bilgiler.setLayout(
            new BoxLayout(bilgiler, BoxLayout.Y_AXIS)
        );

        bilgiler.setOpaque(false);

        JLabel kategoriEtiketi =
            etiketOlustur(kategori, 12, Font.PLAIN);

        kategoriEtiketi.setForeground(
            RenkPaleti.KAHVERENGI
        );

        JLabel baslikEtiketi =
            etiketOlustur(baslik, 16, Font.BOLD);

        baslikEtiketi.setToolTipText(baslik);

        NumberFormat paraBicimi =
            NumberFormat.getNumberInstance(
                Locale.forLanguageTag("tr-TR")
            );

        paraBicimi.setMinimumFractionDigits(2);
        paraBicimi.setMaximumFractionDigits(2);

        JLabel fiyatEtiketi = etiketOlustur(
            paraBicimi.format(fiyat) + " TL",
            24,
            Font.BOLD
        );

        JLabel durumEtiketi =
            etiketOlustur(urunDurumu, 13, Font.PLAIN);

        bilgiler.add(kategoriEtiketi);
        bilgiler.add(Box.createVerticalStrut(5));
        bilgiler.add(baslikEtiketi);
        bilgiler.add(Box.createVerticalStrut(5));
        bilgiler.add(fiyatEtiketi);
        bilgiler.add(Box.createVerticalStrut(5));
        bilgiler.add(durumEtiketi);

        bilgiler.add(Box.createVerticalStrut(10));
        bilgiler.add(new JSeparator());
        bilgiler.add(Box.createVerticalStrut(10));

        // Satici bilgileri
        JPanel saticiPaneli = new JPanel(
            new BorderLayout(10, 0)
        );

        saticiPaneli.setOpaque(false);

        JLabel avatar = new JLabel(
            saticiBasHarfleri,
            SwingConstants.CENTER
        );

        avatar.putClientProperty("html.disable", true);

        avatar.setOpaque(true);
        avatar.setBackground(RenkPaleti.BEJ);

        avatar.setForeground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        avatar.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        avatar.setPreferredSize(
            new Dimension(42, 42)
        );

        JPanel saticiBilgileri = new JPanel(
            new GridLayout(2, 1)
        );

        saticiBilgileri.setOpaque(false);

        saticiBilgileri.add(
            etiketOlustur(
                saticiBasHarfleri, 13, Font.BOLD
            )
        );

        JLabel bolumEtiketi =
            etiketOlustur(bolum, 11, Font.PLAIN);

        bolumEtiketi.setToolTipText(bolum);

        saticiBilgileri.add(bolumEtiketi);

        saticiPaneli.add(avatar, BorderLayout.WEST);

        saticiPaneli.add(
            saticiBilgileri, BorderLayout.CENTER
        );

        bilgiler.add(saticiPaneli);

        add(bilgiler, BorderLayout.CENTER);

        // Ilan detay butonu
        JButton detayButonu =
            new JButton("İlanı incele");

        detayButonu.setBackground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        detayButonu.setForeground(
            RenkPaleti.BEYAZ
        );

        detayButonu.setPreferredSize(
            new Dimension(200, 40)
        );

        detayButonu.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );

        detayButonu.setEnabled(detayIslemi != null);

        detayButonu.addActionListener(e -> {

            if (detayIslemi != null) {
                detayIslemi.run();
            }
        });

        add(detayButonu, BorderLayout.SOUTH);
    }

    // Urun fotografini olustur
    private JLabel fotografOlustur(String yol) {

        JLabel etiket = new JLabel(
            "Fotoğraf bulunamadı",
            SwingConstants.CENTER
        );

        etiket.setOpaque(true);
        etiket.setBackground(RenkPaleti.KREM);

        etiket.setForeground(
            RenkPaleti.KAHVERENGI
        );

        etiket.setPreferredSize(
            new Dimension(240, 150)
        );

        if (yol == null || yol.isBlank()) {
            return etiket;
        }

        try {

            BufferedImage resim =
                ImageIO.read(new File(yol));

            if (resim != null) {

                double oran = Math.min(
                    240.0 / resim.getWidth(),
                    150.0 / resim.getHeight()
                );

                int genislik = Math.max(
                    1,
                    (int) (resim.getWidth() * oran)
                );

                int yukseklik = Math.max(
                    1,
                    (int) (resim.getHeight() * oran)
                );

                Image kucukResim =
                    resim.getScaledInstance(
                        genislik,
                        yukseklik,
                        Image.SCALE_SMOOTH
                    );

                etiket.setText("");

                etiket.setIcon(
                    new ImageIcon(kucukResim)
                );
            }

        } catch (IOException e) {

            etiket.setText("Fotoğraf yüklenemedi.");
        }

        return etiket;
    }

    // Ortak yazi tasarimi
    private JLabel etiketOlustur(
            String metin, int boyut, int stil) {

        JLabel etiket = new JLabel();

        etiket.putClientProperty("html.disable", true);
        etiket.setText(metin);

        etiket.setFont(
            new Font("Segoe UI", stil, boyut)
        );

        etiket.setForeground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        etiket.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

                return etiket;
    }

    public void favoriButonuEkle(FavoriButonu favoriButonu) {

        BorderLayout duzen = (BorderLayout) getLayout();

        Component eskiAltBilesen =
                duzen.getLayoutComponent(BorderLayout.SOUTH);

        JPanel altPanel = new JPanel(
                new BorderLayout(8, 0)
        );

        altPanel.setOpaque(false);

        if (eskiAltBilesen != null) {

            remove(eskiAltBilesen);

            altPanel.add(
                    eskiAltBilesen,
                    BorderLayout.CENTER
            );
        }

        altPanel.add(
                favoriButonu,
                BorderLayout.EAST
        );

        add(altPanel, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }
}