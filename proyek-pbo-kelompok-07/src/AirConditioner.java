public class AirConditioner extends BebanListrik {
    private int suhuSetelan = 24;

    public AirConditioner(String nama, double daya, int prioritas) { super(nama, daya, prioritas); }

    /** Menolak suhu di luar 16-30 derajat Celsius. */
    public boolean setSuhu(int nilai) {
        if (nilai < 16 || nilai > 30) return false;
        suhuSetelan = nilai;
        return true;
    }

    public int getSuhu() { return suhuSetelan; }

    // Daya naik 3% dari daya nominal untuk setiap derajat di bawah 30 (model simulasi).
    @Override public double hitungDayaAktif() { return aktif ? dayaNominal * (1 + (30 - suhuSetelan) * 0.03) : 0; }
    @Override public void nyalakan() { aktif = true; }
    @Override public void matikan()  { aktif = false; }
}
