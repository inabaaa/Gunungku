package com.gunungku.view.komponen;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Panel kartu putih bersudut membulat (warna mengikuti mode terang/gelap). */
public class PanelKartu extends JPanel {
    private final int sudut;

    public PanelKartu() {
        this(new BorderLayout(), 18);
    }

    public PanelKartu(LayoutManager layout) {
        this(layout, 18);
    }

    public PanelKartu(LayoutManager layout, int padding) {
        super(layout);
        this.sudut = 18;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.tint(java.awt.Color.BLACK, Tema.isGelap() ? 40 : 10));
        g2.fillRoundRect(0, 2, getWidth() - 1, getHeight() - 2, sudut, sudut);
        g2.setColor(Tema.kartu());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 3, sudut, sudut);
        g2.setColor(Tema.garis());
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 3, sudut, sudut);
        g2.dispose();
        super.paintComponent(g);
    }
}
