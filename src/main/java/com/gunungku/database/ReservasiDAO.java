package com.gunungku.database;

import com.gunungku.exception.DatabaseException;
import com.gunungku.model.AnggotaRombongan;
import com.gunungku.model.JalurPendakian;
import com.gunungku.model.Pendaki;
import com.gunungku.model.Pengguna;
import com.gunungku.model.Reservasi;
import com.gunungku.model.StatusReservasi;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** [Anggota 3 - Inaba] Akses tabel reservasi dan anggota_rombongan. */
public class ReservasiDAO extends BaseDAO {

    public List<Reservasi> semua(Map<String, Pengguna> petaPengguna, Map<String, JalurPendakian> petaJalur) {
        Map<String, Reservasi> peta = new LinkedHashMap<>();
        try {
            try (PreparedStatement ps = koneksi().prepareStatement("SELECT * FROM reservasi ORDER BY dibuat_pada DESC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pengguna ketua = petaPengguna.get(rs.getString("id_ketua"));
                    JalurPendakian jalur = petaJalur.get(rs.getString("id_jalur"));
                    if (!(ketua instanceof Pendaki) || jalur == null) {
                        continue;
                    }
                    Reservasi r = new Reservasi(rs.getString("id_reservasi"), (Pendaki) ketua, jalur,
                            rs.getDate("tanggal_naik").toLocalDate(), rs.getDate("tanggal_turun").toLocalDate(),
                            StatusReservasi.valueOf(rs.getString("status")), rs.getDouble("total_biaya"));
                    peta.put(r.getIdReservasi(), r);
                }
            }
            try (PreparedStatement ps = koneksi().prepareStatement("SELECT * FROM anggota_rombongan ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reservasi r = peta.get(rs.getString("id_reservasi"));
                    if (r != null) {
                        r.getDaftarAnggota().add(new AnggotaRombongan(rs.getString("nama"), rs.getString("nik"),
                                rs.getInt("usia"), rs.getString("kontak_darurat")));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data reservasi", e);
        }
        return new ArrayList<>(peta.values());
    }

    /** Menyimpan reservasi baru + anggota + kuota terpakai dalam satu transaksi. */
    public void simpan(Reservasi r) {
        transaksi("menyimpan reservasi", c -> {
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO reservasi (id_reservasi, id_ketua, id_jalur, "
                    + "tanggal_naik, tanggal_turun, status, total_biaya) VALUES (?,?,?,?,?,?,?)")) {
                ps.setString(1, r.getIdReservasi());
                ps.setString(2, r.getKetua().getIdPengguna());
                ps.setString(3, r.getJalur().getIdJalur());
                ps.setDate(4, Date.valueOf(r.getTanggalNaik()));
                ps.setDate(5, Date.valueOf(r.getTanggalTurun()));
                ps.setString(6, r.getStatus().name());
                ps.setDouble(7, r.getTotalBiaya());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO anggota_rombongan "
                    + "(id_reservasi, nama, nik, usia, kontak_darurat) VALUES (?,?,?,?,?)")) {
                for (AnggotaRombongan a : r.getDaftarAnggota()) {
                    ps.setString(1, r.getIdReservasi());
                    ps.setString(2, a.getNama());
                    ps.setString(3, a.getNik());
                    ps.setInt(4, a.getUsia());
                    ps.setString(5, a.getKontakDarurat());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            GunungDAO.simpanKuota(c, r.getJalur().getIdJalur(), r.getJalur().getKuota(r.getTanggalNaik()));
        });
    }

    /** Menyimpan status pembatalan sekaligus kuota yang dikembalikan. */
    public void simpanPembatalan(Reservasi r) {
        transaksi("membatalkan reservasi", c -> {
            ubahStatus(c, r);
            GunungDAO.simpanKuota(c, r.getJalur().getIdJalur(), r.getJalur().getKuota(r.getTanggalNaik()));
        });
    }

    public static void ubahStatus(java.sql.Connection c, Reservasi r) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE reservasi SET status=? WHERE id_reservasi=?")) {
            ps.setString(1, r.getStatus().name());
            ps.setString(2, r.getIdReservasi());
            ps.executeUpdate();
        }
    }
}
