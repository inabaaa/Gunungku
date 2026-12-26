package com.gunungku.view;

import com.gunungku.controller.GunungController;
import com.gunungku.exception.DatabaseException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.Gunung;
import com.gunungku.model.JalurPendakian;
import com.gunungku.model.StatusGunung;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.LabelStatus;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.TabelGaya;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** [Anggota 2 - Shafa] CRUD gunung & jalur serta pengaturan status gunung. */
public class KelolaGunungPanel extends Halaman {
    private final GunungController controller = new GunungController();
    private final DefaultTableModel modelGunung =
            TabelGaya.modelBacaSaja("Nama", "Lokasi", "Ketinggian", "Jalur", "Status");
    private final DefaultTableModel modelJalur =
            TabelGaya.modelBacaSaja("Nama Jalur", "Kesulitan", "Estimasi", "Harga Tiket", "Kuota Default");
    private final JTable tblGunung = new JTable(modelGunung);
    private final JTable tblJalur = new JTable(modelJalur);
    private final JComboBox<StatusGunung> cbStatus = new JComboBox<>(StatusGunung.values());
    private final JLabel lblJalur = Tema.subjudul("Jalur pendakian");

    public KelolaGunungPanel(MainFrame frame) {
        super(frame);
        JButton tambah = Tema.tombolUtama("+ Tambah Gunung");
        tambah.addActionListener(e -> {
            FormGunungDialog d = new FormGunungDialog(frame, null);
            d.setVisible(true);
            if (d.isBerhasil()) {
                muatGunung();
                tblGunung.setRowSelectionInterval(modelGunung.getRowCount() - 1, modelGunung.getRowCount() - 1);
            }
        });
        setKepala("Kelola Gunung & Jalur", "Tambah, ubah, hapus data gunung dan jalur, serta buka/tutup gunung", tambah);

        JPanel isi = new JPanel(new GridLayout(2, 1, 0, 18));
        isi.setOpaque(false);
        isi.add(buatKartuGunung());
        isi.add(buatKartuJalur());
        add(isi, BorderLayout.CENTER);

        tblGunung.getColumnModel().getColumn(4).setCellRenderer(new LabelStatus.Renderer());
        TabelGaya.lebarKolom(tblGunung, 140, 260, 110, 80, 160);
        tblGunung.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                muatJalur();
            }
        });
        muatGunung();
        if (modelGunung.getRowCount() > 0) {
            tblGunung.setRowSelectionInterval(0, 0);
        }
    }

    private PanelKartu buatKartuGunung() {
        PanelKartu kartu = new PanelKartu(new BorderLayout(0, 12), 18);
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(Tema.subjudul("Daftar gunung"), BorderLayout.WEST);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        aksi.setOpaque(false);
        aksi.add(Tema.redup("Status:"));
        aksi.add(cbStatus);
        JButton terapkan = Tema.tombolAksen("Terapkan Status");
        terapkan.addActionListener(e -> ubahStatus());
        JButton ubah = Tema.tombolBiasa("Ubah");
        ubah.addActionListener(e -> ubahGunung());
        JButton hapus = Tema.tombolBiasa("Hapus");
        hapus.addActionListener(e -> hapusGunung());
        aksi.add(terapkan);
        aksi.add(ubah);
        aksi.add(hapus);
        atas.add(aksi, BorderLayout.EAST);
        kartu.add(atas, BorderLayout.NORTH);
        JScrollPane sp = TabelGaya.terapkan(tblGunung);
        sp.setPreferredSize(new Dimension(600, 250));
        kartu.add(sp, BorderLayout.CENTER);
        return kartu;
    }

    private PanelKartu buatKartuJalur() {
        PanelKartu kartu = new PanelKartu(new BorderLayout(0, 12), 18);
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(lblJalur, BorderLayout.WEST);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        aksi.setOpaque(false);
        JButton tambah = Tema.tombolUtama("+ Tambah Jalur");
        tambah.addActionListener(e -> tambahJalur());
        JButton ubah = Tema.tombolBiasa("Ubah");
        ubah.addActionListener(e -> ubahJalur());
        JButton hapus = Tema.tombolBiasa("Hapus");
        hapus.addActionListener(e -> hapusJalur());
        aksi.add(tambah);
        aksi.add(ubah);
        aksi.add(hapus);
        atas.add(aksi, BorderLayout.EAST);
        kartu.add(atas, BorderLayout.NORTH);
        JScrollPane sp = TabelGaya.terapkan(tblJalur);
        sp.setPreferredSize(new Dimension(600, 220));
        kartu.add(sp, BorderLayout.CENTER);
        return kartu;
    }

    private List<Gunung> daftar() {
        return controller.semuaGunung();
    }

    private Gunung gunungTerpilih() {
        int i = tblGunung.getSelectedRow();
        return i < 0 ? null : daftar().get(i);
    }

    private JalurPendakian jalurTerpilih() {
        Gunung g = gunungTerpilih();
        int i = tblJalur.getSelectedRow();
        return (g == null || i < 0) ? null : g.getDaftarJalur().get(i);
    }

    private void muatGunung() {
        int pilih = tblGunung.getSelectedRow();
        modelGunung.setRowCount(0);
        for (Gunung g : daftar()) {
            modelGunung.addRow(new Object[]{g.getNama(), g.getLokasi(), Format.angka(g.getKetinggianMdpl()) + " mdpl",
                g.getDaftarJalur().size() + " jalur", g.getStatus()});
        }
        if (pilih >= 0 && pilih < modelGunung.getRowCount()) {
            tblGunung.setRowSelectionInterval(pilih, pilih);
        }
        muatJalur();
    }

    private void muatJalur() {
        modelJalur.setRowCount(0);
        Gunung g = gunungTerpilih();
        if (g == null) {
            lblJalur.setText("Jalur pendakian");
            return;
        }
        lblJalur.setText("Jalur pendakian - " + g.getNama());
        cbStatus.setSelectedItem(g.getStatus());
        for (JalurPendakian j : g.getDaftarJalur()) {
            modelJalur.addRow(new Object[]{j.getNamaJalur(), j.getTingkatKesulitan(), j.getEstimasiJam() + " jam",
                Format.rupiah(j.getHargaTiket()), j.getKuotaDefault() + " orang"});
        }
    }

    private boolean pastikanGunung(Gunung g) {
        if (g == null) {
            Notifikasi.peringatan(this, "Pilih gunung pada tabel terlebih dahulu.");
            return false;
        }
        return true;
    }

    private void ubahStatus() {
        Gunung g = gunungTerpilih();
        if (!pastikanGunung(g)) {
            return;
        }
        StatusGunung s = (StatusGunung) cbStatus.getSelectedItem();
        try {
            controller.ubahStatus(g, s);
            muatGunung();
            Notifikasi.sukses(this, "Status " + g.getNama() + " sekarang: " + s + ".");
        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());
        }
    }

    private void ubahGunung() {
        Gunung g = gunungTerpilih();
        if (!pastikanGunung(g)) {
            return;
        }
        FormGunungDialog d = new FormGunungDialog(frame, g);
        d.setVisible(true);
        if (d.isBerhasil()) {
            muatGunung();
            frame.segarkan();
        }
    }

    private void hapusGunung() {
        Gunung g = gunungTerpilih();
        if (!pastikanGunung(g)) {
            return;
        }
        if (!Notifikasi.konfirmasi(this, "Hapus gunung " + g.getNama() + " beserta semua jalurnya?")) {
            return;
        }
        try {
            controller.hapusGunung(g);
            tblGunung.clearSelection();
            muatGunung();
        } catch (ValidasiException e) {
            Notifikasi.peringatan(this, e.getMessage());
        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());
        }
    }

    private void tambahJalur() {
        Gunung g = gunungTerpilih();
        if (!pastikanGunung(g)) {
            return;
        }
        FormJalurDialog d = new FormJalurDialog(frame, g, null);
        d.setVisible(true);
        if (d.isBerhasil()) {
            muatGunung();
        }
    }

    private void ubahJalur() {
        JalurPendakian j = jalurTerpilih();
        if (j == null) {
            Notifikasi.peringatan(this, "Pilih jalur pada tabel terlebih dahulu.");
            return;
        }
        FormJalurDialog d = new FormJalurDialog(frame, gunungTerpilih(), j);
        d.setVisible(true);
        if (d.isBerhasil()) {
            muatJalur();
        }
    }

    private void hapusJalur() {
        JalurPendakian j = jalurTerpilih();
        if (j == null) {
            Notifikasi.peringatan(this, "Pilih jalur pada tabel terlebih dahulu.");
            return;
        }
        if (!Notifikasi.konfirmasi(this, "Hapus jalur " + j.getNamaJalur() + "?")) {
            return;
        }
        try {
            controller.hapusJalur(gunungTerpilih(), j);
            muatGunung();
        } catch (ValidasiException e) {
            Notifikasi.peringatan(this, e.getMessage());
        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());
        }
    }
}
