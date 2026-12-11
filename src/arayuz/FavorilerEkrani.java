package arayuz;
import arayuz.bilesen.IlanKarti;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;

public class FavorilerEkrani extends JDialog {

    private static final Color KREM = new Color(0xFAF3E8);
    private static final Color BEJ = new Color(0xD9B99B);
    private static final Color KAHVERENGI = new Color(0x96704E);
    private static final Color KOYU_KAHVERENGI = new Color(0x50392B);
    private static final Color HATA = new Color(0xB64040);

    private final List<FavoriIlan> favoriler;
    private final IntConsumer detayIslemi;
    private final IntPredicate kaldirmaIslemi;

    private JPanel listePaneli;
    private JLabel sayacEtiketi;

    public record FavoriIlan(
            int id,
            String baslik,
            BigDecimal fiyat,
            String kategori,
            String urunDurumu,
            String saticiBasHarfleri,
            String bolum,
            String fotografYolu
    ) {}

    public FavorilerEkrani(
            JFrame owner,
            List<FavoriIlan> favoriler,
            IntConsumer detayIslemi,
            IntPredicate kaldirmaIslemi
    ) {
        super(owner, "Al Senin Olsun | Favorilerim", true);

        this.favoriler = new ArrayList<>(favoriler);
        this.detayIslemi = detayIslemi;
        this.kaldirmaIslemi = kaldirmaIslemi;

        setSize(950, 720);
        setMinimumSize(new Dimension(750, 550));
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        arayuzuOlustur();
        favorileriListele();
    }

    private void arayuzuOlustur() {

        JPanel anaPanel = new JPanel(new BorderLayout(0, 15));
        anaPanel.setBackground(KREM);
        anaPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel baslikPaneli = new JPanel();
        baslikPaneli.setLayout(
                new BoxLayout(baslikPaneli, BoxLayout.Y_AXIS)
        );
        baslikPaneli.setOpaque(false);

        JLabel baslik = new JLabel("Favorilerim");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 30));
        baslik.setForeground(KOYU_KAHVERENGI);

        JLabel aciklama = new JLabel(
                "Beğendiğin ilanlar burada seni bekliyor."
        );
        aciklama.setFont(new Font("SansSerif", Font.PLAIN, 15));
        aciklama.setForeground(KAHVERENGI);

        sayacEtiketi = new JLabel();
        sayacEtiketi.setForeground(KAHVERENGI);
        sayacEtiketi.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        baslikPaneli.add(baslik);
        baslikPaneli.add(Box.createVerticalStrut(8));
        baslikPaneli.add(aciklama);
        baslikPaneli.add(Box.createVerticalStrut(15));
        baslikPaneli.add(sayacEtiketi);

        anaPanel.add(baslikPaneli, BorderLayout.NORTH);

        listePaneli = new JPanel(new BorderLayout());
        listePaneli.setBackground(KREM);

        JScrollPane scrollPane = new JScrollPane(listePaneli);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(KREM);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        anaPanel.add(scrollPane, BorderLayout.CENTER);

        JButton kapatButonu = new JButton("Ana Sayfaya Dön");
        kapatButonu.setBackground(KOYU_KAHVERENGI);
        kapatButonu.setForeground(Color.WHITE);
        kapatButonu.setFocusPainted(false);
        kapatButonu.addActionListener(e -> dispose());

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        altPanel.setOpaque(false);
        altPanel.add(kapatButonu);

        anaPanel.add(altPanel, BorderLayout.SOUTH);

        setContentPane(anaPanel);
    }

    private void favorileriListele() {

        listePaneli.removeAll();

        sayacEtiketi.setText(
                favoriler.size() + " favori ilan"
        );

        if (favoriler.isEmpty()) {

            listePaneli.add(
                    bosEkranOlustur(),
                    BorderLayout.CENTER
            );

        } else {

            JPanel kartPaneli = new JPanel(
                    new GridLayout(0, 2, 20, 20)
            );

            kartPaneli.setBackground(KREM);
            kartPaneli.setBorder(
                    new EmptyBorder(5, 5, 15, 5)
            );

            for (FavoriIlan ilan : favoriler) {
                kartPaneli.add(favoriKartiOlustur(ilan));
            }

            if (favoriler.size() % 2 != 0) {
                JPanel bosPanel = new JPanel();
                bosPanel.setOpaque(false);
                kartPaneli.add(bosPanel);
            }

            listePaneli.add(kartPaneli, BorderLayout.NORTH);
        }

        listePaneli.revalidate();
        listePaneli.repaint();
    }

    private JPanel favoriKartiOlustur(FavoriIlan ilan) {

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BEJ),
                new EmptyBorder(12, 12, 12, 12)
        ));

        IlanKarti kart = new IlanKarti(
                ilan.baslik(),
                ilan.fiyat(),
                ilan.kategori(),
                ilan.urunDurumu(),
                ilan.saticiBasHarfleri(),
                ilan.bolum(),
                ilan.fotografYolu(),
                () -> detayIslemi.accept(ilan.id())
        );

        panel.add(kart, BorderLayout.CENTER);

        JButton kaldirButonu = new JButton("Favoriden Kaldır");

        kaldirButonu.setBackground(Color.WHITE);
        kaldirButonu.setForeground(HATA);
        kaldirButonu.setFocusPainted(false);

        kaldirButonu.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        kaldirButonu.addActionListener(
                e -> favoridenKaldir(ilan)
        );

        panel.add(kaldirButonu, BorderLayout.SOUTH);

        return panel;
    }

    private void favoridenKaldir(FavoriIlan ilan) {

        int cevap = JOptionPane.showConfirmDialog(
                this,
                "Bu ilanı favorilerinden kaldırmak istiyor musun?",
                "Favoriden Kaldır",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (cevap != JOptionPane.YES_OPTION) {
            return;
        }

        if (kaldirmaIslemi.test(ilan.id())) {

            favoriler.removeIf(
                    favori -> favori.id() == ilan.id()
            );

            favorileriListele();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "İlan favorilerden kaldırılamadı.",
                    "Hata",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JPanel bosEkranOlustur() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(KREM);

        JPanel icerik = new JPanel();
        icerik.setLayout(
                new BoxLayout(icerik, BoxLayout.Y_AXIS)
        );
        icerik.setOpaque(false);

        JLabel kalp = new JLabel("\u2661");
        kalp.setFont(new Font("SansSerif", Font.PLAIN, 85));
        kalp.setForeground(KAHVERENGI);
        kalp.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel mesaj = new JLabel("Henüz favori ilanın yok.");
        mesaj.setFont(new Font("SansSerif", Font.BOLD, 23));
        mesaj.setForeground(KOYU_KAHVERENGI);
        mesaj.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel aciklama = new JLabel(
                "Beğendiğin ilanları favorilerine ekleyebilirsin."
        );

        aciklama.setForeground(KAHVERENGI);
        aciklama.setAlignmentX(Component.CENTER_ALIGNMENT);

        icerik.add(kalp);
        icerik.add(Box.createVerticalStrut(15));
        icerik.add(mesaj);
        icerik.add(Box.createVerticalStrut(10));
        icerik.add(aciklama);

        panel.add(icerik);

        return panel;
    }
}
