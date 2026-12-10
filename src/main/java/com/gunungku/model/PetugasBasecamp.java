package com.gunungku.model;

import java.util.ArrayList;
import java.util.List;

/** [Anggota 1 - Gracella] Akun petugas basecamp untuk check-in dan check-out. */
public class PetugasBasecamp extends Pengguna {
    private String namaPos;
    private final List<LogPendakian> daftarLog = new ArrayList<>();

    public PetugasBasecamp(String id, String nama, String email, String password, String namaPos) {
        super(id, nama, email, password);
        this.namaPos = namaPos;
    }

    public String getNamaPos() {
        return namaPos;
    }

    public void setNamaPos(String namaPos) {
        this.namaPos = namaPos;
    }

    /** Petugas memvalidasi tiket sebelum pendaki boleh naik. */
    public boolean validasiCheckIn(Tiket t) {
        return t != null && t.validasi();
    }

    /** Petugas mencatat log yang ia tangani (asosiasi 1 petugas : banyak log). */
    public void catatCheckOut(LogPendakian log) {
        if (!daftarLog.contains(log)) {
            daftarLog.add(log);
        }
    }

    public List<LogPendakian> getDaftarLog() {
        return daftarLog;
    }

    @Override
    public void tampilkanMenu() {
        System.out.println("[Menu Petugas " + namaPos + "] " + String.join(" | ", getDaftarMenu()));
    }

    @Override
    public String[] getDaftarMenu() {
        return new String[]{"Check-in", "Check-out", "Riwayat Pendakian"};
    }

    @Override
    public String getPeran() {
        return "PETUGAS";
    }
}
