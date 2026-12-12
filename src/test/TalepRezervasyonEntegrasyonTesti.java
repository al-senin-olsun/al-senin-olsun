package test;

import model.TalepOzet;
import model.TalepOzet.Durum;
import model.RezervasyonOzet;
import model.UrunDurumu;
import servis.TalepServisi;
import servis.IlanServisi;
import java.awt.image.BufferedImage;
import java.io.File;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;

public class TalepRezervasyonEntegrasyonTesti {
    private static int basarili;

    public static void main(String[] args) throws Exception {
        if (args.length < 3 || args.length > 4) {
            throw new IllegalArgumentException("Kullanim: saticiId aliciId kategoriId [ikinciAliciId]");
        }
        int satici = Integer.parseInt(args[0]);
        int alici = Integer.parseInt(args[1]);
        int kategori = Integer.parseInt(args[2]);
        int ikinciAlici = args.length == 4 ? Integer.parseInt(args[3]) : 0;
        if (satici <= 0 || alici <= 0 || kategori <= 0 || satici == alici
                || (args.length == 4 && (ikinciAlici <= 0 || ikinciAlici == satici || ikinciAlici == alici))) {
            throw new IllegalArgumentException("Gecerli ve farkli kullanici ID'leri sec.");
        }
        TalepServisi servis = new TalepServisi();
        IlanServisi ilanServisi = new IlanServisi();
        File fotograf = File.createTempFile("talep-test-", ".png");
        int ilanId = 0;
        try {
            ImageIO.write(new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB), "png", fotograf);
            ilanId = ilanServisi.ilanOlustur(satici, kategori, "Talep Rezervasyon Testi",
                    "Otomatik test ilanidir.", new BigDecimal("150.00"), UrunDurumu.IYI, List.of(fotograf));
            final int id = ilanId;
            System.out.println("Test ilani ID: " + id);
            kontrol(!servis.talepGonder(satici, id), "Kendi ilanina talep gonderilemez");
            kontrol(servis.talepGonder(alici, id), "Talep gonderme");
            kontrol(!servis.talepGonder(alici, id), "Mukerrer bekleyen talep engeli");
            TalepOzet talep = bekleyen(servis, alici, id);
            kontrol(!talep.gelen() && talep.fiyat().compareTo(new BigDecimal("150.00")) == 0,
                    "Giden talep ve fiyat kaydi");
            kontrol(servis.talepleriGetir(satici).stream().anyMatch(t -> t.id() == talep.id() && t.gelen()),
                    "Satici gelen talebi gorur");
            kontrol(!servis.talepDurumunuDegistir(alici, talep.id(), Durum.ONAYLANDI), "Alici kabul edemez");
            kontrol(!servis.talepDurumunuDegistir(satici, talep.id(), Durum.IPTAL_EDILDI), "Satici alici adina iptal edemez");
            kontrol(servis.talepDurumunuDegistir(alici, talep.id(), Durum.IPTAL_EDILDI), "Alici talebini iptal eder");
            kontrol(servis.talepGonder(alici, id), "Iptalden sonra yeniden talep");
            TalepOzet ikinci = bekleyen(servis, alici, id);
            kontrol(servis.talepDurumunuDegistir(satici, ikinci.id(), Durum.REDDEDILDI), "Satici talebi reddeder");
            kontrol(!servis.aktifRezervasyonVarMi(id), "Ret rezervasyon olusturmaz");
            kontrol(servis.talepGonder(alici, id), "Retten sonra yeniden talep");
            TalepOzet son = bekleyen(servis, alici, id);
            if (ikinciAlici != 0) {
                kontrol(servis.talepGonder(ikinciAlici, id), "Baska alici da talep gonderir");
                kontrol(servis.talepleriGetir(ikinciAlici).stream().noneMatch(t -> t.id() == son.id()),
                        "Ucuncu kullanici diger alicinin talebini goremez");
            }
            // Iki thread ayni anda kabul etmeye calisir. Yalniz biri basarili olmali.
            try (var havuz = Executors.newFixedThreadPool(2)) {
                var a = havuz.submit(() -> servis.talepDurumunuDegistir(satici, son.id(), Durum.ONAYLANDI));
                var b = havuz.submit(() -> servis.talepDurumunuDegistir(satici, son.id(), Durum.ONAYLANDI));
                kontrol(a.get() ^ b.get(), "Es zamanli kabul yalniz bir kez basarili");
            }
            kontrol(servis.aktifRezervasyonVarMi(id), "Kabul aktif rezervasyon olusturur");
            List<RezervasyonOzet> rezervasyonlar = servis.rezervasyonlariGetir(alici).stream()
                    .filter(r -> r.ilanId() == id && r.durum() == RezervasyonOzet.Durum.AKTIF).toList();
            kontrol(rezervasyonlar.size() == 1, "Tek aktif rezervasyon");
            RezervasyonOzet rezervasyon = rezervasyonlar.get(0);
            kontrol(!rezervasyon.saticiyim() && rezervasyon.talepId() == son.id(), "Alicinin rezervasyon bilgisi");
            kontrol(servis.rezervasyonlariGetir(satici).stream().anyMatch(r -> r.id() == rezervasyon.id() && r.saticiyim()),
                    "Satici da rezervasyonu gorur");
            kontrol(!servis.talepGonder(alici, id), "Rezerve ilana yeni talep engeli");
            if (ikinciAlici != 0) {
                kontrol(servis.talepleriGetir(ikinciAlici).stream().anyMatch(t -> t.ilanId() == id && t.durum() == Durum.REDDEDILDI),
                        "Diger bekleyen talep otomatik reddedilir");
                kontrol(!servis.rezervasyonIptalEt(ikinciAlici, rezervasyon.id()), "Ucuncu kisi rezervasyonu iptal edemez");
                kontrol(servis.rezervasyonlariGetir(ikinciAlici).stream().noneMatch(r -> r.id() == rezervasyon.id()),
                        "Ucuncu kisi rezervasyonu goremez");
            }
            kontrol(servis.rezervasyonIptalEt(alici, rezervasyon.id()), "Alici rezervasyonu iptal eder");
            kontrol(!servis.aktifRezervasyonVarMi(id), "Iptal sonrasi rezervasyon kalkar");
            kontrol(servis.talepGonder(alici, id), "Rezervasyon iptalinden sonra talep");
            TalepOzet sonBekleyen = bekleyen(servis, alici, id);
            kontrol(ilanServisi.ilaniKaldir(id, satici), "Test ilanini yayindan kaldirma");
            kontrol(!servis.talepDurumunuDegistir(satici, sonBekleyen.id(), Durum.ONAYLANDI), "Pasif ilan kabul edilemez");
            kontrol(!servis.talepGonder(alici, id), "Pasif ilana talep gonderilemez");
            kontrol(servis.talepDurumunuDegistir(alici, sonBekleyen.id(), Durum.IPTAL_EDILDI), "Pasif ilanin bekleyen talebi iptal edilebilir");
            System.out.println("BASARILI TEST: " + basarili + "/" + (ikinciAlici == 0 ? 25 : 30));
        } finally {
            try {
                if (ilanId > 0) {
                    final int id = ilanId;
                    for (RezervasyonOzet r : servis.rezervasyonlariGetir(satici)) {
                        if (r.ilanId() == id && r.durum() == RezervasyonOzet.Durum.AKTIF)
                            servis.rezervasyonIptalEt(satici, r.id());
                    }
                    for (TalepOzet t : servis.talepleriGetir(satici)) {
                        if (t.ilanId() == id && t.durum() == Durum.BEKLEMEDE)
                            servis.talepDurumunuDegistir(satici, t.id(), Durum.REDDEDILDI);
                    }
                    ilanServisi.ilaniKaldir(id, satici);
                }
            } finally { fotograf.delete(); }
        }
    }

    private static TalepOzet bekleyen(TalepServisi servis, int alici, int ilanId) throws Exception {
        return servis.talepleriGetir(alici).stream().filter(t -> t.ilanId() == ilanId
                && t.durum() == Durum.BEKLEMEDE && !t.gelen()).findFirst().orElseThrow();
    }

    private static void kontrol(boolean sonuc, String ad) {
        if (!sonuc) throw new AssertionError("BASARISIZ: " + ad);
        basarili++;
        System.out.println("[OK] " + ad);
    }
}
