package com.gunungku.model;

/**
 * [Anggota 4 - Novena] Kontrak untuk semua metode pembayaran.
 * TransferBank, EWallet, dan Tunai mengimplementasikan interface ini (polymorphism).
 */
public interface MetodePembayaran {
    double BATAS_MINIMAL = 1000; // otomatis public static final

    boolean prosesBayar(double jumlah);

    String getNamaMetode();

    /** Keterangan singkat metode, contoh "BCA - 1234567890". */
    String getDetail();

    /** Alasan jika prosesBayar() gagal. */
    String getPesanGagal();
}
