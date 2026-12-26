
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
import java.awt.Image;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileNameExtensionFilter;

/** [Anggota 2 - Shafa] Form tambah/ubah gunung. */
public class FormGunungDialog extends JDialog {
    private final GunungController controller = new GunungController();
    private final Gunung gunung;

    private final JTextField txtNama = new JTextField();
    private final JTextField txtLokasi = new JTextField();
    private final JSpinner spMdpl =
            new JSpinner(new SpinnerNumberModel(2000, 100, 9000, 10));

    private final JLabel lblFoto = new JLabel(
            "Belum ada foto", JLabel.CENTER);

    private File fotoDipilih;
    private String fotoPath;
    private boolean berhasil;

    public FormGunungDialog(Window induk, Gunung gunung) {
        super(induk, gunung == null ? "Tambah Gunung" : "Ubah Gunung",
                ModalityType.APPLICATION_MODAL);

        this.gunung = gunung;
        this.fotoPath = gunung == null ? null : gunung.getFotoPath();

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setBorder(BorderFactory.createEmptyBorder(22, 24, 18, 24));

        isi.add(Tema.subjudul(
                gunung == null ? "Tambah gunung baru"
                        : "Ubah data " + gunung.getNama()),
                BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.add(field("Nama gunung", txtNama, "contoh: Semeru"));
        form.add(field("Lokasi", txtLokasi, "Kabupaten, Provinsi"));
        form.add(field("Ketinggian (mdpl)", spMdpl, null));

        // Bagian foto
        JPanel panelFoto = new JPanel(new BorderLayout(0, 8));
        JLabel judulFoto = new JLabel("Foto gunung");
        judulFoto.setFont(Tema.font(Font.BOLD, 12f));

        lblFoto.setPreferredSize(new Dimension(300, 145));
        lblFoto.setBorder(BorderFactory.createLineBorder(
                java.awt.Color.LIGHT_GRAY));

        JButton pilihFoto = Tema.tombolBiasa("Pilih Foto");
        pilihFoto.addActionListener(e -> pilihFoto());

        panelFoto.add(judulFoto, BorderLayout.NORTH);
        panelFoto.add(lblFoto, BorderLayout.CENTER);
        panelFoto.add(pilihFoto, BorderLayout.SOUTH);

        form.add(panelFoto);
        isi.add(form, BorderLayout.CENTER);

        if (gunung != null) {
            txtNama.setText(gunung.getNama());
            txtLokasi.setText(gunung.getLokasi());
            spMdpl.setValue(gunung.getKetinggianMdpl());
            tampilkanFotoLama();
        }

        JPanel tombol = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));

        JButton batal = Tema.tombolBiasa("Batal");
        batal.addActionListener(e -> dispose());

        JButton simpan = Tema.tombolUtama("Simpan");
        simpan.addActionListener(e -> simpan());

        tombol.add(batal);
        tombol.add(simpan);

        isi.add(tombol, BorderLayout.SOUTH);

        setContentPane(isi);
        getRootPane().setDefaultButton(simpan);
        setSize(440, 590);
        setLocationRelativeTo(induk);
    }

    static JPanel field(String label, JComponent input,
            String placeholder) {

        JPanel p = new JPanel(new BorderLayout(0, 4));
        JLabel l = new JLabel(label);
        l.setFont(Tema.font(Font.BOLD, 12f));

        if (placeholder != null) {
            input.putClientProperty(
                    "JTextField.placeholderText", placeholder);
        }

        input.setPreferredSize(new Dimension(200, 36));
        p.add(l, BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);

        return p;
    }

    private void pilihFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Gunung");

        FileNameExtensionFilter filter =
                new FileNameExtensionFilter(
                        "File Gambar (JPG, JPEG, PNG)",
                        "jpg", "jpeg", "png");

        chooser.setFileFilter(filter);

        int hasil = chooser.showOpenDialog(this);

        if (hasil == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();

            try {
                Image gambar = ImageIO.read(file);

                if (gambar == null) {
                    Notifikasi.peringatan(
                            this, "File yang dipilih bukan gambar valid.");
                    return;
                }

                fotoDipilih = file;
                tampilkanPreview(gambar);

            } catch (IOException e) {
                Notifikasi.galat(
                        this, "Foto tidak dapat dibaca: " + e.getMessage());
            }
        }
    }

    private void tampilkanPreview(Image gambar) {
        Image ukuran = gambar.getScaledInstance(
                300, 145, Image.SCALE_SMOOTH);

        lblFoto.setText("");
        lblFoto.setIcon(new ImageIcon(ukuran));
    }

    private void tampilkanFotoLama() {
        if (fotoPath == null || fotoPath.isBlank()) {
            return;
        }

        try {
            File file = new File(fotoPath);

            if (file.exists()) {
                Image gambar = ImageIO.read(file);

                if (gambar != null) {
                    tampilkanPreview(gambar);
                }
            }
        } catch (IOException e) {
            System.err.println(
                    "Gagal menampilkan foto lama: " + e.getMessage());
        }
    }

    private String salinFoto(File sumber) throws IOException {
        Path folder = Paths.get("data", "foto-gunung");
        Files.createDirectories(folder);

        String nama = sumber.getName();
        String ekstensi = nama.substring(nama.lastIndexOf("."));

        String namaBaru = UUID.randomUUID().toString() + ekstensi;
        Path tujuan = folder.resolve(namaBaru);

        Files.copy(sumber.toPath(), tujuan,
                StandardCopyOption.REPLACE_EXISTING);

        return folder.resolve(namaBaru).toString()
                .replace("\\", "/");
    }

    private void simpan() {
        try {
            int mdpl = (Integer) spMdpl.getValue();

            if (fotoDipilih != null) {
                fotoPath = salinFoto(fotoDipilih);
            }

            if (gunung == null) {
                controller.tambahGunung(
                        txtNama.getText(),
                        txtLokasi.getText(),
                        mdpl,
                        fotoPath);
            } else {
                controller.ubahGunung(
                        gunung,
                        txtNama.getText(),
                        txtLokasi.getText(),
                        mdpl,
                        fotoPath);
            }

            berhasil = true;
            dispose();

        } catch (ValidasiException e) {
            Notifikasi.peringatan(this, e.getMessage());

        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());

        } catch (IOException e) {
            Notifikasi.galat(
                    this, "Gagal menyimpan foto: " + e.getMessage());
        }
    }

    public boolean isBerhasil() {
        return berhasil;
    }
}
