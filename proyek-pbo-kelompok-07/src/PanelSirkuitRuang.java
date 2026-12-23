public class PanelSirkuitRuang {
    private final double batasDaya;

    PanelSirkuitRuang(double batasDaya) {
        if (batasDaya <= 0) throw new IllegalArgumentException("Batas daya harus positif");
        this.batasDaya = batasDaya;
    }

    public boolean periksaOverload(double totalDaya) { return totalDaya > batasDaya; }
    public double getBatasDaya() { return batasDaya; }
}
