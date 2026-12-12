package dao;
import model.BildirimOzet;
import veritabani.VeritabaniBaglantisi;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BildirimDAO {
    // Sadece DAO katmanindan, olayla ayni transaction icinde cagrilir.
    static void ekle(Connection c, int kullaniciId, String baslik, String mesaj) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "INSERT INTO bildirimler(kullanici_id,baslik,mesaj) VALUES(?,?,?)")) {
            p.setInt(1,kullaniciId); p.setString(2,baslik); p.setString(3,mesaj);
            if (p.executeUpdate()!=1) throw new SQLException("Bildirim kaydedilemedi.");
        }
    }
    public List<BildirimOzet> bildirimleriGetir(int kullaniciId) throws SQLException {
        List<BildirimOzet> liste = new ArrayList<>();
        try (Connection c=VeritabaniBaglantisi.baglan(); PreparedStatement p=c.prepareStatement(
                "SELECT bildirim_id,baslik,mesaj,olusturma_tarihi,okundu FROM bildirimler WHERE kullanici_id=? ORDER BY bildirim_id DESC")) {
            p.setInt(1,kullaniciId);
            try(ResultSet r=p.executeQuery()) {
                while(r.next()) liste.add(new BildirimOzet(r.getInt(1),r.getString(2),r.getString(3),r.getObject(4,LocalDateTime.class),r.getBoolean(5)));
            }
        }
        return liste;
    }
    public boolean okunduYap(int kullaniciId,int bildirimId) throws SQLException {
        try(Connection c=VeritabaniBaglantisi.baglan(); PreparedStatement p=c.prepareStatement(
                "UPDATE bildirimler SET okundu=TRUE WHERE kullanici_id=? AND bildirim_id=?")) {
            p.setInt(1,kullaniciId); p.setInt(2,bildirimId);
            if(p.executeUpdate()>0) return true;
            // Degismis satir sayisi kullanan JDBC ayarlarinda tekrar okuma da basarili.
            try(PreparedStatement q=c.prepareStatement("SELECT bildirim_id FROM bildirimler WHERE kullanici_id=? AND bildirim_id=? AND okundu=TRUE")) {
                q.setInt(1,kullaniciId); q.setInt(2,bildirimId);
                try(ResultSet r=q.executeQuery()) { return r.next(); }
            }
        }
    }
    public int tumunuOkunduYap(int kullaniciId) throws SQLException {
        try(Connection c=VeritabaniBaglantisi.baglan(); PreparedStatement p=c.prepareStatement(
                "UPDATE bildirimler SET okundu=TRUE WHERE kullanici_id=? AND okundu=FALSE")) {
            p.setInt(1,kullaniciId); return p.executeUpdate();
        }
    }
    public int okunmamisSayisi(int kullaniciId) throws SQLException {
        try(Connection c=VeritabaniBaglantisi.baglan(); PreparedStatement p=c.prepareStatement(
                "SELECT COUNT(*) FROM bildirimler WHERE kullanici_id=? AND okundu=FALSE")) {
            p.setInt(1,kullaniciId); try(ResultSet r=p.executeQuery()){r.next();return r.getInt(1);}
        }
    }
}
