package com.gunungku.controller;

import com.gunungku.database.ReservasiDAO;
import com.gunungku.exception.DatabaseException;
import com.gunungku.exception.KuotaPenuhException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.AnggotaRombongan;
import com.gunungku.model.Gunung;
import com.gunungku.model.JalurPendakian;
import com.gunungku.model.KuotaHarian;
import com.gunungku.model.Pendaki;
import com.gunungku.model.Reservasi;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** [Anggota 3 - Inaba] Logika pembuatan, pembatalan, dan riwayat reservasi. */
public class ReservasiController {
    private final SistemGunungKu sistem = SistemGunungKu.getInstance();
    private final ReservasiDAO dao = new ReservasiDAO();

    public KuotaHarian cekKuota(JalurPendakian jalur, LocalDate tanggal) {
        return jalur.getKuota(tanggal);
    }

    public Reservasi buatReservasi(Pendaki ketua, Gunung gunung, JalurPendakian jalur, LocalDate naik,
                                   LocalDate turun, List<AnggotaRombongan> anggota)
            throws ValidasiException, KuotaPenuhException {
        if (gunung == null || jalur == null) {
            throw new ValidasiException("Pilih gunung dan jalur terlebih dahulu.");
        }
        if (!gunung.isBuka()) {
            throw new ValidasiException("Gunung " + gunung.getNama() + " sedang " + gunung.getStatus()
                    + " dan tidak menerima reservasi.");
        }
        if (anggota.size() > Reservasi.MAKS_ANGGOTA) {
            throw new ValidasiException("Anggota rombongan maksimal " + Reservasi.MAKS_ANGGOTA + " orang.");
        }
        Reservasi r = new Reservasi(ketua, jalur, naik, turun, anggota);
        if (r.getJumlahAnggota() != anggota.size()) {
            throw new ValidasiException("Terdapat NIK anggota yang sama (duplikat).");
        }
        r.ajukan(); // validasi + pakai kuota
        try {
            dao.simpan(r);
        } catch (DatabaseException e) {
            // gagal simpan -> kembalikan kuota yang sempat terpakai di memori
            jalur.getKuota(naik).kembalikanKuota(r.getJumlahAnggota());
            throw e;
        }
        sistem.getDaftarReservasi().add(0, r);
        ketua.tambahRiwayat(r);
        return r;
    }

    public void batalkan(Reservasi r) throws ValidasiException {
        r.batalkan();
        dao.simpanPembatalan(r);
    }

    /** Daftar reservasi milik seorang pendaki, terbaru di atas. */
    public List<Reservasi> reservasiPendaki(Pendaki p) {
        List<Reservasi> hasil = new ArrayList<>();
        for (Reservasi r : sistem.getDaftarReservasi()) {
            if (r.getKetua() == p) {
                hasil.add(r);
            }
        }
        return hasil;
    }

    public Gunung gunungDari(Reservasi r) {
        return sistem.cariGunungDariJalur(r.getJalur());
    }
}
