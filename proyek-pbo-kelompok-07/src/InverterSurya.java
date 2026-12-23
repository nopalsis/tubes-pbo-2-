public class InverterSurya extends BebanListrik {
    private final double kapasitasPuncak;
    private double tingkatIrradiasi = 0.8;

    public InverterSurya(String nama, double kapasitasPuncak, int prioritas) {
        super(nama, kapasitasPuncak, prioritas);
        this.kapasitasPuncak = kapasitasPuncak;
    }

    public boolean setIrradiasi(double nilai) {
        if (nilai < 0 || nilai > 1) return false;
        tingkatIrradiasi = nilai;
        return true;
    }

    // Sumber energi: daya bernilai negatif.
    @Override public double hitungDayaAktif() { return aktif ? -kapasitasPuncak * tingkatIrradiasi : 0; }
    @Override public void nyalakan() { aktif = true; }
    @Override public void matikan()  { aktif = false; }
}
