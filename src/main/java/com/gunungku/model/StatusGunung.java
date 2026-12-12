package com.gunungku.model;

/** [Anggota 2 - Shafa] Status operasional gunung. */
public enum StatusGunung {
    BUKA("Buka"),
    TUTUP_SEMENTARA("Tutup Sementara"),
    DITUTUP("Ditutup");

    private final String label;

    StatusGunung(String label) {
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
