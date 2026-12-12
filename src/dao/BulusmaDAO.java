package dao;

import model.BulusmaNoktasi;
import model.BulusmaOzet;
import model.RezervasyonOzet;
import veritabani.VeritabaniBaglantisi;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BulusmaDAO {
    private record Kayit(int ilanId, int aliciId, int saticiId, String rezervasyonDurumu,
                         String ilanDurumu, String talepDurumu) {
        boolean tarafMi(int id) { return id == aliciId || id == saticiId; }
        boolean aktifMi() { return "AKTIF".equals(rezervasyonDurumu)
                && "AKTIF".equals(ilanDurumu) && "ONAYLANDI".equals(talepDurumu); }
    }
    private record Plan(LocalDateTime zaman, boolean alici, boolean satici) {}
    @FunctionalInterface private interface Islem { boolean yap(Connection c) throws SQLException; }

    private boolean transaction(Islem islem) throws SQLException {
        try (Connection c = VeritabaniBaglantisi.baglan()) {
            c.setAutoCommit(false);
            try {
                boolean ok = islem.yap(c);
                if (ok) c.commit(); else c.rollback();
                return ok;
            } catch (SQLException | RuntimeException e) {
                try { c.rollback(); } catch (SQLException hata) { e.addSuppressed(hata); }
                throw e;
            }
        }
    }

    // TalepDAO ile ayni kilit sirasi: once ilan, sonra rezervasyon/talep, sonra bulusma.
    private Kayit kilitle(Connection c, int rezervasyonId) throws SQLException {
        int ilanId;
        try (PreparedStatement p = c.prepareStatement("SELECT ilan_id FROM rezervasyonlar WHERE rezervasyon_id=?")) {
            p.setInt(1, rezervasyonId);
            try (ResultSet r = p.executeQuery()) { if (!r.next()) return null; ilanId = r.getInt(1); }
        }
        int satici; String ilanDurumu;
        try (PreparedStatement p = c.prepareStatement("SELECT satici_id, ilan_durumu FROM ilanlar WHERE ilan_id=? FOR UPDATE")) {
            p.setInt(1, ilanId);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                satici = r.getInt(1); ilanDurumu = r.getString(2);
            }
        }
        try (PreparedStatement p = c.prepareStatement("""
                SELECT r.durum, t.alici_id, t.durum
                FROM rezervasyonlar r JOIN satin_alma_talepleri t ON t.talep_id=r.talep_id
                WHERE r.rezervasyon_id=? AND r.ilan_id=? FOR UPDATE
                """)) {
            p.setInt(1, rezervasyonId); p.setInt(2, ilanId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? new Kayit(ilanId, r.getInt(2), satici, r.getString(1), ilanDurumu, r.getString(3)) : null;
            }
        }
    }

    private Plan planOku(Connection c, int id) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("""
                SELECT bulusma_zamani, alici_onay_zamani, satici_onay_zamani
                FROM bulusmalar WHERE rezervasyon_id=? FOR UPDATE
                """)) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? new Plan(r.getObject(1, LocalDateTime.class),
                        r.getTimestamp(2)!=null, r.getTimestamp(3)!=null) : null;
            }
        }
    }

    private LocalDateTime simdi(Connection c) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT NOW()")) {
            r.next(); return r.getObject(1, LocalDateTime.class);
        }
    }

    public List<BulusmaNoktasi> noktalariGetir() throws SQLException {
        List<BulusmaNoktasi> liste = new ArrayList<>();
        try (Connection c = VeritabaniBaglantisi.baglan();
             PreparedStatement p = c.prepareStatement("SELECT nokta_id,nokta_adi FROM bulusma_noktalari WHERE aktif=TRUE ORDER BY nokta_id");
             ResultSet r = p.executeQuery()) {
            while (r.next()) liste.add(new BulusmaNoktasi(r.getInt(1),r.getString(2)));
        }
        return liste;
    }

    public boolean planKaydet(int kullaniciId, int rezervasyonId, int noktaId, LocalDateTime zaman) throws SQLException {
        return transaction(c -> {
            Kayit k = kilitle(c, rezervasyonId);
            if (k==null || !k.tarafMi(kullaniciId) || !k.aktifMi() || !zaman.isAfter(simdi(c))) return false;
            Plan eski = planOku(c, rezervasyonId);
            if (eski!=null && (eski.alici() || eski.satici())) return false;
            try (PreparedStatement p = c.prepareStatement("SELECT nokta_id FROM bulusma_noktalari WHERE nokta_id=? AND aktif=TRUE FOR SHARE")) {
                p.setInt(1,noktaId);
                try (ResultSet r=p.executeQuery()) { if (!r.next()) return false; }
            }
            String sql = eski==null ? "INSERT INTO bulusmalar(nokta_id,bulusma_zamani,rezervasyon_id) VALUES(?,?,?)"
                    : "UPDATE bulusmalar SET nokta_id=?,bulusma_zamani=? WHERE rezervasyon_id=?";
            try (PreparedStatement p=c.prepareStatement(sql)) {
                p.setInt(1,noktaId); p.setObject(2,zaman); p.setInt(3,rezervasyonId);
                p.executeUpdate();
                int karsi = kullaniciId == k.saticiId() ? k.aliciId() : k.saticiId();
                BildirimDAO.ekle(c, karsi, eski==null ? "Buluşma planlandı" : "Buluşma güncellendi",
                        "İlan #"+k.ilanId()+" için buluşma: "+zaman.toString().replace('T',' '));
                return true;
            }
        });
    }

    // Kullanici sadece kendi rolunun onayini verebilir; para transferi yapilmaz.
    public boolean teslimatiOnayla(int kullaniciId, int rezervasyonId) throws SQLException {
        return transaction(c -> {
            Kayit k=kilitle(c,rezervasyonId);
            if(k==null || !k.tarafMi(kullaniciId)) return false;
            Plan plan=planOku(c,rezervasyonId);
            if(plan==null) return false;
            boolean saticiyim=k.saticiId()==kullaniciId;
            if ("TAMAMLANDI".equals(k.rezervasyonDurumu())) return plan.alici() && plan.satici();
            if(!k.aktifMi() || plan.zaman().isAfter(simdi(c))) return false;
            if(saticiyim ? plan.satici() : plan.alici()) return true;
            String alan=saticiyim ? "satici_onay_zamani" : "alici_onay_zamani";
            try(PreparedStatement p=c.prepareStatement("UPDATE bulusmalar SET "+alan+"=NOW() WHERE rezervasyon_id=? AND "+alan+" IS NULL")) {
                p.setInt(1,rezervasyonId); if(p.executeUpdate()!=1) return false;
            }
            if(saticiyim ? plan.alici() : plan.satici()) {
                try(PreparedStatement p=c.prepareStatement("UPDATE rezervasyonlar SET durum='TAMAMLANDI' WHERE rezervasyon_id=? AND durum='AKTIF'")) {
                    p.setInt(1,rezervasyonId); if(p.executeUpdate()!=1) return false;
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE ilanlar SET ilan_durumu='SATILDI' WHERE ilan_id=? AND ilan_durumu='AKTIF'")) {
                    p.setInt(1,k.ilanId()); if(p.executeUpdate()!=1) return false;
                }
                BildirimDAO.ekle(c,k.aliciId(),"Satış tamamlandı","İlan #"+k.ilanId()+" için iki taraf da teslimatı onayladı.");
                BildirimDAO.ekle(c,k.saticiId(),"Satış tamamlandı","İlan #"+k.ilanId()+" için iki taraf da teslimatı onayladı.");
            } else {
                BildirimDAO.ekle(c,saticiyim?k.aliciId():k.saticiId(),"Teslimat onayı","İlan #"+k.ilanId()+" için karşı taraf teslimatı onayladı.");
            }
            return true;
        });
    }

    public List<BulusmaOzet> bulusmalariGetir(int kullaniciId) throws SQLException {
        List<BulusmaOzet> liste=new ArrayList<>();
        String sql="""
                SELECT r.rezervasyon_id, r.ilan_id, i.baslik, t.fiyat, r.durum, i.satici_id,
                CONCAT(UPPER(LEFT(TRIM(a.ad),1)),'. ',UPPER(LEFT(TRIM(a.soyad),1)),'.') alici,
                CONCAT(UPPER(LEFT(TRIM(s.ad),1)),'. ',UPPER(LEFT(TRIM(s.soyad),1)),'.') satici,
                b.nokta_id, n.nokta_adi, b.bulusma_zamani, b.alici_onay_zamani, b.satici_onay_zamani
                FROM rezervasyonlar r JOIN satin_alma_talepleri t ON r.talep_id=t.talep_id
                JOIN ilanlar i ON i.ilan_id=r.ilan_id
                JOIN kullanicilar a ON a.kullanici_id=t.alici_id
                JOIN kullanicilar s ON s.kullanici_id=i.satici_id
                LEFT JOIN bulusmalar b ON b.rezervasyon_id=r.rezervasyon_id
                LEFT JOIN bulusma_noktalari n ON n.nokta_id=b.nokta_id
                WHERE t.alici_id=? OR i.satici_id=? ORDER BY r.rezervasyon_id DESC
                """;
        try(Connection c=VeritabaniBaglantisi.baglan(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setInt(1,kullaniciId); p.setInt(2,kullaniciId);
            try(ResultSet r=p.executeQuery()) {
                while(r.next()) {
                    boolean saticiyim=r.getInt("satici_id")==kullaniciId;
                    liste.add(new BulusmaOzet(r.getInt("rezervasyon_id"),r.getInt("ilan_id"),r.getString("baslik"),
                            r.getBigDecimal("fiyat"),r.getString(saticiyim?"alici":"satici"),saticiyim,
                            RezervasyonOzet.Durum.valueOf(r.getString("durum")),r.getObject("nokta_id",Integer.class),
                            r.getString("nokta_adi"),r.getObject("bulusma_zamani",LocalDateTime.class),
                            r.getTimestamp("alici_onay_zamani")!=null,r.getTimestamp("satici_onay_zamani")!=null));
                }
            }
        }
        return liste;
    }
}
