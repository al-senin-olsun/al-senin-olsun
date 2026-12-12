package arayuz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class RezervasyonlarimEkrani extends JDialog {
    private static final Color KREM = new Color(0xFAF3E8);
    private static final Color BEJ = new Color(0xD9B99B);
    private static final Color KAHVERENGI = new Color(0x96704E);
    private static final Color KOYU = new Color(0x50392B);
    private static final Color YESIL = new Color(0x38754A);
    private static final Color KIRMIZI = new Color(0xB64040);

    public enum Durum {
        AKTIF("Rezerve edildi"), TAMAMLANDI("Tamamlandı"), IPTAL_EDILDI("İptal edildi");
        private final String etiket;
        Durum(String etiket) { this.etiket = etiket; }
        public String getEtiket() { return etiket; }
    }

    public record RezervasyonBilgisi(int id, String baslik, BigDecimal fiyat,
            String karsiTaraf, boolean saticiyim, Durum durum) {}

    private final List<RezervasyonBilgisi> rezervasyonlar;
    private final java.util.function.IntPredicate iptalIslemi;

    public RezervasyonlarimEkrani(JFrame owner, List<RezervasyonBilgisi> rezervasyonlar) {
        this(owner, rezervasyonlar, null);
    }

    public RezervasyonlarimEkrani(JFrame owner, List<RezervasyonBilgisi> rezervasyonlar,
            java.util.function.IntPredicate iptalIslemi) {
        super(owner, "Al Senin Olsun | Rezervasyonlarım", true);
        this.iptalIslemi = iptalIslemi;
        this.rezervasyonlar = new java.util.ArrayList<>(rezervasyonlar);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(650, 450));
        arayuzuOlustur();
        setLocationRelativeTo(owner);
    }

    private void arayuzuOlustur() {
        JPanel ana = new JPanel(new BorderLayout(0, 16));
        ana.setBackground(KREM);
        ana.setBorder(new EmptyBorder(24, 30, 24, 30));
        JPanel ust = new JPanel();
        ust.setOpaque(false);
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));
        ust.add(etiket("Rezervasyonlarım", 30, true, KOYU));
        ust.add(Box.createVerticalStrut(8));
        ust.add(etiket("Kabul edilen satın alma taleplerini takip et.", 15, false, KAHVERENGI));
        ust.add(Box.createVerticalStrut(6));
        ust.add(etiket("Rezervasyon ödeme veya teslimat yapıldığı anlamına gelmez.", 13, false, KOYU));
        ana.add(ust, BorderLayout.NORTH);

        List<RezervasyonBilgisi> aktif = rezervasyonlar.stream()
                .filter(r -> r.durum() == Durum.AKTIF).toList();
        List<RezervasyonBilgisi> gecmis = rezervasyonlar.stream()
                .filter(r -> r.durum() != Durum.AKTIF).toList();
        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Aktif rezervasyonlar (" + aktif.size() + ")",
                listeOlustur(aktif, "Henüz aktif rezervasyonun yok."));
        sekmeler.addTab("Geçmiş (" + gecmis.size() + ")",
                listeOlustur(gecmis, "Henüz tamamlanan veya iptal edilen rezervasyonun yok."));
        ana.add(sekmeler, BorderLayout.CENTER);

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        alt.setOpaque(false);
        JButton kapat = new JButton("Ana Sayfaya Dön");
        kapat.setBackground(KOYU);
        kapat.setForeground(Color.WHITE);
        kapat.addActionListener(e -> dispose());
        alt.add(kapat);
        ana.add(alt, BorderLayout.SOUTH);
        setContentPane(ana);
    }

    private JScrollPane listeOlustur(List<RezervasyonBilgisi> kayitlar, String bosMesaj) {
        JPanel liste = new JPanel();
        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        liste.setBackground(KREM);
        liste.setBorder(new EmptyBorder(12, 12, 12, 12));
        if (kayitlar.isEmpty()) {
            liste.add(etiket(bosMesaj, 16, true, KAHVERENGI));
        } else {
            for (RezervasyonBilgisi kayit : kayitlar) {
                liste.add(kartOlustur(kayit));
                liste.add(Box.createVerticalStrut(12));
            }
        }
        JPanel alan = new JPanel(new BorderLayout());
        alan.setBackground(KREM);
        alan.add(liste, BorderLayout.NORTH);
        JScrollPane kaydirma = new JScrollPane(alan);
        kaydirma.setBorder(BorderFactory.createEmptyBorder());
        kaydirma.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kaydirma.getVerticalScrollBar().setUnitIncrement(16);
        return kaydirma;
    }

    private JPanel kartOlustur(RezervasyonBilgisi kayit) {
        JPanel kart = new JPanel();
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.setBackground(Color.WHITE);
        kart.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BEJ),
                new EmptyBorder(16, 18, 16, 18)));
        NumberFormat para = NumberFormat.getNumberInstance(Locale.forLanguageTag("tr-TR"));
        para.setMinimumFractionDigits(2);
        para.setMaximumFractionDigits(2);
        kart.add(etiket(kayit.baslik(), 20, true, KOYU));
        kart.add(Box.createVerticalStrut(5));
        kart.add(etiket(para.format(kayit.fiyat()) + " TL", 18, true, KAHVERENGI));
        kart.add(Box.createVerticalStrut(5));
        kart.add(etiket("Rolün: " + (kayit.saticiyim() ? "Satıcı" : "Alıcı"), 14, false, KOYU));
        kart.add(etiket((kayit.saticiyim() ? "Alıcı: " : "Satıcı: ") + kayit.karsiTaraf(), 14, false, KOYU));
        kart.add(Box.createVerticalStrut(8));
        Color renk = switch (kayit.durum()) {
            case AKTIF, TAMAMLANDI -> YESIL;
            case IPTAL_EDILDI -> KIRMIZI;
        };
        kart.add(etiket("Durum: " + kayit.durum().getEtiket(), 15, true, renk));
        if (kayit.durum() == Durum.AKTIF) {
            kart.add(Box.createVerticalStrut(6));
            kart.add(etiket("Sonraki adım: Kampüste buluşma ve elden ödeme.", 13, false, KAHVERENGI));
            if (iptalIslemi != null) {
                JButton iptal = new JButton("Rezervasyonu İptal Et");
                iptal.setForeground(KIRMIZI);
                iptal.addActionListener(e -> {
                    if (JOptionPane.showConfirmDialog(this, "Rezervasyonu iptal etmek istiyor musun?",
                            "Rezervasyon iptali", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                    if (!iptalIslemi.test(kayit.id())) {
                        JOptionPane.showMessageDialog(this, "İptal edilemedi. Teslimat onayı verilmiş veya durum değişmiş olabilir.");
                        return;
                    }
                    int i = rezervasyonlar.indexOf(kayit);
                    if (i >= 0) rezervasyonlar.set(i, new RezervasyonBilgisi(kayit.id(), kayit.baslik(),
                        kayit.fiyat(), kayit.karsiTaraf(), kayit.saticiyim(), Durum.IPTAL_EDILDI));
                    arayuzuOlustur(); revalidate(); repaint();
                });
                kart.add(iptal);
            }
        }
        return kart;
    }

    private static JLabel etiket(String metin, int boyut, boolean kalin, Color renk) {
        JLabel etiket = new JLabel(metin);
        etiket.setFont(new Font("Segoe UI", kalin ? Font.BOLD : Font.PLAIN, boyut));
        etiket.setForeground(renk);
        etiket.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiket;
    }
}
