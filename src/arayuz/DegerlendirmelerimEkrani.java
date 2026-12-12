package arayuz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

public class DegerlendirmelerimEkrani extends JDialog {
    private static final Color KREM = new Color(0xFAF3E8);
    private static final Color BEJ = new Color(0xD9B99B);
    private static final Color KAHVE = new Color(0x96704E);
    private static final Color KOYU = new Color(0x50392B);
    private static final Color YESIL = new Color(0x38754A);
    public static final int YORUM_SINIRI = 500;

    public record Degerlendirme(int puan, String yorum) {
        public Degerlendirme {
            if (puan < 1 || puan > 5) throw new IllegalArgumentException("1-5 arası puan seç.");
            yorum = yorum == null ? "" : yorum.strip();
            if (yorum.length() > YORUM_SINIRI) throw new IllegalArgumentException("Yorum en fazla 500 karakter olabilir.");
        }
    }

    // Listeye yalnizca iki tarafin da onayladigi, tamamlanmis satislar verilir.
    // Kimlik, ilan degil tamamlanan satis/rezervasyon kimligidir.
    public record SatisBilgisi(int id, String baslik, String karsiTaraf,
            boolean saticiyim, Degerlendirme degerlendirme) {
        public SatisBilgisi degerlendir(Degerlendirme yeni) {
            return new SatisBilgisi(id, baslik, karsiTaraf, saticiyim, yeni);
        }
    }

    private final List<SatisBilgisi> satislar;
    private final BiPredicate<Integer, Degerlendirme> kaydetmeIslemi;
    private final JTabbedPane sekmeler = new JTabbedPane();

