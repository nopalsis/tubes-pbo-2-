import java.util.*;

public class SmartHomeManager {
    private final double batasDaya;
    private final List<Ruangan> daftarRuangan = new ArrayList<>();          // agregasi
    private final Map<BebanListrik, int[]> jadwal = new LinkedHashMap<>();

    public SmartHomeManager(double batasDaya) {
        if (batasDaya <= 0) throw new IllegalArgumentException("Batas daya harus positif");
        this.batasDaya = batasDaya;
    }

    public void daftarkanRuangan(Ruangan r) { daftarRuangan.add(r); }

    public List<BebanListrik> semuaPerangkat() {
        List<BebanListrik> semua = new ArrayList<>();
        for (Ruangan r : daftarRuangan) semua.addAll(r.getDaftarPerangkat());
        return semua;
    }

    /** Polimorfisme: tidak ada pemeriksaan tipe konkret. */
    public double hitungDayaTotal() {
        double total = 0;
        for (BebanListrik b : semuaPerangkat()) total += b.hitungDayaAktif();
        return total;
    }

    /** Tahap 1 memeriksa panel tiap ruangan, tahap 2 memeriksa batas seluruh rumah. */
    public List<BebanListrik> jalankanLoadShedding() {
        List<BebanListrik> dipadamkan = new ArrayList<>();
        for (Ruangan r : daftarRuangan) {
            for (BebanListrik b : urutanPemadaman(r.getDaftarPerangkat())) {
                if (!r.getPanel().periksaOverload(r.hitungDayaRuangan())) break;
                b.matikan();
                dipadamkan.add(b);
            }
        }
        for (BebanListrik b : urutanPemadaman(semuaPerangkat())) {
            if (hitungDayaTotal() <= batasDaya) break;
            b.matikan();
            dipadamkan.add(b);
        }
        return dipadamkan;
    }

    // Prioritas rendah (angka besar) lebih dulu, lalu daya terbesar.
    private List<BebanListrik> urutanPemadaman(List<BebanListrik> sumber) {
        List<BebanListrik> kandidat = new ArrayList<>();
        for (BebanListrik b : sumber) if (b.hitungDayaAktif() > 0) kandidat.add(b);
        kandidat.sort(Comparator.comparingInt(BebanListrik::getPrioritas).reversed()
                .thenComparing(BebanListrik::hitungDayaAktif, Comparator.reverseOrder()));
        return kandidat;
    }

    public boolean pindahkanPerangkat(String nama, Ruangan asal, Ruangan tujuan) {
        BebanListrik b = asal.lepasPerangkat(nama);
        if (b == null) return false;
        tujuan.tambahPerangkat(b);
        return true;
    }

    public List<BebanListrik> hapusRuangan(Ruangan r) {
        if (!daftarRuangan.remove(r)) return new ArrayList<>();
        List<BebanListrik> lepas = r.hancurkan();
        lepas.forEach(BebanListrik::matikan);
        return lepas;
    }

    public void aturJadwal(BebanListrik b, int jamMulai, int jamSelesai) {
        if (jamMulai < 0 || jamSelesai > 24 || jamMulai >= jamSelesai)
            throw new IllegalArgumentException("Jadwal tidak valid");
        jadwal.put(b, new int[] {jamMulai, jamSelesai});
    }

    public void jalankanJadwal(int jam) {
        jadwal.forEach((b, w) -> {
            if (jam >= w[0] && jam < w[1]) b.nyalakan(); else b.matikan();
        });
    }

    /** Asosiasi: tarif hanya dipakai lewat parameter, tidak disimpan. */
    public double hitungTagihan(TarifListrikPLN tarif, double kwh, boolean jamPuncak) {
        return tarif.hitungBiaya(kwh, jamPuncak);
    }

    public double getBatasDaya() { return batasDaya; }
}
