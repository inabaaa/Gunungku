package com.gunungku.exception;

/** Dilempar ketika login atau registrasi gagal. */
public class AutentikasiException extends GunungKuException {
    public AutentikasiException(String pesan) {
        super(pesan);
    }
}