    public DegerlendirmelerimEkrani(JFrame owner, List<SatisBilgisi> satislar,
            BiPredicate<Integer, Degerlendirme> kaydetmeIslemi) {
        super(owner, "Al Senin Olsun | Değerlendirmelerim (Test modu)", true);
        this.satislar = new ArrayList<>(satislar);
        this.kaydetmeIslemi = kaydetmeIslemi;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(650, 450));
        arayuzuOlustur();
        listeyiYenile();
        setLocationRelativeTo(owner);
    }

    private void arayuzuOlustur() {
        JPanel ana = new JPanel(new BorderLayout(0, 16));
        ana.setBackground(KREM);
        ana.setBorder(new EmptyBorder(24, 30, 24, 30));
        JPanel ust = new JPanel();
        ust.setOpaque(false);
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));
        ust.add(etiket("Değerlendirmelerim", 30, true, KOYU));
        ust.add(Box.createVerticalStrut(8));
        ust.add(etiket("Tamamlanan satışlarda karşı tarafı değerlendir.", 15, false, KAHVE));
        ust.add(etiket("Test modu: Puan ve yorumlar SQL'e kaydedilmez.", 13, false, KOYU));
        ana.add(ust, BorderLayout.NORTH);
        ana.add(sekmeler, BorderLayout.CENTER);
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        alt.setOpaque(false);
        JButton kapat = buton("Ana Sayfaya Dön", KOYU);
        kapat.addActionListener(e -> dispose());
        alt.add(kapat);
        ana.add(alt, BorderLayout.SOUTH);
        setContentPane(ana);
    }

    private void listeyiYenile() {
        int secili = sekmeler.getSelectedIndex();
        List<SatisBilgisi> bekleyen = satislar.stream().filter(s -> s.degerlendirme() == null).toList();
        List<SatisBilgisi> gecmis = satislar.stream().filter(s -> s.degerlendirme() != null).toList();
        sekmeler.removeAll();
        sekmeler.addTab("Değerlendirilecek (" + bekleyen.size() + ")", liste(bekleyen,
                "Henüz değerlendirebileceğin tamamlanmış satış yok."));
        sekmeler.addTab("Değerlendirdiklerim (" + gecmis.size() + ")", liste(gecmis,
                "Henüz değerlendirme yapmadın."));
        if (secili >= 0) sekmeler.setSelectedIndex(secili);
    }

    private JScrollPane liste(List<SatisBilgisi> veriler, String bosMesaj) {
        JPanel liste = new JPanel();
        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        liste.setBackground(KREM);
        liste.setBorder(new EmptyBorder(12, 12, 12, 12));
        if (veriler.isEmpty()) liste.add(etiket(bosMesaj, 16, true, KAHVE));
        for (SatisBilgisi s : veriler) {
            liste.add(kart(s));
            liste.add(Box.createVerticalStrut(12));
        }
        JPanel alan = new JPanel(new BorderLayout());
        alan.setBackground(KREM);
        alan.add(liste, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(alan);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel kart(SatisBilgisi s) {
        JPanel kart = new JPanel(new BorderLayout(8, 12));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.setBackground(Color.WHITE);
        kart.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BEJ),
                new EmptyBorder(16, 18, 16, 18)));
        JPanel bilgi = new JPanel();
        bilgi.setOpaque(false);
        bilgi.setLayout(new BoxLayout(bilgi, BoxLayout.Y_AXIS));
        bilgi.add(etiket(s.baslik(), 20, true, KOYU));
        bilgi.add(etiket((s.saticiyim() ? "Alıcı: " : "Satıcı: ") + s.karsiTaraf(), 15, false, KOYU));
        bilgi.add(etiket("Satış tamamlandı", 14, true, YESIL));
        if (s.degerlendirme() == null) {
            JButton degerlendir = buton("Değerlendir", KOYU);
            degerlendir.addActionListener(e -> formAc(s));
            JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            alt.setOpaque(false);
            alt.add(degerlendir);
            kart.add(alt, BorderLayout.SOUTH);
        } else {
            int puan = s.degerlendirme().puan();
            bilgi.add(etiket("★".repeat(puan) + "☆".repeat(5 - puan) + "  " + puan + "/5", 21, true, KAHVE));
            JTextArea yorum = new JTextArea(s.degerlendirme().yorum().isEmpty() ? "Yorum eklenmedi." : s.degerlendirme().yorum());
            yorum.setEditable(false);
            yorum.setLineWrap(true);
            yorum.setWrapStyleWord(true);
            yorum.setOpaque(false);
            yorum.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            yorum.setForeground(KOYU);
            yorum.setRows(3);
            yorum.setAlignmentX(Component.LEFT_ALIGNMENT);
            JScrollPane yorumScroll = new JScrollPane(yorum);
            yorumScroll.setBorder(BorderFactory.createEmptyBorder());
            yorumScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
            bilgi.add(yorumScroll);
        }
        kart.add(bilgi, BorderLayout.CENTER);
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, kart.getPreferredSize().height));
        return kart;
    }

    private void formAc(SatisBilgisi s) {
        if (s.degerlendirme() != null) return;
        JPanel form = new JPanel(new BorderLayout(0, 10));
        JPanel puanPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JToggleButton[] yildizlar = new JToggleButton[5];
        // ButtonGroup yerine tek puan secimi, yildizlarin tamamini renklendirir.
        int[] secilen = {0};
        JLabel puanEtiketi = new JLabel("Puan seçilmedi");
        for (int i = 0; i < 5; i++) {
            int puan = i + 1;
            JToggleButton b = new JToggleButton("☆");
            b.setFont(new Font("Dialog", Font.PLAIN, 25));
            b.setForeground(KAHVE);
            b.setToolTipText(puan + " yıldız");
            b.getAccessibleContext().setAccessibleName(puan + " yıldız");
            yildizlar[i] = b;
            b.addActionListener(e -> {
                secilen[0] = puan;
                for (int j = 0; j < 5; j++) {
                    yildizlar[j].setSelected(j < puan);
                    yildizlar[j].setText(j < puan ? "★" : "☆");
                }
                puanEtiketi.setText(puan + "/5");
            });
            puanPaneli.add(b);
        }
        puanPaneli.add(puanEtiketi);
        JTextArea yorum = new JTextArea(5, 30);
        yorum.setLineWrap(true);
        yorum.setWrapStyleWord(true);
        form.add(puanPaneli, BorderLayout.NORTH);
        form.add(new JScrollPane(yorum), BorderLayout.CENTER);
        form.add(new JLabel("Yorum isteğe bağlıdır (en fazla 500 karakter)."), BorderLayout.SOUTH);
        while (JOptionPane.showConfirmDialog(this, form, s.karsiTaraf() + " — Değerlendirme",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            Degerlendirme yeni;
            try {
                yeni = new Degerlendirme(secilen[0], yorum.getText());
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Kontrol", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            if (JOptionPane.showConfirmDialog(this, "Değerlendirmeyi kaydetmek istiyor musun?\nİlk sürümde sonradan değiştirilemez.",
                    "Onay", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) continue;
            if (!kaydetmeIslemi.test(s.id(), yeni)) {
                JOptionPane.showMessageDialog(this, "Değerlendirme kaydedilemedi.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int index = satislar.indexOf(s);
            if (index >= 0) satislar.set(index, s.degerlendir(yeni));
            listeyiYenile();
            return;
        }
    }

    private static JLabel etiket(String metin, int boyut, boolean kalin, Color renk) {
        JLabel l = new JLabel(metin);
        l.setFont(new Font("Segoe UI", kalin ? Font.BOLD : Font.PLAIN, boyut));
        l.setForeground(renk);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JButton buton(String metin, Color renk) {
        JButton b = new JButton(metin);
        b.setBackground(renk);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }
}
