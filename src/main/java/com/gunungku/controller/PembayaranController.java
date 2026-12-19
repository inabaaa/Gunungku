package com.gunungku.controller;

import com.gunungku.database.PembayaranDAO;
import com.gunungku.exception.PembayaranException;
import com.gunungku.model.MetodePembayaran;
import com.gunungku.model.Pembayaran;
import com.gunungku.model.Pendaki;
import com.gunungku.model.Reservasi;
import com.gunungku.model.StatusReservasi;
import com.gunungku.model.Tiket;
import java.util.ArrayList;
import java.util.List;

/** [Anggota 4 - Novena] Logika pembayaran dan pencarian tiket. */
public class PembayaranController {
    private final SistemGunungKu sistem = SistemGunungKu.getInstance();
    private final PembayaranDAO dao = new PembayaranDAO();

    public Pembayaran bayar(Reservasi r, MetodePembayaran metode) throws PembayaranException {
        if (r.getStatus() != StatusReservasi.MENUNGGU_PEMBAYARAN) {
            throw new PembayaranException("Reservasi ini tidak sedang menunggu pembayaran.");
        }
        if (r.getTotalBiaya() < MetodePembayaran.BATAS_MINIMAL) {
            throw new PembayaranException("Total tagihan di bawah batas minimal pembayaran.");
        }
        Pembayaran p = new Pembayaran(r, metode);
        boolean berhasil = p.bayar(); // memanggil prosesBayar() milik metode yang dipilih
        dao.simpan(p);                // pembayaran gagal juga dicatat sebagai riwayat
        if (!berhasil) {
            throw new PembayaranException(metode.getPesanGagal());
        }
        p.cetakBukti();
        return p;
    }

    public Tiket cariTiket(String kode) {
        if (kode == null) {
            return null;
        }
        for (Reservasi r : sistem.getDaftarReservasi()) {
            if (r.getTiket() != null && r.getTiket().getKodeTiket().equalsIgnoreCase(kode.trim())) {
                return r.getTiket();
            }
        }
        return null;
    }

    public List<Tiket> tiketPendaki(Pendaki p) {
        List<Tiket> hasil = new ArrayList<>();
        for (Reservasi r : sistem.getDaftarReservasi()) {
            if (r.getKetua() == p && r.getTiket() != null && r.getStatus() != StatusReservasi.DIBATALKAN) {
                hasil.add(r.getTiket());
            }
        }
        return hasil;
    }
}
