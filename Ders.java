import java.util.Locale;

public class Ders {
    private final String kod;
    private final String ad;

    // null henüz girilmemiş nottur. Sıfır ise geçerli bir sınav notudur.
    private Integer vize;
    private Integer finalNotu;

    public Ders(String kod, String ad) {
        this.kod = kod.toUpperCase(Locale.ROOT);
        this.ad = ad;
    }

    public String getKod() { return kod; }
    public String getAd() { return ad; }
    public Integer getVize() { return vize; }
    public Integer getFinalNotu() { return finalNotu; }

    public void setVize(int not) {
        notKontrol(not);
        vize = not;
    }

    public void setFinalNotu(int not) {
        notKontrol(not);
        finalNotu = not;
    }

    private void notKontrol(int not) {
        if (not < 0 || not > 100) {
            throw new IllegalArgumentException("Sınav notu 0 ile 100 arasında olmalı.");
        }
    }

    public Double puanHesapla() {
        if (vize == null || finalNotu == null) {
            return null;
        }
        return (vize * 40 + finalNotu * 60) / 100.0;
    }

    public boolean gectiMi() {
        Double puan = puanHesapla();
        return puan != null && puan >= 50;
    }

    public String durum() {
        if (puanHesapla() == null) {
            return "Not eksik";
        }
        return gectiMi() ? "Geçti" : "Kaldı";
    }
}
