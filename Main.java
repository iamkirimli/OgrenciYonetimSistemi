import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private static final Scanner klavye = new Scanner(System.in,
            System.console() == null ? StandardCharsets.UTF_8 : System.console().charset());
    private static OgrenciYonetimi sistem;

    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        try {
            sistem = DosyaIslemleri.yukle();
            anaMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nGiriş sonlandırıldı.");
        } catch (IOException e) {
            System.err.println("Dosya işlemi tamamlanamadı: " + e.getMessage());
            System.err.println("ogrenciler.txt dosyasını ve klasör izinlerini kontrol edin.");
            System.exit(1);
        }
    }

    private static void anaMenu() throws IOException {
        while (true) {
            menuYazdir();
            int secim = sayiOku("Seçiminiz: ", 0, 9);
            try {
                switch (secim) {
                    case 1 -> ogrenciEkle();
                    case 2 -> ogrencileriListele();
                    case 3 -> System.out.println(ogrenciSec());
                    case 4 -> ogrenciGuncelle();
                    case 5 -> ogrenciSil();
                    case 6 -> dersEkle();
                    case 7 -> notGir();
                    case 8 -> basariGoster();
                    case 9 -> {
                        String kod = metinOku("Ders kodu: ");
                        System.out.println(sistem.sinifIstatistikleri(kod));
                    }
                    case 0 -> {
                        System.out.println("Program kapatıldı.");
                        return;
                    }
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Uyarı: " + e.getMessage());
            }
        }
    }

    private static void menuYazdir() {
        System.out.println("""

                ===== ÖĞRENCİ YÖNETİM SİSTEMİ =====
                 1 - Öğrenci ekle
                 2 - Öğrencileri listele
                 3 - Öğrenci ara
                 4 - Öğrenci bilgilerini güncelle
                 5 - Öğrenci sil
                 6 - Ders ekle
                 7 - Not gir veya güncelle
                 8 - Başarı durumunu görüntüle
                 9 - Sınıf istatistiklerini görüntüle
                 0 - Çıkış
                ===================================""");
    }

    // nextLine ile okuyup sayıya çevirerek hatalı girişte aynı soruyu tekrar soruyoruz.
    private static int sayiOku(String soru, int min, int max) {
        while (true) {
            System.out.print(soru);
            try {
                int sayi = Integer.parseInt(klavye.nextLine().strip());
                if (sayi >= min && sayi <= max) {
                    return sayi;
                }
            } catch (NumberFormatException e) {
                System.out.println("Lütfen tam sayı girin.");
                continue;
            }
            System.out.println("Lütfen " + min + " ile " + max + " arasında bir sayı girin.");
        }
    }

    private static String metinOku(String soru) {
        while (true) {
            System.out.print(soru);
            String cevap = klavye.nextLine().strip();
            if (!cevap.isEmpty() && !cevap.contains(";")) {
                return cevap;
            }
            System.out.println("Alan boş bırakılamaz ve noktalı virgül içeremez.");
        }
    }

    private static Ogrenci ogrenciSec() {
        String numara = metinOku("Öğrenci numarası: ");
        Ogrenci ogrenci = sistem.ogrenciBul(numara);
        if (ogrenci == null) {
            throw new IllegalArgumentException("Öğrenci bulunamadı.");
        }
        return ogrenci;
    }

    private static void kaydet(String mesaj) throws IOException {
        DosyaIslemleri.kaydet(sistem);
        System.out.println(mesaj);
    }

    private static void ogrenciEkle() throws IOException {
        String numara = metinOku("Öğrenci numarası: ");
        if (!numara.matches("[0-9]+")) {
            throw new IllegalArgumentException("Öğrenci numarası yalnızca rakamlardan oluşmalı.");
        }
        if (sistem.ogrenciBul(numara) != null) {
            throw new IllegalArgumentException("Bu öğrenci numarası zaten kayıtlı.");
        }

        String ad = metinOku("Ad: ");
        String soyad = metinOku("Soyad: ");
        String bolum = metinOku("Bölüm: ");
        int sinif = sayiOku("Sınıf: ", 1, 99);
        sistem.ogrenciEkle(new Ogrenci(numara, ad, soyad, bolum, sinif));
        kaydet("Öğrenci eklendi.");
    }

    private static void ogrencileriListele() {
        if (sistem.getOgrenciler().isEmpty()) {
            System.out.println("Henüz kayıtlı öğrenci yok.");
            return;
        }
        for (Ogrenci ogrenci : sistem.getOgrenciler()) {
            System.out.println(ogrenci);
        }
    }

    private static void ogrenciGuncelle() throws IOException {
        Ogrenci ogrenci = ogrenciSec();
        System.out.println(ogrenci);
        System.out.println("1 - Ad    2 - Soyad    3 - Bölüm    4 - Sınıf    0 - Geri");
        int alan = sayiOku("Değişecek alan: ", 0, 4);
        String ad = ogrenci.getAd();
        String soyad = ogrenci.getSoyad();
        String bolum = ogrenci.getBolum();
        int sinif = ogrenci.getSinif();
        switch (alan) {
            case 1 -> ad = metinOku("Yeni ad: ");
            case 2 -> soyad = metinOku("Yeni soyad: ");
            case 3 -> bolum = metinOku("Yeni bölüm: ");
            case 4 -> sinif = sayiOku("Yeni sınıf: ", 1, 99);
            case 0 -> { return; }
        }
        ogrenci.bilgileriGuncelle(ad, soyad, bolum, sinif);
        kaydet("Bilgiler güncellendi. " + ogrenci);
    }

    private static void ogrenciSil() throws IOException {
        Ogrenci ogrenci = ogrenciSec();
        System.out.println(ogrenci);
        while (true) {
            String cevap = metinOku("Öğrenci ve dersleri silinsin mi? (E/H): ");
            if (cevap.equalsIgnoreCase("E")) {
                sistem.ogrenciSil(ogrenci);
                kaydet("Öğrenci ve dersleri silindi.");
                return;
            }
            if (cevap.equalsIgnoreCase("H")) {
                System.out.println("Silme iptal edildi.");
                return;
            }
            System.out.println("E veya H girin.");
        }
    }

    private static void dersEkle() throws IOException {
        Ogrenci ogrenci = ogrenciSec();
        String kod = metinOku("Ders kodu: ");
        if (ogrenci.dersBul(kod) != null) {
            throw new IllegalArgumentException("Bu öğrenciye aynı ders zaten eklenmiş.");
        }
        String ad = metinOku("Ders adı: ");
        ogrenci.dersEkle(new Ders(kod, ad));
        kaydet("Ders eklendi.");
    }

    private static void notGir() throws IOException {
        Ogrenci ogrenci = ogrenciSec();
        if (ogrenci.getDersler().isEmpty()) {
            System.out.println("Önce 6 numaralı menüden ders ekleyin.");
            return;
        }
        for (Ders ders : ogrenci.getDersler()) {
            System.out.println(ders.getKod() + " - " + ders.getAd());
        }
        Ders ders = ogrenci.dersBul(metinOku("Ders kodu: "));
        if (ders == null) {
            throw new IllegalArgumentException("Bu öğrencide belirtilen ders bulunamadı.");
        }
        System.out.println(ogrenci.getAd() + " " + ogrenci.getSoyad() + " / " + ders.getAd());
        System.out.println("Vize: " + notMetni(ders.getVize()) + "    Final: " + notMetni(ders.getFinalNotu()));
        System.out.println("1 - Vize    2 - Final    0 - Geri");
        int secim = sayiOku("Sınav: ", 0, 2);
        if (secim == 0) {
            return;
        }
        int not = sayiOku("Not (0-100): ", 0, 100);
        if (secim == 1) {
            ders.setVize(not);
        } else {
            ders.setFinalNotu(not);
        }
        kaydet("Not kaydedildi. Ders durumu: " + ders.durum());
        if (ders.puanHesapla() != null) {
            System.out.printf("Ders puanı: %.2f%n", ders.puanHesapla());
        }
    }

    private static String notMetni(Integer not) {
        return not == null ? "-" : not.toString();
    }

    private static void basariGoster() {
        Ogrenci ogrenci = ogrenciSec();
        System.out.println(ogrenci);
        if (ogrenci.getDersler().isEmpty()) {
            System.out.println("Bu öğrenciye henüz ders eklenmemiş.");
            return;
        }

        String satir = "%-10s %-24s %5s %6s %7s   %s%n";
        System.out.printf(satir, "Kod", "Ders", "Vize", "Final", "Puan", "Durum");
        for (Ders ders : ogrenci.getDersler()) {
            Double puan = ders.puanHesapla();
            String puanMetni = puan == null ? "-" : String.format("%.2f", puan);
            System.out.printf(satir, ders.getKod(), ders.getAd(), notMetni(ders.getVize()),
                    notMetni(ders.getFinalNotu()), puanMetni, ders.durum());
        }

        Double ortalama = ogrenci.ortalamaHesapla();
        if (ortalama == null) {
            System.out.println("Ortalama için henüz notları tamamlanmış ders yok.");
        } else {
            System.out.printf("Öğrenci ortalaması: %.2f%n", ortalama);
        }
    }
}
