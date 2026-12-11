package arayuz;

import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.IntPredicate;

import javax.swing.*;

import arayuz.bilesen.IlanKarti;
import arayuz.tema.RenkPaleti;

public class IlanlarimEkrani extends JFrame {

    // Ekrana aktarilacak ilan bilgileri
    public record IlanBilgisi(
        int id,
        String baslik,
        BigDecimal fiyat,
        String kategori,
        String urunDurumu,
        String aciklama,
        String ilanDurumu,
        String saticiBasHarfleri,
        String bolum,
        List<String> fotografYollari
    ) {}

    private final List<IlanBilgisi> ilanlar;

    private final List<String> kategoriler;

    private final Predicate<IlanBilgisi>
        guncellemeIslemi;

    private final IntPredicate kaldirmaIslemi;

    private final JPanel listePaneli =
        new JPanel(new GridLayout(0, 2, 15, 15));

    private final JLabel sayacEtiketi =
        new JLabel();

    private final JComboBox<String> filtreKutusu =
        new JComboBox<>(new String[]{
            "Tümü",
            "Yayında",
            "Satıldı",
            "Kaldırıldı"
        });

    public IlanlarimEkrani(
            JFrame sahibi,
            List<IlanBilgisi> ilanlar,
            List<String> kategoriler,
            Predicate<IlanBilgisi> guncellemeIslemi,
            IntPredicate kaldirmaIslemi) {

        super("Al Senin Olsun | İlanlarım");

        this.ilanlar = new ArrayList<>(ilanlar);
        this.kategoriler = List.copyOf(kategoriler);
        this.guncellemeIslemi = guncellemeIslemi;
        this.kaldirmaIslemi = kaldirmaIslemi;

        setSize(900, 700);
        setMinimumSize(new Dimension(740, 550));
        setLocationRelativeTo(sahibi);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel anaPanel = new JPanel(
            new BorderLayout(15, 15)
        );

        anaPanel.setBackground(RenkPaleti.KREM);

        anaPanel.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 20, 20
            )
        );

        // Ust baslik
        JPanel ustPanel = new JPanel();

        ustPanel.setLayout(
            new BoxLayout(ustPanel, BoxLayout.Y_AXIS)
        );

        ustPanel.setOpaque(false);

        JLabel baslik = new JLabel("İlanlarım");

        baslik.setFont(
            new Font("Segoe UI", Font.BOLD, 28)
        );

        baslik.setForeground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        ustPanel.add(baslik);

        ustPanel.add(Box.createVerticalStrut(8));

        ustPanel.add(sayacEtiketi);

        ustPanel.add(Box.createVerticalStrut(15));

        // Filtreleme alani
        JPanel filtrePaneli = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        filtrePaneli.setOpaque(false);

        filtrePaneli.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        filtrePaneli.add(
            new JLabel("İlan durumu: ")
        );

        filtrePaneli.add(filtreKutusu);

        filtreKutusu.addActionListener(
            e -> ilanlariGoster()
        );

        ustPanel.add(filtrePaneli);

        anaPanel.add(ustPanel, BorderLayout.NORTH);

        // Ilanlarin listelenecegi alan
        listePaneli.setOpaque(false);

        JPanel listeAlani = new JPanel(
            new BorderLayout()
        );

        listeAlani.setBackground(RenkPaleti.KREM);

        listeAlani.add(
            listePaneli, BorderLayout.NORTH
        );

        JScrollPane kaydirma =
            new JScrollPane(listeAlani);

        kaydirma.setBorder(null);

        kaydirma.getVerticalScrollBar()
                 .setUnitIncrement(16);

        anaPanel.add(
            kaydirma, BorderLayout.CENTER
        );

        JButton kapatButonu =
            new JButton("Kapat");

        kapatButonu.addActionListener(
            e -> dispose()
        );

        anaPanel.add(
            kapatButonu, BorderLayout.SOUTH
        );

        setContentPane(anaPanel);

        ilanlariGoster();
    }

    // Ilanlari filtreleyerek goster
    private void ilanlariGoster() {

        listePaneli.removeAll();

        long aktif = ilanlar.stream()
            .filter(i -> i.ilanDurumu().equals("AKTIF"))
            .count();

        long satildi = ilanlar.stream()
            .filter(i -> i.ilanDurumu().equals("SATILDI"))
            .count();

        long kaldirildi = ilanlar.stream()
            .filter(i -> i.ilanDurumu().equals("KALDIRILDI"))
            .count();

        sayacEtiketi.setText(
            "Yayında: " + aktif
            + "     |     Satıldı: " + satildi
            + "     |     Kaldırıldı: " + kaldirildi
        );

        String filtre =
            (String) filtreKutusu.getSelectedItem();

        for (IlanBilgisi ilan : ilanlar) {

            if (!"Tümü".equals(filtre)
                    && !durumAdi(ilan.ilanDurumu())
                            .equals(filtre)) {
                continue;
            }

            listePaneli.add(kartOlustur(ilan));
        }

        if (listePaneli.getComponentCount() == 0) {

            listePaneli.add(
                new JLabel(
                    "Bu durumda ilan bulunmuyor."
                )
            );
        }

        listePaneli.revalidate();
        listePaneli.repaint();
    }

    // Her ilana ozel kart ve butonlar
    private JPanel kartOlustur(IlanBilgisi ilan) {

        JPanel panel = new JPanel(
            new BorderLayout(0, 8)
        );

        panel.setOpaque(false);

        JLabel durum = new JLabel(
            durumAdi(ilan.ilanDurumu())
        );

        durum.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        durum.setForeground(
            ilan.ilanDurumu().equals("AKTIF")
            ? RenkPaleti.BASARILI
            : RenkPaleti.KAHVERENGI
        );

        panel.add(durum, BorderLayout.NORTH);

        String kapakFotografi =
            ilan.fotografYollari().isEmpty()
            ? null
            : ilan.fotografYollari().get(0);

        // Asama 41'de yazdigimiz urun karti
        IlanKarti kart = new IlanKarti(
            ilan.baslik(),
            ilan.fiyat(),
            ilan.kategori(),
            ilan.urunDurumu(),
            ilan.saticiBasHarfleri(),
            ilan.bolum(),
            kapakFotografi,
            () -> detayAc(ilan)
        );

        panel.add(kart, BorderLayout.CENTER);

        JPanel butonlar = new JPanel(
            new GridLayout(1, 2, 8, 0)
        );

        butonlar.setOpaque(false);

        JButton duzenleButonu =
            new JButton("Düzenle");

        JButton kaldirButonu =
            new JButton("Yayından kaldır");

        kaldirButonu.setForeground(
            RenkPaleti.HATA
        );

        boolean aktifMi =
            ilan.ilanDurumu().equals("AKTIF");

        duzenleButonu.setEnabled(aktifMi);
        kaldirButonu.setEnabled(aktifMi);

        duzenleButonu.addActionListener(
            e -> ilanDuzenle(ilan)
        );

        kaldirButonu.addActionListener(
            e -> ilaniKaldir(ilan)
        );

        butonlar.add(duzenleButonu);
        butonlar.add(kaldirButonu);

        panel.add(butonlar, BorderLayout.SOUTH);

        return panel;
    }

    // Asama 42'de yazdigimiz detay ekrani
    private void detayAc(IlanBilgisi ilan) {

        IlanDetayEkrani detay =
            new IlanDetayEkrani(
                this,
                ilan.baslik(),
                ilan.fiyat(),
                ilan.kategori(),
                ilan.urunDurumu(),
                ilan.aciklama(),
                ilan.saticiBasHarfleri(),
                ilan.bolum(),
                ilan.fotografYollari()
            );

        detay.setVisible(true);
    }

    // Ilan duzenleme penceresi
    private void ilanDuzenle(IlanBilgisi ilan) {

        JTextField baslikAlani =
            new JTextField(ilan.baslik());

        JTextField fiyatAlani =
            new JTextField(
                ilan.fiyat().toPlainString()
            );

        JTextArea aciklamaAlani =
            new JTextArea(ilan.aciklama(), 5, 25);

        aciklamaAlani.setLineWrap(true);
        aciklamaAlani.setWrapStyleWord(true);

        JComboBox<String> kategoriKutusu =
            new JComboBox<>(
                kategoriler.toArray(new String[0])
            );

        kategoriKutusu.setSelectedItem(
            ilan.kategori()
        );

        JComboBox<String> durumKutusu =
            new JComboBox<>(new String[]{
                "Sıfır",
                "Az kullanılmış",
                "İyi",
                "Yıpranmış"
            });

        durumKutusu.setSelectedItem(
            ilan.urunDurumu()
        );

        JPanel form = new JPanel();

        form.setLayout(
            new BoxLayout(form, BoxLayout.Y_AXIS)
        );

        form.add(new JLabel("Başlık"));
        form.add(baslikAlani);

        form.add(Box.createVerticalStrut(8));

        form.add(new JLabel("Fiyat (TL)"));
        form.add(fiyatAlani);

        form.add(Box.createVerticalStrut(8));

        form.add(new JLabel("Kategori"));
        form.add(kategoriKutusu);

        form.add(Box.createVerticalStrut(8));

        form.add(new JLabel("Ürün durumu"));
        form.add(durumKutusu);

        form.add(Box.createVerticalStrut(8));

        form.add(new JLabel("Açıklama"));

        form.add(
            new JScrollPane(aciklamaAlani)
        );

        while (true) {

            int secim = JOptionPane.showConfirmDialog(
                this,
                form,
                "İlanı düzenle",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (secim != JOptionPane.OK_OPTION) {
                return;
            }

            String baslik =
                baslikAlani.getText().trim();

            String aciklama =
                aciklamaAlani.getText().trim();

            BigDecimal fiyat;

            try {

                fiyat = new BigDecimal(
                    fiyatAlani.getText()
                        .trim()
                        .replace(',', '.')
                );

            } catch (NumberFormatException e) {

                uyari("Geçerli bir fiyat giriniz.");
                continue;
            }

            if (baslik.isEmpty()
                    || baslik.length() > 100
                    || aciklama.isEmpty()
                    || aciklama.length() > 2000
                    || fiyat.signum() <= 0
                    || fiyat.stripTrailingZeros().scale() > 2
                    || fiyat.compareTo(
                        new BigDecimal("99999999.99")
                    ) > 0
                    || kategoriKutusu.getSelectedItem() == null
                    || durumKutusu.getSelectedItem() == null) {

                uyari("İlan bilgilerini kontrol ediniz.");
                continue;
            }

            IlanBilgisi yeniIlan = new IlanBilgisi(
                ilan.id(),
                baslik,
                fiyat,
                (String) kategoriKutusu.getSelectedItem(),
                (String) durumKutusu.getSelectedItem(),
                aciklama,
                ilan.ilanDurumu(),
                ilan.saticiBasHarfleri(),
                ilan.bolum(),
                ilan.fotografYollari()
            );

            if (!guncellemeIslemi.test(yeniIlan)) {

                uyari("İlan güncellenemedi.");
                return;
            }

            ilanlar.set(
                ilanlar.indexOf(ilan),
                yeniIlan
            );

            ilanlariGoster();

            JOptionPane.showMessageDialog(
                this,
                "İlan başarıyla güncellendi."
            );

            return;
        }
    }

    // Ilani yayindan kaldir
    private void ilaniKaldir(IlanBilgisi ilan) {

        int secim = JOptionPane.showConfirmDialog(
            this,
            "Bu ilanı yayından kaldırmak istiyor musunuz?",
            "Yayından kaldır",
            JOptionPane.YES_NO_OPTION
        );

        if (secim != JOptionPane.YES_OPTION) {
            return;
        }

        if (!kaldirmaIslemi.test(ilan.id())) {

            uyari("İlan kaldırılamadı.");
            return;
        }

        IlanBilgisi yeniIlan = new IlanBilgisi(
            ilan.id(),
            ilan.baslik(),
            ilan.fiyat(),
            ilan.kategori(),
            ilan.urunDurumu(),
            ilan.aciklama(),
            "KALDIRILDI",
            ilan.saticiBasHarfleri(),
            ilan.bolum(),
            ilan.fotografYollari()
        );

        ilanlar.set(
            ilanlar.indexOf(ilan),
            yeniIlan
        );

        ilanlariGoster();
    }

    // SQL durum isimlerini Turkce goster
    private String durumAdi(String durum) {

        return switch (durum) {
            case "AKTIF" -> "Yayında";
            case "SATILDI" -> "Satıldı";
            case "KALDIRILDI" -> "Kaldırıldı";
            default -> "Bilinmiyor";
        };
    }

    private void uyari(String mesaj) {

        JOptionPane.showMessageDialog(
            this,
            mesaj,
            "Uyarı",
            JOptionPane.WARNING_MESSAGE
        );
    }
}