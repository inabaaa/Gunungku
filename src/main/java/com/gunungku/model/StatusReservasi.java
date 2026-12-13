package com.gunungku.model;

/** [Anggota 3 - Inaba] Tahapan status reservasi. */
public enum StatusReservasi {
    MENUNGGU_PEMBAYARAN("Menunggu Pembayaran"),
    LUNAS("Lunas"),
    DIBATALKAN("Dibatalkan"),
    SELESAI("Selesai");

    private final String label;

    StatusReservasi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
