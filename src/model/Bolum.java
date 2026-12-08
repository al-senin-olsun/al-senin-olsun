package model;

public class Bolum {

    private final int bolumId;
    private final int fakulteId;
    private final String bolumAdi;

    public Bolum(int bolumId, int fakulteId,
                 String bolumAdi) {

        this.bolumId = bolumId;
        this.fakulteId = fakulteId;
        this.bolumAdi = bolumAdi;
    }

    public int getBolumId() {
        return bolumId;
    }

    public int getFakulteId() {
        return fakulteId;
    }

    public String getBolumAdi() {
        return bolumAdi;
    }

    @Override
    public String toString() {
        return bolumAdi;
    }
}
