package com.gunungku.exception;

/** Dilempar ketika proses pembayaran gagal. */
public class PembayaranException extends GunungKuException {
    public PembayaranException(String pesan) {
        super(pesan);
    }
}
