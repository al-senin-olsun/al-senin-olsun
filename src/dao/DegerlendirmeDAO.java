package dao;
import model.DegerlendirmeOzet;
import veritabani.VeritabaniBaglantisi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DegerlendirmeDAO {
    public boolean degerlendirmeEkle(int kullaniciId,int rezervasyonId,int puan,String yorum) throws SQLException {
        // Tamamlanmis rezervasyon degismez. UNIQUE kisiti eszamanli ikinci kaydi engeller.
        if(puan<1 || puan>5 || yorum==null || yorum.length()>500) return false;
        try(Connection c=VeritabaniBaglantisi.baglan()) {
            c.setAutoCommit(false);
            try {
                int karsi, ilanId;
                try(PreparedStatement p=c.prepareStatement("""
                    SELECT t.alici_id,i.satici_id,i.ilan_id
                    FROM rezervasyonlar r JOIN satin_alma_talepleri t ON t.talep_id=r.talep_id
                    JOIN ilanlar i ON i.ilan_id=r.ilan_id
                    JOIN bulusmalar b ON b.rezervasyon_id=r.rezervasyon_id
                    WHERE r.rezervasyon_id=? AND r.durum='TAMAMLANDI' AND i.ilan_durumu='SATILDI'
                      AND b.alici_onay_zamani IS NOT NULL AND b.satici_onay_zamani IS NOT NULL
                      AND (t.alici_id=? OR i.satici_id=?)
                    """)) {
                    p.setInt(1,rezervasyonId);p.setInt(2,kullaniciId);p.setInt(3,kullaniciId);
                    try(ResultSet r=p.executeQuery()) {
                        if(!r.next()){c.rollback();return false;}
                        karsi=r.getInt(1)==kullaniciId?r.getInt(2):r.getInt(1);ilanId=r.getInt(3);
                    }
                }
                if(karsi==kullaniciId){c.rollback();return false;}
                try(PreparedStatement p=c.prepareStatement("INSERT INTO degerlendirmeler(rezervasyon_id,degerlendiren_id,degerlendirilen_id,puan,yorum) VALUES(?,?,?,?,?)")) {
                    p.setInt(1,rezervasyonId);p.setInt(2,kullaniciId);p.setInt(3,karsi);p.setInt(4,puan);p.setString(5,yorum);
                    if(p.executeUpdate()!=1){c.rollback();return false;}
                } catch(SQLException e) {if(e.getErrorCode()==1062){c.rollback();return false;}throw e;}
                BildirimDAO.ekle(c,karsi,"Yeni değerlendirme","İlan #"+ilanId+" için yeni bir değerlendirme aldın.");
                c.commit();return true;
            }catch(SQLException | RuntimeException e){try{c.rollback();}catch(SQLException hata){e.addSuppressed(hata);}throw e;}
        }
    }
    public List<DegerlendirmeOzet> satislariGetir(int kullaniciId) throws SQLException {
        List<DegerlendirmeOzet> liste=new ArrayList<>();
        try(Connection c=VeritabaniBaglantisi.baglan(); PreparedStatement p=c.prepareStatement("""
            SELECT r.rezervasyon_id,i.baslik,i.satici_id,
            CONCAT(UPPER(LEFT(TRIM(a.ad),1)),'. ',UPPER(LEFT(TRIM(a.soyad),1)),'.') alici,
            CONCAT(UPPER(LEFT(TRIM(s.ad),1)),'. ',UPPER(LEFT(TRIM(s.soyad),1)),'.') satici,
            d.puan,d.yorum
            FROM rezervasyonlar r JOIN satin_alma_talepleri t ON t.talep_id=r.talep_id
            JOIN ilanlar i ON i.ilan_id=r.ilan_id
            JOIN kullanicilar a ON a.kullanici_id=t.alici_id
            JOIN kullanicilar s ON s.kullanici_id=i.satici_id
            JOIN bulusmalar b ON b.rezervasyon_id=r.rezervasyon_id
            LEFT JOIN degerlendirmeler d ON d.rezervasyon_id=r.rezervasyon_id AND d.degerlendiren_id=?
            WHERE r.durum='TAMAMLANDI' AND i.ilan_durumu='SATILDI'
              AND b.alici_onay_zamani IS NOT NULL AND b.satici_onay_zamani IS NOT NULL
              AND (t.alici_id=? OR i.satici_id=?) ORDER BY r.rezervasyon_id DESC
            """)) {
            p.setInt(1,kullaniciId);p.setInt(2,kullaniciId);p.setInt(3,kullaniciId);
            try(ResultSet r=p.executeQuery()){while(r.next()){
                boolean saticiyim=r.getInt("satici_id")==kullaniciId;
                int puan=r.getInt("puan");Integer puanN=r.wasNull()?null:puan;
                liste.add(new DegerlendirmeOzet(r.getInt("rezervasyon_id"),r.getString("baslik"),r.getString(saticiyim?"alici":"satici"),saticiyim,puanN,r.getString("yorum")));
            }}
        }
        return liste;
    }
}
