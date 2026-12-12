package test;

import model.TalepOzet;
import model.RezervasyonOzet;
import model.UrunDurumu;
import servis.IlanServisi;
import servis.TalepServisi;
import veritabani.VeritabaniBaglantisi;
import java.awt.image.BufferedImage;
import java.io.File;
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import javax.imageio.ImageIO;

public class IlanRezervasyonKorumaTesti {
    private static int basarili;
    public static void main(String[] args) throws Exception {
        if (args.length != 3) throw new IllegalArgumentException("Kullanim: saticiId aliciId kategoriId");
        int satici = Integer.parseInt(args[0]);
        int alici = Integer.parseInt(args[1]);
        int kategori = Integer.parseInt(args[2]);
        if (satici <= 0 || alici <= 0 || kategori <= 0 || satici == alici)
            throw new IllegalArgumentException("Farkli gecerli test kullanicilari gerekli.");
        var ilan = new IlanServisi();
        var talep = new TalepServisi();
        File fotograf = File.createTempFile("ilan-koruma-", ".png");
        int ilanId = 0, rezervasyonId = 0;
        try {
            ImageIO.write(new BufferedImage(100,100,BufferedImage.TYPE_INT_RGB), "png", fotograf);
            ilanId = ilan.ilanOlustur(satici, kategori, "Rezervasyon Koruma Testi", "Otomatik test ilani", new BigDecimal("100.00"), UrunDurumu.IYI, List.of(fotograf));
            final int id = ilanId;
            System.out.println("Test ilani ID: " + id);
            kontrol(talep.talepGonder(alici,id), "Talep gonderildi");
            int t = talep.talepleriGetir(alici).stream().filter(x -> x.ilanId()==id && x.durum()==TalepOzet.Durum.BEKLEMEDE).findFirst().orElseThrow().id();
            kontrol(talep.talepDurumunuDegistir(satici,t,TalepOzet.Durum.ONAYLANDI), "Talep kabul edildi");
            rezervasyonId = talep.rezervasyonlariGetir(alici).stream().filter(x -> x.ilanId()==id && x.durum()==RezervasyonOzet.Durum.AKTIF).findFirst().orElseThrow().id();
            kontrol(engellendi("UPDATE ilanlar SET fiyat=200.00 WHERE ilan_id=?",id), "Rezerve ilan fiyat degisikligi engellendi");
            kontrol(engellendi("UPDATE ilanlar SET baslik='Degistirildi' WHERE ilan_id=?",id), "Rezerve ilan baslik degisikligi engellendi");
            kontrol(engellendi("UPDATE ilanlar SET ilan_durumu='KALDIRILDI' WHERE ilan_id=?",id), "Rezerve ilan kaldirma engellendi");
            kontrol(engellendi("UPDATE ilanlar SET ilan_durumu='SATILDI' WHERE ilan_id=?",id), "Rezervasyon surerken dogrudan satis engellendi");
            kontrol(talep.rezervasyonIptalEt(alici,rezervasyonId), "Rezervasyon iptal edildi");
            try (Connection c = VeritabaniBaglantisi.baglan(); PreparedStatement p = c.prepareStatement("UPDATE ilanlar SET fiyat=200.00 WHERE ilan_id=?")) {
                p.setInt(1,id); kontrol(p.executeUpdate()==1,"Iptalden sonra fiyat degistirilebilir");
            }
            kontrol(ilan.ilaniKaldir(id,satici), "Iptalden sonra ilan kaldirilabilir");
            System.out.println("BASARILI TEST: " + basarili + "/9");
        } finally {
            try {
                if (rezervasyonId > 0 && talep.aktifRezervasyonVarMi(ilanId)) talep.rezervasyonIptalEt(satici,rezervasyonId);
                if (ilanId > 0) {
                    final int id = ilanId;
                    for (TalepOzet t : talep.talepleriGetir(satici)) {
                        if (t.ilanId()==id && t.durum()==TalepOzet.Durum.BEKLEMEDE)
                            talep.talepDurumunuDegistir(satici,t.id(),TalepOzet.Durum.REDDEDILDI);
                    }
                    if (!talep.aktifRezervasyonVarMi(id)) ilan.ilaniKaldir(id,satici);
                }
            } finally { fotograf.delete(); }
        }
    }
    // Transaction rollback: koruma eksikse bile test ilani degismez.
    private static boolean engellendi(String sql,int id) throws SQLException {
        try (Connection c = VeritabaniBaglantisi.baglan()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setInt(1,id); p.executeUpdate(); return false;
            } catch (SQLException e) {
                if ("45000".equals(e.getSQLState()) && e.getMessage().contains("Aktif rezervasyon bulunan ilan")) return true;
                throw e;
            } finally { c.rollback(); }
        }
    }
    private static void kontrol(boolean sonuc,String ad) {
        if (!sonuc) throw new AssertionError("BASARISIZ: " + ad);
        basarili++; System.out.println("[OK] " + ad);
    }
}
