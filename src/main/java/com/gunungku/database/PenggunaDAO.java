package com.gunungku.database;

import com.gunungku.exception.DatabaseException;
import com.gunungku.model.Admin;
import com.gunungku.model.Pendaki;
import com.gunungku.model.Pengguna;
import com.gunungku.model.PetugasBasecamp;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** [Anggota 1 - Gracella] Akses tabel pengguna. */
public class PenggunaDAO extends BaseDAO {

    public List<Pengguna> semua() {
        List<Pengguna> hasil = new ArrayList<>();
        String sql = "SELECT * FROM pengguna ORDER BY nama";
        try (PreparedStatement ps = koneksi().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(keModel(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data pengguna", e);
        }
        return hasil;
    }

    /** Mengubah satu baris ResultSet menjadi objek subclass yang sesuai peran. */
    private Pengguna keModel(ResultSet rs) throws SQLException {
        String id = rs.getString("id_pengguna");
        String nama = rs.getString("nama");
        String email = rs.getString("email");
        Pengguna p;
        switch (rs.getString("peran")) {
            case "ADMIN":
                p = new Admin(id, nama, email, null, rs.getString("kode_admin"));
                break;
            case "PETUGAS":
                p = new PetugasBasecamp(id, nama, email, null, rs.getString("nama_pos"));
                break;
            default:
                Pendaki pd = new Pendaki(id, nama, email, null, rs.getString("no_ktp"), rs.getString("no_hp"));
                pd.setKontakDarurat(rs.getString("kontak_darurat"));
                p = pd;
        }
        p.setPasswordHash(rs.getString("password"));
        return p;
    }

    public void simpan(Pengguna p) {
        String sql = "INSERT INTO pengguna (id_pengguna, nama, email, password, peran, no_ktp, no_hp, "
                + "kontak_darurat, kode_admin, nama_pos) VALUES (?,?,?,?,?,?,?,?,?,?)";
        eksekusi("menyimpan pengguna", c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, p.getIdPengguna());
                ps.setString(2, p.getNama());
                ps.setString(3, p.getEmail());
                ps.setString(4, p.getPasswordHash());
                ps.setString(5, p.getPeran());
                ps.setString(6, p instanceof Pendaki ? ((Pendaki) p).getNoKtp() : null);
                ps.setString(7, p instanceof Pendaki ? ((Pendaki) p).getNoHp() : null);
                ps.setString(8, p instanceof Pendaki ? ((Pendaki) p).getKontakDarurat() : null);
                ps.setString(9, p instanceof Admin ? ((Admin) p).getKodeAdmin() : null);
                ps.setString(10, p instanceof PetugasBasecamp ? ((PetugasBasecamp) p).getNamaPos() : null);
                ps.executeUpdate();
            }
        });
    }
}
