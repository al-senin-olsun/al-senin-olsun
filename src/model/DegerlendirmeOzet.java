package model;
// puan null ise kullanici bu satisi henuz degerlendirmedi.
public record DegerlendirmeOzet(int id, String baslik, String karsiTaraf,
        boolean saticiyim, Integer puan, String yorum) {}
