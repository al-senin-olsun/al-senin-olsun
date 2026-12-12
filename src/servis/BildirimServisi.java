package servis;
import dao.BildirimDAO;
import model.BildirimOzet;
import java.sql.SQLException;
import java.util.List;
public class BildirimServisi {
    private final BildirimDAO dao=new BildirimDAO();
    private void kontrol(int id){if(id<=0) throw new IllegalArgumentException("Gecersiz ID.");}
    public List<BildirimOzet> bildirimleriGetir(int kullaniciId) throws SQLException {kontrol(kullaniciId);return dao.bildirimleriGetir(kullaniciId);}
    public boolean okunduYap(int kullaniciId,int bildirimId) throws SQLException {kontrol(kullaniciId);kontrol(bildirimId);return dao.okunduYap(kullaniciId,bildirimId);}
    public int tumunuOkunduYap(int kullaniciId) throws SQLException {kontrol(kullaniciId);return dao.tumunuOkunduYap(kullaniciId);}
    public int okunmamisSayisi(int kullaniciId) throws SQLException {kontrol(kullaniciId);return dao.okunmamisSayisi(kullaniciId);}
}
