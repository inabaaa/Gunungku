package com.gunungku.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** [Anggota 3 - Inaba] Catatan check-in sampai check-out satu rombongan. */
public class LogPendakian {
    private final Tiket tiket;
    private final PetugasBasecamp petugas;
    private LocalDateTime waktuCheckIn;
    private LocalDateTime waktuCheckOut;
    private final List<BarangBawaan> daftarBarang = new ArrayList<>();
    private int sampahTurun;

    public LogPendakian(Tiket tiket, PetugasBasecamp petugas) {
        this.tiket = tiket;
        this.petugas = petugas;
    }

    /** Konstruktor untuk memuat log dari database. */
    public LogPendakian(Tiket tiket, PetugasBasecamp petugas, LocalDateTime checkIn,
                        LocalDateTime checkOut, int sampahTurun) {
        this(tiket, petugas);
        this.waktuCheckIn = checkIn;
        this.waktuCheckOut = checkOut;
        this.sampahTurun = sampahTurun;
    }

    public Tiket getTiket() {
        return tiket;
    }

    public PetugasBasecamp getPetugas() {
        return petugas;
    }

    public LocalDateTime getWaktuCheckIn() {
        return waktuCheckIn;
    }

    public LocalDateTime getWaktuCheckOut() {
        return waktuCheckOut;
    }

    public int getSampahTurun() {
        return sampahTurun;
    }

    public List<BarangBawaan> getDaftarBarang() {
        return daftarBarang;
    }

    public void catatCheckIn() {
        waktuCheckIn = LocalDateTime.now();
        tiket.tandaiSedangNaik();
    }

    public void tambahBarang(BarangBawaan b) {
        daftarBarang.add(b);
    }

    public void catatCheckOut(int sampahTurun) {
        this.sampahTurun = sampahTurun;
        this.waktuCheckOut = LocalDateTime.now();
        tiket.tandaiSelesai();
        tiket.getReservasi().selesaikan();
    }

    /** Jumlah barang yang berpotensi menjadi sampah plastik saat naik. */
    public int hitungSampahNaik() {
        int total = 0;
        for (BarangBawaan b : daftarBarang) {
            if (b.isSampahPlastik()) {
                total += b.getJumlah();
            }
        }
        return total;
    }

    /** Sesuai jika sampah yang dibawa turun minimal sama dengan potensi sampah saat naik. */
    public boolean sampahSesuai() {
        return sampahTurun >= hitungSampahNaik();
    }

    public boolean isSedangNaik() {
        return waktuCheckIn != null && waktuCheckOut == null;
    }
}
