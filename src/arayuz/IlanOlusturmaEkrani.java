package arayuz;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.imageio.ImageIO;

import servis.IlanServisi;
import model.Kategori;
import model.UrunDurumu;

import java.sql.SQLException;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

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
    new Dimension(Integer.MAX_VALUE, 210)
);

fotografPaneli.setPreferredSize(
    new Dimension(600, 210)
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

    if (fotograflar.length >= 3) {
        uyari("En fazla 3 fotoğraf ekleyebilirsiniz.");
        return;
    }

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

    List<File> liste = new ArrayList<>(
        Arrays.asList(fotograflar)
    );

    for (File dosya : secici.getSelectedFiles()) {

        if (liste.contains(dosya)) {
            continue;
        }

        if (!dosya.isFile()
                || dosya.length() > 5L * 1024 * 1024) {

            uyari("Geçersiz dosya veya 5 MB sınırı aşıldı.");
            return;
        }

        try {

            if (ImageIO.read(dosya) == null) {
                uyari("Geçersiz fotoğraf dosyası.");
                return;
            }

        } catch (Exception e) {

            uyari("Fotoğraf okunamadı.");
            return;
        }

        liste.add(dosya);
    }

    if (liste.size() > 3) {
        uyari("Toplamda en fazla 3 fotoğraf ekleyebilirsiniz.");
        return;
    }

    fotograflar = liste.toArray(new File[0]);

    fotograflariGoster();
}

    private void fotograflariGoster() {

    fotografPaneli.removeAll();

    for (int i = 0; i < 3; i++) {

        final int sira = i;

        JPanel kart = new JPanel(
            new BorderLayout(5, 5)
        );

        kart.setBackground(RenkPaleti.BEYAZ);

        kart.setBorder(
            BorderFactory.createLineBorder(
                RenkPaleti.BEJ
            )
        );

        if (i < fotograflar.length) {

            JLabel baslik = new JLabel(
                i == 0 ? "Kapak fotoğrafı"
                       : "Fotoğraf " + (i + 1),
                SwingConstants.CENTER
            );

            kart.add(baslik, BorderLayout.NORTH);

            ImageIcon resim = new ImageIcon(
                fotograflar[i].getAbsolutePath()
            );

            double oran = Math.min(
                150.0 / resim.getIconWidth(),
                105.0 / resim.getIconHeight()
            );

            Image kucukResim =
                resim.getImage().getScaledInstance(
                    Math.max(1, (int)
                        (resim.getIconWidth() * oran)),
                    Math.max(1, (int)
                        (resim.getIconHeight() * oran)),
                    Image.SCALE_SMOOTH
                );

            JLabel gorsel = new JLabel(
                new ImageIcon(kucukResim)
            );

            kart.add(gorsel, BorderLayout.CENTER);

            JPanel butonlar = new JPanel(
                new GridLayout(2, 1, 4, 4)
            );

            JButton kapakButonu =
                new JButton("Kapak yap");

            kapakButonu.setEnabled(i != 0);

            kapakButonu.addActionListener(
                e -> kapakYap(sira)
            );

            JButton silButonu =
                new JButton("Fotoğrafı kaldır");

            silButonu.setBackground(RenkPaleti.HATA);
            silButonu.setForeground(RenkPaleti.BEYAZ);

            silButonu.addActionListener(
                e -> fotografSil(sira)
            );

            butonlar.add(kapakButonu);
            butonlar.add(silButonu);

            kart.add(butonlar, BorderLayout.SOUTH);

        } else {

            JButton ekleButonu =
                new JButton("+ Fotoğraf ekle");

            ekleButonu.setBackground(RenkPaleti.BEJ);
            ekleButonu.setForeground(
                RenkPaleti.KOYU_KAHVERENGI
            );

            ekleButonu.addActionListener(
                e -> fotografSec()
            );

            kart.add(ekleButonu, BorderLayout.CENTER);
        }

        fotografPaneli.add(kart);
    }

    fotografPaneli.revalidate();
    fotografPaneli.repaint();
}

private void kapakYap(int sira) {

    List<File> liste = new ArrayList<>(
        Arrays.asList(fotograflar)
    );

    File secilen = liste.remove(sira);

    liste.add(0, secilen);

    fotograflar = liste.toArray(new File[0]);

    fotograflariGoster();
}
private void fotografSil(int sira) {

    List<File> liste = new ArrayList<>(
        Arrays.asList(fotograflar)
    );

    liste.remove(sira);

    fotograflar = liste.toArray(new File[0]);

    fotograflariGoster();
}

    private void formuKontrolEt() {

    String baslik =
        baslikAlani.getText().trim();

    String aciklama =
        aciklamaAlani.getText().trim();

    String kategoriAdi =
        (String) kategoriKutusu.getSelectedItem();

    String durumAdi =
        (String) durumKutusu.getSelectedItem();

    if (fotograflar == null
            || fotograflar.length == 0) {

        uyari("En az bir fotoğraf ekleyiniz.");
        return;
    }

    if (kategoriAdi == null || durumAdi == null) {

        uyari("Kategori ve ürün durumunu seçiniz.");
        return;
    }

    try {

        BigDecimal fiyat = new BigDecimal(
            fiyatAlani.getText()
                .trim()
                .replace(',', '.')
        );

        IlanServisi servis = new IlanServisi();

        // Secilen kategorinin SQL ID degerini bul
        int kategoriId = 0;

        for (Kategori kategori :
                servis.kategorileriGetir()) {

            if (kategori.getKategoriAdi()
                    .equals(kategoriAdi)) {

                kategoriId =
                    kategori.getKategoriId();

                break;
            }
        }

        if (kategoriId == 0) {

            uyari("Kategori bulunamadı.");
            return;
        }

        // Urun durumunu SQL formatina cevir
        UrunDurumu urunDurumu = switch (durumAdi) {

            case "Sıfır" ->
                UrunDurumu.SIFIR;

            case "Az kullanılmış" ->
                UrunDurumu.AZ_KULLANILMIS;

            case "İyi" ->
                UrunDurumu.IYI;

            case "Yıpranmış" ->
                UrunDurumu.YIPRANMIS;

            default -> throw new IllegalArgumentException(
                "Geçersiz ürün durumu."
            );
        };

        // Gercek ilan kaydi
        int ilanId = servis.ilanOlustur(
            kullanici.getKullaniciId(),
            kategoriId,
            baslik,
            aciklama,
            fiyat,
            urunDurumu,
            List.of(fotograflar)
        );

        JOptionPane.showMessageDialog(
            this,
            "İlanınız başarıyla yayınlandı!\n"
            + "İlan numarası: " + ilanId
        );

        dispose();

    } catch (NumberFormatException e) {

        uyari("Geçerli bir fiyat giriniz.");

    } catch (IllegalArgumentException e) {

        uyari(e.getMessage());

    } catch (IOException e) {

        uyari("Fotoğraflar kaydedilemedi.");

        e.printStackTrace();

    } catch (SQLException e) {

        uyari(
            "Veritabanı işlemi doğrulanamadı. "
            + "Tekrar denemeden önce ilan kaydını kontrol ediniz."
        );

        e.printStackTrace();
    }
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