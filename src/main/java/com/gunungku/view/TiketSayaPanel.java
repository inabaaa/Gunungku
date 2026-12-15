package com.gunungku.view;

import com.gunungku.controller.PembayaranController;
import com.gunungku.model.Pendaki;
import com.gunungku.model.Tiket;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.Tema;
import com.gunungku.view.komponen.TiketVisual;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

/** [Anggota 4 - Novena] Daftar tiket milik pendaki. */
public class TiketSayaPanel extends Halaman {
    private final PembayaranController controller = new PembayaranController();

    public TiketSayaPanel(MainFrame frame) {
        super(frame);
        setKepala("Tiket Saya", "Tiket terbit otomatis setelah pembayaran berhasil");
        List<Tiket> daftar = controller.tiketPendaki((Pendaki) frame.getPengguna());

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        if (daftar.isEmpty()) {
            PanelKartu kosong = new PanelKartu(new BorderLayout(0, 12), 24);
            kosong.add(Tema.subjudul("Belum ada tiket"), BorderLayout.NORTH);
            kosong.add(Tema.redup("Selesaikan pembayaran reservasi untuk mendapatkan tiket pendakian."),
                    BorderLayout.CENTER);
            JButton cari = Tema.tombolUtama("Jelajah Gunung");
            cari.addActionListener(e -> frame.bukaHalaman("Jelajah Gunung"));
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            p.setOpaque(false);
            p.add(cari);
            kosong.add(p, BorderLayout.SOUTH);
            isi.add(kosong);
        }
        for (Tiket t : daftar) {
            PanelKartu kartu = new PanelKartu(new BorderLayout(0, 10), 18);
            TiketVisual visual = new TiketVisual(t, TiketDialog.namaGunung(t));
            kartu.add(visual, BorderLayout.CENTER);
            JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            aksi.setOpaque(false);
            aksi.add(Tema.redup("Reservasi " + t.getReservasi().getIdReservasi()));
            JButton simpan = Tema.tombolBiasa("Simpan PNG");
            simpan.addActionListener(e -> TiketDialog.simpanGambar(this, visual, t));
            aksi.add(simpan);
            kartu.add(aksi, BorderLayout.SOUTH);
            kartu.setAlignmentX(LEFT_ALIGNMENT);
            isi.add(kartu);
            isi.add(javax.swing.Box.createVerticalStrut(16));
        }
        isi.setBorder(BorderFactory.createEmptyBorder());
        JPanel wadah = new JPanel(new BorderLayout());
        wadah.setOpaque(false);
        wadah.add(isi, BorderLayout.NORTH);
        add(wadah, BorderLayout.CENTER);
    }
}
