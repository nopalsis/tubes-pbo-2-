public class LampuCerdas extends BebanListrik {
    private int tingkatKecerahan = 100;

    public LampuCerdas(String nama, double daya, int prioritas) { super(nama, daya, prioritas); }

    public boolean setKecerahan(int nilai) {
        if (nilai < 10 || nilai > 100) return false;
        tingkatKecerahan = nilai;
        return true;
    }

    @Override public double hitungDayaAktif() { return aktif ? dayaNominal * tingkatKecerahan / 100.0 : 0; }
    @Override public void nyalakan() { aktif = true; }
    @Override public void matikan()  { aktif = false; }
}
