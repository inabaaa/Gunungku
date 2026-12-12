package com.gunungku.model;

import java.time.LocalDate;

/** [Anggota 2 - Shafa] Kuota satu jalur pada satu tanggal. */
public class KuotaHarian {
    private final LocalDate tanggal;
    private int kuotaMaks;
    private int terpakai;

    public KuotaHarian(LocalDate tanggal, int kuotaMaks) {
        this.tanggal = tanggal;
        this.kuotaMaks = kuotaMaks;
        this.terpakai = 0;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public int getKuotaMaks() {
        return kuotaMaks;
    }

    /** Kuota maksimum tidak boleh lebih kecil dari jumlah yang sudah terpakai. */
    public void setKuotaMaks(int k) {
        if (k < 0) {
            throw new IllegalArgumentException("Kuota maksimum tidak boleh negatif");
        }
        if (k < terpakai) {
            throw new IllegalArgumentException("Kuota maksimum (" + k
                    + ") tidak boleh lebih kecil dari kuota terpakai (" + terpakai + ")");
        }
        this.kuotaMaks = k;
    }

    public int getTerpakai() {
        return terpakai;
    }

    public void setTerpakai(int i) {
        this.terpakai = Math.max(0, i);
    }

    public boolean isTersedia(int jumlah) {
        return jumlah > 0 && terpakai + jumlah <= kuotaMaks;
    }

    /** Mengurangi kuota; mengembalikan false jika kuota tidak cukup. */
    public boolean kurangiKuota(int jumlah) {
        if (!isTersedia(jumlah)) {
            return false;
        }
        terpakai += jumlah;
        return true;
    }

    public void kembalikanKuota(int jumlah) {
        terpakai = Math.max(0, terpakai - jumlah);
    }

    public int hitungSisa() {
        return Math.max(0, kuotaMaks - terpakai);
    }

    public double hitungPersenOkupansi() {
        return kuotaMaks == 0 ? 0 : (terpakai * 100.0) / kuotaMaks;
    }
}
