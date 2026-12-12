package arayuz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiPredicate;

public class TaleplerimEkrani extends JDialog {

    private static final Color KREM = new Color(0xFAF3E8);
    private static final Color BEJ = new Color(0xD9B99B);
    private static final Color KAHVERENGI = new Color(0x96704E);
    private static final Color KOYU = new Color(0x50392B);
    private static final Color YESIL = new Color(0x38754A);
    private static final Color KIRMIZI = new Color(0xB64040);

    public enum Durum {
        BEKLEMEDE("Beklemede"),
        ONAYLANDI("Onaylandı"),
        REDDEDILDI("Reddedildi"),
        IPTAL_EDILDI("İptal edildi");

        private final String etiket;

        Durum(String etiket) { this.etiket = etiket; }

        public String getEtiket() { return etiket; }
    }

    public record TalepBilgisi(
            int id,
            String baslik,
            BigDecimal fiyat,
            String karsiTaraf,
            Durum durum,
            boolean gelen
    ) {
        public TalepBilgisi durumDegistir(Durum yeniDurum) {
            return new TalepBilgisi(id, baslik, fiyat,
                    karsiTaraf, yeniDurum, gelen);
        }
    }

    private final List<TalepBilgisi> talepler;
    private final BiPredicate<Integer, Durum> durumIslemi;
    private final JPanel gelenPanel = yeniListePaneli();
    private final JPanel gidenPanel = yeniListePaneli();
    private final JTabbedPane sekmeler = new JTabbedPane();

