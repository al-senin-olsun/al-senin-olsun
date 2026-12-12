package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Nokta ve zaman null ise rezervasyon icin henuz plan yapilmamistir.
public record BulusmaOzet(int rezervasyonId, int ilanId, String baslik,
        BigDecimal fiyat, String karsiTaraf, boolean saticiyim,
        RezervasyonOzet.Durum durum, Integer noktaId, String nokta,
        LocalDateTime zaman, boolean aliciOnayi, boolean saticiOnayi) {
    public boolean planlandiMi() { return zaman != null; }
    public boolean tamamlandiMi() { return durum == RezervasyonOzet.Durum.TAMAMLANDI; }
}
