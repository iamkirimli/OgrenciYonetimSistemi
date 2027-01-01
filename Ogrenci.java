import java.util.ArrayList;
import java.util.List;

public final class Ogrenci {
    // Numara metin olarak tutulur. Böylece baştaki sıfırlar kaybolmaz.
    private final String numara;
    private String ad;
    private String soyad;
    private String bolum;
    private int sinif;
    private final ArrayList<Ders> dersler = new ArrayList<>();

    public Ogrenci(String numara, String ad, String soyad, String bolum, int sinif) {
        if (!numara.matches("[0-9]+")) {
            throw new IllegalArgumentException("Öğrenci numarası yalnızca rakamlardan oluşmalı.");
        }
        this.numara = numara;
        bilgileriGuncelle(ad, soyad, bolum, sinif);
    }

    public String getNumara() { return numara; }
    public String getAd() { return ad; }
    public String getSoyad() { return soyad; }
    public String getBolum() { return bolum; }
    public int getSinif() { return sinif; }
    public List<Ders> getDersler() { return List.copyOf(dersler); }

    public void bilgileriGuncelle(String ad, String soyad, String bolum, int sinif) {
        if (sinif < 1 || sinif > 99) {
            throw new IllegalArgumentException("Sınıf 1 ile 99 arasında olmalı.");
        }
        this.ad = ad;
        this.soyad = soyad;
        this.bolum = bolum;
        this.sinif = sinif;
    }

    public Ders dersBul(String kod) {
        for (Ders ders : dersler) {
            if (ders.getKod().equalsIgnoreCase(kod)) {
                return ders;
            }
        }
        return null;
    }

    public void dersEkle(Ders ders) {
        if (dersBul(ders.getKod()) != null) {
            throw new IllegalArgumentException("Bu öğrenciye aynı ders zaten eklenmiş.");
        }
        dersler.add(ders);
    }

    // Yalnızca hem vizesi hem finali girilen dersler ortalamaya katılır.
    public Double ortalamaHesapla() {
        double toplam = 0;
        int sayi = 0;
        for (Ders ders : dersler) {
            Double puan = ders.puanHesapla();
            if (puan != null) {
                toplam += puan;
                sayi++;
            }
        }
        return sayi == 0 ? null : toplam / sayi;
    }

    @Override
    public String toString() {
        return numara + " - " + ad + " " + soyad + " / " + bolum + " / " + sinif + ". sınıf";
    }
}
