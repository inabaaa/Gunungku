package com.gunungku.exception;

/** Dilempar ketika kuota jalur pada tanggal tertentu tidak mencukupi. */
public class KuotaPenuhException extends GunungKuException {
    private final int sisaKuota;

    public KuotaPenuhException(String pesan, int sisaKuota) {
        super(pesan);
        this.sisaKuota = sisaKuota;
    }

    public int getSisaKuota() {
        return sisaKuota;
    }
}
