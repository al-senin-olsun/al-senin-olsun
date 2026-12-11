package model;

public class IlanOzet {

    private final Ilan ilan;
    private final String kategoriAdi;
    private final String saticiBasHarfleri;
    private final String bolumAdi;
    private final String kapakFotografi;

    public IlanOzet(
            Ilan ilan,
            String kategoriAdi,
            String saticiBasHarfleri,
            String bolumAdi,
            String kapakFotografi) {

        this.ilan = ilan;
        this.kategoriAdi = kategoriAdi;
        this.saticiBasHarfleri = saticiBasHarfleri;
        this.bolumAdi = bolumAdi;
        this.kapakFotografi = kapakFotografi;
    }

    public Ilan getIlan() {
        return ilan;
    }

    public String getKategoriAdi() {
        return kategoriAdi;
    }

    public String getSaticiBasHarfleri() {
        return saticiBasHarfleri;
    }

    public String getBolumAdi() {
        return bolumAdi;
    }

    public String getKapakFotografi() {
        return kapakFotografi;
    }
}