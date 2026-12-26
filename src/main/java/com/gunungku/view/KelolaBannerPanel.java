
package com.gunungku.view;

import com.gunungku.controller.SistemGunungKu;
import com.gunungku.model.BannerBeranda;
import com.gunungku.view.komponen.Tema;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

public class KelolaBannerPanel extends JPanel {

    private final MainFrame frame;

    private JTextField txtJudul;
    private JTextArea txtDeskripsi;
    private JLabel lblPreview;

    private File fotoTerpilih;
    private String fotoPathLama;

    public KelolaBannerPanel(MainFrame frame) {
        this.frame = frame;

        setLayout(new BorderLayout());
        setBackground(Tema.latar());
        setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));

        buatTampilan();
        muatBanner();
    }

    private void buatTampilan() {

        // Panel utama
        JPanel utama = new JPanel();
        utama.setOpaque(false);
        utama.setLayout(new BoxLayout(utama, BoxLayout.Y_AXIS));

        // Judul halaman
        JLabel judulHalaman = new JLabel("Kelola Banner Beranda");
        judulHalaman.setFont(Tema.font(Font.BOLD, 24f));
        judulHalaman.setForeground(Tema.teks());
        judulHalaman.setAlignmentX(LEFT_ALIGNMENT);

        JLabel keterangan = new JLabel(
                "Atur tampilan banner yang akan dilihat oleh pendaki."
        );
        keterangan.setFont(Tema.font(Font.PLAIN, 13f));
        keterangan.setForeground(Tema.teksRedup());
        keterangan.setAlignmentX(LEFT_ALIGNMENT);

        utama.add(judulHalaman);
        utama.add(Box.createVerticalStrut(8));
        utama.add(keterangan);
        utama.add(Box.createVerticalStrut(24));

        // Kartu form
        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(Tema.kartu());
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.garis()),
                BorderFactory.createEmptyBorder(22, 24, 22, 24)
        ));
        kartu.setAlignmentX(LEFT_ALIGNMENT);

        // Label foto
        JLabel lblFoto = new JLabel("Foto Banner");
        lblFoto.setFont(Tema.font(Font.BOLD, 15f));
        lblFoto.setForeground(Tema.teks());
        lblFoto.setAlignmentX(LEFT_ALIGNMENT);

        // Preview foto
        lblPreview = new JLabel(
                "Belum ada foto banner",
                JLabel.CENTER
        );
        lblPreview.setPreferredSize(new Dimension(600, 170));
        lblPreview.setMinimumSize(new Dimension(250, 170));
        lblPreview.setMaximumSize(new Dimension(600, 170));
        lblPreview.setAlignmentX(LEFT_ALIGNMENT);
        lblPreview.setOpaque(true);
        lblPreview.setBackground(Tema.latar());
        lblPreview.setBorder(
                BorderFactory.createLineBorder(Tema.garis())
        );

        // Tombol pilih foto
        JButton btnPilihFoto = new JButton(
                "Pilih Foto"
        );
        btnPilihFoto.setFont(Tema.font(Font.BOLD, 13f));
        btnPilihFoto.setAlignmentX(LEFT_ALIGNMENT);
        btnPilihFoto.addActionListener(e -> pilihFoto());

        // Judul banner
        JLabel lblJudul = new JLabel("Judul Banner");
        lblJudul.setFont(Tema.font(Font.BOLD, 13f));
        lblJudul.setForeground(Tema.teks());
        lblJudul.setAlignmentX(LEFT_ALIGNMENT);

        txtJudul = new JTextField();
        txtJudul.setFont(Tema.font(Font.PLAIN, 14f));
        txtJudul.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );
        txtJudul.setAlignmentX(LEFT_ALIGNMENT);

        // Deskripsi banner
        JLabel lblDeskripsi = new JLabel("Deskripsi Banner");
        lblDeskripsi.setFont(Tema.font(Font.BOLD, 13f));
        lblDeskripsi.setForeground(Tema.teks());
        lblDeskripsi.setAlignmentX(LEFT_ALIGNMENT);

        txtDeskripsi = new JTextArea(4, 30);
        txtDeskripsi.setFont(Tema.font(Font.PLAIN, 14f));
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        txtDeskripsi.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        );

        JScrollPane scrollDeskripsi = new JScrollPane(txtDeskripsi);
        scrollDeskripsi.setAlignmentX(LEFT_ALIGNMENT);
        scrollDeskripsi.setPreferredSize(new Dimension(600, 105));
        scrollDeskripsi.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 105)
        );
        scrollDeskripsi.setBorder(
                BorderFactory.createLineBorder(Tema.garis())
        );

        // Tombol simpan
        JButton btnSimpan = Tema.tombolAksen(
                "Simpan Perubahan"
        );
        btnSimpan.setAlignmentX(LEFT_ALIGNMENT);
        btnSimpan.addActionListener(e -> simpanBanner());

        // Susun komponen kartu
        kartu.add(lblFoto);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(lblPreview);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(btnPilihFoto);
        kartu.add(Box.createVerticalStrut(24));

        kartu.add(lblJudul);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(txtJudul);
        kartu.add(Box.createVerticalStrut(18));

        kartu.add(lblDeskripsi);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(scrollDeskripsi);
        kartu.add(Box.createVerticalStrut(22));

        kartu.add(btnSimpan);

        utama.add(kartu);

        add(utama, BorderLayout.NORTH);
    }

    private void muatBanner() {

        BannerBeranda banner =
                SistemGunungKu.getInstance().getBannerBeranda();

        if (banner == null) {
            return;
        }

        txtJudul.setText(banner.getJudul());
        txtDeskripsi.setText(banner.getDeskripsi());

        fotoPathLama = banner.getFotoPath();

        tampilkanPreview(fotoPathLama);
    }

    private void pilihFoto() {

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Banner");

        FileNameExtensionFilter filter =
                new FileNameExtensionFilter(
                        "File Gambar (JPG, JPEG, PNG)",
                        "jpg", "jpeg", "png"
                );

        chooser.setFileFilter(filter);

        int hasil = chooser.showOpenDialog(this);

        if (hasil == JFileChooser.APPROVE_OPTION) {

            fotoTerpilih = chooser.getSelectedFile();

            tampilkanPreview(
                    fotoTerpilih.getAbsolutePath()
            );
        }
    }

    private void tampilkanPreview(String path) {

        if (path == null || path.isBlank()) {
            lblPreview.setIcon(null);
            lblPreview.setText("Belum ada foto banner");
            return;
        }

        File file = new File(path);

        if (!file.exists()) {
            lblPreview.setIcon(null);
            lblPreview.setText("Foto tidak ditemukan");
            return;
        }

        ImageIcon icon = new ImageIcon(file.getAbsolutePath());

        Image gambar = icon.getImage().getScaledInstance(
                600,
                170,
                Image.SCALE_SMOOTH
        );

        lblPreview.setText("");
        lblPreview.setIcon(new ImageIcon(gambar));
    }

    private String salinFoto(File sumber) throws IOException {

        Path folder = Paths.get("data", "foto-banner");

        Files.createDirectories(folder);

        String nama = UUID.randomUUID().toString()
                + "_" + sumber.getName();

        Path tujuan = folder.resolve(nama);

        Files.copy(
                sumber.toPath(),
                tujuan,
                StandardCopyOption.REPLACE_EXISTING
        );

        return Paths.get("data", "foto-banner", nama)
                .toString()
                .replace("\\", "/");
    }

    private void simpanBanner() {

        String judul = txtJudul.getText().trim();
        String deskripsi = txtDeskripsi.getText().trim();

        if (judul.isEmpty() || deskripsi.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Judul dan deskripsi banner wajib diisi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String fotoPath = fotoPathLama;

        try {

            if (fotoTerpilih != null) {
                fotoPath = salinFoto(fotoTerpilih);
            }

            BannerBeranda banner = new BannerBeranda(
                    1,
                    judul,
                    deskripsi,
                    fotoPath
            );

            SistemGunungKu.getInstance()
                    .simpanBannerBeranda(banner);

            fotoPathLama = fotoPath;
            fotoTerpilih = null;

            JOptionPane.showMessageDialog(
                    this,
                    "Pengaturan banner berhasil disimpan!",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            frame.segarkan();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan banner: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
