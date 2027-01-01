import java.util.ArrayList;
import java.util.List;

public class OgrenciYonetimi {
    private final ArrayList<Ogrenci> ogrenciler = new ArrayList<>();

    public List<Ogrenci> getOgrenciler() {
        return List.copyOf(ogrenciler);
    }

    public Ogrenci ogrenciBul(String numara) {
        for (Ogrenci ogrenci : ogrenciler) {
            if (ogrenci.getNumara().equals(numara)) {
                return ogrenci;
            }
        }
        return null;
    }

    public void ogrenciEkle(Ogrenci ogrenci) {
        if (ogrenciBul(ogrenci.getNumara()) != null) {
            throw new IllegalArgumentException("Bu öğrenci numarası zaten kayıtlı.");
        }
        ogrenciler.add(ogrenci);
    }

    public void ogrenciSil(Ogrenci ogrenci) {
        ogrenciler.remove(ogrenci);
    }

    public String sinifIstatistikleri(String kod) {
        int kayitli = 0, tamamlanan = 0, gecen = 0;
        double toplam = 0, enDusuk = 100, enYuksek = 0;
        String dersAdi = "";

        for (Ogrenci ogrenci : ogrenciler) {
            Ders ders = ogrenci.dersBul(kod);
            if (ders == null) {
                continue;
            }

            dersAdi = ders.getAd();
            kayitli++;
            Double puan = ders.puanHesapla();
            if (puan == null) {
                continue;
            }

            tamamlanan++;
            toplam += puan;
            enDusuk = Math.min(enDusuk, puan);
            enYuksek = Math.max(enYuksek, puan);
            if (ders.gectiMi()) {
                gecen++;
            }
        }

        if (kayitli == 0) {
            return "Bu ders koduyla eşleşen kayıt bulunamadı.";
        }

        String ozet = dersAdi + " - Sınıf istatistikleri\n"
                + "Kayıtlı öğrenci : " + kayitli + "\n"
                + "Notu eksik      : " + (kayitli - tamamlanan) + "\n";

        if (tamamlanan == 0) {
            return ozet + "Henüz iki sınav notu da girilmiş öğrenci yok.";
        }

        // Başarı oranının paydasına eksik notu olan öğrenciler dahil edilmez.
        return ozet + String.format(
                "Sınıf ortalaması: %.2f%nEn yüksek puan  : %.2f%nEn düşük puan   : %.2f%n"
                + "Geçen           : %d%nKalan           : %d%nBaşarı oranı    : %%%.2f",
                toplam / tamamlanan, enYuksek, enDusuk, gecen, tamamlanan - gecen,
                100.0 * gecen / tamamlanan);
    }
}
