package arayuz;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import javax.swing.*;
import javax.imageio.ImageIO;

import arayuz.tema.RenkPaleti;

public class IlanDetayEkrani extends JDialog {

    private final List<String> fotografYollari;

    private int aktifFotograf = 0;

    private final JLabel fotografEtiketi =
        new JLabel("", SwingConstants.CENTER);

    private final JLabel sayacEtiketi =
        new JLabel("", SwingConstants.CENTER);

    private final JButton oncekiButon =
        new JButton("<");

    private final JButton sonrakiButon =
        new JButton(">");

    public IlanDetayEkrani(
            JFrame sahibi,
            String baslik,
            BigDecimal fiyat,
            String kategori,
            String urunDurumu,
            String aciklama,
            String saticiBasHarfleri,
            String bolum,
            List<String> fotografYollari) {

        super(sahibi, "Al Senin Olsun | İlan Detayı", true);

        this.fotografYollari = fotografYollari == null
            ? List.of()
            : List.copyOf(fotografYollari);

        setSize(800, 530);
        setMinimumSize(new Dimension(700, 490));
        setLocationRelativeTo(sahibi);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel anaPanel = new JPanel(
            new BorderLayout(20, 20)
        );

        anaPanel.setBackground(RenkPaleti.KREM);

        anaPanel.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 20, 20
            )
        );

        // Sol taraf: Urun fotograflari
        JPanel fotografPaneli = new JPanel(
            new BorderLayout(10, 10)
        );

        fotografPaneli.setOpaque(false);

        fotografPaneli.setPreferredSize(
            new Dimension(340, 350)
        );

        fotografEtiketi.setOpaque(true);

        fotografEtiketi.setBackground(
            RenkPaleti.BEYAZ
        );

        fotografEtiketi.setForeground(
            RenkPaleti.KAHVERENGI
        );

        fotografPaneli.add(
            fotografEtiketi, BorderLayout.CENTER
        );

        JPanel gecisPaneli = new JPanel(
            new BorderLayout(10, 0)
        );

        gecisPaneli.setOpaque(false);

        gecisPaneli.add(
            oncekiButon, BorderLayout.WEST
        );

        gecisPaneli.add(
            sayacEtiketi, BorderLayout.CENTER
        );

        gecisPaneli.add(
            sonrakiButon, BorderLayout.EAST
        );

        fotografPaneli.add(
            gecisPaneli, BorderLayout.SOUTH
        );

        oncekiButon.addActionListener(e -> {

            if (aktifFotograf > 0) {
                aktifFotograf--;
                fotografiGoster();
            }
        });

        sonrakiButon.addActionListener(e -> {

            if (aktifFotograf
                    < this.fotografYollari.size() - 1) {

                aktifFotograf++;
                fotografiGoster();
            }
        });

        anaPanel.add(
            fotografPaneli, BorderLayout.WEST
        );

        // Sag taraf: Urun bilgileri
        JPanel bilgiler = new JPanel();

        bilgiler.setLayout(
            new BoxLayout(bilgiler, BoxLayout.Y_AXIS)
        );

        bilgiler.setOpaque(false);

        bilgiler.add(
            etiketOlustur(kategori, 13, Font.PLAIN)
        );

        bilgiler.add(Box.createVerticalStrut(8));

        JTextArea baslikAlani =
            metinAlaniOlustur(baslik, 22, Font.BOLD);

        baslikAlani.setRows(2);

        bilgiler.add(baslikAlani);

        NumberFormat paraBicimi =
            NumberFormat.getNumberInstance(
                Locale.forLanguageTag("tr-TR")
            );

        paraBicimi.setMinimumFractionDigits(2);
        paraBicimi.setMaximumFractionDigits(2);

        bilgiler.add(
            etiketOlustur(
                paraBicimi.format(fiyat) + " TL",
                28,
                Font.BOLD
            )
        );

        bilgiler.add(Box.createVerticalStrut(10));

        bilgiler.add(
            etiketOlustur(
                "Ürün durumu: " + urunDurumu,
                14,
                Font.PLAIN
            )
        );

        bilgiler.add(Box.createVerticalStrut(15));
        bilgiler.add(new JSeparator());
        bilgiler.add(Box.createVerticalStrut(10));

        bilgiler.add(
            etiketOlustur(
                "Ürün açıklaması", 16, Font.BOLD
            )
        );

        bilgiler.add(Box.createVerticalStrut(8));

        JTextArea aciklamaAlani =
            metinAlaniOlustur(
                aciklama, 14, Font.PLAIN
            );

        JScrollPane kaydirma =
            new JScrollPane(aciklamaAlani);

        kaydirma.setPreferredSize(
            new Dimension(300, 100)
        );

        kaydirma.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        bilgiler.add(kaydirma);

        bilgiler.add(Box.createVerticalStrut(12));
        bilgiler.add(new JSeparator());
        bilgiler.add(Box.createVerticalStrut(10));

        bilgiler.add(
            etiketOlustur(
                "Satıcı: " + saticiBasHarfleri,
                16,
                Font.BOLD
            )
        );

        bilgiler.add(
            etiketOlustur(bolum, 13, Font.PLAIN)
        );

        bilgiler.add(Box.createVerticalStrut(12));

        bilgiler.add(
            etiketOlustur(
                "Teslimat: Kampüste buluşma",
                13,
                Font.PLAIN
            )
        );

        bilgiler.add(
            etiketOlustur(
                "Ödeme: Elden ödeme",
                13,
                Font.PLAIN
            )
        );

        anaPanel.add(
            bilgiler, BorderLayout.CENTER
        );

        // Kapat butonu
        JButton kapatButonu =
            new JButton("Kapat");

        kapatButonu.setBackground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        kapatButonu.setForeground(
            RenkPaleti.BEYAZ
        );

        kapatButonu.setPreferredSize(
            new Dimension(200, 40)
        );

        kapatButonu.addActionListener(
            e -> dispose()
        );

        anaPanel.add(
            kapatButonu, BorderLayout.SOUTH
        );

        setContentPane(anaPanel);

        fotografiGoster();
    }

    // Secili fotografi ekrana getir
    private void fotografiGoster() {

        fotografEtiketi.setIcon(null);

        if (fotografYollari.isEmpty()) {

            fotografEtiketi.setText(
                "Fotoğraf bulunamadı"
            );

            sayacEtiketi.setText("0 / 0");

            oncekiButon.setEnabled(false);
            sonrakiButon.setEnabled(false);

            return;
        }

        try {

            BufferedImage resim = ImageIO.read(
                new File(
                    fotografYollari.get(aktifFotograf)
                )
            );

            if (resim != null) {

                double oran = Math.min(
                    320.0 / resim.getWidth(),
                    300.0 / resim.getHeight()
                );

                int genislik = Math.max(
                    1, (int) (resim.getWidth() * oran)
                );

                int yukseklik = Math.max(
                    1, (int) (resim.getHeight() * oran)
                );

                Image yeniResim =
                    resim.getScaledInstance(
                        genislik,
                        yukseklik,
                        Image.SCALE_SMOOTH
                    );

                fotografEtiketi.setText("");

                fotografEtiketi.setIcon(
                    new ImageIcon(yeniResim)
                );

            } else {

                fotografEtiketi.setText(
                    "Fotoğraf yüklenemedi"
                );
            }

        } catch (IOException e) {

            fotografEtiketi.setText(
                "Fotoğraf bulunamadı"
            );
        }

        sayacEtiketi.setText(
            (aktifFotograf + 1)
            + " / "
            + fotografYollari.size()
        );

        oncekiButon.setEnabled(
            aktifFotograf > 0
        );

        sonrakiButon.setEnabled(
            aktifFotograf < fotografYollari.size() - 1
        );
    }

    // Ortak etiket tasarimi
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

    // Ortak metin alani tasarimi
    private JTextArea metinAlaniOlustur(
            String metin, int boyut, int stil) {

        JTextArea alan = new JTextArea(metin);

        alan.setEditable(false);
        alan.setLineWrap(true);
        alan.setWrapStyleWord(true);

        alan.setBackground(RenkPaleti.KREM);

        alan.setForeground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        alan.setFont(
            new Font("Segoe UI", stil, boyut)
        );

        alan.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        return alan;
    }
}
