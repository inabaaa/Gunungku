package com.gunungku.view.komponen;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

/** Badge status berbentuk pil berwarna, contoh: [ LUNAS ]. */
public class LabelStatus extends JLabel {
    private Color warna;
    private boolean pekat;

    public LabelStatus(Enum<?> status) {
        this(status == null ? "DRAF" : status.name(), status == null ? "Draf" : status.toString());
    }

    public LabelStatus(String kode, String teks) {
        super(teks);
        setStatus(kode, teks);
        setFont(Tema.font(Font.BOLD, 11.5f));
        setBorder(BorderFactory.createEmptyBorder(4, 11, 4, 11));
        setOpaque(false);
    }

    public final void setStatus(String kode, String teks) {
        warna = Tema.warnaStatus(kode);
        setText(teks);
        setForeground(warna.darker());
        if (Tema.isGelap()) {
            setForeground(warna.brighter());
        }
        repaint();
    }

    /** Badge berwarna penuh dengan teks putih (untuk di atas gambar). */
    public LabelStatus pekat() {
        pekat = true;
        setForeground(Color.WHITE);
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(pekat ? warna : Tema.tint(warna, 45));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    /** Renderer tabel: sel berisi enum status akan tampil sebagai badge. */
    public static class Renderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            JPanel wadah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 7));
            wadah.setBackground(selected ? table.getSelectionBackground() : table.getBackground());
            if (value instanceof Enum) {
                wadah.add(new LabelStatus((Enum<?>) value));
            } else if (value != null) {
                String s = value.toString();
                wadah.add(new LabelStatus(s.toUpperCase().replace(' ', '_'), s));
            }
            return wadah;
        }
    }
}
