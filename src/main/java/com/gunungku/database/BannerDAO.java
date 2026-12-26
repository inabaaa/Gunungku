
package com.gunungku.database;

import com.gunungku.model.BannerBeranda;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * [Fitur Banner] Akses data pengaturan banner beranda.
 */
public class BannerDAO extends BaseDAO {

    private static final int ID_BANNER = 1;

    /**
     * Mengambil pengaturan banner dari database.
     */
    public BannerBeranda ambilBanner() {
        String sql = "SELECT * FROM banner_beranda WHERE id = ?";

        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setInt(1, ID_BANNER);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new BannerBeranda(
                            rs.getInt("id"),
                            rs.getString("judul"),
                            rs.getString("deskripsi"),
                            rs.getString("foto_path")
                    );
                }
            }
        } catch (SQLException e) {
            throw new com.gunungku.exception.DatabaseException(
                    "Gagal mengambil pengaturan banner", e);
        }

        return null;
    }

    /**
     * Menyimpan pengaturan banner baru atau memperbarui banner lama.
     */
    public void simpanBanner(BannerBeranda banner) {
        eksekusi("menyimpan pengaturan banner", c -> {
            String sql = "INSERT INTO banner_beranda "
                    + "(id, judul, deskripsi, foto_path) "
                    + "VALUES (?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE "
                    + "judul = VALUES(judul), "
                    + "deskripsi = VALUES(deskripsi), "
                    + "foto_path = VALUES(foto_path)";

            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, ID_BANNER);
                ps.setString(2, banner.getJudul());
                ps.setString(3, banner.getDeskripsi());
                ps.setString(4, banner.getFotoPath());
                ps.executeUpdate();
            }
        });
    }
}
