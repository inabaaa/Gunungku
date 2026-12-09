package com.gunungku.exception;

/**
 * Exception induk (checked) untuk semua kesalahan proses bisnis GunungKu.
 * Semua exception khusus aplikasi mewarisi kelas ini (inheritance).
 */
public class GunungKuException extends Exception {
    public GunungKuException(String pesan) {
        super(pesan);
    }
}
