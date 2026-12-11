package model;

public enum IlanDurumu {

    AKTIF("Yayında"),
    SATILDI("Satıldı"),
    KALDIRILDI("Yayından kaldırıldı");

    private final String gorunenAd;

    IlanDurumu(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }

    @Override
    public String toString() {
        return gorunenAd;
    }
}