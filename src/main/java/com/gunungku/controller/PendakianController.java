package com.gunungku.controller;

import com.gunungku.database.LogPendakianDAO;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.BarangBawaan;
import com.gunungku.model.LogPendakian;
import com.gunungku.model.PetugasBasecamp;
import com.gunungku.model.Tiket;
import java.util.ArrayList;
import java.util.List;

/** [Anggota 3 - Inaba] Logika check-in, check-out, dan pemeriksaan sampah. */
public class PendakianController {
    private final SistemGunungKu sistem = SistemGunungKu.getInstance();
    private final LogPendakianDAO dao = new LogPendakianDAO();
    private final PembayaranController pembayaranController = new PembayaranController();

    /** Mencari tiket berdasarkan kode; melempar exception jika tidak ditemukan. */
    public Tiket cariTiket(String kode) throws ValidasiException {
        if (kode == null || kode.isBlank()) {
            throw new ValidasiException("Masukkan kode tiket.");
        }
        Tiket t = pembayaranController.cariTiket(kode);
        if (t == null) {
            throw new ValidasiException("Tiket dengan kode " + kode.trim().toUpperCase() + " tidak ditemukan.");
        }
        return t;
    }

    public LogPendakian checkIn(Tiket tiket, PetugasBasecamp petugas, List<BarangBawaan> barang)
            throws ValidasiException {
        if (!petugas.validasiCheckIn(tiket)) {
            throw new ValidasiException("Tiket tidak valid: " + tiket.getAlasanTidakValid());
        }
        LogPendakian log = new LogPendakian(tiket, petugas);
        for (BarangBawaan b : barang) {
            if (b.getJumlah() <= 0) {
                throw new ValidasiException("Jumlah barang " + b.getNamaBarang() + " harus lebih dari 0.");
            }
            log.tambahBarang(b);
        }
        log.catatCheckIn();
        dao.simpanCheckIn(log);
        sistem.getDaftarLog().add(0, log);
        return log;
    }

    public void checkOut(LogPendakian log, PetugasBasecamp petugas, int sampahTurun) throws ValidasiException {
        if (!log.isSedangNaik()) {
            throw new ValidasiException("Rombongan ini sudah check-out.");
        }
        if (sampahTurun < 0) {
            throw new ValidasiException("Jumlah sampah tidak boleh negatif.");
        }
        log.catatCheckOut(sampahTurun);
        petugas.catatCheckOut(log);
        dao.simpanCheckOut(log);
    }

    public List<LogPendakian> logSedangNaik() {
        List<LogPendakian> hasil = new ArrayList<>();
        for (LogPendakian l : sistem.getDaftarLog()) {
            if (l.isSedangNaik()) {
                hasil.add(l);
            }
        }
        return hasil;
    }

    public List<LogPendakian> semuaLog() {
        return sistem.getDaftarLog();
    }
}
