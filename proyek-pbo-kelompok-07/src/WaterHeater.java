public class WaterHeater extends BebanListrik {
    private boolean sedangMemanaskan;

    public WaterHeater(String nama, double daya, int prioritas) { super(nama, daya, prioritas); }

    @Override public double hitungDayaAktif() { return sedangMemanaskan ? dayaNominal : 0; }
    @Override public void nyalakan() { aktif = true;  sedangMemanaskan = true; }
    @Override public void matikan()  { aktif = false; sedangMemanaskan = false; }
}
