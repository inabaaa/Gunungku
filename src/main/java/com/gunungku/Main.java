package com.gunungku;

import com.gunungku.controller.SistemGunungKu;
import com.gunungku.database.Koneksi;
import com.gunungku.exception.DatabaseException;
import com.gunungku.view.komponen.Tema;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Titik masuk aplikasi GunungKu.
 * Urutan: pasang tema -> cek koneksi database -> jalankan sistem (muat data + tampilkan login).
 */
public class Main {
    public static void main(String[] args) {
        java.util.Locale.setDefault(java.util.Locale.forLanguageTag("id-ID")); // format tanggal Indonesia
        Tema.terapkan(false);

        String galat = Koneksi.tesKoneksi();
        if (galat != null) {
            tampilkanGalat("Tidak dapat terhubung ke database MySQL.\n\n" + galat
                    + "\n\nPastikan:\n1. MySQL/XAMPP sudah berjalan\n"
                    + "2. Script database/gunungku.sql sudah dijalankan\n"
                    + "3. User & password di Koneksi.java sudah sesuai");
            return;
        }
        try {
            SistemGunungKu.getInstance().jalankan();
        } catch (DatabaseException e) {
            tampilkanGalat("Gagal memuat data: " + e.getMessage());
        }
    }

    private static void tampilkanGalat(String pesan) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(null, pesan, "GunungKu", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        });
    }
}
