package arayuz;

import servis.ProfilOkuyucu.ProfilBilgisi;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Locale;

public class ProfilEkrani extends JDialog {
    private static final Color KREM = new Color(0xFAF3E8);
    private static final Color BEJ = new Color(0xD9B99B);
    private static final Color KAHVE = new Color(0x96704E);
    private static final Color KOYU = new Color(0x50392B);

    public ProfilEkrani(JFrame owner, ProfilBilgisi profil,
            Runnable ilanlarim, Runnable favorilerim) {
        super(owner, "Al Senin Olsun | Profilim", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 650);
        setMinimumSize(new Dimension(540, 450));
        JPanel ana = new JPanel(new BorderLayout(0, 16));
        ana.setBackground(KREM);
        ana.setBorder(new EmptyBorder(24, 30, 24, 30));

        JPanel ust = dikeyPanel();
        ust.add(etiket("Profilim", 30, true, KOYU));
        ust.add(Box.createVerticalStrut(6));
        ust.add(etiket("Hesap bilgilerini buradan görüntüle.", 15, false, KAHVE));
        ana.add(ust, BorderLayout.NORTH);

        JPanel icerik = dikeyPanel();
        JPanel kimlik = new JPanel(new BorderLayout(16, 0));
        kimlik.setBackground(Color.WHITE);
        kimlik.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BEJ), new EmptyBorder(18, 18, 18, 18)));
        String ad = profil.ad() + " " + profil.soyad();
        JLabel avatar = etiket(basHarf(profil.ad()) + basHarf(profil.soyad()), 28, true, KOYU);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(BEJ);
        avatar.setPreferredSize(new Dimension(78, 78));
        kimlik.add(avatar, BorderLayout.WEST);
        JPanel kimlikYazi = dikeyPanel();
        kimlikYazi.add(etiket(ad, 23, true, KOYU));
        kimlikYazi.add(Box.createVerticalStrut(6));
        kimlikYazi.add(etiket("BAİBÜ öğrencisi", 14, false, KAHVE));
        kimlikYazi.add(etiket("Alıcı ve satıcı", 14, false, KOYU));
        kimlik.add(kimlikYazi, BorderLayout.CENTER);
        kimlik.setAlignmentX(Component.LEFT_ALIGNMENT);
        kimlik.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        icerik.add(kimlik);
        icerik.add(Box.createVerticalStrut(16));

        JPanel bilgiler = new JPanel(new GridLayout(0, 1, 0, 9));
        bilgiler.setBackground(Color.WHITE);
        bilgiler.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BEJ), new EmptyBorder(16, 18, 16, 18)));
        bilgiler.add(etiket("Hesap bilgileri", 19, true, KOYU));
        bilgiler.add(bilgiSatiri("Ad soyad", ad));
        bilgiler.add(bilgiSatiri("Öğrenci numarası", profil.ogrenciNo()));
        bilgiler.add(bilgiSatiri("Fakülte", profil.fakulte()));
        bilgiler.add(bilgiSatiri("Bölüm", profil.bolum()));
        bilgiler.setAlignmentX(Component.LEFT_ALIGNMENT);
        bilgiler.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        icerik.add(bilgiler);
        icerik.add(Box.createVerticalStrut(12));
        icerik.add(etiket("Ad ve öğrenci numarası yalnızca kendi profilinde gösterilir.", 12, false, KAHVE));
        icerik.add(Box.createVerticalStrut(12));
        JPanel kisayollar = new JPanel(new GridLayout(1, 2, 10, 0));
        kisayollar.setOpaque(false);
        kisayollar.setAlignmentX(Component.LEFT_ALIGNMENT);
        kisayollar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        kisayollar.add(buton("İlanlarım", () -> { dispose(); ilanlarim.run(); }));
        kisayollar.add(buton("Favorilerim", () -> { dispose(); favorilerim.run(); }));
        icerik.add(kisayollar);
        icerik.add(Box.createVerticalGlue());
        JScrollPane kaydirma = new JScrollPane(icerik);
        kaydirma.setBorder(null);
        kaydirma.getViewport().setBackground(KREM);
        kaydirma.getVerticalScrollBar().setUnitIncrement(16);
        ana.add(kaydirma, BorderLayout.CENTER);
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        alt.setOpaque(false);
        alt.add(buton("Ana Sayfaya Dön", this::dispose));
        ana.add(alt, BorderLayout.SOUTH);
        setContentPane(ana);
        setLocationRelativeTo(owner);
    }

    private static String basHarf(String isim) {
        if (isim == null || isim.isBlank()) return "?";
        String temiz = isim.strip();
        return temiz.substring(0, temiz.offsetByCodePoints(0, 1)).toUpperCase(Locale.forLanguageTag("tr-TR"));
    }

    private JPanel dikeyPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private JPanel bilgiSatiri(String baslik, String deger) {
        JPanel satir = new JPanel(new BorderLayout(12, 0));
        satir.setOpaque(false);
        satir.add(etiket(baslik, 14, false, KAHVE), BorderLayout.WEST);
        JTextField alan = new JTextField(deger == null ? "—" : deger);
        alan.setEditable(false);
        alan.setBorder(null);
        alan.setOpaque(false);
        alan.setFont(new Font("SansSerif", Font.BOLD, 14));
        alan.setForeground(KOYU);
        alan.setHorizontalAlignment(SwingConstants.RIGHT);
        satir.add(alan, BorderLayout.CENTER);
        return satir;
    }

    private JLabel etiket(String metin, int boyut, boolean kalin, Color renk) {
        JLabel etiket = new JLabel(metin);
        etiket.setFont(new Font("SansSerif", kalin ? Font.BOLD : Font.PLAIN, boyut));
        etiket.setForeground(renk);
        etiket.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiket;
    }

    private JButton buton(String metin, Runnable islem) {
        JButton buton = new JButton(metin);
        buton.setBackground(KOYU);
        buton.setForeground(Color.WHITE);
        buton.setFocusPainted(false);
        buton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        buton.setPreferredSize(new Dimension(170, 38));
        buton.addActionListener(e -> islem.run());
        return buton;
    }
}
