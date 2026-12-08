package arayuz;

import java.awt.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.util.Locale;

import arayuz.tema.RenkPaleti;
import model.Kullanici;

public class AnaSayfa extends JFrame {

    private final Kullanici kullanici;

    private final JTextField aramaAlani =
        new JTextField();

    private final JComboBox<String> kategoriKutusu =
        new JComboBox<>(new String[]{
            "Tümü", "Kitap", "Elektronik",
            "Giyim", "Yurt eşyası"
        });

    private final JPanel urunPaneli =
        new JPanel(new GridLayout(0, 3, 18, 18));

    // Gecici ornek urunler
    private final String[][] urunler = {
        {"Bilimsel hesap makinesi", "400 TL", "Elektronik", "🧮"},
        {"Veri Yapıları kitabı", "180 TL", "Kitap", "📚"},
        {"Sırt çantası", "250 TL", "Giyim", "🎒"},
        {"Masa lambası", "150 TL", "Yurt eşyası", "💡"},
        {"Kulaklık", "300 TL", "Elektronik", "🎧"},
        {"Java programlama kitabı", "200 TL", "Kitap", "📖"}
    };

    public AnaSayfa(Kullanici kullanici) {

        this.kullanici = kullanici;

        setTitle("Al Senin Olsun | Ana Sayfa");
        setSize(1200, 800);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel anaPanel = new JPanel(new BorderLayout());

        anaPanel.add(solMenuOlustur(), BorderLayout.WEST);
        anaPanel.add(icerikOlustur(), BorderLayout.CENTER);

        setContentPane(anaPanel);

        urunleriListele();
    }

    private JPanel solMenuOlustur() {

        JPanel menu = new JPanel();

        menu.setPreferredSize(new Dimension(230, 0));

        menu.setBackground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        menu.setLayout(
            new BoxLayout(menu, BoxLayout.Y_AXIS)
        );

        menu.setBorder(
            BorderFactory.createEmptyBorder(25, 18, 25, 18)
        );

        JLabel logo = new JLabel("🤝");

        logo.setFont(
            new Font("Segoe UI Emoji", Font.PLAIN, 42)
        );

        logo.setForeground(RenkPaleti.BEJ);

        JLabel marka = new JLabel("al, senin olsun.");

        marka.setFont(
            new Font("Segoe UI", Font.BOLD, 22)
        );

        marka.setForeground(RenkPaleti.KREM);

        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        marka.setAlignmentX(Component.CENTER_ALIGNMENT);

        menu.add(logo);
        menu.add(Box.createVerticalStrut(12));
        menu.add(marka);
        menu.add(Box.createVerticalStrut(35));

        String[] menuler = {
            "Ana sayfa",
            "İlan oluştur",
            "İlanlarım",
            "Favorilerim",
            "Taleplerim",
            "Buluşmalarım",
            "Profilim"
        };

        for (String isim : menuler) {

            JButton buton = menuButonuOlustur(isim);

            buton.addActionListener(e -> {

                if (isim.equals("Ana sayfa")) {

                    urunleriListele();

                } else {

                    JOptionPane.showMessageDialog(
                        this,
                        isim + " ekranı geliştirme aşamasında."
                    );
                }
            });

            menu.add(buton);
            menu.add(Box.createVerticalStrut(9));
        }

        menu.add(Box.createVerticalGlue());

        JButton cikis = menuButonuOlustur("Çıkış yap");

        cikis.addActionListener(e -> {

            new GirisEkrani().setVisible(true);

            dispose();
        });

        menu.add(cikis);

        return menu;
    }

    private JButton menuButonuOlustur(String isim) {

        JButton buton = new JButton(isim);

        buton.setBackground(RenkPaleti.KAHVERENGI);
        buton.setForeground(RenkPaleti.BEYAZ);

        buton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        buton.setAlignmentX(Component.CENTER_ALIGNMENT);
        buton.setHorizontalAlignment(SwingConstants.LEFT);

        buton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return buton;
    }

