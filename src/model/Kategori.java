package model;

public class Kategori {

    private final int kategoriId;
    private final String kategoriAdi;

    public Kategori(int kategoriId, String kategoriAdi) {

        this.kategoriId = kategoriId;
        this.kategoriAdi = kategoriAdi;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public String getKategoriAdi() {
        return kategoriAdi;
    }

    @Override
    public String toString() {
        return kategoriAdi;
    }
}