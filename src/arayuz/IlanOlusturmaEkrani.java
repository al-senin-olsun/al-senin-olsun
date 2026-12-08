package arayuz;

import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.imageio.ImageIO;

import arayuz.tema.RenkPaleti;
import model.Kullanici;

public class IlanOlusturmaEkrani extends JDialog {

    private final Kullanici kullanici;

    private final JTextField baslikAlani =
        new JTextField();

    private final JTextField fiyatAlani =
        new JTextField();

    private final JTextArea aciklamaAlani =
        new JTextArea(5, 30);

    private final JComboBox<String> kategoriKutusu =
        new JComboBox<>(new String[]{
            "Kitap ve ders notları",
            "Elektronik",
            "Giyim ve aksesuar",
            "Yurt ve ev eşyaları",
            "Kırtasiye",
            "Spor malzemeleri",
            "Hobi ve sanat",
            "Müzik aletleri",
            "Diğer"
        });

    private final JComboBox<String> durumKutusu =
        new JComboBox<>(new String[]{
            "Sıfır",
            "Az kullanılmış",
            "İyi",
            "Yıpranmış"
        });

    private File[] fotograflar = new File[0];

    private final JPanel fotografPaneli =
        new JPanel(new GridLayout(1, 3, 10, 10));

    public IlanOlusturmaEkrani(
            JFrame sahibi, Kullanici kullanici) {

        super(sahibi, "Al Senin Olsun | Yeni İlan", true);

        this.kullanici = kullanici;

        setSize(750, 800);
        setLocationRelativeTo(sahibi);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel();

        form.setLayout(
            new BoxLayout(form, BoxLayout.Y_AXIS)
        );

        form.setBackground(RenkPaleti.KREM);

        form.setBorder(
            BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );

        JLabel baslik = new JLabel("Yeni ilan oluştur");

        baslik.setFont(
            new Font("Segoe UI", Font.BOLD, 30)
        );

        form.add(baslik);
        form.add(Box.createVerticalStrut(20));

        form.add(new JLabel(
            "Ürün fotoğrafları (1-3 adet)"
        ));

        fotografPaneli.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 130)
        );

        fotografPaneli.setPreferredSize(
            new Dimension(600, 130)
        );

        fotografPaneli.setOpaque(false);

        form.add(fotografPaneli);

        fotograflariGoster();

        JButton fotografButonu =
            new JButton("Fotoğraf seç");

        fotografButonu.addActionListener(
            e -> fotografSec()
        );

        form.add(fotografButonu);
        form.add(Box.createVerticalStrut(15));

        alanEkle(form, "İlan başlığı", baslikAlani);
        alanEkle(form, "Kategori", kategoriKutusu);
        alanEkle(form, "Fiyat (TL)", fiyatAlani);
        alanEkle(form, "Ürün durumu", durumKutusu);

        aciklamaAlani.setLineWrap(true);
        aciklamaAlani.setWrapStyleWord(true);

        form.add(new JLabel("Ürün açıklaması"));

        JScrollPane aciklamaKaydirma =
            new JScrollPane(aciklamaAlani);

        aciklamaKaydirma.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 100)
        );

        form.add(aciklamaKaydirma);
        form.add(Box.createVerticalStrut(15));

        form.add(new JLabel(
            "Ödeme: Kampüste buluşma ve elden ödeme"
        ));

        form.add(Box.createVerticalStrut(15));

        JButton yayinlaButonu =
            new JButton("İlanı yayınla");

        yayinlaButonu.setBackground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        yayinlaButonu.setForeground(RenkPaleti.BEYAZ);

        yayinlaButonu.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 45)
        );

        yayinlaButonu.addActionListener(
            e -> formuKontrolEt()
        );

        form.add(yayinlaButonu);

        for (Component bilesen : form.getComponents()) {

            if (bilesen instanceof JComponent jc) {
                jc.setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }

        JScrollPane kaydirma = new JScrollPane(form);

        kaydirma.setBorder(null);
        kaydirma.getVerticalScrollBar()
            .setUnitIncrement(16);

        setContentPane(kaydirma);
    }

    private void alanEkle(
            JPanel panel, String baslik, JComponent alan) {

        panel.add(new JLabel(baslik));
        panel.add(Box.createVerticalStrut(5));

        alan.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 40)
        );

        alan.setPreferredSize(new Dimension(500, 40));

        panel.add(alan);
        panel.add(Box.createVerticalStrut(12));
    }

    private void fotografSec() {

        JFileChooser secici = new JFileChooser();

        secici.setMultiSelectionEnabled(true);
        secici.setAcceptAllFileFilterUsed(false);

        secici.setFileFilter(
            new FileNameExtensionFilter(
                "Fotoğraf dosyaları", "jpg", "jpeg", "png"
            )
        );

        if (secici.showOpenDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File[] secilenler = secici.getSelectedFiles();

        if (secilenler.length < 1
                || secilenler.length > 3) {

            JOptionPane.showMessageDialog(
                this, "En fazla 3 fotoğraf seçebilirsiniz."
            );

            return;
        }

        for (File dosya : secilenler) {

            if (!dosya.isFile()
                    || dosya.length() > 5 * 1024 * 1024) {

                JOptionPane.showMessageDialog(
                    this, "Her fotoğraf en fazla 5 MB olabilir."
                );

                return;
            }

            try {

                if (ImageIO.read(dosya) == null) {
                    throw new Exception();
                }

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                    this, "Geçersiz fotoğraf dosyası."
                );

                return;
            }
        }

        fotograflar = secilenler;

        fotograflariGoster();
    }

    private void fotograflariGoster() {

        fotografPaneli.removeAll();

        for (int i = 0; i < 3; i++) {

            JLabel kutu = new JLabel(
                "Fotoğraf " + (i + 1),
                SwingConstants.CENTER
            );

            kutu.setOpaque(true);
            kutu.setBackground(RenkPaleti.BEJ);

            kutu.setBorder(
                BorderFactory.createLineBorder(
                    RenkPaleti.KAHVERENGI
                )
            );

            if (i < fotograflar.length) {

                ImageIcon resim = new ImageIcon(
                    fotograflar[i].getAbsolutePath()
                );

                double oran = Math.min(
                    160.0 / resim.getIconWidth(),
                    110.0 / resim.getIconHeight()
                );

                Image kucukResim =
                    resim.getImage().getScaledInstance(
                        Math.max(1, (int)
                            (resim.getIconWidth() * oran)),
                        Math.max(1, (int)
                            (resim.getIconHeight() * oran)),
                        Image.SCALE_SMOOTH
                    );

                kutu.setText("");
                kutu.setIcon(new ImageIcon(kucukResim));
            }

            fotografPaneli.add(kutu);
        }

        fotografPaneli.revalidate();
        fotografPaneli.repaint();
    }

    private void formuKontrolEt() {

        if (fotograflar.length == 0) {
            uyari("En az bir fotoğraf seçmelisiniz.");
            return;
        }

        String baslik = baslikAlani.getText().trim();

        if (baslik.isEmpty() || baslik.length() > 100) {
            uyari("Başlık 1-100 karakter olmalıdır.");
            return;
        }

        String aciklama = aciklamaAlani.getText().trim();

        if (aciklama.isEmpty()
                || aciklama.length() > 2000) {

            uyari("Açıklama 1-2000 karakter olmalıdır.");
            return;
        }

        try {

            BigDecimal fiyat = new BigDecimal(
                fiyatAlani.getText().trim().replace(',', '.')
            );

            if (fiyat.signum() <= 0
                    || fiyat.scale() > 2
                    || fiyat.compareTo(
                        new BigDecimal("99999999.99")
                    ) > 0) {

                uyari("Geçerli bir fiyat giriniz.");
                return;
            }

        } catch (NumberFormatException e) {

            uyari("Fiyat alanına sayı giriniz.");
            return;
        }

        JOptionPane.showMessageDialog(
            this,
            "İlan bilgileri geçerli!\n"
            + "Veritabanı bağlantısı henüz eklenmedi."
        );
    }

    private void uyari(String mesaj) {

        JOptionPane.showMessageDialog(
            this,
            mesaj,
            "Eksik veya hatalı bilgi",
            JOptionPane.WARNING_MESSAGE
        );
    }
}