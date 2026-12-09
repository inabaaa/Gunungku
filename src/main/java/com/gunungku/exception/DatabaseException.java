package com.gunungku.exception;

/**
 * Exception unchecked (RuntimeException) untuk membungkus SQLException
 * dari lapisan database, agar controller tidak wajib menulis throws di mana-mana.
 */
public class DatabaseException extends RuntimeException {
    public DatabaseException(String pesan, Throwable penyebab) {
        super(pesan + (penyebab != null ? " (" + penyebab.getMessage() + ")" : ""), penyebab);
    }
}
