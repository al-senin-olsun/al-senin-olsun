package model;

import java.math.BigDecimal;

public record RezervasyonOzet(int id, int talepId, int ilanId, int aliciId,
        int saticiId, String baslik, BigDecimal fiyat, String karsiTaraf,
        boolean saticiyim, Durum durum) {
    public enum Durum { AKTIF, TAMAMLANDI, IPTAL_EDILDI }
}
