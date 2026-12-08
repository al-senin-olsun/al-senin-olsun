package arayuz;

import java.awt.*;
import java.util.Arrays;
import java.util.List;

import javax.swing.*;

import arayuz.tema.RenkPaleti;
import dao.FakulteDAO;
import dao.BolumDAO;
import model.Fakulte;
import model.Bolum;
import servis.KullaniciServisi;

public class KayitEkrani extends JDialog {

    private final JTextField adAlani = new JTextField();
    private final JTextField soyadAlani = new JTextField();
    private final JTextField ogrenciNoAlani = new JTextField();

    private final JPasswordField sifreAlani =
        new JPasswordField();

    private final JPasswordField sifreTekrarAlani =
        new JPasswordField();

    private final JComboBox<Fakulte> fakulteKutusu =
        new JComboBox<>();

    private final JComboBox<Bolum> bolumKutusu =
        new JComboBox<>();

    private final JCheckBox aydinlatmaKutusu =
        new JCheckBox("Bilgilendirme metnini okudum.");

    private final JButton kayitButonu =
        new JButton("Kayıt ol");

    private final FakulteDAO fakulteDAO = new FakulteDAO();
    private final BolumDAO bolumDAO = new BolumDAO();

    private final KullaniciServisi servis =
        new KullaniciServisi();

    public KayitEkrani(JFrame sahibi) {

        super(sahibi, "Al Senin Olsun | Kayıt Ol", true);

        setSize(1050, 780);
        setMinimumSize(new Dimension(850, 650));
        setLocationRelativeTo(sahibi);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel anaPanel = new JPanel(new GridLayout(1, 2));

        anaPanel.add(markaPaneliOlustur());
        anaPanel.add(formOlustur());

        setContentPane(anaPanel);

        fakulteKutusu.addActionListener(
            e -> bolumleriYukle()
        );

        kayitButonu.addActionListener(
            e -> kayitOl()
        );

        fakulteleriYukle();
    }

    private JPanel markaPaneliOlustur() {

        JPanel panel = new JPanel();

        panel.setBackground(RenkPaleti.KOYU_KAHVERENGI);

        panel.setLayout(
            new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        JLabel logo = new JLabel("🤝");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        logo.setForeground(RenkPaleti.BEJ);

        JLabel marka = new JLabel("al, senin olsun.");
        marka.setFont(new Font("Segoe UI", Font.BOLD, 38));
        marka.setForeground(RenkPaleti.KREM);

        JLabel slogan = new JLabel(
            "Benim fazlam, senin ihtiyacın."
        );

        slogan.setForeground(RenkPaleti.BEJ);
        slogan.setFont(new Font("Segoe UI", Font.PLAIN, 17));

        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        marka.setAlignmentX(Component.CENTER_ALIGNMENT);
        slogan.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(logo);
        panel.add(Box.createVerticalStrut(20));
        panel.add(marka);
        panel.add(Box.createVerticalStrut(15));
        panel.add(slogan);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JScrollPane formOlustur() {

        JPanel form = new JPanel();

        form.setLayout(
            new BoxLayout(form, BoxLayout.Y_AXIS)
        );

        form.setBackground(RenkPaleti.KREM);

        form.setBorder(
            BorderFactory.createEmptyBorder(25, 45, 25, 45)
        );

        JLabel baslik = new JLabel("Aramıza katıl!");

        baslik.setFont(new Font("Segoe UI", Font.BOLD, 30));

        form.add(baslik);
        form.add(Box.createVerticalStrut(8));
        form.add(new JLabel("Öğrenci hesabını oluştur."));
        form.add(Box.createVerticalStrut(20));

        alanEkle(form, "Ad", adAlani);
        alanEkle(form, "Soyad", soyadAlani);
        alanEkle(form, "Öğrenci numarası", ogrenciNoAlani);
        alanEkle(form, "Fakülte", fakulteKutusu);
        alanEkle(form, "Bölüm", bolumKutusu);
        alanEkle(form, "Şifre", sifreAlani);
        alanEkle(form, "Şifre tekrar", sifreTekrarAlani);

        JButton metinButonu =
            new JButton("Bilgilendirme metnini oku");

        metinButonu.addActionListener(e ->
            JOptionPane.showMessageDialog(
                this,
                "Bu uygulama bir öğrenci projesidir.\n"
                + "Ad, soyad, öğrenci numarası ve bölüm "
                + "bilgileri hesap işlemleri için kullanılır.\n"
                + "Şifreler güvenli özet olarak saklanır.\n"
                + "Test aşamasında gerçek kişisel veri kullanmayınız.",
                "Bilgilendirme",
                JOptionPane.INFORMATION_MESSAGE
            )
        );

        form.add(metinButonu);

        aydinlatmaKutusu.setOpaque(false);
        form.add(aydinlatmaKutusu);
        form.add(Box.createVerticalStrut(12));

        kayitButonu.setBackground(
            RenkPaleti.KOYU_KAHVERENGI
        );

        kayitButonu.setForeground(RenkPaleti.BEYAZ);

        kayitButonu.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        form.add(kayitButonu);
        form.add(Box.createVerticalStrut(12));

        JButton geriButonu = new JButton("Giriş ekranına dön");

        geriButonu.setBackground(RenkPaleti.BEJ);
        geriButonu.setForeground(RenkPaleti.KOYU_KAHVERENGI);

        geriButonu.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 40)
        );

        geriButonu.addActionListener(e -> dispose());

        form.add(geriButonu);

        for (Component bilesen : form.getComponents()) {
            if (bilesen instanceof JComponent jc) {
                jc.setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }

        JScrollPane kaydirma = new JScrollPane(form);
        kaydirma.setBorder(null);
        kaydirma.getVerticalScrollBar().setUnitIncrement(16);

        return kaydirma;
    }

    private void alanEkle(
            JPanel panel, String baslik, JComponent alan) {

        panel.add(new JLabel(baslik));
        panel.add(Box.createVerticalStrut(5));

        alan.setPreferredSize(new Dimension(320, 36));

        alan.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 36)
        );

