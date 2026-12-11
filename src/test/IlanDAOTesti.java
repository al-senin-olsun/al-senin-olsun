package test;

import java.sql.SQLException;
import java.util.List;

import dao.KategoriDAO;
import dao.IlanDAO;

import model.Kategori;
import model.Ilan;

public class IlanDAOTesti {

    public static void main(String[] args)
            throws SQLException {

        KategoriDAO kategoriDAO = new KategoriDAO();
        IlanDAO ilanDAO = new IlanDAO();

        System.out.println("=== KATEGORI TESTI ===");

        List<Kategori> kategoriler =
            kategoriDAO.kategorileriGetir();

        for (Kategori kategori : kategoriler) {

            System.out.println(
                kategori.getKategoriId() + " - "
                + kategori.getKategoriAdi()
            );
        }

        System.out.println(
            "\nToplam kategori: " + kategoriler.size()
        );

        if (!kategoriler.isEmpty()) {

            System.out.println(
                "Gecerli kategori: "
                + kategoriDAO.kategoriVarMi(
                    kategoriler.get(0).getKategoriId()
                )
            );
        }

        System.out.println(
            "Gecersiz kategori: "
            + kategoriDAO.kategoriVarMi(-1)
        );

        System.out.println("\n=== ILAN LISTELEME TESTI ===");

        List<Ilan> ilanlar =
            ilanDAO.aktifIlanlariGetir();

        System.out.println(
            "Aktif ilan sayisi: " + ilanlar.size()
        );

        for (Ilan ilan : ilanlar) {

            System.out.println(
                ilan.getBaslik() + " - "
                + ilan.getFiyat() + " TL"
            );
        }

        System.out.println(
            "Olmayan ilan bulundu mu: "
            + ilanDAO.ilanGetir(-1).isPresent()
        );

        System.out.println("\nDAO sorgu testleri tamamlandi.");
    }
}