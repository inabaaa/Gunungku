package com.gunungku.model;

/** [Anggota 3 - Inaba] Barang yang dibawa pendaki saat naik. */
public class BarangBawaan {
    private String namaBarang;
    private int jumlah;
    private boolean sampahPlastik;

    public BarangBawaan(String nama, int jumlah, boolean sampahPlastik) {
        this.namaBarang = nama;
        this.jumlah = jumlah;
        this.sampahPlastik = sampahPlastik;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String nama) {
        this.namaBarang = nama;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public boolean isSampahPlastik() {
        return sampahPlastik;
    }

    public void setSampahPlastik(boolean nilai) {
        this.sampahPlastik = nilai;
    }
}
