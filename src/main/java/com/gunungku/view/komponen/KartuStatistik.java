package com.gunungku.view.komponen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Kartu angka ringkas untuk dashboard, contoh: "Reservasi Aktif - 12". */
public class KartuStatistik extends PanelKartu {
    private final JLabel lblNilai;
    private final JLabel lblKeterangan;

    public KartuStatistik(String judul, String nilai, String keterangan, Color aksen, String simbol) {
        super(new BorderLayout(14, 0), 16);
        add(new Ikon(simbol, aksen), BorderLayout.WEST);

        JPanel teks = new JPanel(new GridLayout(3, 1, 0, 0));
        teks.setOpaque(false);
        JLabel lblJudul = Tema.redup(judul);
        lblNilai = new JLabel(nilai);
        lblNilai.setFont(Tema.font(Font.BOLD, 22f));
        lblNilai.setForeground(Tema.teks());
        lblKeterangan = Tema.redup(keterangan);
        lblKeterangan.setFont(Tema.font(Font.PLAIN, 11.5f));
        teks.add(lblJudul);
        teks.add(lblNilai);
        teks.add(lblKeterangan);
        add(teks, BorderLayout.CENTER);
    }

    public void setNilai(String nilai) {
        lblNilai.setText(nilai);
    }

    public void setKeterangan(String ket) {
        lblKeterangan.setText(ket);
    }

    /** Lingkaran berwarna berisi huruf/simbol sederhana. */
    private static class Ikon extends JComponent {
        private final String simbol;
        private final Color warna;

        Ikon(String simbol, Color warna) {
            this.simbol = simbol;
            this.warna = warna;
            setPreferredSize(new Dimension(48, 48));
            setBorder(BorderFactory.createEmptyBorder());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int y = (getHeight() - 48) / 2;
            g2.setColor(Tema.tint(warna, 38));
            g2.fillRoundRect(0, y, 48, 48, 16, 16);
            g2.setColor(warna);
            g2.setFont(Tema.font(Font.BOLD, 18f));
            int sw = g2.getFontMetrics().stringWidth(simbol);
            g2.drawString(simbol, (48 - sw) / 2, y + 31);
            g2.dispose();
        }
    }

    /** Label kecil rata tengah untuk keperluan lain. */
    public static JLabel tengah(String teks) {
        JLabel l = new JLabel(teks, SwingConstants.CENTER);
        l.setForeground(Tema.teksRedup());
        return l;
    }
}
