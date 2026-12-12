package servis;

import dao.BulusmaDAO;
import model.BulusmaNoktasi;
import model.BulusmaOzet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class BulusmaServisi {
    private final BulusmaDAO dao = new BulusmaDAO();
    private void idKontrol(int id) { if(id<=0) throw new IllegalArgumentException("Gecersiz ID."); }
    public List<BulusmaNoktasi> noktalariGetir() throws SQLException { return dao.noktalariGetir(); }
    public List<BulusmaOzet> bulusmalariGetir(int kullaniciId) throws SQLException {
        idKontrol(kullaniciId); return dao.bulusmalariGetir(kullaniciId);
    }
    public boolean planKaydet(int kullaniciId,int rezervasyonId,int noktaId,LocalDateTime zaman) throws SQLException {
        idKontrol(kullaniciId); idKontrol(rezervasyonId); idKontrol(noktaId);
        if(zaman==null) throw new IllegalArgumentException("Bulusma zamani gerekli.");
        return dao.planKaydet(kullaniciId,rezervasyonId,noktaId,zaman.withNano(0));
    }
    public boolean teslimatiOnayla(int kullaniciId,int rezervasyonId) throws SQLException {
        idKontrol(kullaniciId); idKontrol(rezervasyonId); return dao.teslimatiOnayla(kullaniciId,rezervasyonId);
    }
}
