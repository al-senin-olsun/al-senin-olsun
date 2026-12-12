package dao;

import model.TalepOzet;
import model.RezervasyonOzet;
import veritabani.VeritabaniBaglantisi;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TalepDAO {
    private record IlanKaydi(int saticiId, BigDecimal fiyat, String durum) {}
    private record TalepKaydi(int ilanId, int aliciId, String durum) {}

    @FunctionalInterface
    private interface Islem { boolean yap(Connection c) throws SQLException; }

    // Tum yazma islemlerinde once ilan satirini kilitle.
    private boolean transaction(Islem islem) throws SQLException {
        try (Connection c = VeritabaniBaglantisi.baglan()) {
            c.setAutoCommit(false);
            try {
                boolean sonuc = islem.yap(c);
                if (sonuc) c.commit(); else c.rollback();
                return sonuc;
            } catch (SQLException | RuntimeException e) {
                try { c.rollback(); } catch (SQLException hata) { e.addSuppressed(hata); }
                throw e;
            }
        }
    }

    private IlanKaydi ilanKilitle(Connection c, int ilanId) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("""
                SELECT satici_id, fiyat, ilan_durumu FROM ilanlar
                WHERE ilan_id = ? FOR UPDATE
                """)) {
            p.setInt(1, ilanId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? new IlanKaydi(r.getInt(1), r.getBigDecimal(2), r.getString(3)) : null;
            }
        }
    }

    private TalepKaydi talepOku(Connection c, int talepId, boolean kilitle) throws SQLException {
        String sql = "SELECT ilan_id, alici_id, durum FROM satin_alma_talepleri WHERE talep_id = ?";
        if (kilitle) sql += " FOR UPDATE";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, talepId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? new TalepKaydi(r.getInt(1), r.getInt(2), r.getString(3)) : null;
            }
        }
    }

    private boolean aktifRezervasyonVarMi(Connection c, int ilanId, boolean kilitle) throws SQLException {
        String sql = "SELECT rezervasyon_id FROM rezervasyonlar WHERE aktif_ilan_id = ?";
        if (kilitle) sql += " FOR UPDATE";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, ilanId);
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        }
    }

    public boolean aktifRezervasyonVarMi(int ilanId) throws SQLException {
        try (Connection c = VeritabaniBaglantisi.baglan()) {
            return aktifRezervasyonVarMi(c, ilanId, false);
        }
    }

    public boolean talepGonder(int aliciId, int ilanId) throws SQLException {
        return transaction(c -> {
            IlanKaydi ilan = ilanKilitle(c, ilanId);
            if (ilan == null || !"AKTIF".equals(ilan.durum()) || ilan.saticiId() == aliciId
                    || aktifRezervasyonVarMi(c, ilanId, true)) return false;
            try (PreparedStatement p = c.prepareStatement("""
                    SELECT talep_id FROM satin_alma_talepleri
                    WHERE alici_id = ? AND bekleyen_ilan_id = ? FOR UPDATE
                    """)) {
                p.setInt(1, aliciId); p.setInt(2, ilanId);
                try (ResultSet r = p.executeQuery()) { if (r.next()) return false; }
            }
            try (PreparedStatement p = c.prepareStatement("""
                    INSERT INTO satin_alma_talepleri (ilan_id, alici_id, fiyat)
                    VALUES (?, ?, ?)
                    """)) {
                p.setInt(1, ilanId); p.setInt(2, aliciId); p.setBigDecimal(3, ilan.fiyat());
                if (p.executeUpdate() != 1) return false;
                BildirimDAO.ekle(c, ilan.saticiId(), "Yeni satın alma talebi", "İlan #" + ilanId + " için satın alma talebi geldi.");
                return true;
            }
        });
    }

    public boolean talepDurumunuDegistir(int kullaniciId, int talepId, TalepOzet.Durum yeniDurum)
            throws SQLException {
        if (yeniDurum == null || yeniDurum == TalepOzet.Durum.BEKLEMEDE) return false;
        return transaction(c -> {
            TalepKaydi ilk = talepOku(c, talepId, false);
            if (ilk == null) return false;
            IlanKaydi ilan = ilanKilitle(c, ilk.ilanId());
            TalepKaydi talep = talepOku(c, talepId, true);
            if (ilan == null || talep == null || talep.ilanId() != ilk.ilanId()
                    || !"BEKLEMEDE".equals(talep.durum())) return false;
            if (yeniDurum == TalepOzet.Durum.IPTAL_EDILDI) {
                if (kullaniciId != talep.aliciId()) return false;
            } else if (kullaniciId != ilan.saticiId()) return false;

            if (yeniDurum == TalepOzet.Durum.ONAYLANDI) {
                if (!"AKTIF".equals(ilan.durum()) || ilan.saticiId() == talep.aliciId()
                        || aktifRezervasyonVarMi(c, talep.ilanId(), true)) return false;
                try (PreparedStatement p = c.prepareStatement("""
                        INSERT INTO rezervasyonlar (talep_id, ilan_id) VALUES (?, ?)
                        """)) {
                    p.setInt(1, talepId); p.setInt(2, talep.ilanId());
                    if (p.executeUpdate() != 1) return false;
                }
            }
            try (PreparedStatement p = c.prepareStatement("""
                    UPDATE satin_alma_talepleri SET durum = ?
                    WHERE talep_id = ? AND durum = 'BEKLEMEDE'
                    """)) {
                p.setString(1, yeniDurum.name()); p.setInt(2, talepId);
                if (p.executeUpdate() != 1) return false;
            }
            int alici = talep.aliciId();
            String mesaj = "İlan #" + talep.ilanId();
            switch (yeniDurum) {
                case ONAYLANDI -> BildirimDAO.ekle(c, alici, "Talebin kabul edildi", mesaj + " için rezervasyon oluşturuldu.");
                case REDDEDILDI -> BildirimDAO.ekle(c, alici, "Talebin reddedildi", mesaj + " için talebin reddedildi.");
                case IPTAL_EDILDI -> BildirimDAO.ekle(c, ilan.saticiId(), "Talep iptal edildi", mesaj + " için alıcı talebini iptal etti.");
                default -> throw new IllegalStateException("Gecersiz durum.");
            }
            // Kabul edilen ilan icin diger bekleyen talepleri kapat.
            if (yeniDurum == TalepOzet.Durum.ONAYLANDI) {
                try (PreparedStatement p = c.prepareStatement("""
                        INSERT INTO bildirimler(kullanici_id,baslik,mesaj)
                        SELECT alici_id, 'Talep kapandı', ? FROM satin_alma_talepleri
                        WHERE ilan_id=? AND durum='BEKLEMEDE'
                        """)) {
                    p.setString(1, mesaj + " başka bir alıcıya ayrıldı."); p.setInt(2, talep.ilanId()); p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement("""
                        UPDATE satin_alma_talepleri SET durum = 'REDDEDILDI'
                        WHERE ilan_id = ? AND durum = 'BEKLEMEDE'
                        """)) {
                    p.setInt(1, talep.ilanId()); p.executeUpdate();
                }
            }
            return true;
        });
    }

    // Iki taraftan biri aktif rezervasyonu iptal edebilir.
    // Teslimat altyapisi eklenince onay verilmis rezervasyonlara ek kural konacak.
    public boolean rezervasyonIptalEt(int kullaniciId, int rezervasyonId) throws SQLException {
        return transaction(c -> {
            int ilanId;
            try (PreparedStatement p = c.prepareStatement(
                    "SELECT ilan_id FROM rezervasyonlar WHERE rezervasyon_id = ?")) {
                p.setInt(1, rezervasyonId);
                try (ResultSet r = p.executeQuery()) {
                    if (!r.next()) return false;
                    ilanId = r.getInt(1);
                }
            }
            IlanKaydi ilan = ilanKilitle(c, ilanId);
            if (ilan == null) return false;
            int talepId;
            try (PreparedStatement p = c.prepareStatement("""
                    SELECT talep_id FROM rezervasyonlar
                    WHERE rezervasyon_id = ? AND ilan_id = ? AND durum = 'AKTIF' FOR UPDATE
                    """)) {
                p.setInt(1, rezervasyonId); p.setInt(2, ilanId);
                try (ResultSet r = p.executeQuery()) {
                    if (!r.next()) return false;
                    talepId = r.getInt(1);
                }
            }
            TalepKaydi talep = talepOku(c, talepId, true);
            if (talep == null || !"ONAYLANDI".equals(talep.durum())
                    || (kullaniciId != ilan.saticiId() && kullaniciId != talep.aliciId())) return false;
            // Ilk teslimat onayindan sonra rezervasyon iptal edilemez.
            try (PreparedStatement p = c.prepareStatement("""
                    SELECT rezervasyon_id FROM bulusmalar
                    WHERE rezervasyon_id = ? AND (alici_onay_zamani IS NOT NULL OR satici_onay_zamani IS NOT NULL)
                    FOR UPDATE
                    """)) {
                p.setInt(1, rezervasyonId);
                try (ResultSet r = p.executeQuery()) { if (r.next()) return false; }
            }
            try (PreparedStatement p = c.prepareStatement("""
                    UPDATE rezervasyonlar SET durum = 'IPTAL_EDILDI'
                    WHERE rezervasyon_id = ? AND durum = 'AKTIF'
                    """)) {
                p.setInt(1, rezervasyonId);
                if (p.executeUpdate() != 1) return false;
            }
            try (PreparedStatement p = c.prepareStatement("""
                    UPDATE satin_alma_talepleri SET durum = 'IPTAL_EDILDI'
                    WHERE talep_id = ? AND durum = 'ONAYLANDI'
                    """)) {
                p.setInt(1, talepId); if (p.executeUpdate() != 1) return false;
                int karsi = kullaniciId == ilan.saticiId() ? talep.aliciId() : ilan.saticiId();
                BildirimDAO.ekle(c, karsi, "Rezervasyon iptal edildi", "İlan #" + ilanId + " rezervasyonu iptal edildi.");
                return true;
            }
        });
    }

    private static final String ORTAK_ALANLAR = """
            t.talep_id, t.ilan_id, t.alici_id, i.satici_id, i.baslik, t.fiyat,
            CONCAT(UPPER(LEFT(TRIM(a.ad),1)), '. ', UPPER(LEFT(TRIM(a.soyad),1)), '.') AS alici,
            CONCAT(UPPER(LEFT(TRIM(s.ad),1)), '. ', UPPER(LEFT(TRIM(s.soyad),1)), '.') AS satici
            """;
    private static final String ORTAK_JOIN = """
            FROM satin_alma_talepleri t
            JOIN ilanlar i ON i.ilan_id = t.ilan_id
            JOIN kullanicilar a ON a.kullanici_id = t.alici_id
            JOIN kullanicilar s ON s.kullanici_id = i.satici_id
            """;

    public List<TalepOzet> talepleriGetir(int kullaniciId) throws SQLException {
        List<TalepOzet> liste = new ArrayList<>();
        String sql = "SELECT " + ORTAK_ALANLAR + ", t.durum AS talep_durumu " + ORTAK_JOIN
                + " WHERE t.alici_id = ? OR i.satici_id = ? ORDER BY t.talep_id DESC";
        try (Connection c = VeritabaniBaglantisi.baglan(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, kullaniciId); p.setInt(2, kullaniciId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    boolean gelen = r.getInt("satici_id") == kullaniciId;
                    liste.add(new TalepOzet(r.getInt("talep_id"), r.getInt("ilan_id"),
                            r.getInt("alici_id"), r.getInt("satici_id"), r.getString("baslik"),
                            r.getBigDecimal("fiyat"), r.getString(gelen ? "alici" : "satici"),
                            TalepOzet.Durum.valueOf(r.getString("talep_durumu")), gelen));
                }
            }
        }
        return liste;
    }

    public List<RezervasyonOzet> rezervasyonlariGetir(int kullaniciId) throws SQLException {
        List<RezervasyonOzet> liste = new ArrayList<>();
        String sql = "SELECT " + ORTAK_ALANLAR + ", r.rezervasyon_id, r.durum AS rezervasyon_durumu "
                + ORTAK_JOIN + " JOIN rezervasyonlar r ON r.talep_id = t.talep_id AND r.ilan_id = t.ilan_id "
                + " WHERE t.alici_id = ? OR i.satici_id = ? ORDER BY r.rezervasyon_id DESC";
        try (Connection c = VeritabaniBaglantisi.baglan(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, kullaniciId); p.setInt(2, kullaniciId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    boolean saticiyim = r.getInt("satici_id") == kullaniciId;
                    liste.add(new RezervasyonOzet(r.getInt("rezervasyon_id"), r.getInt("talep_id"),
                            r.getInt("ilan_id"), r.getInt("alici_id"), r.getInt("satici_id"),
                            r.getString("baslik"), r.getBigDecimal("fiyat"), r.getString(saticiyim ? "alici" : "satici"),
                            saticiyim, RezervasyonOzet.Durum.valueOf(r.getString("rezervasyon_durumu"))));
                }
            }
        }
        return liste;
    }
}
