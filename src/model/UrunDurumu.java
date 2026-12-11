package model;


public enum UrunDurumu {

    SIFIR("Sıfır"),
    AZ_KULLANILMIS("Az kullanılmış"),
    IYI("İyi"),
    YIPRANMIS("Yıpranmış");

    private final String gorunenAd;

    UrunDurumu(String gorunenAd) {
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