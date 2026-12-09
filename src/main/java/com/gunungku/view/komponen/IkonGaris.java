package com.gunungku.view.komponen;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * Ikon garis sederhana yang dilukis dengan kode (tanpa file gambar),
 * sehingga tampil sama di Windows, macOS, maupun Linux.
 */
public class IkonGaris implements Icon {
    private final String jenis;
    private final int ukuran;
    private final Color warna;

    public IkonGaris(String jenis, int ukuran, Color warna) {
        this.jenis = jenis;
        this.ukuran = ukuran;
        this.warna = warna;
    }

    /** Memilih jenis ikon dari nama menu. */
    public static String jenisUntukMenu(String menu) {
        switch (menu) {
            case "Beranda": return "rumah";
            case "Jelajah Gunung": return "gunung";
            case "Reservasi Saya": return "daftar";
            case "Tiket Saya": return "tiket";
            case "Dashboard": return "grid";
            case "Kelola Gunung": return "gunung";
            case "Kuota Harian": return "kalender";
            case "Laporan Okupansi": return "grafik";
            case "Check-in": return "masuk";
            case "Check-out": return "keluar";
            case "Riwayat Pendakian": return "daftar";
            default: return "grid";
        }
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        float s = ukuran / 20f;
        g2.scale(s, s);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D p = new Path2D.Float();
        switch (jenis) {
            case "rumah":
                p.moveTo(3, 9); p.lineTo(10, 3); p.lineTo(17, 9);
                p.moveTo(5, 8); p.lineTo(5, 17); p.lineTo(15, 17); p.lineTo(15, 8);
                p.moveTo(8.5, 17); p.lineTo(8.5, 12); p.lineTo(11.5, 12); p.lineTo(11.5, 17);
                break;
            case "gunung":
                p.moveTo(1.5, 17); p.lineTo(7.5, 6); p.lineTo(11, 12); p.lineTo(13, 9); p.lineTo(18.5, 17); p.closePath();
                p.moveTo(5.8, 9.2); p.lineTo(7.5, 10.5); p.lineTo(9.2, 9.2);
                break;
            case "daftar":
                g2.drawRoundRect(3, 2, 14, 16, 3, 3);
                p.moveTo(6.5, 7); p.lineTo(13.5, 7);
                p.moveTo(6.5, 10.5); p.lineTo(13.5, 10.5);
                p.moveTo(6.5, 14); p.lineTo(11, 14);
                break;
            case "tiket":
                p.moveTo(2, 5); p.lineTo(18, 5); p.lineTo(18, 8.3);
                p.curveTo(16, 8.3, 16, 11.7, 18, 11.7); p.lineTo(18, 15); p.lineTo(2, 15); p.lineTo(2, 11.7);
                p.curveTo(4, 11.7, 4, 8.3, 2, 8.3); p.closePath();
                p.moveTo(12.5, 6.5); p.lineTo(12.5, 13.5);
                break;
            case "grid":
                g2.drawRoundRect(2, 2, 7, 7, 2, 2); g2.drawRoundRect(11, 2, 7, 7, 2, 2);
                g2.drawRoundRect(2, 11, 7, 7, 2, 2); g2.drawRoundRect(11, 11, 7, 7, 2, 2);
                break;
            case "kalender":
                g2.drawRoundRect(2, 4, 16, 14, 3, 3);
                p.moveTo(2, 8.5); p.lineTo(18, 8.5);
                p.moveTo(6.5, 2); p.lineTo(6.5, 5.5);
                p.moveTo(13.5, 2); p.lineTo(13.5, 5.5);
                break;
            case "grafik":
                p.moveTo(2.5, 17.5); p.lineTo(17.5, 17.5);
                p.moveTo(5, 15); p.lineTo(5, 10);
                p.moveTo(9, 15); p.lineTo(9, 5);
                p.moveTo(13, 15); p.lineTo(13, 8);
                p.moveTo(16.5, 15); p.lineTo(16.5, 12);
                break;
            case "masuk":
                p.moveTo(11, 3); p.lineTo(16, 3); p.lineTo(16, 17); p.lineTo(11, 17);
                p.moveTo(3, 10); p.lineTo(12, 10);
                p.moveTo(9, 7); p.lineTo(12, 10); p.lineTo(9, 13);
                break;
            case "keluar":
                p.moveTo(9, 3); p.lineTo(4, 3); p.lineTo(4, 17); p.lineTo(9, 17);
                p.moveTo(8, 10); p.lineTo(17, 10);
                p.moveTo(14, 7); p.lineTo(17, 10); p.lineTo(14, 13);
                break;
            case "bulan":
                p.moveTo(14, 13.5);
                p.curveTo(8, 15, 4, 9, 8, 3.5);
                p.curveTo(3, 4.5, 2, 12, 6.5, 15.5);
                p.curveTo(9, 17.5, 13, 16.5, 14, 13.5);
                break;
            default:
                g2.drawOval(3, 3, 14, 14);
        }
        g2.draw(p);
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return ukuran;
    }

    @Override
    public int getIconHeight() {
        return ukuran;
    }
}
