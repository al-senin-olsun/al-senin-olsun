package arayuz;

import java.util.ArrayList;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import model.UrunDurumu;
import arayuz.IlanlarimEkrani.IlanBilgisi;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Comparator;
import arayuz.bilesen.FavoriButonu;
import java.util.Set;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import arayuz.TaleplerimEkrani.TalepBilgisi;
import arayuz.TaleplerimEkrani.Durum;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import arayuz.tema.RenkPaleti;
import arayuz.bilesen.IlanKarti;

import model.Kullanici;
import model.Ilan;
import model.IlanOzet;
import model.IlanFotografi;
import model.Kategori;

import servis.IlanServisi;
import servis.FavoriServisi;

public class AnaSayfa extends JFrame {

    private final Kullanici kullanici;
    // MySQL'den yuklenen favori ID'lerinin arayuzdeki kopyasi
    private final Set<Integer> favoriIlanIdleri = new HashSet<>();
    private final FavoriServisi favoriServisi = new FavoriServisi();
    private boolean favorilerYuklendi = false;

    // Gecici arayuz taslagi: SQL entegrasyonunda servisle degistirilecek.
    // Her AnaSayfa nesnesi yalnizca giris yapan kullaniciya aittir.
    private final Map<Integer, TalepBilgisi> geciciTalepler = new LinkedHashMap<>();
    // Test modu: gercek bulusma servisi gelince degistirilecek.
    private final Map<Integer, BulusmalarimEkrani.BulusmaPlani> geciciBulusmalar = new LinkedHashMap<>();
    // Sadece oturumdaki kullanicinin test onaylari; gercek satis olusturmaz.
    private final Set<Integer> geciciTeslimatOnaylari = new HashSet<>();
    // Yalnizca bu oturumun test bildirimleri; karsi tarafa gonderilmez.
    private final List<BildirimlerimEkrani.BildirimBilgisi> geciciBildirimler = new ArrayList<>();
    private int sonrakiBildirimId = 1;

    private final IlanServisi ilanServisi =
        new IlanServisi();

    private final JTextField aramaAlani =
        new JTextField();

    private final JComboBox<String> kategoriKutusu =
        new JComboBox<>(new String[]{"Tümü"});

    private final GridLayout kartYerlesimi =
        new GridLayout(0, 3, 18, 18);

    private final JPanel urunPaneli =
        new JPanel(kartYerlesimi);

    private List<IlanOzet> ilanlar = List.of();

    private boolean kategorilerYukleniyor = false;

    private boolean veriYuklendi = false;

    public AnaSayfa(Kullanici kullanici) {

        this.kullanici = kullanici;

        setTitle("Al Senin Olsun | Ana Sayfa");
        setSize(1200, 800);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel anaPanel = new JPanel(
            new BorderLayout()
        );

        JScrollPane menuKaydirma = new JScrollPane(solMenuOlustur());
        menuKaydirma.setPreferredSize(new Dimension(230, 0));
        menuKaydirma.setBorder(null);
        menuKaydirma.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        menuKaydirma.getVerticalScrollBar().setUnitIncrement(16);
        anaPanel.add(menuKaydirma, BorderLayout.WEST);

        anaPanel.add(
            icerikOlustur(), BorderLayout.CENTER
        );

        setContentPane(anaPanel);

        verileriYukle();
    }

