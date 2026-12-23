/** Kontrak seluruh perangkat listrik (abstraksi). */
public abstract class BebanListrik {
    protected final String nama;
    protected final double dayaNominal;
    protected boolean aktif;
    protected int prioritas; // 1 = kritis, 2 = sedang, 3 = boleh dipadamkan lebih dulu

    protected BebanListrik(String nama, double dayaNominal, int prioritas) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama wajib diisi");
        if (dayaNominal <= 0) throw new IllegalArgumentException("Daya nominal harus positif");
        this.nama = nama;
        this.dayaNominal = dayaNominal;
        if (!setPrioritas(prioritas)) throw new IllegalArgumentException("Prioritas harus 1-3");
    }

    public abstract double hitungDayaAktif();
    public abstract void nyalakan();
    public abstract void matikan();

    public final boolean setPrioritas(int nilai) {
        if (nilai < 1 || nilai > 3) return false;
        this.prioritas = nilai;
        return true;
    }

    public String getNama()   { return nama; }
    public boolean isAktif()  { return aktif; }
    public int getPrioritas() { return prioritas; }
}
