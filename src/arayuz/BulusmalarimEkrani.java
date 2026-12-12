package arayuz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.function.BiPredicate;

public class BulusmalarimEkrani extends JDialog {
    private static final Color KREM = new Color(0xFAF3E8);
    private static final Color BEJ = new Color(0xD9B99B);
    private static final Color KAHVE = new Color(0x96704E);
    private static final Color KOYU = new Color(0x50392B);
    private static final Color YESIL = new Color(0x38754A);
    private static final DateTimeFormatter TARIH = DateTimeFormatter
            .ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter SAAT = DateTimeFormatter
            .ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    public record BulusmaBilgisi(int rezervasyonId, String baslik,
            String karsiTaraf, boolean saticiyim) {}
    public record BulusmaPlani(String nokta, LocalDateTime zaman) {}

    private final List<BulusmaBilgisi> kayitlar;
    private final List<String> noktalar;
    private final Map<Integer, BulusmaPlani> planlar;
    private final java.util.Set<Integer> kilitli;
    private final BiPredicate<Integer, BulusmaPlani> kaydetmeIslemi;
    private final JPanel liste = new JPanel();
    private final JLabel sayac = etiket("", 14, true, KAHVE);

    public BulusmalarimEkrani(JFrame owner, List<BulusmaBilgisi> kayitlar,
            List<String> noktalar, Map<Integer, BulusmaPlani> planlar,
            BiPredicate<Integer, BulusmaPlani> kaydetmeIslemi) {
        this(owner, kayitlar, noktalar, planlar, java.util.Set.of(), kaydetmeIslemi);
    }

