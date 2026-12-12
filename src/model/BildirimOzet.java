package model;
import java.time.LocalDateTime;
public record BildirimOzet(int id, String baslik, String mesaj, LocalDateTime tarih, boolean okundu) {}
