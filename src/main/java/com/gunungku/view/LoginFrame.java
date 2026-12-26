
package com.gunungku.view;

import com.gunungku.controller.SistemGunungKu;
import com.gunungku.exception.AutentikasiException;
import com.gunungku.model.Pengguna;
import com.gunungku.view.komponen.IkonGaris;
import com.gunungku.view.komponen.LukisanGunung;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.Tema;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** [Anggota 1 - Gracella] Halaman login GunungKu. */
public class LoginFrame extends JFrame {

    private final SistemGunungKu sistem =
            SistemGunungKu.getInstance();

    private final JTextField txtEmail = new JTextField();
    private final JPasswordField txtPassword =
            new JPasswordField();

    public LoginFrame() {
        super("GunungKu - Masuk");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 660);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        JPanel isi = new JPanel(new GridLayout(1, 2));
        isi.add(buatPanelKiri());
        isi.add(buatPanelKanan());

        setContentPane(isi);
        getRootPane().setDefaultButton(null);
    }

    private JPanel buatPanelKiri() {

        LukisanGunung kiri = new LukisanGunung(
                "GunungKu",
                new BorderLayout()
        );

        // Menggunakan foto gunung dan Snoopy sebagai background.
        kiri.setFoto("data/foto-banner/gunung.jpeg");
        kiri.setBayangan(true);
        kiri.setTampilSalju(false);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(
                new BoxLayout(teks, BoxLayout.Y_AXIS)
        );

        teks.setBorder(
                BorderFactory.createEmptyBorder(
                        48, 44, 0, 44
                )
        );

        JLabel logo = new JLabel("GunungKu");
        logo.setIcon(
                new IkonGaris("gunung", 30, Color.WHITE)
        );
        logo.setIconTextGap(10);
        logo.setFont(Tema.font(Font.BOLD, 26f));
        logo.setForeground(Color.WHITE);

        JLabel judul = new JLabel(
                "<html>Rencanakan pendakian,<br>"
                + "jaga kuota, rawat alam.</html>"
        );

        judul.setFont(Tema.font(Font.BOLD, 30f));
        judul.setForeground(Color.WHITE);

        JLabel desk = new JLabel(
                "<html><div style='width:330px'>"
                + "Reservasi tiket pendakian rombongan, "
                + "pantau kuota harian setiap jalur, "
                + "dan catat sampah yang dibawa turun "
                + "dalam satu aplikasi.</div></html>"
        );

        desk.setFont(Tema.font(Font.PLAIN, 14f));
        desk.setForeground(
                new Color(255, 255, 255, 215)
        );

        teks.add(logo);
        teks.add(Box.createVerticalStrut(44));
        teks.add(judul);
        teks.add(Box.createVerticalStrut(14));
        teks.add(desk);
        teks.add(Box.createVerticalStrut(22));

        for (String f : new String[]{
            "Kuota per jalur & tanggal",
            "Pembayaran Transfer, E-Wallet, Tunai",
            "Check-in & cek sampah di basecamp"
        }) {

            JLabel l = new JLabel("•   " + f);
            l.setFont(Tema.font(Font.BOLD, 13f));
            l.setForeground(Color.WHITE);

            l.setBorder(
                    BorderFactory.createEmptyBorder(
                            4, 0, 4, 0
                    )
            );

            teks.add(l);
        }

        kiri.add(teks, BorderLayout.NORTH);

        return kiri;
    }

    private JPanel buatPanelKanan() {

        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setBackground(Tema.latar());

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints c = new GridBagConstraints();

        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(4, 0, 4, 0);

        JLabel judul = Tema.judul(
                "Selamat datang kembali"
        );

        judul.setFont(Tema.font(Font.BOLD, 24f));

        form.add(judul, c);
        form.add(
                Tema.redup("Masuk untuk melanjutkan ke GunungKu"),
                c
        );

        c.insets = new Insets(22, 0, 4, 0);
        form.add(label("Email"), c);

        c.insets = new Insets(2, 0, 4, 0);

        txtEmail.putClientProperty(
                "JTextField.placeholderText",
                "nama@email.com"
        );

        txtEmail.setPreferredSize(
                new Dimension(320, 40)
        );

        form.add(txtEmail, c);

        c.insets = new Insets(12, 0, 4, 0);
        form.add(label("Password"), c);

        c.insets = new Insets(2, 0, 4, 0);

        txtPassword.putClientProperty(
                "JTextField.placeholderText",
                "Minimal 6 karakter"
        );

        txtPassword.putClientProperty(
                "JPasswordField.showRevealButton",
                true
        );

        txtPassword.setPreferredSize(
                new Dimension(320, 40)
        );

        form.add(txtPassword, c);

        JButton btnMasuk = Tema.tombolUtama("Masuk");

        btnMasuk.setPreferredSize(
                new Dimension(320, 42)
        );

        btnMasuk.addActionListener(e -> masuk());
        txtPassword.addActionListener(e -> masuk());
        txtEmail.addActionListener(
                e -> txtPassword.requestFocus()
        );

        c.insets = new Insets(20, 0, 6, 0);
        form.add(btnMasuk, c);

        JPanel daftar = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 4, 0)
        );

        daftar.setOpaque(false);
        daftar.add(Tema.redup("Belum punya akun?"));

        JButton btnDaftar = new JButton(
                "Daftar sebagai pendaki"
        );

        btnDaftar.putClientProperty(
                "JButton.buttonType",
                "borderless"
        );

        btnDaftar.setForeground(Tema.HIJAU);
        btnDaftar.setFont(Tema.font(Font.BOLD, 13f));
        btnDaftar.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        btnDaftar.addActionListener(
                e -> new RegisterDialog(this).setVisible(true)
        );

        daftar.add(btnDaftar);

        c.insets = new Insets(4, 0, 18, 0);
        form.add(daftar, c);

        c.insets = new Insets(4, 0, 0, 0);
        form.add(buatAkunDemo(), c);

        kanan.add(form);

        return kanan;
    }

    /** Kotak akun demo. */
    private JPanel buatAkunDemo() {

        PanelKartu kotak = new PanelKartu(
                new BorderLayout(0, 8),
                14
        );

        kotak.add(
                Tema.redup("Akun demo (klik untuk mengisi):"),
                BorderLayout.NORTH
        );

        JPanel tombol = new JPanel(
                new GridLayout(1, 3, 8, 0)
        );

        tombol.setOpaque(false);

        String[][] akun = {
            {"Pendaki", "pendaki@gunungku.id", "pendaki123"},
            {"Admin", "admin@gunungku.id", "admin123"},
            {"Petugas", "petugas@gunungku.id", "petugas123"}
        };

        for (String[] a : akun) {

            JButton b = Tema.tombolBiasa(a[0]);

            b.addActionListener(e -> {
                txtEmail.setText(a[1]);
                txtPassword.setText(a[2]);
            });

            tombol.add(b);
        }

        kotak.add(tombol, BorderLayout.CENTER);

        return kotak;
    }

    private JLabel label(String teks) {

        JLabel l = new JLabel(teks);
        l.setFont(Tema.font(Font.BOLD, 12.5f));

        return l;
    }

    private void masuk() {

        try {

            Pengguna p = sistem.login(
                    txtEmail.getText(),
                    new String(txtPassword.getPassword())
            );

            dispose();

            new MainFrame(p).setVisible(true);

        } catch (AutentikasiException e) {

            Notifikasi.galat(this, e.getMessage());
            txtPassword.setText("");

        }
    }
}
