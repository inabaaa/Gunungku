package com.gunungku.database;

import com.gunungku.exception.DatabaseException;
import com.gunungku.model.Gunung;
import com.gunungku.model.JalurPendakian;
import com.gunungku.model.KuotaHarian;
import com.gunungku.model.StatusGunung;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** [Anggota 2 - Shafa] Akses tabel gunung, jalur_pendakian, dan kuota_harian. */
public class GunungDAO extends BaseDAO {

    /** Memuat semua gunung lengkap dengan jalur dan kuota hariannya. */
    public List<Gunung> semua() {
        Map<String, Gunung> petaGunung = new LinkedHashMap<>();
        Map<String, JalurPendakian> petaJalur = new LinkedHashMap<>();
        try {
            try (PreparedStatement ps = koneksi().prepareStatement("SELECT * FROM gunung ORDER BY nama");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Gunung g = new Gunung(rs.getString("id_gunung"), rs.getString("nama"),
                            rs.getString("lokasi"), rs.getInt("ketinggian_mdpl"));
                    g.setStatus(StatusGunung.valueOf(rs.getString("status")));
                    g.setFotoPath(rs.getString("foto_path"));
                    petaGunung.put(g.getIdGunung(), g);
                }
            }
            try (PreparedStatement ps = koneksi().prepareStatement("SELECT * FROM jalur_pendakian ORDER BY nama_jalur");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JalurPendakian j = new JalurPendakian(rs.getString("id_jalur"), rs.getString("nama_jalur"),
                            rs.getString("tingkat_kesulitan"), rs.getInt("estimasi_jam"), rs.getDouble("harga_tiket"));
                    j.setKuotaDefault(rs.getInt("kuota_default"));
                    Gunung g = petaGunung.get(rs.getString("id_gunung"));
                    if (g != null) {
                        g.tambahJalur(j);
                        petaJalur.put(j.getIdJalur(), j);
                    }
                }
            }
            try (PreparedStatement ps = koneksi().prepareStatement("SELECT * FROM kuota_harian");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JalurPendakian j = petaJalur.get(rs.getString("id_jalur"));
                    if (j != null) {
                        KuotaHarian k = new KuotaHarian(rs.getDate("tanggal").toLocalDate(), rs.getInt("kuota_maks"));
                        k.setTerpakai(rs.getInt("terpakai"));
                        j.setKuotaHarian(k.getTanggal(), k);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data gunung", e);
        }
        return new ArrayList<>(petaGunung.values());
    }

    public void simpanGunung(Gunung g) {
        eksekusi("menyimpan gunung", c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO gunung "
                    + "(id_gunung, nama, lokasi, ketinggian_mdpl, status, foto_path) "
                    + "VALUES (?,?,?,?,?,?)")) {
                ps.setString(1, g.getIdGunung());
                ps.setString(2, g.getNama());
                ps.setString(3, g.getLokasi());
                ps.setInt(4, g.getKetinggianMdpl());
                ps.setString(5, g.getStatus().name());
                ps.setString(6, g.getFotoPath());
                ps.executeUpdate();
            }
        });
    }

    /** Memperbarui data gunung termasuk statusnya. */
    public void ubahGunung(Gunung g) {
        eksekusi("mengubah gunung", c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE gunung SET nama=?, lokasi=?, ketinggian_mdpl=?, " 
                    + "status=?, foto_path=? WHERE id_gunung=?")) {
                ps.setString(1, g.getNama());
                ps.setString(2, g.getLokasi());
                ps.setInt(3, g.getKetinggianMdpl());
                ps.setString(4, g.getStatus().name());
                ps.setString(5, g.getFotoPath());
                ps.setString(6, g.getIdGunung());
                ps.executeUpdate();
            }
        });
    }

    public void hapusGunung(String idGunung) {
        eksekusi("menghapus gunung", c -> {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM gunung WHERE id_gunung=?")) {
                ps.setString(1, idGunung);
                ps.executeUpdate();
            }
        });
    }

    public void simpanJalur(String idGunung, JalurPendakian j) {
        eksekusi("menyimpan jalur", c -> {
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO jalur_pendakian (id_jalur, id_gunung, "
                    + "nama_jalur, tingkat_kesulitan, estimasi_jam, harga_tiket, kuota_default) VALUES (?,?,?,?,?,?,?)")) {
                ps.setString(1, j.getIdJalur());
                ps.setString(2, idGunung);
                ps.setString(3, j.getNamaJalur());
                ps.setString(4, j.getTingkatKesulitan());
                ps.setInt(5, j.getEstimasiJam());
                ps.setDouble(6, j.getHargaTiket());
                ps.setInt(7, j.getKuotaDefault());
                ps.executeUpdate();
            }
        });
    }

    public void ubahJalur(JalurPendakian j) {
        eksekusi("mengubah jalur", c -> {
            try (PreparedStatement ps = c.prepareStatement("UPDATE jalur_pendakian SET nama_jalur=?, "
                    + "tingkat_kesulitan=?, estimasi_jam=?, harga_tiket=?, kuota_default=? WHERE id_jalur=?")) {
                ps.setString(1, j.getNamaJalur());
                ps.setString(2, j.getTingkatKesulitan());
                ps.setInt(3, j.getEstimasiJam());
                ps.setDouble(4, j.getHargaTiket());
                ps.setInt(5, j.getKuotaDefault());
                ps.setString(6, j.getIdJalur());
                ps.executeUpdate();
            }
        });
    }

    public void hapusJalur(String idJalur) {
        eksekusi("menghapus jalur", c -> {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM jalur_pendakian WHERE id_jalur=?")) {
                ps.setString(1, idJalur);
                ps.executeUpdate();
            }
        });
    }

    public void simpanKuota(String idJalur, KuotaHarian k) {
        eksekusi("menyimpan kuota", c -> simpanKuota(c, idJalur, k));
    }

    /**
     * Versi yang menerima Connection agar bisa dipakai di dalam transaksi DAO lain
     * (misalnya ReservasiDAO saat reservasi diajukan/dibatalkan).
     */
    public static void simpanKuota(Connection c, String idJalur, KuotaHarian k) throws SQLException {
        String sql = "INSERT INTO kuota_harian (id_jalur, tanggal, kuota_maks, terpakai) VALUES (?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE kuota_maks=VALUES(kuota_maks), terpakai=VALUES(terpakai)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idJalur);
            ps.setDate(2, Date.valueOf(k.getTanggal()));
            ps.setInt(3, k.getKuotaMaks());
            ps.setInt(4, k.getTerpakai());
            ps.executeUpdate();
        }
    }
}
