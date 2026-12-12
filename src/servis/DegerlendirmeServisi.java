package servis;
import dao.DegerlendirmeDAO;
import model.DegerlendirmeOzet;
import java.sql.SQLException;
import java.util.List;
public class DegerlendirmeServisi {
    private final DegerlendirmeDAO dao=new DegerlendirmeDAO();
    public boolean degerlendirmeEkle(int kullaniciId,int rezervasyonId,int puan,String yorum) throws SQLException {
        if(kullaniciId<=0 || rezervasyonId<=0 || puan<1 || puan>5) return false;
        yorum=yorum==null?"":yorum.strip();
        if(yorum.length()>500) return false;
        return dao.degerlendirmeEkle(kullaniciId,rezervasyonId,puan,yorum);
    }
    public List<DegerlendirmeOzet> satislariGetir(int kullaniciId) throws SQLException {
        if(kullaniciId<=0) throw new IllegalArgumentException("Gecersiz kullanici ID.");
        return dao.satislariGetir(kullaniciId);
    }
}
