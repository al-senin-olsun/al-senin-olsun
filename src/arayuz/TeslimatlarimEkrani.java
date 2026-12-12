package arayuz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntPredicate;

public class TeslimatlarimEkrani extends JDialog {
    private static final Color KREM = new Color(0xFAF3E8);
    private static final Color BEJ = new Color(0xD9B99B);
    private static final Color KAHVE = new Color(0x96704E);
    private static final Color KOYU = new Color(0x50392B);
    private static final Color YESIL = new Color(0x38754A);
    private static final DateTimeFormatter ZAMAN = DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm");

    public record TeslimatBilgisi(int id, String baslik, BigDecimal fiyat,
            String karsiTaraf, boolean saticiyim, String nokta, LocalDateTime zaman,
            boolean aliciOnayi, boolean saticiOnayi) {
        public boolean tamamlandiMi() { return aliciOnayi && saticiOnayi; }
        public boolean kendiOnayim() { return saticiyim ? saticiOnayi : aliciOnayi; }
        public TeslimatBilgisi onayla() {
            return new TeslimatBilgisi(id, baslik, fiyat, karsiTaraf, saticiyim, nokta, zaman,
                    aliciOnayi || !saticiyim, saticiOnayi || saticiyim);
        }
    }

    private final List<TeslimatBilgisi> kayitlar;
    private final IntPredicate onayIslemi;
    private final JTabbedPane sekmeler = new JTabbedPane();

    public TeslimatlarimEkrani(JFrame owner, List<TeslimatBilgisi> kayitlar,
            IntPredicate onayIslemi) {
        super(owner, "Al Senin Olsun | Teslimatlarım", true);
        this.kayitlar = new ArrayList<>(kayitlar);
        this.onayIslemi = onayIslemi;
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
        ust.add(etiket("Ödeme ve Teslimatlarım", 30, true, KOYU));
        ust.add(Box.createVerticalStrut(8));
        ust.add(etiket("Elden ödeme ve ürün teslimatını onayla.", 15, false, KAHVE));
        ust.add(Box.createVerticalStrut(6));
        ust.add(etiket("Ödeme kampüste elden yapılır. Uygulama para transferi yapmaz.", 13, false, KOYU));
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
        List<TeslimatBilgisi> aktif = kayitlar.stream().filter(k -> !k.tamamlandiMi()).toList();
        List<TeslimatBilgisi> gecmis = kayitlar.stream().filter(TeslimatBilgisi::tamamlandiMi).toList();
        sekmeler.removeAll();
        sekmeler.addTab("Onay bekleyen (" + aktif.size() + ")", liste(aktif,
                "Henüz onay bekleyen teslimatın yok."));
        sekmeler.addTab("Tamamlanan (" + gecmis.size() + ")", liste(gecmis,
                "Henüz tamamlanan teslimatın yok."));
        if (secili >= 0) sekmeler.setSelectedIndex(secili);
    }

    private JScrollPane liste(List<TeslimatBilgisi> veriler, String bosMesaj) {
        JPanel liste = new JPanel();
        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        liste.setBackground(KREM);
        liste.setBorder(new EmptyBorder(12, 12, 12, 12));
        if (veriler.isEmpty()) liste.add(etiket(bosMesaj, 16, true, KAHVE));
        for (TeslimatBilgisi k : veriler) {
            liste.add(kart(k));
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

    private JPanel kart(TeslimatBilgisi k) {
        JPanel kart = new JPanel(new BorderLayout(8, 12));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.setBackground(Color.WHITE);
        kart.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BEJ),
                new EmptyBorder(16, 18, 16, 18)));
        JPanel bilgi = new JPanel();
        bilgi.setOpaque(false);
        bilgi.setLayout(new BoxLayout(bilgi, BoxLayout.Y_AXIS));
        NumberFormat para = NumberFormat.getNumberInstance(Locale.forLanguageTag("tr-TR"));
        para.setMinimumFractionDigits(2);
        para.setMaximumFractionDigits(2);
        bilgi.add(etiket(k.baslik(), 20, true, KOYU));
        bilgi.add(etiket(para.format(k.fiyat()) + " TL — elden ödeme", 18, true, KAHVE));
        bilgi.add(Box.createVerticalStrut(6));
        bilgi.add(etiket((k.saticiyim() ? "Alıcı: " : "Satıcı: ") + k.karsiTaraf(), 14, false, KOYU));
        bilgi.add(etiket("Buluşma: " + k.nokta() + " | " + k.zaman().format(ZAMAN), 14, false, KOYU));
        bilgi.add(Box.createVerticalStrut(8));
        bilgi.add(etiket("Alıcı onayı: " + (k.aliciOnayi() ? "Verildi" : "Bekleniyor"), 14, true, k.aliciOnayi() ? YESIL : KAHVE));
        bilgi.add(etiket("Satıcı onayı: " + (k.saticiOnayi() ? "Verildi" : "Bekleniyor"), 14, true, k.saticiOnayi() ? YESIL : KAHVE));
        bilgi.add(etiket(k.tamamlandiMi() ? "Satış tamamlandı" :
                k.kendiOnayim() ? "Karşı tarafın onayı bekleniyor." : "Teslimat onayı bekleniyor.",
                14, true, k.tamamlandiMi() ? YESIL : KOYU));
        kart.add(bilgi, BorderLayout.CENTER);
        if (!k.kendiOnayim()) {
            JPanel islemler = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            islemler.setOpaque(false);
            JButton onay = buton(k.saticiyim() ? "Ödemeyi Aldım, Teslim Ettim" : "Ödedim, Teslim Aldım", YESIL);
            boolean zamanGeldi = !k.zaman().isAfter(LocalDateTime.now());
            onay.setEnabled(zamanGeldi);
            if (!zamanGeldi) onay.setToolTipText("Planlanan buluşma zamanı henüz gelmedi.");
            onay.addActionListener(e -> onayla(k));
            islemler.add(onay);
            kart.add(islemler, BorderLayout.SOUTH);
        }
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, kart.getPreferredSize().height));
        return kart;
    }

    private void onayla(TeslimatBilgisi k) {
        if (k.kendiOnayim() || k.zaman().isAfter(LocalDateTime.now())) return;
        String mesaj = k.saticiyim() ? "Elden ödemeyi aldığını ve ürünü teslim ettiğini onaylıyor musun?" :
                "Elden ödeme yaptığını ve ürünü teslim aldığını onaylıyor musun?";
        if (JOptionPane.showConfirmDialog(this, mesaj + "\nYalnızca gerçekten ödeme ve teslimat gerçekleştiyse onayla.", "Teslimat Onayı",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (!onayIslemi.test(k.id())) {
            JOptionPane.showMessageDialog(this, "Onay kaydedilemedi.", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int index = kayitlar.indexOf(k);
        if (index >= 0) kayitlar.set(index, k.onayla());
        listeyiYenile();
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
