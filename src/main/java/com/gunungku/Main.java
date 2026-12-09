package com.gunungku;

import com.gunungku.database.Koneksi;
import com.gunungku.view.komponen.Tema;
import javax.swing.JOptionPane;

/**
 * VERSI GILIRAN 0: hanya menguji tema FlatLaf dan koneksi database.
 * Akan diganti versi lengkap oleh Gracella pada Giliran 1.
 */
public class Main {
    public static void main(String[] args) {
        java.util.Locale.setDefault(java.util.Locale.forLanguageTag("id-ID"));
        Tema.terapkan(false);
        String galat = Koneksi.tesKoneksi();
        if (galat == null) {
            JOptionPane.showMessageDialog(null, "Koneksi database berhasil! Kerangka project GunungKu siap.",
                    "GunungKu", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null, "Koneksi database GAGAL:\n" + galat,
                    "GunungKu", JOptionPane.ERROR_MESSAGE);
        }
        System.exit(0);
    }
}
