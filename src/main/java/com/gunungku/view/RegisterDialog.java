package com.gunungku.view;

import com.gunungku.controller.SistemGunungKu;
import com.gunungku.exception.DatabaseException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** [Anggota 1 - Gracella] Form registrasi akun pendaki baru. */
public class RegisterDialog extends JDialog {
    private final JTextField txtNama = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JPasswordField txtKonfirmasi = new JPasswordField();
    private final JTextField txtKtp = new JTextField();
    private final JTextField txtHp = new JTextField();
    private final JTextField txtDarurat = new JTextField();

    public RegisterDialog(Window induk) {
        super(induk, "Daftar Akun Pendaki", ModalityType.APPLICATION_MODAL);
        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel kepala = new JPanel(new BorderLayout(0, 4));
        kepala.add(Tema.judul("Buat akun pendaki"), BorderLayout.NORTH);
        kepala.add(Tema.redup("Data KTP dipakai sebagai identitas ketua rombongan."), BorderLayout.SOUTH);
        isi.add(kepala, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 6, 4, 6);
        c.weightx = 1;
        tambah(form, c, 0, 0, 2, "Nama lengkap", txtNama, "Sesuai KTP");
        tambah(form, c, 0, 1, 2, "Email", txtEmail, "nama@email.com");
        tambah(form, c, 0, 2, 1, "Password", txtPassword, "Minimal 6 karakter");
        tambah(form, c, 1, 2, 1, "Konfirmasi password", txtKonfirmasi, "Ulangi password");
        tambah(form, c, 0, 3, 1, "No. KTP (NIK)", txtKtp, "16 digit");
        tambah(form, c, 1, 3, 1, "No. HP", txtHp, "08xxxxxxxxxx");
        tambah(form, c, 0, 4, 2, "Kontak darurat", txtDarurat, "Nama - nomor HP keluarga");
        isi.add(form, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton batal = Tema.tombolBiasa("Batal");
        batal.addActionListener(e -> dispose());
        JButton daftar = Tema.tombolUtama("Daftar Sekarang");
        daftar.addActionListener(e -> daftar());
        tombol.add(batal);
        tombol.add(daftar);
        isi.add(tombol, BorderLayout.SOUTH);

        setContentPane(isi);
        getRootPane().setDefaultButton(daftar);
        pack();
        setMinimumSize(new Dimension(560, getHeight()));
        setLocationRelativeTo(induk);
    }

    private void tambah(JPanel form, GridBagConstraints c, int x, int y, int lebar, String label,
                        JComponent field, String placeholder) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        JLabel l = new JLabel(label);
        l.setFont(Tema.font(Font.BOLD, 12f));
        field.putClientProperty("JTextField.placeholderText", placeholder);
        field.setPreferredSize(new Dimension(220, 38));
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = lebar;
        form.add(p, c);
    }

    private void daftar() {
        try {
            SistemGunungKu.getInstance().registrasiPendaki(txtNama.getText(), txtEmail.getText(),
                    new String(txtPassword.getPassword()), new String(txtKonfirmasi.getPassword()),
                    txtKtp.getText().trim(), txtHp.getText().trim(), txtDarurat.getText());
            Notifikasi.sukses(this, "Registrasi berhasil! Silakan masuk dengan email " + txtEmail.getText().trim() + ".");
            dispose();
        } catch (ValidasiException e) {
            Notifikasi.peringatan(this, e.getMessage());
        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());
        }
    }
}
