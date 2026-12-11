package model;

public class IlanFotografi {

    private final int fotografId;
    private final int ilanId;
    private final String dosyaYolu;
    private final int sira;

    public IlanFotografi(
            int fotografId,
            int ilanId,
            String dosyaYolu,
            int sira) {

        this.fotografId = fotografId;
        this.ilanId = ilanId;
        this.dosyaYolu = dosyaYolu;
        this.sira = sira;
    }

    public int getFotografId() {
        return fotografId;
    }

    public int getIlanId() {
        return ilanId;
    }

    public String getDosyaYolu() {
        return dosyaYolu;
    }

    public int getSira() {
        return sira;
    }

    public boolean kapakFotografiMi() {
        return sira == 1;
    }
}