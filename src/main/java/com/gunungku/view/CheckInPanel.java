package com.gunungku.view;

import com.gunungku.controller.PendakianController;
import com.gunungku.exception.DatabaseException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.AnggotaRombongan;
import com.gunungku.model.BarangBawaan;
import com.gunungku.model.LogPendakian;
import com.gunungku.model.PetugasBasecamp;
import com.gunungku.model.Reservasi;
import com.gunungku.model.Tiket;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.LabelStatus;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.TabelGaya;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** [Anggota 3 - Inaba] Petugas memvalidasi tiket dan mencatat barang bawaan saat check-in. */
public class CheckInPanel extends Halaman {
    // Barang yang sering dibawa: {nama, berpotensi sampah plastik?}
    private static final Object[][] BARANG_UMUM = {
        {"Botol air mineral", true}, {"Mi instan", true}, {"Snack kemasan", true}, {"Tisu basah", true},
        {"Kopi sachet", true}, {"Gas kaleng", false}, {"Tenda", false}, {"Kompor portable", false}};

    private final PendakianController controller = new PendakianController();
    private final PetugasBasecamp petugas;
    private Tiket tiket;

    private final JTextField txtKode = new JTextField();
    private final JPanel panelInfo = new JPanel(new BorderLayout(0, 10));
    private final JTextField txtBarang = new JTextField();
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JCheckBox cbPlastik = new JCheckBox("Sampah plastik");
    private final DefaultTableModel model = TabelGaya.modelBacaSaja("Barang", "Jumlah", "Potensi Sampah Plastik");
    private final JTable tabel = new JTable(model);
    private final List<BarangBawaan> barang = new ArrayList<>();
    private final JLabel lblTotalPlastik = Tema.subjudul("0 item");
    private final JButton btnCheckIn = Tema.tombolUtama("Check-in Sekarang");

    public CheckInPanel(MainFrame frame) {
        super(frame);
        this.petugas = (PetugasBasecamp) frame.getPengguna();
        setKepala("Check-in Pendaki", "Validasi tiket, catat barang bawaan, lalu izinkan rombongan naik • "
                + petugas.getNamaPos());

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.weightx = 0.45;
        c.insets = new Insets(0, 0, 0, 16);
        isi.add(buatKartuTiket(), c);
        c.gridx = 1;
        c.weightx = 0.55;
        c.insets = new Insets(0, 0, 0, 0);
        isi.add(buatKartuBarang(), c);
        add(isi, BorderLayout.CENTER);
        tampilkanInfo();
    }

    private PanelKartu buatKartuTiket() {
        PanelKartu k = new PanelKartu(new BorderLayout(0, 14), 20);
        k.add(Tema.subjudul("1. Validasi tiket"), BorderLayout.NORTH);
        JPanel tengah = new JPanel(new BorderLayout(0, 16));
        tengah.setOpaque(false);
        JPanel cari = new JPanel(new BorderLayout(8, 0));
        cari.setOpaque(false);
        txtKode.putClientProperty("JTextField.placeholderText", "Masukkan kode tiket, contoh GK-DEMO-0001");
        txtKode.setPreferredSize(new Dimension(200, 40));
        txtKode.addActionListener(e -> cekTiket());
        JButton cek = Tema.tombolAksen("Cek Tiket");
        cek.addActionListener(e -> cekTiket());
        cari.add(txtKode, BorderLayout.CENTER);
        cari.add(cek, BorderLayout.EAST);
        tengah.add(cari, BorderLayout.NORTH);
        panelInfo.setOpaque(false);
        tengah.add(panelInfo, BorderLayout.CENTER);
        k.add(tengah, BorderLayout.CENTER);
        return k;
    }

