package com.gunungku.model;

/** [Anggota 4 - Novena] Status penggunaan tiket. */
public enum StatusTiket {
    BELUM_DIGUNAKAN("Belum Digunakan"),
    SEDANG_NAIK("Sedang Naik"),
    SELESAI("Selesai");

    private final String label;

    StatusTiket(String label) {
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
