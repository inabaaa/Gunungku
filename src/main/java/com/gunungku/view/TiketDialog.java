package com.gunungku.view;

import com.gunungku.controller.SistemGunungKu;
import com.gunungku.model.Gunung;
import com.gunungku.model.Tiket;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.Tema;
import com.gunungku.view.komponen.TiketVisual;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JPanel;

/** [Anggota 4 - Novena] Menampilkan tiket dan menyimpannya sebagai gambar PNG. */
public class TiketDialog extends JDialog {

    public TiketDialog(Window induk, Tiket tiket) {
        super(induk, "Tiket " + tiket.getKodeTiket(), ModalityType.APPLICATION_MODAL);
        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setBorder(BorderFactory.createEmptyBorder(22, 24, 18, 24));
        isi.add(Tema.redup("Tunjukkan kode tiket ini kepada petugas basecamp saat check-in."), BorderLayout.NORTH);
        TiketVisual visual = new TiketVisual(tiket, namaGunung(tiket));
        isi.add(visual, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton simpan = Tema.tombolBiasa("Simpan sebagai PNG");
        simpan.addActionListener(e -> simpanGambar(this, visual, tiket));
        JButton tutup = Tema.tombolUtama("Tutup");
        tutup.addActionListener(e -> dispose());
        tombol.add(simpan);
        tombol.add(tutup);
        isi.add(tombol, BorderLayout.SOUTH);
        setContentPane(isi);
        pack();
        setResizable(false);
        setLocationRelativeTo(induk);
    }

    static String namaGunung(Tiket t) {
        Gunung g = SistemGunungKu.getInstance().cariGunungDariJalur(t.getReservasi().getJalur());
        return g == null ? "Gunung" : g.getNama();
    }

    static void simpanGambar(java.awt.Component induk, TiketVisual visual, Tiket tiket) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("tiket-" + tiket.getKodeTiket() + ".png"));
        if (fc.showSaveDialog(induk) == JFileChooser.APPROVE_OPTION) {
            try {
                ImageIO.write(visual.keGambar(), "png", fc.getSelectedFile());
                Notifikasi.sukses(induk, "Tiket disimpan ke " + fc.getSelectedFile().getAbsolutePath());
            } catch (IOException ex) {
                Notifikasi.galat(induk, "Gagal menyimpan gambar: " + ex.getMessage());
            }
        }
    }
}
