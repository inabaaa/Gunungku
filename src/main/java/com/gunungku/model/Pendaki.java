package com.gunungku.model;

import java.util.ArrayList;
import java.util.List;

/** [Anggota 1 - Gracella] Akun pendaki yang dapat melakukan reservasi. */
public class Pendaki extends Pengguna {
    private String noKtp;
    private String noHp;
    private String kontakDarurat;
    private final List<Reservasi> riwayatReservasi = new ArrayList<>();

    public Pendaki(String id, String nama, String email, String password, String noKtp, String noHp) {
        super(id, nama, email, password);
        this.noKtp = noKtp;
        this.noHp = noHp;
    }

    public String getNoKtp() {
        return noKtp;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getKontakDarurat() {
        return kontakDarurat;
    }

    public void setKontakDarurat(String kontakDarurat) {
        this.kontakDarurat = kontakDarurat;
    }

    public void tambahRiwayat(Reservasi r) {
        if (!riwayatReservasi.contains(r)) {
            riwayatReservasi.add(r);
        }
    }

    public List<Reservasi> getRiwayatReservasi() {
        return riwayatReservasi;
    }

    public void lihatRiwayat() {
        System.out.println("Riwayat reservasi " + getNama() + ":");
        for (Reservasi r : riwayatReservasi) {
            System.out.println(" - " + r);
        }
    }

    @Override
    public void tampilkanMenu() {
        System.out.println("[Menu Pendaki] " + String.join(" | ", getDaftarMenu()));
    }

    @Override
    public String[] getDaftarMenu() {
        return new String[]{"Beranda", "Jelajah Gunung", "Reservasi Saya", "Tiket Saya"};
    }

    @Override
    public String getPeran() {
        return "PENDAKI";
    }
}
