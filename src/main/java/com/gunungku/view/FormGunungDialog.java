package com.gunungku.view;

import com.gunungku.controller.GunungController;
import com.gunungku.exception.DatabaseException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.Gunung;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** [Anggota 2 - Shafa] Form tambah/ubah gunung. Jika gunung == null berarti tambah. */
public class FormGunungDialog extends JDialog {
    private final GunungController controller = new GunungController();
    private final Gunung gunung;
    private final JTextField txtNama = new JTextField();
    private final JTextField txtLokasi = new JTextField();
    private final JSpinner spMdpl = new JSpinner(new SpinnerNumberModel(2000, 100, 9000, 10));
    private boolean berhasil;

    public FormGunungDialog(Window induk, Gunung gunung) {
        super(induk, gunung == null ? "Tambah Gunung" : "Ubah Gunung", ModalityType.APPLICATION_MODAL);
        this.gunung = gunung;
        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setBorder(BorderFactory.createEmptyBorder(22, 24, 18, 24));
        isi.add(Tema.subjudul(gunung == null ? "Tambah gunung baru" : "Ubah data " + gunung.getNama()),
                BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.add(field("Nama gunung", txtNama, "contoh: Semeru"));
        form.add(field("Lokasi", txtLokasi, "Kabupaten, Provinsi"));
        form.add(field("Ketinggian (mdpl)", spMdpl, null));
        isi.add(form, BorderLayout.CENTER);

        if (gunung != null) {
            txtNama.setText(gunung.getNama());
            txtLokasi.setText(gunung.getLokasi());
            spMdpl.setValue(gunung.getKetinggianMdpl());
        }

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton batal = Tema.tombolBiasa("Batal");
        batal.addActionListener(e -> dispose());
        JButton simpan = Tema.tombolUtama("Simpan");
        simpan.addActionListener(e -> simpan());
        tombol.add(batal);
        tombol.add(simpan);
        isi.add(tombol, BorderLayout.SOUTH);
        setContentPane(isi);
        getRootPane().setDefaultButton(simpan);
        setSize(420, 340);
        setLocationRelativeTo(induk);
    }

    static JPanel field(String label, JComponent input, String placeholder) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        JLabel l = new JLabel(label);
        l.setFont(Tema.font(Font.BOLD, 12f));
        if (placeholder != null) {
            input.putClientProperty("JTextField.placeholderText", placeholder);
        }
        input.setPreferredSize(new Dimension(200, 36));
        p.add(l, BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    private void simpan() {
        try {
            int mdpl = (Integer) spMdpl.getValue();
            if (gunung == null) {
                controller.tambahGunung(txtNama.getText(), txtLokasi.getText(), mdpl);
            } else {
                controller.ubahGunung(gunung, txtNama.getText(), txtLokasi.getText(), mdpl);
            }
            berhasil = true;
            dispose();
        } catch (ValidasiException e) {
            Notifikasi.peringatan(this, e.getMessage());
        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());
        }
    }

    public boolean isBerhasil() {
        return berhasil;
    }
}
