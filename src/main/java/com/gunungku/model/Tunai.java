package com.gunungku.model;

/** [Anggota 4 - Novena] Pembayaran tunai di loket basecamp. */
public class Tunai implements MetodePembayaran {
    private String kodeLoket;
    private double uangDiterima;
    private String pesanGagal = "";

    public Tunai(String kodeLoket, double uangDiterima) {
        this.kodeLoket = kodeLoket;
        this.uangDiterima = uangDiterima;
    }

    public String getKodeLoket() {
        return kodeLoket;
    }

    public void setKodeLoket(String kodeLoket) {
        this.kodeLoket = kodeLoket;
    }

    public double getUangDiterima() {
        return uangDiterima;
    }

    public void setUangDiterima(double uang) {
        this.uangDiterima = uang;
    }

    public double hitungKembalian(double jumlah) {
        return Math.max(0, uangDiterima - jumlah);
    }

    @Override
    public boolean prosesBayar(double jumlah) {
        if (jumlah < BATAS_MINIMAL) {
            pesanGagal = "Nominal di bawah batas minimal pembayaran.";
            return false;
        }
        if (uangDiterima < jumlah) {
            pesanGagal = "Uang yang diterima kurang dari total tagihan.";
            return false;
        }
        return true;
    }

    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public String getDetail() {
        return "Loket " + kodeLoket;
    }

    @Override
    public String getPesanGagal() {
        return pesanGagal;
    }
}
