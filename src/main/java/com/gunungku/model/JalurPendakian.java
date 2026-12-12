package com.gunungku.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** [Anggota 2 - Shafa] Satu jalur pendakian beserta kuota per tanggal (composition). */
public class JalurPendakian {
    private final String idJalur;
    private String namaJalur;
    private String tingkatKesulitan;
    private int estimasiJam;
    private double hargaTiket;
    private int kuotaDefault;
    private final List<KuotaHarian> daftarKuota = new ArrayList<>();

    public JalurPendakian(String id, String nama, String kesulitan, int estimasiJam, double harga) {
        this.idJalur = id;
        this.namaJalur = nama;
        this.tingkatKesulitan = kesulitan;
        this.estimasiJam = estimasiJam;
        this.hargaTiket = harga;
        this.kuotaDefault = 100;
    }

    public String getIdJalur() {
        return idJalur;
    }

    public String getNamaJalur() {
        return namaJalur;
    }

    public void setNamaJalur(String nama) {
        this.namaJalur = nama;
    }

    public String getTingkatKesulitan() {
        return tingkatKesulitan;
    }

    public void setTingkatKesulitan(String kesulitan) {
        this.tingkatKesulitan = kesulitan;
    }

    public int getEstimasiJam() {
        return estimasiJam;
    }

    public void setEstimasiJam(int jam) {
        this.estimasiJam = jam;
    }

    public double getHargaTiket() {
        return hargaTiket;
    }

    public void setHargaTiket(double harga) {
        this.hargaTiket = harga;
    }

    public int getKuotaDefault() {
        return kuotaDefault;
    }

    public void setKuotaDefault(int kuota) {
        this.kuotaDefault = kuota;
    }

    /**
     * Mengambil kuota untuk tanggal tertentu. Jika belum pernah diatur,
     * kuota dibuat otomatis memakai kuotaDefault.
     */
    public KuotaHarian getKuota(LocalDate tgl) {
        for (KuotaHarian k : daftarKuota) {
            if (k.getTanggal().equals(tgl)) {
                return k;
            }
        }
        KuotaHarian baru = new KuotaHarian(tgl, kuotaDefault);
        daftarKuota.add(baru);
        return baru;
    }

    /** Mengganti/menambahkan kuota untuk tanggal tertentu. */
    public void setKuotaHarian(LocalDate tgl, KuotaHarian k) {
        daftarKuota.removeIf(lama -> lama.getTanggal().equals(tgl));
        daftarKuota.add(k);
    }

    public List<KuotaHarian> getDaftarKuota() {
        return daftarKuota;
    }

    @Override
    public String toString() {
        return namaJalur;
    }
}