        panel.add(alan);
        panel.add(Box.createVerticalStrut(10));
    }

    private void fakulteleriYukle() {

        try {

            List<Fakulte> fakulteler =
                fakulteDAO.fakulteleriGetir();

            fakulteKutusu.removeAllItems();

            for (Fakulte fakulte : fakulteler) {
                fakulteKutusu.addItem(fakulte);
            }

            fakulteKutusu.setSelectedIndex(-1);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Fakülteler yüklenemedi."
            );
        }
    }

    private void bolumleriYukle() {

        bolumKutusu.removeAllItems();

        Fakulte secilen =
            (Fakulte) fakulteKutusu.getSelectedItem();

        if (secilen == null) {
            return;
        }

        try {

            List<Bolum> bolumler =
                bolumDAO.fakulteyeGoreGetir(
                    secilen.getFakulteId()
                );

            for (Bolum bolum : bolumler) {
                bolumKutusu.addItem(bolum);
            }

            bolumKutusu.setSelectedIndex(-1);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Bölümler yüklenemedi."
            );
        }
    }

    private void kayitOl() {

        Bolum bolum =
            (Bolum) bolumKutusu.getSelectedItem();

        if (bolum == null) {
            JOptionPane.showMessageDialog(
                this, "Fakülte ve bölümünüzü seçiniz."
            );
            return;
        }

        if (!aydinlatmaKutusu.isSelected()) {
            JOptionPane.showMessageDialog(
                this, "Bilgilendirme metnini okuyunuz."
            );
            return;
        }

        String ad = adAlani.getText();
        String soyad = soyadAlani.getText();
        String no = ogrenciNoAlani.getText().trim();

        char[] sifre = sifreAlani.getPassword();

        char[] tekrar = sifreTekrarAlani.getPassword();

        kayitButonu.setEnabled(false);
        kayitButonu.setText("Kayıt yapılıyor...");

        sifreAlani.setText("");
        sifreTekrarAlani.setText("");

        SwingWorker<Boolean, Void> worker =
            new SwingWorker<>() {

                @Override
                protected Boolean doInBackground()
                        throws Exception {

                    try {

                        return servis.kayitOl(
                            no, ad, soyad,
                            bolum.getBolumId(),
                            sifre, tekrar
                        );

                    } finally {

                        Arrays.fill(sifre, '\0');
                        Arrays.fill(tekrar, '\0');
                    }
                }

                @Override
                protected void done() {

                    try {

                        if (get()) {

                            JOptionPane.showMessageDialog(
                                KayitEkrani.this,
                                "Hesabınız başarıyla oluşturuldu!"
                            );

                            dispose();

                        } else {

                            JOptionPane.showMessageDialog(
                                KayitEkrani.this,
                                "Kayıt tamamlanamadı."
                            );
                        }

                    } catch (Exception e) {

                        Throwable sebep = e.getCause();

                        String mesaj =
                            sebep instanceof IllegalArgumentException
                            ? sebep.getMessage()
                            : "Kayıt sırasında bir hata oluştu.";

                        JOptionPane.showMessageDialog(
                            KayitEkrani.this, mesaj
                        );

                    } finally {

                        kayitButonu.setEnabled(true);
                        kayitButonu.setText("Kayıt ol");
                    }
                }
            };

        worker.execute();
    }
}