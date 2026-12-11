package arayuz;

import java.awt.*;
import java.util.Arrays;
import java.util.Optional;

import javax.swing.*;

import arayuz.tema.RenkPaleti;
import model.Kullanici;
import servis.KullaniciServisi;

public class GirisEkrani extends JFrame {

    private final JTextField ogrenciNoAlani =
        new JTextField();

    private final JPasswordField sifreAlani =
        new JPasswordField();

    private final JButton girisButonu =
        new JButton("Giriş yap");

    private final JButton kayitButonu =
        new JButton("Kayıt ol");

    private final JLabel mesajEtiketi =
        new JLabel(" ");

    private final KullaniciServisi kullaniciServisi =
        new KullaniciServisi();

    public GirisEkrani() {

        setTitle("Al Senin Olsun | Giriş Yap");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel anaPanel = new JPanel(
            new GridLayout(1, 2)
        );

        anaPanel.add(markaPaneliOlustur());
        anaPanel.add(girisPaneliOlustur());

        setContentPane(anaPanel);

        girisButonu.addActionListener(
            e -> girisYap()
        );

        getRootPane().setDefaultButton(girisButonu);

        kayitButonu.addActionListener(e -> {

            KayitEkrani kayitEkrani =
                new KayitEkrani(this);

            kayitEkrani.setVisible(true);
        });
    }

    // Sol taraftaki marka paneli
    private JPanel markaPaneliOlustur() {

        JPanel panel = new JPanel();

        panel.setBackground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        panel.setLayout(
            new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                40, 25, 40, 25
            )
        );

        JLabel logo = new JLabel("🤝");

        logo.setFont(
            new Font("Segoe UI Emoji", Font.PLAIN, 64)
        );

        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setForeground(RenkPaleti.BEJ);

        JLabel marka = new JLabel("al, senin olsun.");

        marka.setFont(
            new Font("Segoe UI", Font.BOLD, 38)
        );

        marka.setForeground(RenkPaleti.KREM);
        marka.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel slogan = new JLabel(
            "Benim fazlam, senin ihtiyacın."
        );

        slogan.setFont(
            new Font("Segoe UI", Font.PLAIN, 17)
        );

        slogan.setForeground(RenkPaleti.BEJ);
        slogan.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel aciklama = new JLabel(
            "BAİBÜ öğrencilerine özel"
        );

