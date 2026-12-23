import java.util.*;

public class Ruangan {
    private static int jumlah = 0;
    private final int id;
    private final String nama;
    private PanelSirkuitRuang panel;                                        // komposisi
    private final List<BebanListrik> daftarPerangkat = new ArrayList<>();   // agregasi

    public Ruangan(String nama, double batasDaya) {
        this.id = ++jumlah;
        this.nama = nama;
        this.panel = new PanelSirkuitRuang(batasDaya); // dibuat bersama ruangan
        System.out.println("  [log] Ruangan " + nama + " dibuat, panel sirkuit ikut dibuat");
    }

    public void tambahPerangkat(BebanListrik b) { daftarPerangkat.add(b); }

    public BebanListrik lepasPerangkat(String namaPerangkat) {
        for (BebanListrik b : daftarPerangkat) {
            if (b.getNama().equals(namaPerangkat)) {
                daftarPerangkat.remove(b);
                return b;
            }
        }
        return null;
    }

    public double hitungDayaRuangan() {
        double total = 0;
        for (BebanListrik b : daftarPerangkat) total += b.hitungDayaAktif();
        return total;
    }

    /** Panel dihancurkan, perangkat dikembalikan dalam keadaan tetap hidup. */
    public List<BebanListrik> hancurkan() {
        List<BebanListrik> lepas = new ArrayList<>(daftarPerangkat);
        daftarPerangkat.clear();
        panel = null;
        System.out.println("  [log] Ruangan " + nama + " dihapus, panel sirkuit ikut dihancurkan");
        return lepas;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public PanelSirkuitRuang getPanel() { return panel; }
    public List<BebanListrik> getDaftarPerangkat() { return Collections.unmodifiableList(daftarPerangkat); }
}
