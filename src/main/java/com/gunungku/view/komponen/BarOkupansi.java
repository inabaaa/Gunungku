package com.gunungku.view.komponen;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

/** [Anggota 2 - Shafa] Bar persentase okupansi: hijau < 60%, kuning < 85%, merah >= 85%. */
public class BarOkupansi extends JComponent {
    private double persen;
    private boolean tampilTeks = true;
    private Color latarSel;

    public BarOkupansi(double persen) {
        this.persen = persen;
        setPreferredSize(new Dimension(160, 22));
    }

    public void setPersen(double persen) {
        this.persen = persen;
        repaint();
    }

    public void setTampilTeks(boolean tampil) {
        this.tampilTeks = tampil;
    }

    public static Color warnaUntuk(double persen) {
        if (persen >= 85) {
            return Tema.MERAH;
        }
        if (persen >= 60) {
            return Tema.KUNING;
        }
        return Tema.HIJAU_MUDA;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (latarSel != null) {
            g2.setColor(latarSel);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        int teksW = tampilTeks ? 52 : 0;
        int barW = getWidth() - teksW - 4;
        int tinggi = 8;
        int y = (getHeight() - tinggi) / 2;
        g2.setColor(Tema.garis());
        g2.fillRoundRect(0, y, barW, tinggi, tinggi, tinggi);
        int isi = (int) Math.round(barW * Math.min(100, persen) / 100.0);
        if (isi > 0) {
            g2.setColor(warnaUntuk(persen));
            g2.fillRoundRect(0, y, Math.max(isi, tinggi), tinggi, tinggi, tinggi);
        }
        if (tampilTeks) {
            g2.setFont(Tema.font(Font.BOLD, 12f));
            g2.setColor(Tema.teks());
            String s = String.format("%.0f%%", persen);
            g2.drawString(s, barW + 10, getHeight() / 2 + 5);
        }
        g2.dispose();
    }

    /** Renderer tabel untuk kolom bertipe Double (persen okupansi). */
    public static class Renderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
            BarOkupansi bar = new BarOkupansi(v instanceof Number ? ((Number) v).doubleValue() : 0);
            bar.latarSel = sel ? t.getSelectionBackground() : t.getBackground();
            bar.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return new javax.swing.JPanel(new java.awt.BorderLayout()) {
                {
                    setBackground(bar.latarSel);
                    setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12));
                    add(bar);
                }
            };
        }
    }
}