    private PanelKartu buatKartuBarang() {
        PanelKartu k = new PanelKartu(new BorderLayout(0, 12), 20);
        k.add(Tema.subjudul("2. Barang bawaan"), BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setOpaque(false);
        JPanel cepat = new JPanel(new GridLayout(2, 4, 6, 6));
        cepat.setOpaque(false);
        for (Object[] b : BARANG_UMUM) {
            JButton t = Tema.tombolBiasa((String) b[0]);
            t.setFont(Tema.font(Font.PLAIN, 12f));
            t.addActionListener(e -> {
                txtBarang.setText((String) b[0]);
                cbPlastik.setSelected((Boolean) b[1]);
                spJumlah.requestFocus();
            });
            cepat.add(t);
        }
        JPanel input = new JPanel(new BorderLayout(8, 0));
        input.setOpaque(false);
        txtBarang.putClientProperty("JTextField.placeholderText", "Nama barang");
        txtBarang.setPreferredSize(new Dimension(160, 36));
        spJumlah.setPreferredSize(new Dimension(70, 36));
        cbPlastik.setOpaque(false);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        kanan.add(spJumlah);
        kanan.add(cbPlastik);
        JButton tambah = Tema.tombolUtama("+ Tambah");
        tambah.addActionListener(e -> tambahBarang());
        kanan.add(tambah);
        input.add(txtBarang, BorderLayout.CENTER);
        input.add(kanan, BorderLayout.EAST);

        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.setOpaque(false);
        atas.add(Tema.redup("Pilih cepat:"), BorderLayout.NORTH);
        atas.add(cepat, BorderLayout.CENTER);
        atas.add(input, BorderLayout.SOUTH);
        tengah.add(atas, BorderLayout.NORTH);
        JScrollPane sp = TabelGaya.terapkan(tabel);
        sp.setPreferredSize(new Dimension(400, 200));
        tengah.add(sp, BorderLayout.CENTER);
        k.add(tengah, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        JPanel total = new JPanel(new GridLayout(2, 1));
        total.setOpaque(false);
        total.add(Tema.redup("Potensi sampah plastik dibawa naik"));
        total.add(lblTotalPlastik);
        bawah.add(total, BorderLayout.WEST);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        tombol.setOpaque(false);
        JButton hapus = Tema.tombolBiasa("Hapus barang");
        hapus.addActionListener(e -> hapusBarang());
        btnCheckIn.addActionListener(e -> checkIn());
        tombol.add(hapus);
        tombol.add(btnCheckIn);
        bawah.add(tombol, BorderLayout.EAST);
        k.add(bawah, BorderLayout.SOUTH);
        return k;
    }

    private void cekTiket() {
        try {
            tiket = controller.cariTiket(txtKode.getText());
        } catch (ValidasiException e) {
            tiket = null;
            Notifikasi.peringatan(this, e.getMessage());
        }
        tampilkanInfo();
    }

    private void tampilkanInfo() {
        panelInfo.removeAll();
        btnCheckIn.setEnabled(tiket != null && tiket.validasi());
        if (tiket == null) {
            panelInfo.add(Tema.redup("<html>Hasil pemeriksaan tiket akan tampil di sini.<br>"
                    + "Coba kode demo: <b>GK-DEMO-0001</b></html>"), BorderLayout.NORTH);
        } else {
            Reservasi r = tiket.getReservasi();
            String alasan = tiket.getAlasanTidakValid();
            JPanel status = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            status.setOpaque(false);
            status.add(new LabelStatus(alasan == null ? "BERHASIL" : "GAGAL",
                    alasan == null ? "TIKET VALID" : "TIDAK VALID"));
            if (alasan != null) {
                status.add(Tema.redup(alasan));
            }
            panelInfo.add(status, BorderLayout.NORTH);

            JPanel rinci = new JPanel(new GridLayout(0, 2, 12, 6));
            rinci.setOpaque(false);
            String[][] data = {
                {"Kode tiket", tiket.getKodeTiket()},
                {"Status tiket", tiket.getStatusTiket().toString()},
                {"Ketua", r.getKetua().getNama() + " (" + r.getKetua().getNoHp() + ")"},
                {"Jalur", TiketDialog.namaGunung(tiket) + " • " + r.getJalur().getNamaJalur()},
                {"Jadwal", Format.tanggal(r.getTanggalNaik()) + " - " + Format.tanggal(r.getTanggalTurun())},
                {"Rombongan", r.getJumlahAnggota() + " orang"}};
            for (String[] d : data) {
                rinci.add(Tema.redup(d[0]));
                JLabel v = new JLabel(d[1]);
                v.setFont(Tema.font(Font.BOLD, 13f));
                rinci.add(v);
            }
            JPanel anggota = new JPanel(new GridLayout(0, 1, 0, 2));
            anggota.setOpaque(false);
            anggota.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
            anggota.add(Tema.subjudul("Anggota"));
            for (AnggotaRombongan a : r.getDaftarAnggota()) {
                anggota.add(new JLabel("• " + a.getNama() + " - " + a.getUsia() + " th"));
            }
            JPanel tengah = new JPanel(new BorderLayout());
            tengah.setOpaque(false);
            tengah.add(rinci, BorderLayout.NORTH);
            tengah.add(anggota, BorderLayout.CENTER);
            panelInfo.add(tengah, BorderLayout.CENTER);
        }
        panelInfo.revalidate();
        panelInfo.repaint();
    }

    private void tambahBarang() {
        String nama = txtBarang.getText().trim();
        if (nama.isEmpty()) {
            Notifikasi.peringatan(this, "Isi nama barang terlebih dahulu.");
            return;
        }
        BarangBawaan b = new BarangBawaan(nama, (Integer) spJumlah.getValue(), cbPlastik.isSelected());
        barang.add(b);
        model.addRow(new Object[]{b.getNamaBarang(), b.getJumlah(), b.isSampahPlastik() ? "Ya" : "Tidak"});
        txtBarang.setText("");
        spJumlah.setValue(1);
        cbPlastik.setSelected(false);
        hitungTotal();
    }

    private void hapusBarang() {
        int i = tabel.getSelectedRow();
        if (i >= 0) {
            barang.remove(i);
            model.removeRow(i);
            hitungTotal();
        }
    }

    private void hitungTotal() {
        int total = 0;
        for (BarangBawaan b : barang) {
            if (b.isSampahPlastik()) {
                total += b.getJumlah();
            }
        }
        lblTotalPlastik.setText(total + " item");
    }

    private void checkIn() {
        if (tiket == null) {
            return;
        }
        if (barang.isEmpty() && !Notifikasi.konfirmasi(this, "Belum ada barang yang dicatat. Lanjutkan check-in?")) {
            return;
        }
        try {
            LogPendakian log = controller.checkIn(tiket, petugas, barang);
            Notifikasi.sukses(this, "Check-in berhasil pukul " + Format.waktu(log.getWaktuCheckIn()) + ".\n"
                    + "Potensi sampah plastik yang wajib dibawa turun: " + log.hitungSampahNaik() + " item.");
            frame.segarkan();
        } catch (ValidasiException e) {
            Notifikasi.peringatan(this, e.getMessage());
        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());
        }
    }
}
