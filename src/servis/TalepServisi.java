package servis;

import dao.TalepDAO;
import model.TalepOzet;
import model.RezervasyonOzet;
import java.sql.SQLException;
import java.util.List;

public class TalepServisi {
    private final TalepDAO dao = new TalepDAO();

    private void idKontrol(int id) {
        if (id <= 0) throw new IllegalArgumentException("Gecersiz ID.");
    }

    public boolean talepGonder(int aliciId, int ilanId) throws SQLException {
        idKontrol(aliciId); idKontrol(ilanId);
        return dao.talepGonder(aliciId, ilanId);
    }

    public boolean talepDurumunuDegistir(int kullaniciId, int talepId, TalepOzet.Durum durum) throws SQLException {
        idKontrol(kullaniciId); idKontrol(talepId);
        if (durum == null || durum == TalepOzet.Durum.BEKLEMEDE)
            throw new IllegalArgumentException("Gecersiz talep durumu.");
        return dao.talepDurumunuDegistir(kullaniciId, talepId, durum);
    }

    public boolean rezervasyonIptalEt(int kullaniciId, int rezervasyonId) throws SQLException {
        idKontrol(kullaniciId); idKontrol(rezervasyonId);
        return dao.rezervasyonIptalEt(kullaniciId, rezervasyonId);
    }

    public boolean aktifRezervasyonVarMi(int ilanId) throws SQLException {
        idKontrol(ilanId); return dao.aktifRezervasyonVarMi(ilanId);
    }

    public List<TalepOzet> talepleriGetir(int kullaniciId) throws SQLException {
        idKontrol(kullaniciId); return dao.talepleriGetir(kullaniciId);
    }

    public List<RezervasyonOzet> rezervasyonlariGetir(int kullaniciId) throws SQLException {
        idKontrol(kullaniciId); return dao.rezervasyonlariGetir(kullaniciId);
    }
}
