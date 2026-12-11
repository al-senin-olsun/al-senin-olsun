package servis;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import dao.IlanDAO;
import dao.KategoriDAO;

import model.Ilan;
import model.Kategori;
import model.IlanFotografi;
import model.UrunDurumu;

import yardimci.FotografYoneticisi;

import model.IlanOzet;

public class IlanServisi {

    private final IlanDAO ilanDAO = new IlanDAO();

    private final KategoriDAO kategoriDAO =
        new KategoriDAO();

    private final FotografYoneticisi fotografYoneticisi =
        new FotografYoneticisi();

    // 1. Yeni ilan olustur
    public int ilanOlustur(
            int saticiId,
            int kategoriId,
            String baslik,
            String aciklama,
            BigDecimal fiyat,
            UrunDurumu urunDurumu,
            List<File> fotograflar)
            throws SQLException, IOException {

        ilanBilgileriniDogrula(
            saticiId,
            kategoriId,
            baslik,
            aciklama,
            fiyat,
            urunDurumu,
            fotograflar
        );

        if (!kategoriDAO.kategoriVarMi(kategoriId)) {

            throw new IllegalArgumentException(
                "Gecersiz kategori."
            );
        }

        // Fotograflari yerel klasore kaydet
        List<String> fotografYollari =
            fotografYoneticisi.fotograflariKaydet(
                fotograflar
            );

        // Ilani ve fotograf yollarini SQL'e kaydet
        try {

            return ilanDAO.ilanEkle(
                saticiId,
                kategoriId,
                baslik.trim(),
                aciklama.trim(),
                fiyat,
                urunDurumu,
                fotografYollari
            );

        } catch (IllegalArgumentException e) {

            fotografYoneticisi.fotograflariSil(
                fotografYollari
            );

            throw e;

        } catch (SQLException e) {

            // SQL isleminin sonucundan emin olmadan
            // fotograf dosyalarini silmiyoruz.
            System.err.println(
                "SQL kaydi kontrol edilmeli."
            );

            throw e;
        }
    }

private void ilanBilgileriniDogrula(
        int saticiId,
        int kategoriId,
        String baslik,
        String aciklama,
        BigDecimal fiyat,
        UrunDurumu urunDurumu,
        List<File> fotograflar) {

    ilanAlanlariniDogrula(
        saticiId,
        kategoriId,
        baslik,
        aciklama,
        fiyat,
        urunDurumu
    );

    if (fotograflar == null
            || fotograflar.isEmpty()
            || fotograflar.size() > 3) {

        throw new IllegalArgumentException(
            "En az 1, en fazla 3 fotograf ekleyiniz."
        );
    }
}

// Ortak ilan bilgisi kontrolu
private void ilanAlanlariniDogrula(
        int kullaniciId,
        int kategoriId,
        String baslik,
        String aciklama,
        BigDecimal fiyat,
        UrunDurumu urunDurumu) {

    if (kullaniciId <= 0) {
        throw new IllegalArgumentException(
            "Gecersiz kullanici."
        );
    }

    if (kategoriId <= 0) {
        throw new IllegalArgumentException(
            "Kategori seciniz."
        );
    }

    if (baslik == null
            || baslik.trim().isEmpty()
            || baslik.trim().length() > 100) {

        throw new IllegalArgumentException(
            "Baslik 1-100 karakter olmalidir."
        );
    }

    if (aciklama == null
            || aciklama.trim().isEmpty()
            || aciklama.trim().length() > 2000) {

        throw new IllegalArgumentException(
            "Aciklama 1-2000 karakter olmalidir."
        );
    }

    if (fiyat == null
            || fiyat.signum() <= 0
            || fiyat.stripTrailingZeros().scale() > 2
            || fiyat.compareTo(
                new BigDecimal("99999999.99")
            ) > 0) {

        throw new IllegalArgumentException(
            "Gecerli bir fiyat giriniz."
        );
    }

    if (urunDurumu == null) {
        throw new IllegalArgumentException(
            "Urun durumunu seciniz."
        );
    }
} 
// Mevcut ilani duzenle
public boolean ilanGuncelle(
        int ilanId,
        int kullaniciId,
        int kategoriId,
        String baslik,
        String aciklama,
        BigDecimal fiyat,
        UrunDurumu urunDurumu)
        throws SQLException {

    if (ilanId <= 0) {
        throw new IllegalArgumentException(
            "Gecersiz ilan."
        );
    }

    ilanAlanlariniDogrula(
        kullaniciId,
        kategoriId,
        baslik,
        aciklama,
        fiyat,
        urunDurumu
    );

    if (!kategoriDAO.kategoriVarMi(kategoriId)) {
        throw new IllegalArgumentException(
            "Gecersiz kategori."
        );
    }

    return ilanDAO.ilanGuncelle(
        ilanId,
        kullaniciId,
        kategoriId,
        baslik.trim(),
        aciklama.trim(),
        fiyat,
        urunDurumu
    );
}
    // 3. Kategorileri getir
    public List<Kategori> kategorileriGetir()
            throws SQLException {

        return kategoriDAO.kategorileriGetir();
    }
// Ana sayfa icin ayrintili ilan bilgileri
public List<IlanOzet> aktifIlanOzetleriGetir()
        throws SQLException {

    return ilanDAO.aktifIlanOzetleriGetir();
}

// Ilanlarim ekrani icin ayrintili bilgiler
public List<IlanOzet> kullaniciIlanOzetleriGetir(
        int kullaniciId) throws SQLException {

    if (kullaniciId <= 0) {

        throw new IllegalArgumentException(
            "Gecersiz kullanici."
        );
    }

    return ilanDAO.kullaniciIlanOzetleriGetir(
        kullaniciId
    );
}
    // 4. Aktif ilanlari getir
    public List<Ilan> aktifIlanlariGetir()
            throws SQLException {

        return ilanDAO.aktifIlanlariGetir();
    }

    // 5. Kullanicinin kendi ilanlarini getir
    public List<Ilan> kullaniciIlanlariniGetir(
            int kullaniciId) throws SQLException {

        return ilanDAO.kullaniciIlanlariniGetir(
            kullaniciId
        );
    }

    // 6. Ilanin fotograflarini getir
    public List<IlanFotografi> fotograflariGetir(
            int ilanId) throws SQLException {

        return ilanDAO.fotograflariGetir(ilanId);
    }

    // 7. Ilani yayindan kaldir
    public boolean ilaniKaldir(
            int ilanId,
            int kullaniciId) throws SQLException {

        return ilanDAO.ilaniKaldir(
            ilanId, kullaniciId
        );
    }
}