package com.gunungku.view;

import com.gunungku.controller.GunungController;
import com.gunungku.exception.DatabaseException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.Gunung;
import com.gunungku.model.JalurPendakian;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** [Anggota 2 - Shafa] Form tambah/ubah jalur pendakian. */
public class FormJalurDialog extends JDialog {
    public static final String[] KESULITAN = {"Mudah", "Sedang", "Sulit", "Sangat Sulit"};

    private final GunungController controller = new GunungController();
    private final Gunung gunung;
    private final JalurPendakian jalur;
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cbKesulitan = new JComboBox<>(KESULITAN);
    private final JSpinner spJam = new JSpinner(new SpinnerNumberModel(8, 1, 72, 1));
    private final JSpinner spHarga = new JSpinner(new SpinnerNumberModel(25000, 0, 5_000_000, 5000));
    private final JSpinner spKuota = new JSpinner(new SpinnerNumberModel(100, 1, 5000, 10));
    private boolean berhasil;

    public FormJalurDialog(Window induk, Gunung gunung, JalurPendakian jalur) {
        super(induk, jalur == null ? "Tambah Jalur" : "Ubah Jalur", ModalityType.APPLICATION_MODAL);
        this.gunung = gunung;
        this.jalur = jalur;
        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setBorder(BorderFactory.createEmptyBorder(22, 24, 18, 24));
        isi.add(Tema.subjudul((jalur == null ? "Jalur baru - " : "Ubah jalur - ") + gunung.getNama()),
                BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 12, 10));
        form.add(FormGunungDialog.field("Nama jalur", txtNama, "contoh: Ranu Pani"));
        form.add(FormGunungDialog.field("Tingkat kesulitan", cbKesulitan, null));
        form.add(FormGunungDialog.field("Estimasi ke puncak (jam)", spJam, null));
        form.add(FormGunungDialog.field("Harga tiket / orang (Rp)", spHarga, null));
        form.add(FormGunungDialog.field("Kuota default / hari", spKuota, null));
        isi.add(form, BorderLayout.CENTER);

        if (jalur != null) {
            txtNama.setText(jalur.getNamaJalur());
            cbKesulitan.setSelectedItem(jalur.getTingkatKesulitan());
            spJam.setValue(jalur.getEstimasiJam());
            spHarga.setValue((int) jalur.getHargaTiket());
            spKuota.setValue(jalur.getKuotaDefault());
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
        setSize(520, 380);
        setLocationRelativeTo(induk);
    }

    private void simpan() {
        try {
            String kesulitan = (String) cbKesulitan.getSelectedItem();
            int jam = (Integer) spJam.getValue();
            double harga = ((Number) spHarga.getValue()).doubleValue();
            int kuota = (Integer) spKuota.getValue();
            if (jalur == null) {
                controller.tambahJalur(gunung, txtNama.getText(), kesulitan, jam, harga, kuota);
            } else {
                controller.ubahJalur(jalur, txtNama.getText(), kesulitan, jam, harga, kuota);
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