        aciklama.setForeground(RenkPaleti.BEJ);
        aciklama.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());

        panel.add(logo);
        panel.add(Box.createVerticalStrut(20));

        panel.add(marka);
        panel.add(Box.createVerticalStrut(15));

        panel.add(slogan);

        panel.add(Box.createVerticalGlue());

        panel.add(aciklama);

        return panel;
    }

    // Sag taraftaki giris formu
    private JPanel girisPaneliOlustur() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(RenkPaleti.KREM);

        JPanel form = new JPanel();

        form.setLayout(
            new BoxLayout(form, BoxLayout.Y_AXIS)
        );

        form.setOpaque(false);

        JLabel baslik = new JLabel("Hoş geldin!");

        baslik.setFont(
            new Font("Segoe UI", Font.BOLD, 32)
        );

        JLabel altBaslik = new JLabel(
            "Alışverişe başlamak için giriş yap."
        );

        form.add(baslik);
        form.add(Box.createVerticalStrut(8));
        form.add(altBaslik);
        form.add(Box.createVerticalStrut(35));

        form.add(new JLabel("Öğrenci numarası"));
        form.add(Box.createVerticalStrut(8));

        ogrenciNoAlani.putClientProperty(
            "JTextField.placeholderText",
            "9 haneli öğrenci numarası"
        );

        bilesenBoyutlandir(ogrenciNoAlani, 46);

        form.add(ogrenciNoAlani);
        form.add(Box.createVerticalStrut(20));

        form.add(new JLabel("Şifre"));
        form.add(Box.createVerticalStrut(8));

        sifreAlani.putClientProperty(
            "JTextField.placeholderText",
            "Şifrenizi giriniz"
        );

        bilesenBoyutlandir(sifreAlani, 46);

        form.add(sifreAlani);
        form.add(Box.createVerticalStrut(15));

        mesajEtiketi.setForeground(RenkPaleti.HATA);

        mesajEtiketi.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        form.add(mesajEtiketi);
        form.add(Box.createVerticalStrut(12));

        bilesenBoyutlandir(girisButonu, 46);

        girisButonu.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );

        form.add(girisButonu);
        form.add(Box.createVerticalStrut(25));

        form.add(new JLabel("Henüz hesabın yok mu?"));
        form.add(Box.createVerticalStrut(10));

        bilesenBoyutlandir(kayitButonu, 42);

        kayitButonu.setBackground(RenkPaleti.BEJ);

        kayitButonu.setForeground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        kayitButonu.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );

        form.add(kayitButonu);

        for (Component bilesen : form.getComponents()) {

            if (bilesen instanceof JComponent jc) {

                jc.setAlignmentX(
                    Component.LEFT_ALIGNMENT
                );
            }
        }

        panel.add(form);

        return panel;
    }

    // Ortak bilesen boyutlari
    private void bilesenBoyutlandir(
            JComponent bilesen, int yukseklik) {

        Dimension boyut =
            new Dimension(320, yukseklik);

        bilesen.setPreferredSize(boyut);
        bilesen.setMaximumSize(boyut);
    }

    // Gercek kullanici giris islemi
    private void girisYap() {

        String ogrenciNo =
            ogrenciNoAlani.getText().trim();

        char[] sifre = sifreAlani.getPassword();

        if (!ogrenciNo.matches("[0-9]{9}")
                || sifre.length == 0) {

            mesajEtiketi.setForeground(
                RenkPaleti.HATA
            );

            mesajEtiketi.setText(
                "Numaranızı ve şifrenizi kontrol edin."
            );

            Arrays.fill(sifre, '\0');

            return;
        }

        girisButonu.setEnabled(false);
        kayitButonu.setEnabled(false);

        mesajEtiketi.setForeground(
            RenkPaleti.KAHVERENGI
        );

        mesajEtiketi.setText("Giriş kontrol ediliyor...");

        sifreAlani.setText("");

        SwingWorker<Optional<Kullanici>, Void> worker =
            new SwingWorker<>() {

                @Override
                protected Optional<Kullanici>
                        doInBackground() throws Exception {

                    try {

                        return kullaniciServisi.girisYap(
                            ogrenciNo, sifre
                        );

                    } finally {

                        Arrays.fill(sifre, '\0');
                    }
                }

                @Override
                protected void done() {

                    try {

                        Optional<Kullanici> sonuc = get();

                        if (sonuc.isPresent()) {

                            Kullanici kullanici =
                                sonuc.get();

                            mesajEtiketi.setForeground(
                                RenkPaleti.BASARILI
                            );

                            mesajEtiketi.setText(
                                "Giriş başarılı!"
                            );

                            JOptionPane.showMessageDialog(
                                GirisEkrani.this,
                                "Hoş geldin, "
                                + kullanici.getAd()
                                + "!"
                            );

                            // Ana sayfayi ac
                            AnaSayfa anaSayfa =
                                new AnaSayfa(kullanici);

                            anaSayfa.setVisible(true);

                            // Giris ekranini kapat
                            GirisEkrani.this.dispose();

                        } else {

                            mesajEtiketi.setForeground(
                                RenkPaleti.HATA
                            );

                            mesajEtiketi.setText(
                                "Öğrenci numarası veya şifre hatalı."
                            );
                        }

                    } catch (Exception e) {

                        e.printStackTrace();

                        mesajEtiketi.setForeground(
                            RenkPaleti.HATA
                        );

                        mesajEtiketi.setText(
                            "Giriş veya ana sayfa açılırken hata oluştu."
                        );

                    } finally {

                        girisButonu.setEnabled(true);
                        kayitButonu.setEnabled(true);
                    }
                }
            };

        worker.execute();
    }
}