    // SOL MENU
    private JPanel solMenuOlustur() {

        JPanel menu = new JPanel();

        menu.setPreferredSize(
            new Dimension(230, 0)
        );

        menu.setBackground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        menu.setLayout(
            new BoxLayout(menu, BoxLayout.Y_AXIS)
        );

        menu.setBorder(
            BorderFactory.createEmptyBorder(
                25, 18, 25, 18
            )
        );

        JLabel logo = new JLabel("🤝");

        logo.setFont(
            new Font("Segoe UI Emoji", Font.PLAIN, 42)
        );

        logo.setForeground(RenkPaleti.BEJ);

        JLabel marka = new JLabel("al, senin olsun.");

        marka.setFont(
            new Font("Segoe UI", Font.BOLD, 22)
        );

        marka.setForeground(RenkPaleti.KREM);

        logo.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        marka.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        menu.add(logo);
        menu.add(Box.createVerticalStrut(12));
        menu.add(marka);
        menu.add(Box.createVerticalStrut(35));

        String[] menuler = {
            "Ana sayfa",
            "İlan oluştur",
            "İlanlarım",
            "Favorilerim",
            "Taleplerim",
            "Rezervasyonlarım",
            "Buluşmalarım",
            "Teslimatlarım",
            "Profilim",
            "Bildirimlerim",
            "Değerlendirmelerim"
        };

        for (String isim : menuler) {

            JButton buton =
                menuButonuOlustur(isim);

            buton.addActionListener(e -> {

                switch (isim) {

                    case "Ana sayfa" ->
                        verileriYukle();

                    case "İlan oluştur" ->
                        ilanOlusturmaEkraniniAc();

                        case "İlanlarım" ->
                            ilanlarimEkraniniAc();

                        case "Favorilerim" -> favorilerimEkraniniAc();
                        case "Taleplerim" -> taleplerimEkraniniAc();
                        case "Rezervasyonlarım" -> rezervasyonlarimEkraniniAc();
                        case "Buluşmalarım" -> bulusmalarimEkraniniAc();
                        case "Teslimatlarım" -> teslimatlarimEkraniniAc();
                        case "Bildirimlerim" -> bildirimlerimEkraniniAc();
                        case "Değerlendirmelerim" -> degerlendirmelerimEkraniniAc();
                        case "Profilim" -> profilimEkraniniAc();    

                    default ->
                        JOptionPane.showMessageDialog(
                            this,
                            isim + " ekranı geliştirme aşamasında."
                        );
                }
            });

            menu.add(buton);
            menu.add(Box.createVerticalStrut(9));
        }

        menu.add(Box.createVerticalGlue());

        JButton cikis =
            menuButonuOlustur("Çıkış yap");

        cikis.addActionListener(e -> {

            new GirisEkrani().setVisible(true);

            dispose();
        });

        menu.add(cikis);

        return menu;
    }

    // MENU BUTONLARI
    private JButton menuButonuOlustur(
            String isim) {

        JButton buton = new JButton(isim);

        buton.setBackground(
            RenkPaleti.KAHVERENGI
        );

        buton.setForeground(
            RenkPaleti.BEYAZ
        );

        buton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        buton.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        buton.setHorizontalAlignment(
            SwingConstants.LEFT
        );

        buton.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );

