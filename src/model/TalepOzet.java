package model;

import java.math.BigDecimal;

public record TalepOzet(int id, int ilanId, int aliciId, int saticiId,
        String baslik, BigDecimal fiyat, String karsiTaraf,
        Durum durum, boolean gelen) {
    public enum Durum { BEKLEMEDE, ONAYLANDI, REDDEDILDI, IPTAL_EDILDI }
}
