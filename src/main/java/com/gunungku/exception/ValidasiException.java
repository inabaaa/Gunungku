package com.gunungku.exception;

/** Dilempar ketika data yang dimasukkan pengguna tidak valid. */
public class ValidasiException extends GunungKuException {
    public ValidasiException(String pesan) {
        super(pesan);
    }
}