    public BulusmalarimEkrani(JFrame owner, List<BulusmaBilgisi> kayitlar,
            List<String> noktalar, Map<Integer, BulusmaPlani> planlar,
            java.util.Set<Integer> kilitli, BiPredicate<Integer, BulusmaPlani> kaydetmeIslemi) {
        super(owner, "Al Senin Olsun | Buluşmalarım", true);
        this.kilitli = java.util.Set.copyOf(kilitli);
        this.kayitlar = new ArrayList<>(kayitlar);
        this.noktalar = List.copyOf(noktalar);
        this.planlar = new HashMap<>(planlar);
        this.kaydetmeIslemi = kaydetmeIslemi;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(650, 450));
        arayuzOlustur();
        listeyiYenile();
        setLocationRelativeTo(owner);
    }

    private void arayuzOlustur() {
        JPanel ana = new JPanel(new BorderLayout(0, 16));
        ana.setBackground(KREM);
        ana.setBorder(new EmptyBorder(24, 30, 24, 30));
        JPanel ust = new JPanel();
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));
        ust.setOpaque(false);
        ust.add(etiket("Buluşmalarım", 30, true, KOYU));
        ust.add(Box.createVerticalStrut(8));
        ust.add(etiket("Rezervasyonların için kampüste buluşma planla.", 15, false, KAHVE));
        ust.add(Box.createVerticalStrut(6));
        ust.add(etiket("Buluşma planını kaydet; karşı taraf bildirim alır.", 13, false, KOYU));
        ust.add(Box.createVerticalStrut(12));
        ust.add(sayac);
        ana.add(ust, BorderLayout.NORTH);
        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        liste.setBackground(KREM);
        liste.setBorder(new EmptyBorder(4, 4, 4, 4));
        JPanel alan = new JPanel(new BorderLayout());
        alan.setBackground(KREM);
        alan.add(liste, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(alan);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        ana.add(scroll, BorderLayout.CENTER);
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        alt.setOpaque(false);
        JButton kapat = buton("Ana Sayfaya Dön");
        kapat.addActionListener(e -> dispose());
        alt.add(kapat);
        ana.add(alt, BorderLayout.SOUTH);
        setContentPane(ana);
    }

    private void listeyiYenile() {
        liste.removeAll();
        long planlanan = kayitlar.stream().filter(k -> planlar.containsKey(k.rezervasyonId())).count();
        sayac.setText(kayitlar.size() + " aktif rezervasyon | " + planlanan + " buluşma planı");
        if (kayitlar.isEmpty()) {
            liste.add(etiket("Henüz buluşma planlayabileceğin aktif rezervasyon yok.", 16, true, KAHVE));
            liste.add(Box.createVerticalStrut(8));
            liste.add(etiket("Satıcı talebini kabul ettikten sonra burada görünecek.", 14, false, KOYU));
        }
        for (BulusmaBilgisi kayit : kayitlar) {
            liste.add(kart(kayit));
            liste.add(Box.createVerticalStrut(12));
        }
        liste.revalidate();
        liste.repaint();
    }

    private JPanel kart(BulusmaBilgisi kayit) {
        JPanel kart = new JPanel(new BorderLayout(12, 10));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.setBackground(Color.WHITE);
        kart.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BEJ),
                new EmptyBorder(16, 18, 16, 18)));
        JPanel metin = new JPanel();
        metin.setOpaque(false);
        metin.setLayout(new BoxLayout(metin, BoxLayout.Y_AXIS));
        metin.add(etiket(kayit.baslik(), 20, true, KOYU));
        metin.add(Box.createVerticalStrut(5));
        metin.add(etiket((kayit.saticiyim() ? "Alıcı: " : "Satıcı: ") + kayit.karsiTaraf(), 14, false, KOYU));
        metin.add(Box.createVerticalStrut(8));
        BulusmaPlani plan = planlar.get(kayit.rezervasyonId());
        if (plan == null) {
            metin.add(etiket("Buluşma henüz planlanmadı.", 15, true, KAHVE));
        } else {
            metin.add(etiket("Plan kaydedildi", 15, true, YESIL));
            metin.add(etiket("Nokta: " + plan.nokta(), 14, false, KOYU));
            metin.add(etiket("Tarih: " + plan.zaman().format(TARIH) + " | Saat: " + plan.zaman().format(SAAT), 14, false, KOYU));
        }
        metin.add(etiket("Ödeme: Kampüste elden", 13, false, KAHVE));
        kart.add(metin, BorderLayout.CENTER);
        JPanel islemler = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        islemler.setOpaque(false);
        JButton duzenle = buton(plan == null ? "Buluşma Planla" : "Planı Düzenle");
        duzenle.setEnabled(!noktalar.isEmpty() && !kilitli.contains(kayit.rezervasyonId()));
        if (kilitli.contains(kayit.rezervasyonId())) duzenle.setToolTipText("Teslimat onayı sonrası plan değiştirilemez.");
        duzenle.addActionListener(e -> planla(kayit));
        islemler.add(duzenle);
        kart.add(islemler, BorderLayout.SOUTH);
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, kart.getPreferredSize().height));
        return kart;
    }

    private void planla(BulusmaBilgisi kayit) {
        BulusmaPlani eski = planlar.get(kayit.rezervasyonId());
        JComboBox<String> nokta = new JComboBox<>(noktalar.toArray(String[]::new));
        JTextField tarih = new JTextField(LocalDate.now().plusDays(1).format(TARIH));
        JTextField saat = new JTextField("14:00");
        if (eski != null) {
            nokta.setSelectedItem(eski.nokta());
            tarih.setText(eski.zaman().format(TARIH));
            saat.setText(eski.zaman().format(SAAT));
        }
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Buluşma noktası:")); form.add(nokta);
        form.add(new JLabel("Tarih (GG.AA.YYYY):")); form.add(tarih);
        form.add(new JLabel("Saat (SS:DD):")); form.add(saat);
        while (JOptionPane.showConfirmDialog(this, form, "Buluşma Planı",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                LocalDateTime zaman = LocalDateTime.of(LocalDate.parse(tarih.getText().trim(), TARIH),
                        LocalTime.parse(saat.getText().trim(), SAAT));
                if (!zaman.isAfter(LocalDateTime.now())) {
                    JOptionPane.showMessageDialog(this, "Gelecekteki bir tarih ve saat seçmelisin.",
                            "Geçersiz tarih", JOptionPane.WARNING_MESSAGE);
                    continue;
                }
                String secim = (String) nokta.getSelectedItem();
                if (!noktalar.contains(secim)) {
                    JOptionPane.showMessageDialog(this, "Geçerli bir buluşma noktası seç.");
                    continue;
                }
                BulusmaPlani yeni = new BulusmaPlani(secim, zaman);
                if (!kaydetmeIslemi.test(kayit.rezervasyonId(), yeni)) {
                    JOptionPane.showMessageDialog(this, "Plan kaydedilemedi. Eski plan korunuyor.",
                            "Hata", JOptionPane.ERROR_MESSAGE);
                    continue;
                }
                planlar.put(kayit.rezervasyonId(), yeni);
                listeyiYenile();
                return;
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Tarih ve saati belirtilen biçimde ve geçerli olarak gir.",
                        "Geçersiz giriş", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private static JButton buton(String metin) {
        JButton b = new JButton(metin);
        b.setBackground(KOYU);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static JLabel etiket(String metin, int boyut, boolean kalin, Color renk) {
        JLabel l = new JLabel(metin);
        l.setFont(new Font("Segoe UI", kalin ? Font.BOLD : Font.PLAIN, boyut));
        l.setForeground(renk);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
