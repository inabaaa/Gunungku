package com.gunungku.model;

import java.util.ArrayList;
import java.util.List;

/** [Anggota 2 - Shafa] Data gunung yang memiliki banyak jalur (composition). */
public class Gunung {
    private final String idGunung;
    private String nama;
    private String lokasi;
    private int ketinggianMdpl;
    private StatusGunung status;
    private String fotoPath;
    private final List<JalurPendakian> daftarJalur = new ArrayList<>();

    public Gunung(String id, String nama, String lokasi, int ketinggianMdpl) {
        this.idGunung = id;
        this.nama = nama;
        this.lokasi = lokasi;
        this.ketinggianMdpl = ketinggianMdpl;
        this.status = StatusGunung.BUKA;
    }

    public String getIdGunung() {
        return idGunung;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getLokasi() {
        return lokasi;
    }

    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }

    public int getKetinggianMdpl() {
        return ketinggianMdpl;
    }

    public void setKetinggianMdpl(int m) {
        this.ketinggianMdpl = m;
    }
    
    public String getFotoPath() {
        return fotoPath;
    }
    
    public void setFotoPath(String fotoPath) {
        this.fotoPath = fotoPath;
    }

    public void tambahJalur(JalurPendakian j) {
        daftarJalur.add(j);
    }

    public boolean hapusJalur(String idJalur) {
        return daftarJalur.removeIf(j -> j.getIdJalur().equals(idJalur));
    }

    public JalurPendakian cariJalur(String idJalur) {
        for (JalurPendakian j : daftarJalur) {
            if (j.getIdJalur().equals(idJalur)) {
                return j;
            }
        }
        return null;
    }

    public List<JalurPendakian> getDaftarJalur() {
        return daftarJalur;
    }

    public void tutupGunung() {
        status = StatusGunung.DITUTUP;
    }

    public void tutupSementara() {
        status = StatusGunung.TUTUP_SEMENTARA;
    }

    public void bukaGunung() {
        status = StatusGunung.BUKA;
    }

    public boolean isBuka() {
        return status == StatusGunung.BUKA;
    }

    public StatusGunung getStatus() {
        return status;
    }

    /** Dipakai saat memuat data dari database. */
    public void setStatus(StatusGunung status) {
        this.status = status;
    }

    /** Harga tiket termurah dari semua jalur (untuk ditampilkan di kartu gunung). */
    public double getHargaTermurah() {
        double min = Double.MAX_VALUE;
        for (JalurPendakian j : daftarJalur) {
            min = Math.min(min, j.getHargaTiket());
        }
        return daftarJalur.isEmpty() ? 0 : min;
    }

    @Override
    public String toString() {
        return nama;
    }
}