    public TaleplerimEkrani(JFrame owner, List<TalepBilgisi> talepler,
                           BiPredicate<Integer, Durum> durumIslemi) {
        super(owner, "Al Senin Olsun | Taleplerim", true);
        this.talepler = new ArrayList<>(talepler);
        this.durumIslemi = durumIslemi;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(650, 450));
        setLocationRelativeTo(owner);
        arayuzuOlustur();
        listeyiYenile();
    }

    private static JPanel yeniListePaneli() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(KREM);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        return panel;
    }

    private JScrollPane kaydirmaPaneli(JPanel liste) {
        JPanel alan = new JPanel(new BorderLayout());
        alan.setBackground(KREM);
        alan.add(liste, BorderLayout.NORTH);
        JScrollPane kaydirma = new JScrollPane(alan);
        kaydirma.setBorder(BorderFactory.createEmptyBorder());
        kaydirma.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kaydirma.getVerticalScrollBar().setUnitIncrement(16);
        return kaydirma;
    }

    private void arayuzuOlustur() {
        JPanel anaPanel = new JPanel(new BorderLayout(0, 16));
        anaPanel.setBackground(KREM);
        anaPanel.setBorder(new EmptyBorder(24, 30, 24, 30));

        JPanel ust = new JPanel();
        ust.setOpaque(false);
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));
        JLabel baslik = etiket("Taleplerim", 30, true, KOYU);
        JLabel aciklama = etiket("Satın alma taleplerini buradan takip et.",
                15, false, KAHVERENGI);
        ust.add(baslik);
        ust.add(Box.createVerticalStrut(8));
        ust.add(aciklama);
        anaPanel.add(ust, BorderLayout.NORTH);

        sekmeler.addTab("Gelen talepler", kaydirmaPaneli(gelenPanel));
        sekmeler.addTab("Giden talepler", kaydirmaPaneli(gidenPanel));
        anaPanel.add(sekmeler, BorderLayout.CENTER);

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        alt.setOpaque(false);
        JButton kapat = buton("Ana Sayfaya Dön", KOYU);
        kapat.addActionListener(e -> dispose());
        alt.add(kapat);
        anaPanel.add(alt, BorderLayout.SOUTH);
        setContentPane(anaPanel);
    }

    private void listeyiYenile() {
        gelenPanel.removeAll();
        gidenPanel.removeAll();
        int gelen = 0;
        int giden = 0;
        for (TalepBilgisi talep : talepler) {
            JPanel panel = talep.gelen() ? gelenPanel : gidenPanel;
            panel.add(talepKarti(talep));
            panel.add(Box.createVerticalStrut(12));
            if (talep.gelen()) gelen++; else giden++;
        }
        if (gelen == 0) gelenPanel.add(bosMesaj("Henüz gelen talebin yok."));
        if (giden == 0) gidenPanel.add(bosMesaj("Henüz satın alma talebi göndermedin."));
        sekmeler.setTitleAt(0, "Gelen talepler (" + gelen + ")");
        sekmeler.setTitleAt(1, "Giden talepler (" + giden + ")");
        gelenPanel.revalidate();
        gelenPanel.repaint();
        gidenPanel.revalidate();
        gidenPanel.repaint();
    }

    private JPanel talepKarti(TalepBilgisi talep) {
        JPanel kart = new JPanel(new BorderLayout(12, 12));
        kart.setBackground(Color.WHITE);
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BEJ), new EmptyBorder(14, 16, 14, 16)));

        JPanel bilgi = new JPanel();
        bilgi.setOpaque(false);
        bilgi.setLayout(new BoxLayout(bilgi, BoxLayout.Y_AXIS));
        NumberFormat para = NumberFormat.getNumberInstance(Locale.forLanguageTag("tr-TR"));
        para.setMinimumFractionDigits(2);
        para.setMaximumFractionDigits(2);
        bilgi.add(etiket(talep.baslik(), 19, true, KOYU));
        bilgi.add(Box.createVerticalStrut(5));
        bilgi.add(etiket(para.format(talep.fiyat()) + " TL", 18, true, KAHVERENGI));
        bilgi.add(Box.createVerticalStrut(5));
        bilgi.add(etiket((talep.gelen() ? "Alıcı: " : "Satıcı: ") + talep.karsiTaraf(),
                14, false, KOYU));
        bilgi.add(Box.createVerticalStrut(5));
        Color durumRengi = switch (talep.durum()) {
            case ONAYLANDI -> YESIL;
            case REDDEDILDI, IPTAL_EDILDI -> KIRMIZI;
            case BEKLEMEDE -> KAHVERENGI;
        };
        bilgi.add(etiket("Durum: " + talep.durum().getEtiket(), 14, true, durumRengi));
        kart.add(bilgi, BorderLayout.CENTER);

        if (talep.durum() == Durum.BEKLEMEDE) {
            JPanel islemler = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            islemler.setOpaque(false);
            if (talep.gelen()) {
                JButton kabul = buton("Kabul Et", YESIL);
                kabul.addActionListener(e -> durumDegistir(talep, Durum.ONAYLANDI));
                JButton ret = buton("Reddet", KIRMIZI);
                ret.addActionListener(e -> durumDegistir(talep, Durum.REDDEDILDI));
                islemler.add(kabul);
                islemler.add(ret);
            } else {
                JButton iptal = buton("Talebi İptal Et", KIRMIZI);
                iptal.addActionListener(e -> durumDegistir(talep, Durum.IPTAL_EDILDI));
                islemler.add(iptal);
            }
            kart.add(islemler, BorderLayout.SOUTH);
        }
        return kart;
    }

    private void durumDegistir(TalepBilgisi talep, Durum yeniDurum) {
        int secim = JOptionPane.showConfirmDialog(this,
                "Talep durumunu '" + yeniDurum.getEtiket() + "' olarak değiştirmek istiyor musun?",
                "Talep işlemi", JOptionPane.YES_NO_OPTION);
        if (secim != JOptionPane.YES_OPTION) return;
        if (!durumIslemi.test(talep.id(), yeniDurum)) {
            JOptionPane.showMessageDialog(this, "Talep işlemi gerçekleştirilemedi.",
                    "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }
        for (int i = 0; i < talepler.size(); i++) {
            if (talepler.get(i).id() == talep.id()) {
                talepler.set(i, talep.durumDegistir(yeniDurum));
                break;
            }
        }
        listeyiYenile();
    }

    private static JLabel etiket(String metin, int boyut, boolean kalin, Color renk) {
        JLabel etiket = new JLabel(metin);
        etiket.setFont(new Font("Segoe UI", kalin ? Font.BOLD : Font.PLAIN, boyut));
        etiket.setForeground(renk);
        return etiket;
    }

    private static JLabel bosMesaj(String mesaj) {
        JLabel etiket = etiket(mesaj, 18, true, KAHVERENGI);
        etiket.setBorder(new EmptyBorder(24, 8, 24, 8));
        return etiket;
    }

    private static JButton buton(String metin, Color renk) {
        JButton buton = new JButton(metin);
        buton.setBackground(renk);
        buton.setForeground(Color.WHITE);
        buton.setFocusPainted(false);
        buton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return buton;
    }
}
