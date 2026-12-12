package com.gunungku.view;

import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;

/**
 * Kelas induk semua halaman di dalam MainFrame.
 * Menyediakan padding dan baris judul yang seragam.
 */
public class Halaman extends JPanel implements Scrollable {
    protected final MainFrame frame;

    public Halaman(MainFrame frame) {
        super(new BorderLayout(0, 18));
        this.frame = frame;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 24, 26));
    }

    /** Membuat baris judul + deskripsi + tombol aksi di sisi kanan. */
    protected void setKepala(String judul, String deskripsi, JComponent... aksi) {
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        JPanel teks = new JPanel(new GridLayout(2, 1, 0, 2));
        teks.setOpaque(false);
        teks.add(Tema.judul(judul));
        teks.add(Tema.redup(deskripsi));
        kepala.add(teks, BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        kanan.setOpaque(false);
        for (JComponent a : aksi) {
            kanan.add(a);
        }
        kepala.add(kanan, BorderLayout.EAST);
        add(kepala, BorderLayout.NORTH);
    }

    // ----- Scrollable: lebar halaman selalu mengikuti lebar jendela -----
    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle r, int orientasi, int arah) {
        return 18;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle r, int orientasi, int arah) {
        return 200;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
    }
}
