package com.gunungku.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Mengelola satu koneksi JDBC ke MySQL (pola Singleton dengan atribut static).
 * Ubah URL/USER/PASSWORD di bawah jika konfigurasi MySQL kalian berbeda.
 */
public final class Koneksi {
    // Bisa ditimpa lewat argumen JVM, contoh: -Ddb.password=rahasia
    private static final String URL = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/gunungku?serverTimezone=Asia/Jakarta");
    private static final String USER = System.getProperty("db.user", "root");
    private static final String PASSWORD = System.getProperty("db.password", "");

    private static Connection koneksi;

    private Koneksi() { }

    public static Connection getKoneksi() throws SQLException {
        if (koneksi == null || koneksi.isClosed()) {
            try {
                // Langkah 1 JDBC: memuat library driver
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                // Driver lain (mis. untuk pengujian) tetap bisa dipakai lewat DriverManager
                System.err.println("Driver MySQL tidak ditemukan di classpath.");
            }
            // Langkah 2 JDBC: membuka koneksi
            koneksi = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return koneksi;
    }

    /** Mengecek koneksi; mengembalikan pesan error, atau null jika berhasil. */
    public static String tesKoneksi() {
        try {
            getKoneksi();
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static void tutup() {
        try {
            if (koneksi != null && !koneksi.isClosed()) {
                koneksi.close();
            }
        } catch (SQLException e) {
            System.err.println("Gagal menutup koneksi: " + e.getMessage());
        }
    }
}
