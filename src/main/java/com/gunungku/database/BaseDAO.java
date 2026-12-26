package com.gunungku.database;

import com.gunungku.exception.DatabaseException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Kelas abstrak induk semua DAO (Data Access Object).
 * Menyediakan koneksi dan helper transaksi agar tidak ditulis berulang.
 */
public abstract class BaseDAO {

    /** Interface fungsional untuk blok kode yang dijalankan di dalam transaksi. */
    protected interface Aksi {
        void jalankan(Connection c) throws SQLException;
    }

    protected Connection koneksi() {
        try {
            return Koneksi.getKoneksi();
        } catch (SQLException e) {
            throw new DatabaseException("Tidak dapat terhubung ke database", e);
        }
    }

    /** Menjalankan beberapa query sebagai satu transaksi: commit jika semua berhasil, rollback jika gagal. */
    
    protected void transaksi(String namaProses, Aksi aksi) {
        Connection c = koneksi();
        try {
            c.setAutoCommit(false);
            aksi.jalankan(c);
            c.commit();
        } catch (SQLException e) {
            try {
                c.rollback();
            } catch (SQLException ex) {
                System.err.println("Rollback gagal: " + ex.getMessage());
            }
            throw new DatabaseException("Gagal " + namaProses, e);
        } finally {
            try {
                c.setAutoCommit(true);
            } catch (SQLException ex) {
                System.err.println(ex.getMessage());
            }
        }
    }

    /** Menjalankan satu query tanpa transaksi. */
    protected void eksekusi(String namaProses, Aksi aksi) {
        try {
            aksi.jalankan(koneksi());
        } catch (SQLException e) {
            throw new DatabaseException("Gagal " + namaProses, e);
        }
    }
}
