package com.gunungku.database;

import com.gunungku.exception.DatabaseException;
import com.gunungku.model.Pembayaran;
import com.gunungku.model.Reservasi;
import com.gunungku.model.StatusTiket;
import com.gunungku.model.Tiket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;

/** [Anggota 4 - Novena] Akses tabel pembayaran dan tiket. */
public class PembayaranDAO extends BaseDAO {

    /** Menyimpan pembayaran; jika berhasil sekaligus menyimpan status LUNAS dan tiket baru. */
    public void simpan(Pembayaran p) {
        transaksi("menyimpan pembayaran", c -> {
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO pembayaran (id_pembayaran, id_reservasi, "
                    + "metode, detail, jumlah, waktu_bayar, berhasil) VALUES (?,?,?,?,?,?,?)")) {
                ps.setString(1, p.getIdPembayaran());
                ps.setString(2, p.getReservasi().getIdReservasi());
                ps.setString(3, p.getMetode().getNamaMetode());
                ps.setString(4, p.getMetode().getDetail());
                ps.setDouble(5, p.getJumlah());
                LocalDateTime w = p.getWaktuBayar() != null ? p.getWaktuBayar() : LocalDateTime.now();
                ps.setTimestamp(6, Timestamp.valueOf(w));
                ps.setBoolean(7, p.isBerhasil());
                ps.executeUpdate();
            }
            if (p.isBerhasil()) {
                ReservasiDAO.ubahStatus(c, p.getReservasi());
                Tiket t = p.getReservasi().getTiket();
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO tiket (kode_tiket, id_reservasi, status) VALUES (?,?,?)")) {
                    ps.setString(1, t.getKodeTiket());
                    ps.setString(2, p.getReservasi().getIdReservasi());
                    ps.setString(3, t.getStatusTiket().name());
                    ps.executeUpdate();
                }
            }
        });
    }

    /** Memuat semua tiket lalu memasangkannya ke objek reservasi masing-masing. */
    public void muatTiket(Map<String, Reservasi> petaReservasi) {
        try (PreparedStatement ps = koneksi().prepareStatement("SELECT * FROM tiket");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Reservasi r = petaReservasi.get(rs.getString("id_reservasi"));
                if (r != null) {
                    r.setTiket(new Tiket(rs.getString("kode_tiket"), r, StatusTiket.valueOf(rs.getString("status"))));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data tiket", e);
        }
    }

    public static void ubahStatusTiket(Connection c, Tiket t) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE tiket SET status=? WHERE kode_tiket=?")) {
            ps.setString(1, t.getStatusTiket().name());
            ps.setString(2, t.getKodeTiket());
            ps.executeUpdate();
        }
    }
}
