package com.gunungku.model;

/**
 * KERANGKA SEMENTARA (dibuat di Giliran 0).
 * Isi lengkap ditulis Novena pada Giliran 4 (file ini akan DITIMPA).
 * Method di bawah adalah "kontrak" yang sudah disepakati agar kelas lain bisa dikompilasi.
 */
public class Tiket {

    public String getKodeTiket() {
        return "-";
    }

    public StatusTiket getStatusTiket() {
        return StatusTiket.BELUM_DIGUNAKAN;
    }

    public boolean validasi() {
        return false;
    }
}
