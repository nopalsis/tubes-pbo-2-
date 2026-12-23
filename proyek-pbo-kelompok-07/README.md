# Proyek PBO Kelompok 7: Sistem Automasi dan Manajemen Beban Energi Rumah Pintar

## Anggota
- Chadijah Putih Ath Thaariq (H1H025029)
- Naufal Siswanto (H1H025033)
- Felix Erza Shandika (H1H025034)

## Struktur
- `src/`  inti PBO (Java, 9 kelas)
- `test/` program konsol skenario uji
- `doc/`  diagram dan simulasi web (tambahkan laporan PDF di sini)

## Menjalankan (JDK 17 atau lebih baru)
    javac -d out src/*.java test/Main.java
    java -cp out Main

Simulasi web: buka `doc/ecohome_smartpower.html` di peramban. Halaman ini berdiri
sendiri (JavaScript) dan meniru rancangan kelas Java.

## Fitur
Load shedding berbasis prioritas, mutasi perangkat, bukti siklus hidup komposisi dan
agregasi, jadwal perangkat, dan kalkulasi tagihan.
