package com.gunungku.database;

import com.gunungku.exception.DatabaseException;
import com.gunungku.model.BarangBawaan;
import com.gunungku.model.LogPendakian;
import com.gunungku.model.Pengguna;
import com.gunungku.model.PetugasBasecamp;
import com.gunungku.model.Tiket;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** [Anggota 3 - Inaba] Akses tabel log_pendakian dan barang_bawaan. */
public class LogPendakianDAO extends BaseDAO {

    public List<LogPendakian> semua(Map<String, Tiket> petaTiket, Map<String, Pengguna> petaPengguna) {
        Map<String, LogPendakian> peta = new LinkedHashMap<>();
        try {
            try (PreparedStatement ps = koneksi().prepareStatement("SELECT * FROM log_pendakian ORDER BY waktu_checkin DESC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Tiket t = petaTiket.get(rs.getString("kode_tiket"));
                    Pengguna p = petaPengguna.get(rs.getString("id_petugas"));
                    if (t == null || !(p instanceof PetugasBasecamp)) {
                        continue;
                    }
                    Timestamp out = rs.getTimestamp("waktu_checkout");
                    LogPendakian log = new LogPendakian(t, (PetugasBasecamp) p,
                            rs.getTimestamp("waktu_checkin").toLocalDateTime(),
                            out == null ? null : out.toLocalDateTime(), rs.getInt("sampah_turun"));
                    ((PetugasBasecamp) p).catatCheckOut(log);
                    peta.put(t.getKodeTiket(), log);
                }
            }
            try (PreparedStatement ps = koneksi().prepareStatement("SELECT * FROM barang_bawaan ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LogPendakian log = peta.get(rs.getString("kode_tiket"));
                    if (log != null) {
                        log.tambahBarang(new BarangBawaan(rs.getString("nama_barang"), rs.getInt("jumlah"),
                                rs.getBoolean("sampah_plastik")));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat log pendakian", e);
        }
        return new ArrayList<>(peta.values());
    }

    public void simpanCheckIn(LogPendakian log) {
        transaksi("menyimpan check-in", c -> {
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO log_pendakian (kode_tiket, id_petugas, "
                    + "waktu_checkin, sampah_turun) VALUES (?,?,?,0)")) {
                ps.setString(1, log.getTiket().getKodeTiket());
                ps.setString(2, log.getPetugas().getIdPengguna());
                ps.setTimestamp(3, Timestamp.valueOf(log.getWaktuCheckIn()));
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO barang_bawaan "
                    + "(kode_tiket, nama_barang, jumlah, sampah_plastik) VALUES (?,?,?,?)")) {
                for (BarangBawaan b : log.getDaftarBarang()) {
                    ps.setString(1, log.getTiket().getKodeTiket());
                    ps.setString(2, b.getNamaBarang());
                    ps.setInt(3, b.getJumlah());
                    ps.setBoolean(4, b.isSampahPlastik());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            PembayaranDAO.ubahStatusTiket(c, log.getTiket());
        });
    }

    public void simpanCheckOut(LogPendakian log) {
        transaksi("menyimpan check-out", c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE log_pendakian SET waktu_checkout=?, sampah_turun=? WHERE kode_tiket=?")) {
                ps.setTimestamp(1, Timestamp.valueOf(log.getWaktuCheckOut()));
                ps.setInt(2, log.getSampahTurun());
                ps.setString(3, log.getTiket().getKodeTiket());
                ps.executeUpdate();
            }
            PembayaranDAO.ubahStatusTiket(c, log.getTiket());
            ReservasiDAO.ubahStatus(c, log.getTiket().getReservasi());
        });
    }
}
