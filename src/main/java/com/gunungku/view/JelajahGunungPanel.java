package com.gunungku.view;

import com.gunungku.controller.GunungController;
import com.gunungku.model.Gunung;
import com.gunungku.model.JalurPendakian;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.LabelStatus;
import com.gunungku.view.komponen.LukisanGunung;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** [Anggota 2 - Shafa] Katalog gunung untuk pendaki dalam bentuk kartu bergambar. */
public class JelajahGunungPanel extends Halaman {
    private final GunungController controller = new GunungController();
    private final JPanel grid = new JPanel(new GridLayout(0, 3, 18, 18));
    private final JTextField txtCari = new JTextField();

    public JelajahGunungPanel(MainFrame frame) {
        super(frame);
        txtCari.putClientProperty("JTextField.placeholderText", "Cari gunung atau lokasi...");
        txtCari.putClientProperty("JTextField.showClearButton", true);
        txtCari.setPreferredSize(new Dimension(260, 38));
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { muat(); }
            public void removeUpdate(DocumentEvent e) { muat(); }
            public void changedUpdate(DocumentEvent e) { muat(); }
        });
        setKepala("Jelajah Gunung", "Pilih gunung dan jalur favoritmu, lalu pesan tiket rombongan", txtCari);
        grid.setOpaque(false);
        JPanel wadah = new JPanel(new BorderLayout());
        wadah.setOpaque(false);
        wadah.add(grid, BorderLayout.NORTH);
        add(wadah, BorderLayout.CENTER);
        muat();
    }

    private void muat() {
        String kata = txtCari.getText().trim().toLowerCase();
        grid.removeAll();
        for (Gunung g : controller.semuaGunung()) {
            if (kata.isEmpty() || g.getNama().toLowerCase().contains(kata)
                    || g.getLokasi().toLowerCase().contains(kata)) {
                grid.add(buatKartu(g));
            }
        }
        if (grid.getComponentCount() == 0) {
            grid.add(Tema.redup("Tidak ada gunung yang cocok dengan \"" + kata + "\"."));
        }
        grid.revalidate();
        grid.repaint();
    }

    private JPanel buatKartu(Gunung g) {
        PanelKartu kartu = new PanelKartu(new BorderLayout(), 0);

        // Gambar + badge status + ketinggian
        LukisanGunung gambar = new LukisanGunung(g.getNama(), new BorderLayout());
        gambar.setPreferredSize(new Dimension(300, 150));
        gambar.setFoto(g.getFotoPath());
        gambar.setSudutAtas(18);
        gambar.setBorder(BorderFactory.createEmptyBorder(12, 12, 10, 12));
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        atas.setOpaque(false);
        atas.add(new LabelStatus(g.getStatus()).pekat());
        gambar.add(atas, BorderLayout.NORTH);
        JLabel mdpl = new JLabel(Format.angka(g.getKetinggianMdpl()) + " mdpl");
        mdpl.setFont(Tema.font(Font.BOLD, 14f));
        mdpl.setForeground(Color.WHITE);
        gambar.add(mdpl, BorderLayout.SOUTH);
        kartu.add(gambar, BorderLayout.NORTH);

        // Informasi
        JPanel info = new JPanel(new BorderLayout(0, 10));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        JPanel teks = new JPanel(new GridLayout(3, 1, 0, 2));
        teks.setOpaque(false);
        JLabel nama = new JLabel(g.getNama());
        nama.setFont(Tema.font(Font.BOLD, 17f));
        teks.add(nama);
        teks.add(Tema.redup(g.getLokasi()));
        StringBuilder jalur = new StringBuilder();
        for (JalurPendakian j : g.getDaftarJalur()) {
            jalur.append(jalur.length() == 0 ? "" : ", ").append(j.getNamaJalur());
        }
        JLabel lblJalur = Tema.redup(g.getDaftarJalur().size() + " jalur: " + jalur);
        lblJalur.setToolTipText(jalur.toString());
        teks.add(lblJalur);
        info.add(teks, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        JPanel harga = new JPanel(new GridLayout(2, 1));
        harga.setOpaque(false);
        harga.add(Tema.redup("Mulai dari"));
        JLabel lblHarga = new JLabel(Format.rupiah(g.getHargaTermurah()));
        lblHarga.setFont(Tema.font(Font.BOLD, 15f));
        lblHarga.setForeground(Tema.JINGGA);
        harga.add(lblHarga);
        bawah.add(harga, BorderLayout.WEST);
        JButton pesan = g.isBuka() ? Tema.tombolUtama("Pesan Tiket") : Tema.tombolBiasa(g.getStatus().toString());
        pesan.setEnabled(g.isBuka() && !g.getDaftarJalur().isEmpty());
        pesan.addActionListener(e -> frame.bukaFormReservasi(g));
        bawah.add(pesan, BorderLayout.EAST);
        info.add(bawah, BorderLayout.SOUTH);
        kartu.add(info, BorderLayout.CENTER);
        return kartu;
    }
}
