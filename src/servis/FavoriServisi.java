package servis;

import dao.FavoriDAO;
import java.sql.SQLException;
import java.util.Set;

public class FavoriServisi {

    private final FavoriDAO favoriDAO =
            new FavoriDAO();

    // Favorilere ilan ekleme
    public boolean favoriEkle(
            int kullaniciId,
            int ilanId
    ) throws SQLException {

        idKontrolEt(kullaniciId, ilanId);

        return favoriDAO.favoriEkle(
                kullaniciId, ilanId
        );
    }

    // Favorilerden ilan kaldirma
    public boolean favoriKaldir(
            int kullaniciId,
            int ilanId
    ) throws SQLException {

        idKontrolEt(kullaniciId, ilanId);

        return favoriDAO.favoriKaldir(
                kullaniciId, ilanId
        );
    }

    // Ilan favorilerde mi?
    public boolean favorideMi(
            int kullaniciId,
            int ilanId
    ) throws SQLException {

        idKontrolEt(kullaniciId, ilanId);

        return favoriDAO.favorideMi(
                kullaniciId, ilanId
        );
    }

    // Kullanicinin aktif favorilerini getirme
    public Set<Integer> favoriIlanIdleriGetir(
            int kullaniciId
    ) throws SQLException {

        if (kullaniciId <= 0) {

            throw new IllegalArgumentException(
                    "Gecersiz kullanici ID."
            );
        }

        return favoriDAO.favoriIlanIdleriGetir(
                kullaniciId
        );
    }

    // Favori durumunu degistirme
    public boolean favoriDurumunuDegistir(
            int kullaniciId,
            int ilanId,
            boolean yeniDurum
    ) throws SQLException {

        idKontrolEt(kullaniciId, ilanId);

        if (yeniDurum) {

            boolean eklendi =
                    favoriEkle(kullaniciId, ilanId);

            return eklendi ||
        favoriIlanIdleriGetir(kullaniciId).contains(ilanId);

        } else {

            favoriKaldir(kullaniciId, ilanId);

            return !favorideMi(kullaniciId, ilanId);
        }
    }

    // ID kontrolu
    private void idKontrolEt(
            int kullaniciId,
            int ilanId
    ) {

        if (kullaniciId <= 0) {

            throw new IllegalArgumentException(
                    "Gecersiz kullanici ID."
            );
        }

        if (ilanId <= 0) {

            throw new IllegalArgumentException(
                    "Gecersiz ilan ID."
            );
        }
    }
}