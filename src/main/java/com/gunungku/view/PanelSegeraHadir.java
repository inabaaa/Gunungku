package com.gunungku.view;

import com.gunungku.view.komponen.LukisanGunung;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Halaman sementara untuk menu yang fiturnya belum digabungkan anggota lain. */
public class PanelSegeraHadir extends Halaman {
    public PanelSegeraHadir(MainFrame frame, String menu) {
        super(frame);
        setKepala(menu, "Fitur ini sedang dikerjakan oleh anggota kelompok.");
        PanelKartu kartu = new PanelKartu(new BorderLayout(0, 16), 24);
        LukisanGunung gambar = new LukisanGunung(menu);
        gambar.setPreferredSize(new Dimension(400, 220));
        kartu.add(gambar, BorderLayout.CENTER);
        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        JLabel a = Tema.subjudul("Segera hadir");
        a.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel b = Tema.redup("Halaman \"" + menu + "\" akan muncul setelah fiturnya di-merge ke branch main.");
        b.setHorizontalAlignment(SwingConstants.CENTER);
        teks.add(a);
        teks.add(b);
        kartu.add(teks, BorderLayout.SOUTH);
        add(kartu, BorderLayout.CENTER);
    }
}
