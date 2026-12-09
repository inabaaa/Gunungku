package com.gunungku.view.komponen;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/** Lingkaran berisi inisial nama pengguna. */
public class Avatar extends JComponent {
    private final String inisial;
    private final Color warna;

    public Avatar(String inisial, Color warna, int ukuran) {
        this.inisial = inisial;
        this.warna = warna;
        setPreferredSize(new Dimension(ukuran, ukuran));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int d = Math.min(getWidth(), getHeight());
        g2.setColor(warna);
        g2.fillOval(0, 0, d, d);
        g2.setColor(Color.WHITE);
        g2.setFont(Tema.font(Font.BOLD, d * 0.38f));
        int sw = g2.getFontMetrics().stringWidth(inisial);
        int asc = g2.getFontMetrics().getAscent();
        g2.drawString(inisial, (d - sw) / 2, (d + asc) / 2 - 2);
        g2.dispose();
    }
}
