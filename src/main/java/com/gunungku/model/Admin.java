package com.gunungku.model;

/** [Anggota 1 - Gracella] Akun pengelola gunung, jalur, kuota, dan laporan. */
public class Admin extends Pengguna {
    private String kodeAdmin;

    public Admin(String id, String nama, String email, String password, String kodeAdmin) {
        super(id, nama, email, password);
        this.kodeAdmin = kodeAdmin;
    }

    public String getKodeAdmin() {
        return kodeAdmin;
    }

    public void setKodeAdmin(String kodeAdmin) {
        this.kodeAdmin = kodeAdmin;
    }

    // Method di bawah dipanggil saat admin membuka menu terkait (log aktivitas).
    public void kelolaGunung() {
        System.out.println("[" + kodeAdmin + "] membuka Kelola Gunung & Jalur");
    }

    public void aturKuota() {
        System.out.println("[" + kodeAdmin + "] membuka Pengaturan Kuota Harian");
    }

    public void lihatLaporanOkupansi() {
        System.out.println("[" + kodeAdmin + "] membuka Laporan Okupansi");
    }

    @Override
    public void tampilkanMenu() {
        System.out.println("[Menu Admin] " + String.join(" | ", getDaftarMenu()));
    }

    @Override
    public String[] getDaftarMenu() {
        return new String[]{"Dashboard", "Kelola Gunung", "Kelola Banner Beranda", "Kuota Harian", "Laporan Okupansi"};
    }

    @Override
    public String getPeran() {
        return "ADMIN";
    }
}