    private JPanel icerikOlustur() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));

        panel.setBackground(RenkPaleti.KREM);

        panel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        JPanel ustPanel = new JPanel();

        ustPanel.setLayout(
            new BoxLayout(ustPanel, BoxLayout.Y_AXIS)
        );

        ustPanel.setOpaque(false);

        JLabel hosgeldin = new JLabel(
            "Merhaba, " + kullanici.getAd() + "!"
        );

        hosgeldin.setFont(
            new Font("Segoe UI", Font.BOLD, 30)
        );

        ustPanel.add(hosgeldin);
        ustPanel.add(new JLabel("Bugün ne arıyorsun?"));
        ustPanel.add(Box.createVerticalStrut(18));

        JPanel aramaPaneli = new JPanel(
            new BorderLayout(12, 0)
        );

        aramaPaneli.setOpaque(false);

        aramaAlani.putClientProperty(
            "JTextField.placeholderText",
            "Aradığın ürünü bul..."
        );

        aramaAlani.setPreferredSize(new Dimension(300, 42));

        aramaPaneli.add(aramaAlani, BorderLayout.CENTER);
        aramaPaneli.add(kategoriKutusu, BorderLayout.EAST);

        ustPanel.add(aramaPaneli);
        ustPanel.add(Box.createVerticalStrut(20));

        JPanel banner = new JPanel(new GridLayout(2, 1, 0, 8));

        banner.setBackground(RenkPaleti.BEJ);

        banner.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel bannerBaslik =
            new JLabel("Kampüste ikinci bir şans.");

        bannerBaslik.setFont(
            new Font("Segoe UI", Font.BOLD, 25)
        );

        banner.add(bannerBaslik);

        banner.add(new JLabel(
            "Kullanmadığın eşyalar yeni sahiplerini bekliyor."
        ));

        ustPanel.add(banner);
        ustPanel.add(Box.createVerticalStrut(20));

        JLabel baslik = new JLabel("Örnek ürün ilanları");

        baslik.setFont(new Font("Segoe UI", Font.BOLD, 20));

        ustPanel.add(baslik);

        for (Component bilesen : ustPanel.getComponents()) {

            if (bilesen instanceof JComponent jc) {
                jc.setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }

        kategoriKutusu.addActionListener(
            e -> urunleriListele()
        );

        aramaAlani.getDocument().addDocumentListener(
            new DocumentListener() {

                public void insertUpdate(DocumentEvent e) {
                    urunleriListele();
                }

                public void removeUpdate(DocumentEvent e) {
                    urunleriListele();
                }

                public void changedUpdate(DocumentEvent e) {
                    urunleriListele();
                }
            }
        );

        urunPaneli.setOpaque(false);

        JScrollPane kaydirma = new JScrollPane(urunPaneli);

        kaydirma.setBorder(null);
        kaydirma.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(ustPanel, BorderLayout.NORTH);
        panel.add(kaydirma, BorderLayout.CENTER);

        return panel;
    }

    private void urunleriListele() {

        urunPaneli.removeAll();

        Locale turkce = Locale.forLanguageTag("tr-TR");

        String aranan =
            aramaAlani.getText().toLowerCase(turkce).trim();

        String kategori =
            (String) kategoriKutusu.getSelectedItem();

        for (String[] urun : urunler) {

            boolean isimUyuyor =
                urun[0].toLowerCase(turkce).contains(aranan);

            boolean kategoriUyuyor =
                "Tümü".equals(kategori)
                || urun[2].equals(kategori);

            if (isimUyuyor && kategoriUyuyor) {

                urunPaneli.add(urunKartiOlustur(urun));
            }
        }

        if (urunPaneli.getComponentCount() == 0) {

            urunPaneli.add(
                new JLabel("Aradığınız ürün bulunamadı.")
            );
        }

        urunPaneli.revalidate();
        urunPaneli.repaint();
    }

    private JPanel urunKartiOlustur(String[] urun) {

        JPanel kart = new JPanel(new BorderLayout(0, 10));

        kart.setBackground(RenkPaleti.BEYAZ);

        kart.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RenkPaleti.BEJ),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
            )
        );

        JLabel gorsel = new JLabel(
            urun[3], SwingConstants.CENTER
        );

        gorsel.setFont(
            new Font("Segoe UI Emoji", Font.PLAIN, 55)
        );

        gorsel.setOpaque(true);
        gorsel.setBackground(RenkPaleti.KREM);

        gorsel.setPreferredSize(new Dimension(150, 120));

        JPanel bilgiler = new JPanel(new GridLayout(3, 1, 0, 5));

        bilgiler.setOpaque(false);

        JLabel isim = new JLabel(urun[0]);

        isim.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel fiyat = new JLabel(urun[1]);

        fiyat.setFont(new Font("Segoe UI", Font.BOLD, 20));
        fiyat.setForeground(RenkPaleti.KAHVERENGI);

        bilgiler.add(isim);
        bilgiler.add(new JLabel(urun[2]));
        bilgiler.add(fiyat);

        kart.add(gorsel, BorderLayout.CENTER);
        kart.add(bilgiler, BorderLayout.SOUTH);

        return kart;
    }
}