        return buton;
    }

    // ANA SAYFA ICERIGI
    private JPanel icerikOlustur() {

        JPanel panel = new JPanel(
            new BorderLayout(15, 15)
        );

        panel.setBackground(RenkPaleti.KREM);

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                25, 30, 25, 30
            )
        );

        JPanel ustPanel = new JPanel();

        ustPanel.setLayout(
            new BoxLayout(ustPanel, BoxLayout.Y_AXIS)
        );

        ustPanel.setOpaque(false);

        JLabel hosgeldin = new JLabel(
            "Merhaba, " + kullanici.getAd() + "!"
        );

        hosgeldin.setFont(
            new Font("Segoe UI", Font.BOLD, 30)
        );

        ustPanel.add(hosgeldin);

        ustPanel.add(
            new JLabel("Bugün ne arıyorsun?")
        );

        ustPanel.add(Box.createVerticalStrut(18));

        JPanel aramaPaneli = new JPanel(
            new BorderLayout(12, 0)
        );

        aramaPaneli.setOpaque(false);

        aramaAlani.putClientProperty(
            "JTextField.placeholderText",
            "Aradığın ürünü bul..."
        );

        aramaAlani.setPreferredSize(
            new Dimension(300, 42)
        );

        aramaPaneli.add(
            aramaAlani, BorderLayout.CENTER
        );

        aramaPaneli.add(
            kategoriKutusu, BorderLayout.EAST
        );

        ustPanel.add(aramaPaneli);

        ustPanel.add(Box.createVerticalStrut(20));

        // Banner
        JPanel banner = new JPanel(
            new GridLayout(2, 1, 0, 8)
        );

        banner.setBackground(RenkPaleti.BEJ);

        banner.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 20, 20
            )
        );

        JLabel bannerBaslik = new JLabel(
            "Kampüste ikinci bir şans."
        );

        bannerBaslik.setFont(
            new Font("Segoe UI", Font.BOLD, 25)
        );

        banner.add(bannerBaslik);

        banner.add(new JLabel(
            "Kullanmadığın eşyalar yeni sahiplerini bekliyor."
        ));

        ustPanel.add(banner);

        ustPanel.add(Box.createVerticalStrut(20));

        JLabel baslik = new JLabel("Güncel ilanlar");

        baslik.setFont(
            new Font("Segoe UI", Font.BOLD, 20)
        );

        ustPanel.add(baslik);

        for (Component bilesen :
                ustPanel.getComponents()) {

            if (bilesen instanceof JComponent jc) {

                jc.setAlignmentX(
                    Component.LEFT_ALIGNMENT
                );
            }
        }

        // Kategori filtreleme
        kategoriKutusu.addActionListener(e -> {

            if (!kategorilerYukleniyor) {
                urunleriListele();
            }
        });

        // Arama yapildiginda urunleri filtrele
        aramaAlani.getDocument()
            .addDocumentListener(

                new DocumentListener() {

                    public void insertUpdate(
                            DocumentEvent e) {

                        urunleriListele();
                    }

                    public void removeUpdate(
                            DocumentEvent e) {

                        urunleriListele();
                    }

                    public void changedUpdate(
                            DocumentEvent e) {

                        urunleriListele();
                    }
                }
            );

        urunPaneli.setOpaque(false);

        JPanel listeAlani = new JPanel(
            new BorderLayout()
        );

        listeAlani.setBackground(
            RenkPaleti.KREM
        );

        listeAlani.add(
            urunPaneli, BorderLayout.NORTH
        );

        JScrollPane kaydirma =
            new JScrollPane(listeAlani);

        kaydirma.setBorder(null);

        kaydirma.getVerticalScrollBar()
                 .setUnitIncrement(16);

        // Pencere boyutuna gore kart sayisi
        kaydirma.getViewport().addComponentListener(

            new ComponentAdapter() {

                @Override
                public void componentResized(
                        ComponentEvent e) {

                    int sutunSayisi =
                        kaydirma.getViewport().getWidth()
                        >= 850 ? 3 : 2;

                    if (kartYerlesimi.getColumns()
                            != sutunSayisi) {

                        kartYerlesimi.setColumns(
                            sutunSayisi
                        );

                        urunleriListele();
                    }
                }
            }
        );

        panel.add(
            ustPanel, BorderLayout.NORTH
        );

        panel.add(
            kaydirma, BorderLayout.CENTER
        );

        return panel;
    }

    // GERCEK VERILERI MYSQL'DEN GETIR
    private void verileriYukle() {

        try {

            List<Kategori> kategoriler =
                ilanServisi.kategorileriGetir();

            ilanlar =
                ilanServisi.aktifIlanOzetleriGetir();

            String eskiKategori =
                (String) kategoriKutusu.getSelectedItem();

            kategorilerYukleniyor = true;

            try {

                kategoriKutusu.removeAllItems();

                kategoriKutusu.addItem("Tümü");

                for (Kategori kategori : kategoriler) {

                    kategoriKutusu.addItem(
                        kategori.getKategoriAdi()
                    );
                }

                if (eskiKategori != null) {

                    kategoriKutusu.setSelectedItem(
                        eskiKategori
                    );
                }

            } finally {

                kategorilerYukleniyor = false;
            }

            veriYuklendi = true;

        } catch (SQLException e) {

            veriYuklendi = false;

            ilanlar = List.of();

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "İlanlar veritabanından alınamadı.",
                "Bağlantı hatası",
                JOptionPane.ERROR_MESSAGE
            );
        }

        if (veriYuklendi) {
            favorileriYukle();
        } else {
            favorilerYuklendi = false;
            favoriIlanIdleri.clear();
        }

        urunleriListele();
    }

    // Kullanicinin favorilerini MySQL'den yukle
    private void favorileriYukle() {
        try {
            Set<Integer> kayitliFavoriler =
                favoriServisi.favoriIlanIdleriGetir(
                    kullanici.getKullaniciId()
                );

            favoriIlanIdleri.clear();
            favoriIlanIdleri.addAll(kayitliFavoriler);
            favorilerYuklendi = true;

        } catch (SQLException e) {
            favorilerYuklendi = false;
            favoriIlanIdleri.clear();
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Favoriler yüklenemedi. Ana sayfayı yenileyerek tekrar deneyin.",
                "Bağlantı hatası",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Once MySQL'e kaydet, basarili olursa arayuzdeki durumu degistir
    private boolean favoriDurumunuKaydet(int ilanId, boolean yeniDurum) {
        if (!favorilerYuklendi) {
            return false;
        }

        try {
            boolean basarili = favoriServisi.favoriDurumunuDegistir(
                kullanici.getKullaniciId(), ilanId, yeniDurum
            );

            if (basarili) {
                if (yeniDurum) {
                    favoriIlanIdleri.add(ilanId);
                } else {
                    favoriIlanIdleri.remove(ilanId);
                }
            }
            return basarili;

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }

    // GERCEK ILANLARI LISTELE VE FILTRELE
    private void urunleriListele() {

        urunPaneli.removeAll();

        Locale turkce =
            Locale.forLanguageTag("tr-TR");

        String aranan = aramaAlani.getText()
            .toLowerCase(turkce)
            .trim();

        String kategori =
            (String) kategoriKutusu.getSelectedItem();

        for (IlanOzet ozet : ilanlar) {

            Ilan ilan = ozet.getIlan();

            boolean isimUyuyor =
                ilan.getBaslik()
                    .toLowerCase(turkce)
                    .contains(aranan);

            boolean aciklamaUyuyor =
                ilan.getAciklama()
                    .toLowerCase(turkce)
                    .contains(aranan);

            boolean kategoriUyuyor =
                "Tümü".equals(kategori)
                || ozet.getKategoriAdi().equals(kategori);

            if ((isimUyuyor || aciklamaUyuyor)
                    && kategoriUyuyor) {

                urunPaneli.add(
                    urunKartiOlustur(ozet)
                );
            }
        }

        int kartSayisi =
            urunPaneli.getComponentCount();

        if (kartSayisi == 0) {

            String mesaj;

            if (!veriYuklendi) {

                mesaj = "İlanlar yüklenemedi.";

            } else if (ilanlar.isEmpty()) {

                mesaj = "Henüz yayınlanmış ilan bulunmuyor.";

            } else {

                mesaj = "Aradığınız ürün bulunamadı.";
            }

            urunPaneli.add(new JLabel(mesaj));

        } else {

            // Eksik sutunlari bos birak
            int sutun =
                kartYerlesimi.getColumns();

            int bosluk =
                (sutun - kartSayisi % sutun) % sutun;

            for (int i = 0; i < bosluk; i++) {

                JPanel bosPanel = new JPanel();

                bosPanel.setOpaque(false);

                urunPaneli.add(bosPanel);
            }
        }

        urunPaneli.revalidate();
        urunPaneli.repaint();
    }

    // ILAN KARTI VE FAVORI BUTONU
    private JPanel urunKartiOlustur(IlanOzet ozet) {

        Ilan ilan = ozet.getIlan();
        int ilanId = ilan.getIlanId();

        IlanKarti kart = new IlanKarti(
            ilan.getBaslik(),
            ilan.getFiyat(),
            ozet.getKategoriAdi(),
            ilan.getUrunDurumu().getGorunenAd(),
            ozet.getSaticiBasHarfleri(),
            ozet.getBolumAdi(),
            ozet.getKapakFotografi(),
            () -> ilanDetayiniAc(ozet)
        );

        FavoriButonu favoriButonu = new FavoriButonu(
            favoriIlanIdleri.contains(ilanId),
            yeniDurum -> favoriDurumunuKaydet(ilanId, yeniDurum)
        );

        favoriButonu.setEnabled(favorilerYuklendi);
        if (!favorilerYuklendi) {
            favoriButonu.setToolTipText("Favoriler yüklenemedi");
        }
        kart.favoriButonuEkle(favoriButonu);
        return kart;
    }

    // ASAMA 42'DE YAZDIGIMIZ DETAY EKRANI
    private void ilanDetayiniAc(IlanOzet ozet) {

        Ilan ilan = ozet.getIlan();

        try {

            List<String> fotografYollari =
                ilanServisi.fotograflariGetir(
                    ilan.getIlanId()
                )
                .stream()
                .sorted(
                    Comparator.comparingInt(
                        IlanFotografi::getSira
                    )
                )
                .map(IlanFotografi::getDosyaYolu)
                .toList();

            IlanDetayEkrani detay =
                new IlanDetayEkrani(
                    this,
                    ilan.getBaslik(),
                    ilan.getFiyat(),
                    ozet.getKategoriAdi(),
                    ilan.getUrunDurumu().getGorunenAd(),
                    ilan.getAciklama(),
                    ozet.getSaticiBasHarfleri(),
                    ozet.getBolumAdi(),
                    fotografYollari
                );

            satinAlmaButonunuEkle(detay, ozet);
            detay.setVisible(true);

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "İlan detayları yüklenemedi.",
                "Hata",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // SATIN ALMA TALEBI - GECICI ARAYUZ BAGLANTISI
    private void satinAlmaButonunuEkle(IlanDetayEkrani detay, IlanOzet ozet) {
        Ilan ilan = ozet.getIlan();
        int ilanId = ilan.getIlanId();
        boolean kendiIlani = ilan.getSaticiId() == kullanici.getKullaniciId();

        JButton talepButonu = new JButton("Satın Alma Talebi Gönder");
        talepButonu.setBackground(RenkPaleti.KOYU_KAHVERENGI);
        talepButonu.setForeground(RenkPaleti.BEYAZ);
        talepButonu.setFocusPainted(false);
        talepButonu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        talepButonu.setPreferredSize(new Dimension(240, 40));

        JLabel bilgi = new JLabel("Test modu: Talepler henüz SQL'e kaydedilmez.");
        bilgi.setForeground(RenkPaleti.KAHVERENGI);

        Runnable butonuGuncelle = () -> {
            TalepBilgisi mevcut = geciciTalepler.get(ilanId);
            boolean bekliyor = mevcut != null && mevcut.durum() == Durum.BEKLEMEDE;
            boolean onaylandi = mevcut != null && mevcut.durum() == Durum.ONAYLANDI;
            talepButonu.setEnabled(!kendiIlani && ilan.aktifMi() && !bekliyor && !onaylandi);
            if (kendiIlani) {
                talepButonu.setText("Kendi ilanına talep gönderemezsin");
            } else if (!ilan.aktifMi()) {
                talepButonu.setText("İlan artık yayında değil");
            } else if (bekliyor) {
                talepButonu.setText("Talep Beklemede");
            } else if (onaylandi) {
                talepButonu.setText("Talep Onaylandı");
            } else {
                talepButonu.setText("Satın Alma Talebi Gönder");
            }
        };

        talepButonu.addActionListener(e -> {
            if (!talepButonu.isEnabled()) return;
            int secim = JOptionPane.showConfirmDialog(detay,
                "Bu ilana test amaçlı satın alma talebi göndermek istiyor musun?\n"
                + "Henüz satıcıya gerçek talep gönderilmeyecek.",
                "Satın Alma Talebi", JOptionPane.YES_NO_OPTION);
            if (secim != JOptionPane.YES_OPTION) return;

            geciciTalepler.put(ilanId, new TalepBilgisi(
                ilanId, ilan.getBaslik(), ilan.getFiyat(),
                ozet.getSaticiBasHarfleri(), Durum.BEKLEMEDE, false
            ));
            testBildirimiEkle("Test talebi oluşturuldu", ilan.getBaslik()
                + " için oturumda test talebi oluşturuldu. Satıcıya gönderilmedi.");
            butonuGuncelle.run();
            JOptionPane.showMessageDialog(detay,
                "Test talebi oluşturuldu. Taleplerim > Giden talepler bölümünden görebilirsin.");
        });
        butonuGuncelle.run();

        // Mevcut detay ekranini degistirmeden altina talep alanini ekle.
        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        altPanel.setBackground(RenkPaleti.KREM);
        altPanel.add(bilgi);
        altPanel.add(talepButonu);
        Container eskiIcerik = detay.getContentPane();
        JPanel yeniIcerik = new JPanel(new BorderLayout());
        detay.setContentPane(yeniIcerik);
        yeniIcerik.add(eskiIcerik, BorderLayout.CENTER);
        yeniIcerik.add(altPanel, BorderLayout.SOUTH);
        detay.setSize(Math.max(detay.getWidth(), 850), detay.getHeight() + 60);
        detay.setLocationRelativeTo(this);
    }

    private void taleplerimEkraniniAc() {
        // Gercek gelen talepler, Hatice'nin SQL servisi ile gelecek.
        List<TalepBilgisi> talepler = new ArrayList<>(geciciTalepler.values());
        TaleplerimEkrani ekran = new TaleplerimEkrani(this, talepler,
            (talepId, yeniDurum) -> {
                TalepBilgisi mevcut = geciciTalepler.get(talepId);
                if (mevcut == null || mevcut.gelen()
                    || mevcut.durum() != Durum.BEKLEMEDE
                    || yeniDurum != Durum.IPTAL_EDILDI) return false;
                geciciTalepler.put(talepId, mevcut.durumDegistir(yeniDurum));
                testBildirimiEkle("Test talebi iptal edildi", mevcut.baslik()
                    + " için oturumdaki test talebi iptal edildi.");
                return true;
            });
        ekran.setTitle("Al Senin Olsun | Taleplerim (Test modu)");
        ekran.setVisible(true);
    }

    // Gecici taleplerden yalnizca kabul edilenleri goster.
    // Gercek rezervasyonlar backend entegrasyonunda servisten gelecek.
    private void rezervasyonlarimEkraniniAc() {
        List<RezervasyonlarimEkrani.RezervasyonBilgisi> kayitlar =
            geciciTalepler.values().stream()
                .filter(t -> t.durum() == Durum.ONAYLANDI)
                .map(t -> new RezervasyonlarimEkrani.RezervasyonBilgisi(
                    t.id(), t.baslik(), t.fiyat(), t.karsiTaraf(), t.gelen(),
                    RezervasyonlarimEkrani.Durum.AKTIF))
                .toList();
        RezervasyonlarimEkrani ekran = new RezervasyonlarimEkrani(this, kayitlar);
        ekran.setTitle("Al Senin Olsun | Rezervasyonlarım (Test modu)");
        ekran.setVisible(true);
    }

    // Sadece kabul edilen talepler icin gecici bulusma plani.
    private void bulusmalarimEkraniniAc() {
        List<BulusmalarimEkrani.BulusmaBilgisi> kayitlar =
            geciciTalepler.values().stream()
                .filter(t -> t.durum() == Durum.ONAYLANDI)
                .map(t -> new BulusmalarimEkrani.BulusmaBilgisi(
                    t.id(), t.baslik(), t.karsiTaraf(), t.gelen()))
                .toList();
        BulusmalarimEkrani ekran = new BulusmalarimEkrani(this, kayitlar,
            List.of("Kütüphane önü", "Yemekhane girişi", "Merkezi kantin"),
            geciciBulusmalar, (rezervasyonId, plan) -> {
                TalepBilgisi talep = geciciTalepler.get(rezervasyonId);
                if (talep == null || talep.durum() != Durum.ONAYLANDI
                        || geciciTeslimatOnaylari.contains(rezervasyonId)) return false;
                geciciBulusmalar.put(rezervasyonId, plan);
                return true;
            });
        ekran.setTitle("Al Senin Olsun | Buluşmalarım (Test modu)");
        ekran.setVisible(true);
    }

    // Planlanmis ve kabul edilmis taleplerin teslimat taslagi.
    private void teslimatlarimEkraniniAc() {
        List<TeslimatlarimEkrani.TeslimatBilgisi> kayitlar =
            geciciTalepler.values().stream()
                .filter(t -> t.durum() == Durum.ONAYLANDI && geciciBulusmalar.containsKey(t.id()))
                .map(t -> {
                    var plan = geciciBulusmalar.get(t.id());
                    boolean kendiOnayi = geciciTeslimatOnaylari.contains(t.id());
                    return new TeslimatlarimEkrani.TeslimatBilgisi(
                        t.id(), t.baslik(), t.fiyat(), t.karsiTaraf(), t.gelen(),
                        plan.nokta(), plan.zaman(), kendiOnayi && !t.gelen(), kendiOnayi && t.gelen());
                }).toList();
        TeslimatlarimEkrani ekran = new TeslimatlarimEkrani(this, kayitlar, id -> {
            TalepBilgisi talep = geciciTalepler.get(id);
            var plan = geciciBulusmalar.get(id);
            if (talep == null || talep.durum() != Durum.ONAYLANDI || plan == null
                    || plan.zaman().isAfter(java.time.LocalDateTime.now())) return false;
            return geciciTeslimatOnaylari.add(id);
        });
        ekran.setVisible(true);
    }

    private void testBildirimiEkle(String baslik, String mesaj) {
        geciciBildirimler.add(new BildirimlerimEkrani.BildirimBilgisi(
            sonrakiBildirimId++, baslik, mesaj, java.time.LocalDateTime.now(), false));
    }

    private void bildirimlerimEkraniniAc() {
        BildirimlerimEkrani ekran = new BildirimlerimEkrani(this, geciciBildirimler, id -> {
            for (int i = 0; i < geciciBildirimler.size(); i++) {
                var bildirim = geciciBildirimler.get(i);
                if (bildirim.id() == id) {
                    geciciBildirimler.set(i, bildirim.okunduYap());
                    return true;
                }
            }
            return false;
        });
        ekran.setTitle("Al Senin Olsun | Bildirimlerim (Test modu)");
        ekran.setVisible(true);
    }

    private void degerlendirmelerimEkraniniAc() {
        // Gercek tamamlanmis satislar henuz backend'den gelmiyor.
        // Tek tarafli test onaylari tamamlanmis satis sayilmaz.
        new DegerlendirmelerimEkrani(this, List.of(),
            (satisId, degerlendirme) -> false).setVisible(true);
    }

    private void profilimEkraniniAc() {
        try {
            var profil = new servis.ProfilOkuyucu().getir(kullanici.getKullaniciId());
            new ProfilEkrani(this, profil,
                this::ilanlarimEkraniniAc, this::favorilerimEkraniniAc).setVisible(true);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Profil bilgileri yüklenemedi.", "Bağlantı hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void favorilerimEkraniniAc() {

        // Guncel aktif ilanlari ve kullanicinin favorilerini al
        verileriYukle();
        if (!veriYuklendi || !favorilerYuklendi) {
            return;
        }

        List<FavorilerEkrani.FavoriIlan> favoriler = new ArrayList<>();

        for (IlanOzet ozet : ilanlar) {
            Ilan ilan = ozet.getIlan();

            if (favoriIlanIdleri.contains(ilan.getIlanId())) {
                favoriler.add(new FavorilerEkrani.FavoriIlan(
                    ilan.getIlanId(),
                    ilan.getBaslik(),
                    ilan.getFiyat(),
                    ozet.getKategoriAdi(),
                    ilan.getUrunDurumu().getGorunenAd(),
                    ozet.getSaticiBasHarfleri(),
                    ozet.getBolumAdi(),
                    ozet.getKapakFotografi()
                ));
            }
        }

        FavorilerEkrani ekran = new FavorilerEkrani(
            this,
            favoriler,
            ilanId -> {
                for (IlanOzet ozet : ilanlar) {
                    if (ozet.getIlan().getIlanId() == ilanId) {
                        ilanDetayiniAc(ozet);
                        break;
                    }
                }
            },
            ilanId -> favoriDurumunuKaydet(ilanId, false)
        );

        ekran.setVisible(true);
        verileriYukle();
    }

    // GERCEK ILAN OLUSTURMA EKRANI
    // GERCEK ILANLARIM EKRANI
private void ilanlarimEkraniniAc() {

    try {

        int kullaniciId =
            kullanici.getKullaniciId();

        List<Kategori> kategoriler =
            ilanServisi.kategorileriGetir();

        List<String> kategoriAdlari =
            kategoriler.stream()
                .map(Kategori::getKategoriAdi)
                .toList();

        List<IlanOzet> ozetler =
            ilanServisi.kullaniciIlanOzetleriGetir(
                kullaniciId
            );

        List<IlanBilgisi> kendiIlanlarim =
            new ArrayList<>();

        // Kullanicinin ilanlarini hazirla
        for (IlanOzet ozet : ozetler) {

            Ilan ilan = ozet.getIlan();

            List<String> fotografYollari =
                ilanServisi.fotograflariGetir(
                    ilan.getIlanId()
                )
                .stream()
                .sorted(
                    Comparator.comparingInt(
                        IlanFotografi::getSira
                    )
                )
                .map(IlanFotografi::getDosyaYolu)
                .toList();

            kendiIlanlarim.add(
                new IlanBilgisi(
                    ilan.getIlanId(),
                    ilan.getBaslik(),
                    ilan.getFiyat(),
                    ozet.getKategoriAdi(),
                    ilan.getUrunDurumu().getGorunenAd(),
                    ilan.getAciklama(),
                    ilan.getIlanDurumu().name(),
                    ozet.getSaticiBasHarfleri(),
                    ozet.getBolumAdi(),
                    fotografYollari
                )
            );
        }

        IlanlarimEkrani ekran =
            new IlanlarimEkrani(
                this,
                kendiIlanlarim,
                kategoriAdlari,

                // Gercek ilan guncelleme
                yeniIlan -> {

                    try {

                        int kategoriId =
                            kategoriler.stream()
                                .filter(k ->
                                    k.getKategoriAdi()
                                        .equals(yeniIlan.kategori())
                                )
                                .findFirst()
                                .orElseThrow(() ->
                                    new IllegalArgumentException(
                                        "Kategori bulunamadi."
                                    )
                                )
                                .getKategoriId();

                        UrunDurumu durum =
                            switch (yeniIlan.urunDurumu()) {

                                case "Sıfır" ->
                                    UrunDurumu.SIFIR;

                                case "Az kullanılmış" ->
                                    UrunDurumu.AZ_KULLANILMIS;

                                case "İyi" ->
                                    UrunDurumu.IYI;

                                case "Yıpranmış" ->
                                    UrunDurumu.YIPRANMIS;

                                default ->
                                    throw new IllegalArgumentException(
                                        "Gecersiz urun durumu."
                                    );
                            };

                        return ilanServisi.ilanGuncelle(
                            yeniIlan.id(),
                            kullaniciId,
                            kategoriId,
                            yeniIlan.baslik(),
                            yeniIlan.aciklama(),
                            yeniIlan.fiyat(),
                            durum
                        );

                    } catch (SQLException
                            | IllegalArgumentException e) {

                        e.printStackTrace();

                        return false;
                    }
                },

                // Gercek ilan kaldirma
                ilanId -> {

                    try {

                        return ilanServisi.ilaniKaldir(
                            ilanId,
                            kullaniciId
                        );

                    } catch (SQLException e) {

                        e.printStackTrace();

                        return false;
                    }
                }
            );

        // Ilanlarim kapaninca ana sayfayi yenile
        ekran.addWindowListener(
            new WindowAdapter() {

                @Override
                public void windowClosed(WindowEvent e) {

                    AnaSayfa.this.setEnabled(true);

                    verileriYukle();

                    AnaSayfa.this.toFront();
                }
            }
        );

        setEnabled(false);

        ekran.setVisible(true);

    } catch (SQLException e) {

        e.printStackTrace();

        JOptionPane.showMessageDialog(
            this,
            "İlanlarınız yüklenemedi.",
            "Hata",
            JOptionPane.ERROR_MESSAGE
        );
    }
}


    private void ilanOlusturmaEkraniniAc() {

        IlanOlusturmaEkrani ekran =
            new IlanOlusturmaEkrani(
                this,
                kullanici
            );

        ekran.setVisible(true);

        // Pencere kapandiktan sonra ilanlari yenile
        verileriYukle();
    }
}
