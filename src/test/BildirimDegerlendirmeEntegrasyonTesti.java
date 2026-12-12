package test;

import model.*;
import servis.*;
import veritabani.VeritabaniBaglantisi;
import java.awt.image.BufferedImage;
import java.io.File;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import javax.imageio.ImageIO;

public class BildirimDegerlendirmeEntegrasyonTesti {
    private static int basarili;
    public static void main(String[] args) throws Exception {
        if(args.length!=3) throw new IllegalArgumentException("Kullanim: saticiId aliciId kategoriId");
        int satici=Integer.parseInt(args[0]), alici=Integer.parseInt(args[1]), kategori=Integer.parseInt(args[2]);
        if(satici<=0 || alici<=0 || kategori<=0 || satici==alici) throw new IllegalArgumentException("Farkli ve gecerli ID'ler gerekli.");
        var ilan=new IlanServisi(); var talep=new TalepServisi(); var bulusma=new BulusmaServisi();
        var bildirim=new BildirimServisi(); var puan=new DegerlendirmeServisi();
        File fotograf=File.createTempFile("bildirim-test-", ".png");
        int ilanId=0, rezervasyonId=0;
        try {
            ImageIO.write(new BufferedImage(100,100,BufferedImage.TYPE_INT_RGB),"png",fotograf);
            ilanId=ilan.ilanOlustur(satici,kategori,"Bildirim Degerlendirme Testi","Otomatik test ilani",new BigDecimal("100.00"),UrunDurumu.IYI,List.of(fotograf));
            final int id=ilanId;
            System.out.println("Test ilani ID: "+id);
            String onek="İlan #"+id+" ";
            int nokta=bulusma.noktalariGetir().getFirst().id();
            kontrol(talep.talepGonder(alici,id),"Talep gonderildi");
            var b=new BildirimServisi().bildirimleriGetir(satici).stream().filter(x->x.mesaj().startsWith(onek)&&x.baslik().equals("Yeni satın alma talebi")).findFirst().orElseThrow();
            kontrol(!b.okundu(),"Yeni talep bildirimi kalici ve okunmamis");
            kontrol(bildirim.bildirimleriGetir(alici).stream().noneMatch(x->x.id()==b.id()),"Baska kullanicinin bildirimi listelenmez");
            kontrol(!bildirim.okunduYap(alici,b.id()),"Baska kullanicinin bildirimi degistirilemez");
            kontrol(bildirim.okunmamisSayisi(satici)>0,"Okunmamis sayisi");
            kontrol(bildirim.okunduYap(satici,b.id()),"Tek bildirim okundu");
            kontrol(new BildirimServisi().bildirimleriGetir(satici).stream().anyMatch(x->x.id()==b.id()&&x.okundu()),"Okundu bilgisi kalici");
            kontrol(!talep.talepGonder(alici,id),"Tekrar talep engeli");
            kontrol(say(bildirim,satici,onek,"Yeni satın alma talebi")==1,"Tekrar talep bildirimi olusmadi");
            int t=talep.talepleriGetir(alici).stream().filter(x->x.ilanId()==id&&x.durum()==TalepOzet.Durum.BEKLEMEDE).findFirst().orElseThrow().id();
            kontrol(talep.talepDurumunuDegistir(satici,t,TalepOzet.Durum.ONAYLANDI),"Talep kabul edildi");
            kontrol(say(bildirim,alici,onek,"Talebin kabul edildi")==1,"Kabul bildirimi");
            rezervasyonId=talep.rezervasyonlariGetir(alici).stream().filter(x->x.ilanId()==id&&x.durum()==RezervasyonOzet.Durum.AKTIF).findFirst().orElseThrow().id();
            final int r=rezervasyonId;
            kontrol(!puan.degerlendirmeEkle(alici,r,5,"Erken"),"Tamamlanmamis satis degerlendirilemez");
            kontrol(puan.satislariGetir(alici).stream().noneMatch(x->x.id()==r),"Aktif satis listelenmez");
            kontrol(bulusma.planKaydet(alici,r,nokta,LocalDateTime.now().plusDays(1)),"Bulusma planlandi");
            kontrol(say(bildirim,satici,onek,"Buluşma planlandı")==1,"Bulusma bildirimi");
            // Yalnizca bu testin kendi bulusmasi beklemeden onaylanabilsin.
            try(Connection c=VeritabaniBaglantisi.baglan(); PreparedStatement p=c.prepareStatement("UPDATE bulusmalar SET bulusma_zamani=DATE_SUB(NOW(),INTERVAL 1 HOUR) WHERE rezervasyon_id=?")) {
                p.setInt(1,r); kontrol(p.executeUpdate()==1,"Test bulusmasi gecmise alindi");
            }
            kontrol(bulusma.teslimatiOnayla(alici,r),"Alici teslimat onayi");
            kontrol(say(bildirim,satici,onek,"Teslimat onayı")==1,"Teslimat bildirimi");
            kontrol(bulusma.teslimatiOnayla(alici,r)&&say(bildirim,satici,onek,"Teslimat onayı")==1,"Tekrar onayda bildirim cogalmaz");
            kontrol(bulusma.teslimatiOnayla(satici,r),"Satici teslimat onayi");
            kontrol(say(bildirim,satici,onek,"Satış tamamlandı")==1&&say(bildirim,alici,onek,"Satış tamamlandı")==1,"Iki tarafa satis bildirimi");
            kontrol(puan.satislariGetir(alici).stream().anyMatch(x->x.id()==r&&x.puan()==null&&!x.saticiyim()),"Alicinin degerlendirilebilir satisi");
            kontrol(puan.satislariGetir(satici).stream().anyMatch(x->x.id()==r&&x.puan()==null&&x.saticiyim()),"Saticinin degerlendirilebilir satisi");
            kontrol(!puan.degerlendirmeEkle(alici,r,6,"Gecersiz"),"Gecersiz puan engeli");
            kontrol(!puan.degerlendirmeEkle(alici,r,5,"a".repeat(501)),"Uzun yorum engeli");
            kontrol(puan.degerlendirmeEkle(alici,r,5,"Tesekkurler"),"Alici degerlendirmesi");
            kontrol(!puan.degerlendirmeEkle(alici,r,4,"Tekrar"),"Mukerrer degerlendirme engeli");
            kontrol(new DegerlendirmeServisi().satislariGetir(alici).stream().anyMatch(x->x.id()==r&&Integer.valueOf(5).equals(x.puan())&&"Tesekkurler".equals(x.yorum())),"Puan ve yorum kalici");
            kontrol(say(bildirim,satici,onek,"Yeni değerlendirme")==1,"Tek degerlendirme bildirimi");
            kontrol(puan.degerlendirmeEkle(satici,r,4,null),"Satici da yorum olmadan puan verebilir");
            kontrol(say(bildirim,alici,onek,"Yeni değerlendirme")==1,"Aliciya degerlendirme bildirimi");
            // Test kullanicisinin mevcut bildirimleri de okundu olur.
            bildirim.tumunuOkunduYap(satici);
            kontrol(bildirim.okunmamisSayisi(satici)==0,"Tumunu okundu yap");
            System.out.println("BASARILI TEST: "+basarili+"/32");
        } finally {
            try {
                if(rezervasyonId>0) {
                    final int r=rezervasyonId;
                    var k=bulusma.bulusmalariGetir(satici).stream().filter(x->x.rezervasyonId()==r).findFirst().orElseThrow();
                    if(k.durum()==RezervasyonOzet.Durum.AKTIF) {
                        if(talep.rezervasyonIptalEt(satici,r)) ilan.ilaniKaldir(ilanId,satici);
                        else System.out.println("Test rezervasyonu aktif kaldi: "+r);
                    }
                } else if(ilanId>0) ilan.ilaniKaldir(ilanId,satici);
            } finally {fotograf.delete();}
        }
    }
    private static long say(BildirimServisi s,int id,String onek,String baslik) throws Exception {
        return s.bildirimleriGetir(id).stream().filter(x->x.mesaj().startsWith(onek)&&x.baslik().equals(baslik)).count();
    }
    private static void kontrol(boolean sonuc,String ad) {
        if(!sonuc) throw new AssertionError("BASARISIZ: "+ad);
        basarili++; System.out.println("[OK] "+ad);
    }
}
