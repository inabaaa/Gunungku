package com.gunungku.view.komponen;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;

/**
 * Pusat pengaturan tampilan: warna, font, dan gaya tombol.
 * Semua anggota memakai kelas ini agar tampilan aplikasi seragam.
 */
public final class Tema {
    // Palet warna GunungKu
    public static final Color HIJAU = new Color(0x1F6F5C);
    public static final Color HIJAU_TUA = new Color(0x12352E);
    public static final Color HIJAU_MUDA = new Color(0x3FA084);
    public static final Color JINGGA = new Color(0xF28C38);
    public static final Color KUNING = new Color(0xE9B949);
    public static final Color MERAH = new Color(0xD64545);
    public static final Color BIRU = new Color(0x3B7DD8);
    public static final Color ABU = new Color(0x8A9A95);

    private static boolean gelap = false;

    private Tema() { }

    /** Dipanggil sekali di Main sebelum jendela pertama dibuat. */
    public static void terapkan(boolean modeGelap) {
        gelap = modeGelap;
        Map<String, String> ekstra = new HashMap<>();
        ekstra.put("@accentColor", "#1F6F5C");
        ekstra.put("Panel.background", gelap ? "#1B2220" : "#F2F5F3");
        FlatLaf.setGlobalExtraDefaults(ekstra);

        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("TabbedPane.showTabSeparators", true);
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("TitlePane.unifiedBackground", true);
        UIManager.put("OptionPane.yesButtonText", "Ya");
        UIManager.put("OptionPane.noButtonText", "Tidak");
        UIManager.put("OptionPane.cancelButtonText", "Batal");
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("FileChooser.saveButtonText", "Simpan");
        UIManager.put("FileChooser.cancelButtonText", "Batal");

        if (gelap) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }
        Font f = UIManager.getFont("defaultFont");
        if (f != null && f.getSize() < 13) {
            UIManager.put("defaultFont", f.deriveFont(13f));
        }
    }

    /** Berpindah antara mode terang dan gelap lalu memperbarui semua jendela. */
    public static void gantiMode() {
        terapkan(!gelap);
        FlatLaf.updateUI();
    }

    public static boolean isGelap() {
        return gelap;
    }

    // ---------- warna dinamis (mengikuti mode terang/gelap) ----------
    public static Color latar() {
        return gelap ? new Color(0x1B2220) : new Color(0xF2F5F3);
    }

    public static Color kartu() {
        return gelap ? new Color(0x26302D) : Color.WHITE;
    }

    public static Color garis() {
        return gelap ? new Color(0x34403C) : new Color(0xE1E8E5);
    }

    public static Color teks() {
        return gelap ? new Color(0xE8EEEC) : new Color(0x1C2B27);
    }

    public static Color teksRedup() {
        return gelap ? new Color(0x9DB0AA) : new Color(0x6B7C77);
    }

    public static Color tint(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    // ---------- font ----------
    public static Font font(int gaya, float ukuran) {
        Font dasar = UIManager.getFont("defaultFont");
        if (dasar == null) {
            dasar = new Font("SansSerif", Font.PLAIN, 13);
        }
        return dasar.deriveFont(gaya, ukuran);
    }

    // ---------- pembuat komponen siap pakai ----------
    public static JLabel judul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.BOLD, 22f));
        l.setForeground(teks());
        return l;
    }

    public static JLabel subjudul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.BOLD, 15f));
        l.setForeground(teks());
        return l;
    }

    public static JLabel redup(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.PLAIN, 12.5f));
        l.setForeground(teksRedup());
        return l;
    }

    public static JButton tombolUtama(String teks) {
        return tombolWarna(teks, HIJAU);
    }

    public static JButton tombolAksen(String teks) {
        return tombolWarna(teks, JINGGA);
    }

    public static JButton tombolBahaya(String teks) {
        return tombolWarna(teks, MERAH);
    }

    private static JButton tombolWarna(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(font(Font.BOLD, 13f));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setMargin(new java.awt.Insets(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton tombolBiasa(String teks) {
        JButton b = new JButton(teks);
        b.setFont(font(Font.PLAIN, 13f));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new java.awt.Insets(8, 16, 8, 16));
        return b;
    }

    /** Warna untuk badge status (dipakai LabelStatus). */
    public static Color warnaStatus(String namaStatus) {
        switch (namaStatus) {
            case "BUKA":
            case "LUNAS":
            case "SELESAI":
            case "BERHASIL":
            case "SESUAI":
                return HIJAU_MUDA;
            case "MENUNGGU_PEMBAYARAN":
            case "TUTUP_SEMENTARA":
            case "BELUM_DIGUNAKAN":
                return JINGGA;
            case "SEDANG_NAIK":
                return BIRU;
            case "DITUTUP":
            case "DIBATALKAN":
            case "GAGAL":
            case "TIDAK_SESUAI":
                return MERAH;
            default:
                return ABU;
        }
    }
}
