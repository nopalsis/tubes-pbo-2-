/** Tarif bersifat simulasi, bukan tarif resmi yang diperbarui. */
public class TarifListrikPLN {
    private final int golonganDaya;
    private final double tarifPerKwh;
    private final double faktorBebanPuncak = 1.25;

    public TarifListrikPLN(int golonganDaya) {
        this.golonganDaya = golonganDaya;
        this.tarifPerKwh = switch (golonganDaya) {
            case 900 -> 1352;
            case 1300, 2200 -> 1444;
            case 3500, 6600 -> 1699;
            default -> throw new IllegalArgumentException("Golongan daya tidak dikenal");
        };
    }

    public double hitungBiaya(double kwh, boolean jamPuncak) {
        if (kwh < 0) throw new IllegalArgumentException("kWh tidak boleh negatif");
        return kwh * tarifPerKwh * (jamPuncak ? faktorBebanPuncak : 1);
    }

    public int getGolonganDaya() { return golonganDaya; }
}
