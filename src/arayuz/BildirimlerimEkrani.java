package arayuz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntPredicate;

public class BildirimlerimEkrani extends JDialog {
    private static final Color KREM = new Color(0xFAF3E8);
    private static final Color BEJ = new Color(0xD9B99B);
    private static final Color KAHVE = new Color(0x96704E);
    private static final Color KOYU = new Color(0x50392B);
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public record BildirimBilgisi(int id, String baslik, String mesaj,
                                   LocalDateTime tarih, boolean okundu) {
        public BildirimBilgisi okunduYap() {
            return new BildirimBilgisi(id, baslik, mesaj, tarih, true);
        }
    }

    private final List<BildirimBilgisi> bildirimler;
    private final IntPredicate okumaIslemi;
    private final JPanel liste = new JPanel();
    private final JLabel sayac = new JLabel();
    private final JCheckBox okunmamis = new JCheckBox("Sadece okunmamışlar");
    private final JButton tumu = new JButton("Tümünü Okundu İşaretle");

    public BildirimlerimEkrani(JFrame owner, List<BildirimBilgisi> bildirimler,
                              IntPredicate okumaIslemi) {
        super(owner, "Al Senin Olsun | Bildirimlerim", true);
        this.bildirimler = new ArrayList<>(bildirimler);
        this.okumaIslemi = okumaIslemi;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(650, 450));
        setLocationRelativeTo(owner);
        arayuzuOlustur();
        listeyiYenile();
    }

    private JLabel etiket(String yazi, int boyut, boolean kalin, Color renk) {
        JLabel l = new JLabel(yazi);
        l.setFont(new Font("SansSerif", kalin ? Font.BOLD : Font.PLAIN, boyut));
        l.setForeground(renk);
        return l;
    }

    private JButton buton(String yazi) {
        JButton b = new JButton(yazi);
        b.setBackground(KOYU);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private void arayuzuOlustur() {
        JPanel ana = new JPanel(new BorderLayout(0, 16));
        ana.setBackground(KREM);
        ana.setBorder(new EmptyBorder(24, 30, 24, 30));
        JPanel ust = new JPanel();
        ust.setOpaque(false);
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));
        ust.add(etiket("Bildirimlerim", 30, true, KOYU));
        ust.add(Box.createVerticalStrut(8));
        ust.add(etiket("Taleplerin ve işlemlerinle ilgili gelişmeleri takip et.", 15, false, KAHVE));
        ust.add(Box.createVerticalStrut(10));
        sayac.setForeground(KAHVE);
        ust.add(sayac);
        JPanel filtre = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        filtre.setOpaque(false);
        okunmamis.setOpaque(false);
        okunmamis.addActionListener(e -> listeyiYenile());
        tumu.setBackground(KOYU);
        tumu.setForeground(Color.WHITE);
        tumu.addActionListener(e -> tumunuOku());
        filtre.add(okunmamis);
        filtre.add(tumu);
        filtre.setAlignmentX(Component.LEFT_ALIGNMENT);
        ust.add(filtre);
        ana.add(ust, BorderLayout.NORTH);

        liste.setBackground(KREM);
        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        JPanel alan = new JPanel(new BorderLayout());
        alan.setBackground(KREM);
        alan.add(liste, BorderLayout.NORTH);
        JScrollPane kaydirma = new JScrollPane(alan);
        kaydirma.setBorder(null);
        kaydirma.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kaydirma.getVerticalScrollBar().setUnitIncrement(16);
        ana.add(kaydirma, BorderLayout.CENTER);

        JButton kapat = buton("Ana Sayfaya Dön");
        kapat.addActionListener(e -> dispose());
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        alt.setOpaque(false);
        alt.add(kapat);
        ana.add(alt, BorderLayout.SOUTH);
        setContentPane(ana);
    }

    private void listeyiYenile() {
        liste.removeAll();
        long yeni = bildirimler.stream().filter(b -> !b.okundu()).count();
        sayac.setText(bildirimler.size() + " bildirim | " + yeni + " okunmamış");
        tumu.setEnabled(yeni > 0);
        List<BildirimBilgisi> gorunen = bildirimler.stream()
                .filter(b -> !okunmamis.isSelected() || !b.okundu())
                .sorted(Comparator.comparing(BildirimBilgisi::tarih).reversed()
                        .thenComparing(Comparator.comparingInt(BildirimBilgisi::id).reversed()))
                .toList();
        if (gorunen.isEmpty()) {
            liste.add(etiket(okunmamis.isSelected() ? "Okunmamış bildirimin yok."
                    : "Henüz bildirimin yok.", 20, true, KAHVE));
        }
        for (BildirimBilgisi b : gorunen) {
            liste.add(kart(b));
            liste.add(Box.createVerticalStrut(12));
        }
        liste.revalidate();
        liste.repaint();
    }

    private JPanel kart(BildirimBilgisi b) {
        JPanel kart = new JPanel(new BorderLayout(12, 8));
        kart.setBackground(b.okundu() ? Color.WHITE : new Color(0xF1E3D3));
        kart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BEJ), new EmptyBorder(14, 16, 14, 16)));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel bilgi = new JPanel(new BorderLayout(0, 6));
        bilgi.setOpaque(false);
        bilgi.add(etiket(b.baslik(), 18, true, KOYU), BorderLayout.NORTH);
        JTextArea mesaj = new JTextArea(b.mesaj());
        mesaj.setEditable(false);
        mesaj.setOpaque(false);
        mesaj.setLineWrap(true);
        mesaj.setWrapStyleWord(true);
        mesaj.setFont(new Font("SansSerif", Font.PLAIN, 14));
        mesaj.setForeground(KOYU);
        mesaj.setRows(3);
        bilgi.add(mesaj, BorderLayout.CENTER);
        bilgi.add(etiket(b.tarih().format(TARIH), 12, false, KAHVE), BorderLayout.SOUTH);
        kart.add(bilgi, BorderLayout.CENTER);
        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sag.setOpaque(false);
        if (b.okundu()) {
            sag.add(etiket("Okundu", 13, false, KAHVE));
        } else {
            JButton oku = buton("Okundu İşaretle");
            oku.addActionListener(e -> {
                if (!oku(b.id())) hataGoster();
                listeyiYenile();
            });
            sag.add(oku);
        }
        kart.add(sag, BorderLayout.SOUTH);
        return kart;
    }

    private boolean oku(int id) {
        for (int i = 0; i < bildirimler.size(); i++) {
            BildirimBilgisi b = bildirimler.get(i);
            if (b.id() == id) {
                if (b.okundu()) return true;
                if (!okumaIslemi.test(id)) return false;
                bildirimler.set(i, b.okunduYap());
                return true;
            }
        }
        return false;
    }

    private void tumunuOku() {
        boolean basarili = true;
        for (BildirimBilgisi b : List.copyOf(bildirimler)) {
            if (!b.okundu() && !oku(b.id())) basarili = false;
        }
        if (!basarili) hataGoster();
        listeyiYenile();
    }

    private void hataGoster() {
        JOptionPane.showMessageDialog(this, "Bazı bildirimler güncellenemedi.",
                "İşlem başarısız", JOptionPane.ERROR_MESSAGE);
    }
}
