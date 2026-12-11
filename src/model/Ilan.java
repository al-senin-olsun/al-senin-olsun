package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Ilan {

    private final int ilanId;
    private final int saticiId;
    private final int kategoriId;
    private final String baslik;
    private final String aciklama;
    private final BigDecimal fiyat;
    private final UrunDurumu urunDurumu;
    private final IlanDurumu ilanDurumu;
    private final LocalDateTime olusturmaTarihi;
    private final LocalDateTime guncellemeTarihi;

    public Ilan(
            int ilanId,
            int saticiId,
            int kategoriId,
            String baslik,
            String aciklama,
            BigDecimal fiyat,
            UrunDurumu urunDurumu,
            IlanDurumu ilanDurumu,
            LocalDateTime olusturmaTarihi,
            LocalDateTime guncellemeTarihi) {

        this.ilanId = ilanId;
        this.saticiId = saticiId;
        this.kategoriId = kategoriId;
        this.baslik = baslik;
        this.aciklama = aciklama;
        this.fiyat = fiyat;
        this.urunDurumu = urunDurumu;
        this.ilanDurumu = ilanDurumu;
        this.olusturmaTarihi = olusturmaTarihi;
        this.guncellemeTarihi = guncellemeTarihi;
    }

    public int getIlanId() {
        return ilanId;
    }

    public int getSaticiId() {
        return saticiId;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public String getBaslik() {
        return baslik;
    }

    public String getAciklama() {
        return aciklama;
    }

    public BigDecimal getFiyat() {
        return fiyat;
    }

    public UrunDurumu getUrunDurumu() {
        return urunDurumu;
    }

    public IlanDurumu getIlanDurumu() {
        return ilanDurumu;
    }

    public LocalDateTime getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    public LocalDateTime getGuncellemeTarihi() {
        return guncellemeTarihi;
    }

    public boolean aktifMi() {
        return ilanDurumu == IlanDurumu.AKTIF;
    }

    public boolean sahibiMi(int kullaniciId) {
        return saticiId == kullaniciId;
    }

    @Override
    public String toString() {
        return baslik;
    }
}