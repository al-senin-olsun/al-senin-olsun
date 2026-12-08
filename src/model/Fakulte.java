package model;

public class Fakulte {

    private final int fakulteId;
    private final String fakulteAdi;

    public Fakulte(int fakulteId, String fakulteAdi) {
        this.fakulteId = fakulteId;
        this.fakulteAdi = fakulteAdi;
    }

    public int getFakulteId() {
        return fakulteId;
    }

    public String getFakulteAdi() {
        return fakulteAdi;
    }

    @Override
    public String toString() {
        return fakulteAdi;
    }
}