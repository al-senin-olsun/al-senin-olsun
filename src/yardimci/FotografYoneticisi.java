package yardimci;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import javax.imageio.ImageIO;

public class FotografYoneticisi {

    private static final long MAKSIMUM_BOYUT =
        5L * 1024 * 1024;

    private static final Path KLASOR =
        Path.of("uploads", "ilanlar");

    // Fotograflari kontrol et ve kaydet
    public List<String> fotograflariKaydet(
            List<File> fotograflar) throws IOException {

        if (fotograflar == null
                || fotograflar.isEmpty()
                || fotograflar.size() > 3) {

            throw new IllegalArgumentException(
                "En az 1, en fazla 3 fotograf secilmelidir."
            );
        }

        for (File fotograf : fotograflar) {
            fotografDogrula(fotograf);
        }

        Files.createDirectories(KLASOR);

        List<String> kaydedilenYollar = new ArrayList<>();

        try {

            for (File fotograf : fotograflar) {

                String uzanti = uzantiGetir(fotograf);

                String yeniIsim =
                    UUID.randomUUID() + "." + uzanti;

                Path hedef = KLASOR.resolve(yeniIsim);

                kaydedilenYollar.add(
                    hedef.toString().replace('\\', '/')
                );

                Files.copy(fotograf.toPath(), hedef);
            }

            return kaydedilenYollar;

        } catch (IOException | RuntimeException e) {

            fotograflariSil(kaydedilenYollar);
            throw e;
        }
    }

    // Fotograf kurallarini kontrol eder
    private void fotografDogrula(File fotograf)
            throws IOException {

        if (fotograf == null || !fotograf.isFile()) {

            throw new IllegalArgumentException(
                "Fotograf dosyasi bulunamadi."
            );
        }

        if (fotograf.length() > MAKSIMUM_BOYUT) {

            throw new IllegalArgumentException(
                "Fotograf en fazla 5 MB olabilir."
            );
        }

        String uzanti = uzantiGetir(fotograf);

        if (!uzanti.equals("jpg")
                && !uzanti.equals("jpeg")
                && !uzanti.equals("png")) {

            throw new IllegalArgumentException(
                "Sadece JPG, JPEG ve PNG desteklenir."
            );
        }

        if (ImageIO.read(fotograf) == null) {

            throw new IllegalArgumentException(
                "Gecersiz fotograf dosyasi."
            );
        }
    }

    private String uzantiGetir(File dosya) {

        String isim = dosya.getName();

        int nokta = isim.lastIndexOf('.');

        if (nokta < 0) {
            return "";
        }

        return isim.substring(nokta + 1)
            .toLowerCase(Locale.ROOT);
    }

    // Basarisiz islemlerde kopyalanan dosyalari temizler
    public void fotograflariSil(List<String> yollar) {

        Path kok = KLASOR.toAbsolutePath().normalize();

        for (String yol : yollar) {

            try {

                Path dosya = Path.of(yol)
                    .toAbsolutePath().normalize();

                if (kok.equals(dosya.getParent())) {
                    Files.deleteIfExists(dosya);
                }

            } catch (IOException e) {

                System.err.println(
                    "Fotograf temizlenemedi: " + yol
                );
            }
        }
    }
}