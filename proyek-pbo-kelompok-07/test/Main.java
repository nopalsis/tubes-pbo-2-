import java.lang.ref.WeakReference;
import java.lang.reflect.Modifier;
import java.util.*;

/** Driver skenario uji. */
public class Main {
    private static int lulus = 0, total = 0;

    private static void judul(String s) { System.out.println("\n=== Skenario " + (total + 1) + ": " + s + " ==="); }

    private static void periksa(boolean kondisi) {
        total++;
        if (kondisi) lulus++;
        System.out.println("  Status: " + (kondisi ? "LULUS" : "GAGAL"));
    }

    private static String watt(double d) { return Math.round(d) + " W"; }

    public static void main(String[] args) throws InterruptedException {
        SmartHomeManager rumah = new SmartHomeManager(2200);

        judul("Pendaftaran tiga ruangan (komposisi)");
        Ruangan kamar = new Ruangan("Kamar Tidur", 1500);
        Ruangan tamu  = new Ruangan("Ruang Tamu", 2000);
        Ruangan dapur = new Ruangan("Dapur", 1800);
        rumah.daftarkanRuangan(kamar);
        rumah.daftarkanRuangan(tamu);
        rumah.daftarkanRuangan(dapur);
        periksa(kamar.getPanel() != null && tamu.getPanel() != null && dapur.getPanel() != null);

        judul("Penempatan perangkat (agregasi)");
        AirConditioner acKamar = new AirConditioner("AC Kamar", 900, 2);
        BebanListrik pemanas = new WaterHeater("Water Heater", 1200, 3);
        kamar.tambahPerangkat(new LampuCerdas("Lampu Kamar", 12, 1));
        kamar.tambahPerangkat(acKamar);
        tamu.tambahPerangkat(new LampuCerdas("Lampu Tamu", 12, 1));
        tamu.tambahPerangkat(new AirConditioner("AC Tamu", 900, 2));
        tamu.tambahPerangkat(new InverterSurya("Inverter Atap", 800, 1));
        dapur.tambahPerangkat(new LampuCerdas("Lampu Dapur", 12, 1));
        dapur.tambahPerangkat(pemanas);
        System.out.println("  Jumlah perangkat terpasang: " + rumah.semuaPerangkat().size());
        periksa(rumah.semuaPerangkat().size() == 7);

        judul("Kelas abstrak BebanListrik");
        boolean abstrak = Modifier.isAbstract(BebanListrik.class.getModifiers());
        System.out.println("  BebanListrik abstract: " + abstrak + " (new BebanListrik() ditolak compiler)");
        periksa(abstrak);

        judul("Beban total polimorfik");
        for (BebanListrik b : rumah.semuaPerangkat()) if (b != pemanas) b.nyalakan();
        double jumlah = 0;
        for (BebanListrik b : rumah.semuaPerangkat()) {
            System.out.printf("  %-15s %-15s %6s%n", b.getNama(), b.getClass().getSimpleName(), watt(b.hitungDayaAktif()));
            jumlah += b.hitungDayaAktif();
        }
        System.out.println("  Total beban netto: " + watt(rumah.hitungDayaTotal()));
        periksa(Math.abs(jumlah - rumah.hitungDayaTotal()) < 1e-9);

        judul("Validasi suhu AC (enkapsulasi)");
        boolean tolakTinggi = !acKamar.setSuhu(35);
        boolean tolakRendah = !acKamar.setSuhu(10);
        boolean terima = acKamar.setSuhu(24);
        System.out.println("  setSuhu(35) ditolak: " + tolakTinggi);
        System.out.println("  setSuhu(10) ditolak: " + tolakRendah);
        System.out.println("  setSuhu(24) diterima: " + terima);
        periksa(tolakTinggi && tolakRendah && terima);

        judul("Load shedding");
        pemanas.nyalakan();
        System.out.println("  Beban sebelum: " + watt(rumah.hitungDayaTotal()) + " (batas " + watt(rumah.getBatasDaya()) + ")");
        for (BebanListrik b : rumah.jalankanLoadShedding())
            System.out.println("  Dipadamkan: " + b.getNama() + " (prioritas " + b.getPrioritas() + ")");
        System.out.println("  Beban sesudah: " + watt(rumah.hitungDayaTotal()));
        periksa(rumah.hitungDayaTotal() <= rumah.getBatasDaya() && !pemanas.isAktif());

        judul("Mutasi perangkat antarruangan");
        boolean pindah = rumah.pindahkanPerangkat("AC Kamar", kamar, tamu);
        System.out.println("  AC Kamar dipindahkan ke " + tamu.getNama() + ": " + pindah);
        System.out.println("  Daya Ruang Tamu: " + watt(tamu.hitungDayaRuangan()) + " / " + watt(tamu.getPanel().getBatasDaya()));
        periksa(pindah && tamu.getDaftarPerangkat().contains(acKamar) && !kamar.getDaftarPerangkat().contains(acKamar));

        judul("Penghapusan ruangan (siklus hidup)");
        WeakReference<PanelSirkuitRuang> panelDapur = new WeakReference<>(dapur.getPanel());
        List<BebanListrik> selamat = rumah.hapusRuangan(dapur);
        dapur = null;
        for (int i = 0; i < 10 && panelDapur.get() != null; i++) { System.gc(); Thread.sleep(20); }
        System.out.println("  Panel Dapur sudah dibersihkan garbage collector: " + (panelDapur.get() == null));
        System.out.println("  " + pemanas.getNama() + " masih dapat diakses: " + selamat.contains(pemanas));
        {
            SmartHomeManager sementara = new SmartHomeManager(1000);
            sementara.daftarkanRuangan(kamar);
        }
        System.out.println("  " + kamar.getNama() + " tetap hidup setelah manajer sementara keluar scope");
        periksa(panelDapur.get() == null && selamat.contains(pemanas) && kamar.getPanel() != null);

        judul("Tagihan listrik (asosiasi)");
        TarifListrikPLN tarif = new TarifListrikPLN(2200);
        double biasa = rumah.hitungTagihan(tarif, 100, false);
        double puncak = rumah.hitungTagihan(tarif, 100, true);
        System.out.printf("  100 kWh normal     : Rp%,.0f%n", biasa);
        System.out.printf("  100 kWh jam puncak : Rp%,.0f%n", puncak);
        periksa(Math.abs(puncak - biasa * 1.25) < 1e-6);

        System.out.println("\nHASIL: " + lulus + " dari " + total + " skenario lulus");
    }
}
