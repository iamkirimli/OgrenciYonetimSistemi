import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class DosyaIslemleri {
    private static final Path DOSYA = Path.of("ogrenciler.txt");

    public static OgrenciYonetimi yukle() throws IOException {
        OgrenciYonetimi sistem = new OgrenciYonetimi();
        if (Files.notExists(DOSYA)) {
            return sistem;
        }

        int satirNo = 0;
        for (String satir : Files.readAllLines(DOSYA, StandardCharsets.UTF_8)) {
            satirNo++;
            if (satirNo == 1 && satir.startsWith("\uFEFF")) {
                satir = satir.substring(1); // Bazı metin editörlerinin eklediği UTF-8 işareti
            }
            if (satir.isBlank()) {
                continue;
            }

            try {
                satirOku(sistem, satir);
            } catch (IllegalArgumentException e) {
                // Hatalı dosyayı eksik bir öğrenci listesiyle değiştirmeyelim.
                throw new IOException("ogrenciler.txt, satır " + satirNo + " - " + e.getMessage());
            }
        }
        return sistem;
    }

    private static void satirOku(OgrenciYonetimi sistem, String satir) {
        // -1, satır sonundaki boş final alanının da okunmasını sağlar.
        String[] alan = satir.split(";", -1);
        if (alan.length != 6) {
            throw new IllegalArgumentException("Satırda 6 alan olmalı.");
        }
        for (int i = 0; i < alan.length; i++) {
            alan[i] = alan[i].strip();
            if (alan[i].isEmpty() && !(alan[0].equals("DERS") && i >= 4)) {
                throw new IllegalArgumentException("Zorunlu alan boş bırakılmış.");
            }
        }

        if (alan[0].equals("OGRENCI")) {
            int sinif = Integer.parseInt(alan[5]);
            sistem.ogrenciEkle(new Ogrenci(alan[1], alan[2], alan[3], alan[4], sinif));
        } else if (alan[0].equals("DERS")) {
            Ogrenci ogrenci = sistem.ogrenciBul(alan[1]);
            if (ogrenci == null) {
                throw new IllegalArgumentException("Dersin ait olduğu öğrenci bulunamadı.");
            }
            Ders ders = new Ders(alan[2], alan[3]);
            if (!alan[4].isEmpty()) {
                ders.setVize(Integer.parseInt(alan[4]));
            }
            if (!alan[5].isEmpty()) {
                ders.setFinalNotu(Integer.parseInt(alan[5]));
            }
            ogrenci.dersEkle(ders);
        } else {
            throw new IllegalArgumentException("Kayıt türü tanınmadı.");
        }
    }

    private static String notYaz(Integer not) {
        return not == null ? "" : not.toString();
    }

    public static void kaydet(OgrenciYonetimi sistem) throws IOException {
        ArrayList<String> satirlar = new ArrayList<>();
        for (Ogrenci ogrenci : sistem.getOgrenciler()) {
            satirlar.add(String.join(";", "OGRENCI", ogrenci.getNumara(), ogrenci.getAd(),
                    ogrenci.getSoyad(), ogrenci.getBolum(), String.valueOf(ogrenci.getSinif())));

            for (Ders ders : ogrenci.getDersler()) {
                satirlar.add(String.join(";", "DERS", ogrenci.getNumara(), ders.getKod(),
                        ders.getAd(), notYaz(ders.getVize()), notYaz(ders.getFinalNotu())));
            }
        }

        // Önce geçici dosyaya yaz. Yazma tamamlanınca eski kayıtların yerini alsın.
        Path gecici = Files.createTempFile(Path.of("."), "ogrenciler-", ".tmp");
        try {
            Files.write(gecici, satirlar, StandardCharsets.UTF_8);
            Files.move(gecici, DOSYA, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(gecici);
        }
    }
}
