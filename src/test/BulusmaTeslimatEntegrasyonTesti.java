package test;

import model.BulusmaOzet;
import model.RezervasyonOzet;
import model.TalepOzet;
import model.UrunDurumu;
import servis.BulusmaServisi;
import servis.TalepServisi;
import servis.IlanServisi;
import veritabani.VeritabaniBaglantisi;
import java.awt.image.BufferedImage;
import java.io.File;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import javax.imageio.ImageIO;

public class BulusmaTeslimatEntegrasyonTesti {
    private static int basarili;
    public static void main(String[] args) throws Exception {
        if(args.length!=3) throw new IllegalArgumentException("Kullanim: saticiId aliciId kategoriId");
        int satici=Integer.parseInt(args[0]), alici=Integer.parseInt(args[1]), kategori=Integer.parseInt(args[2]);
        if(satici<=0 || alici<=0 || kategori<=0 || satici==alici) throw new IllegalArgumentException("Farkli ve gecerli ID'ler gerekli.");
        BulusmaServisi servis=new BulusmaServisi();
        TalepServisi talep=new TalepServisi();
        IlanServisi ilan=new IlanServisi();
        File fotograf=File.createTempFile("bulusma-test-", ".png");
        int ilanId=0, rezervasyonId=0;
        try {
            ImageIO.write(new BufferedImage(100,100,BufferedImage.TYPE_INT_RGB),"png",fotograf);
            ilanId=ilan.ilanOlustur(satici,kategori,"Bulusma Teslimat Testi","Otomatik test ilani",new BigDecimal("150.00"),UrunDurumu.IYI,List.of(fotograf));
            final int id=ilanId;
            System.out.println("Test ilani ID: "+id);
            var noktalar=servis.noktalariGetir();
            kontrol(!noktalar.isEmpty(),"Bulusma noktalari listeleniyor");
            int nokta=noktalar.getFirst().id();
            kontrol(talep.talepGonder(alici,id),"Talep gonderme");
            var t=talep.talepleriGetir(alici).stream().filter(x->x.ilanId()==id && x.durum()==TalepOzet.Durum.BEKLEMEDE).findFirst().orElseThrow();
            kontrol(talep.talepDurumunuDegistir(satici,t.id(),TalepOzet.Durum.ONAYLANDI),"Talep kabul ve rezervasyon");
            rezervasyonId=talep.rezervasyonlariGetir(alici).stream().filter(x->x.ilanId()==id && x.durum()==RezervasyonOzet.Durum.AKTIF).findFirst().orElseThrow().id();
            final int r=rezervasyonId;
            kontrol(!bul(servis,alici,r).planlandiMi(),"Yeni rezervasyon plansiz");
            kontrol(!servis.teslimatiOnayla(alici,r),"Plansiz teslimat engeli");
            kontrol(!servis.planKaydet(alici,r,nokta,LocalDateTime.now().minusDays(1)),"Gecmis tarih engeli");
            LocalDateTime yarin=LocalDateTime.now().plusDays(1).withNano(0);
            kontrol(servis.planKaydet(alici,r,nokta,yarin),"Bulusma plani kaydi");
            kontrol(yarin.equals(bul(new BulusmaServisi(),satici,r).zaman()),"Plan kalici ve saticiya gorunuyor");
            kontrol(!bul(servis,alici,r).saticiyim() && bul(servis,satici,r).saticiyim(),"Roller dogru");
            kontrol(servis.planKaydet(satici,r,nokta,yarin.plusHours(1)),"Plan guncelleme");
            kontrol(!servis.teslimatiOnayla(satici,r),"Gelecekteki teslimat engeli");
            // Sadece bu testin yarattigi kaydin zamanini gecmise alarak beklemeden onay test edilir.
            try(Connection c=VeritabaniBaglantisi.baglan(); PreparedStatement p=c.prepareStatement(
                    "UPDATE bulusmalar SET bulusma_zamani=DATE_SUB(NOW(), INTERVAL 1 HOUR) WHERE rezervasyon_id=?")) {
                p.setInt(1,r); kontrol(p.executeUpdate()==1,"Test bulusmasi gecmise alindi");
            }
            kontrol(servis.teslimatiOnayla(alici,r),"Alici onayi");
            BulusmaOzet ilk=bul(servis,satici,r);
            kontrol(ilk.aliciOnayi() && !ilk.saticiOnayi() && !ilk.tamamlandiMi(),"Tek onay satisi tamamlamaz");
            kontrol(servis.teslimatiOnayla(alici,r),"Tekrar onay guvenli");
            kontrol(!talep.rezervasyonIptalEt(alici,r),"Ilk onaydan sonra iptal engeli");
            kontrol(!servis.planKaydet(satici,r,nokta,yarin),"Ilk onaydan sonra plan degistirilemez");
            kontrol(servis.teslimatiOnayla(satici,r),"Satici onayi");
            BulusmaOzet son=bul(new BulusmaServisi(),alici,r);
            kontrol(son.aliciOnayi() && son.saticiOnayi() && son.tamamlandiMi(),"Iki onayla rezervasyon tamamlandi");
            kontrol(!talep.aktifRezervasyonVarMi(id),"Aktif rezervasyon kapandi");
            try(Connection c=VeritabaniBaglantisi.baglan(); PreparedStatement p=c.prepareStatement("SELECT ilan_durumu FROM ilanlar WHERE ilan_id=?")) {
                p.setInt(1,id);
                try(ResultSet rs=p.executeQuery()) { kontrol(rs.next() && "SATILDI".equals(rs.getString(1)),"Ilan SATILDI olarak guncellendi"); }
            }
            kontrol(!talep.talepGonder(alici,id),"Satilan ilana yeni talep engeli");
            kontrol(!talep.rezervasyonIptalEt(satici,r),"Tamamlanan rezervasyon iptal edilemez");
            System.out.println("BASARILI TEST: "+basarili+"/23");
        } finally {
            try {
                if(rezervasyonId>0) {
                    BulusmaOzet k=bul(servis,satici,rezervasyonId);
                    if(k.durum()==RezervasyonOzet.Durum.AKTIF) {
                        if(!talep.rezervasyonIptalEt(satici,rezervasyonId)) {
                            System.out.println("Test kaydi ilk onay nedeniyle aktif kaldi; rezervasyon ID: "+rezervasyonId);
                        } else if(ilanId>0) ilan.ilaniKaldir(ilanId,satici);
                    }
                } else if(ilanId>0) ilan.ilaniKaldir(ilanId,satici);
            } finally { fotograf.delete(); }
        }
    }
    private static BulusmaOzet bul(BulusmaServisi servis,int kullanici,int id) throws Exception {
        return servis.bulusmalariGetir(kullanici).stream().filter(x->x.rezervasyonId()==id).findFirst().orElseThrow();
    }
    private static void kontrol(boolean sonuc,String ad) {
        if(!sonuc) throw new AssertionError("BASARISIZ: "+ad);
        basarili++; System.out.println("[OK] "+ad);
    }
}
