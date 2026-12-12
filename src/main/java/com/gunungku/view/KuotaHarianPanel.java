package com.gunungku.view;

import com.gunungku.controller.GunungController;
import com.gunungku.exception.DatabaseException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.Gunung;
import com.gunungku.model.JalurPendakian;
import com.gunungku.model.KuotaHarian;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.BarOkupansi;
import com.gunungku.view.komponen.InputTanggal;
import com.gunungku.view.komponen.KartuStatistik;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.TabelGaya;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** [Anggota 2 - Shafa] Mengatur kuota maksimum per jalur per tanggal. */
public class KuotaHarianPanel extends Halaman {
    private static final int JUMLAH_HARI = 14;
    private final GunungController controller = new GunungController();
    private final JComboBox<Gunung> cbGunung = new JComboBox<>();
    private final JComboBox<JalurPendakian> cbJalur = new JComboBox<>();
    private final InputTanggal inTanggal = new InputTanggal(LocalDate.now());
    private final JSpinner spKuota = new JSpinner(new SpinnerNumberModel(100, 0, 10000, 5));
    private final KartuStatistik kMaks = new KartuStatistik("Kuota maksimum", "-", "orang", Tema.HIJAU, "M");
    private final KartuStatistik kTerpakai = new KartuStatistik("Terpakai", "-", "sudah reservasi", Tema.JINGGA, "T");
    private final KartuStatistik kSisa = new KartuStatistik("Sisa kuota", "-", "masih tersedia", Tema.BIRU, "S");
    private final BarOkupansi bar = new BarOkupansi(0);
    private final DefaultTableModel model =
            TabelGaya.modelBacaSaja("Tanggal", "Kuota Maks", "Terpakai", "Sisa", "Okupansi");
    private final JTable tabel = new JTable(model);

    public KuotaHarianPanel(MainFrame frame) {
        super(frame);
        setKepala("Kuota Harian", "Atur kuota berbeda untuk tanggal tertentu (misal libur panjang atau cuaca buruk)");

        for (Gunung g : controller.semuaGunung()) {
            cbGunung.addItem(g);
        }
        cbGunung.addActionListener(e -> isiJalur());
        cbJalur.addActionListener(e -> tampilkan());
        inTanggal.addChangeListener(e -> tampilkan());

        PanelKartu filter = new PanelKartu(new FlowLayout(FlowLayout.LEFT, 10, 0), 16);
        filter.add(Tema.redup("Gunung"));
        cbGunung.setPreferredSize(new Dimension(170, 36));
        filter.add(cbGunung);
        filter.add(Tema.redup("Jalur"));
        cbJalur.setPreferredSize(new Dimension(170, 36));
        filter.add(cbJalur);
        filter.add(Tema.redup("Tanggal"));
        inTanggal.setPreferredSize(new Dimension(140, 36));
        filter.add(inTanggal);
        filter.add(Tema.redup("Kuota baru"));
        spKuota.setPreferredSize(new Dimension(90, 36));
        filter.add(spKuota);
        JButton simpan = Tema.tombolUtama("Simpan Kuota");
        simpan.addActionListener(e -> simpan());
        filter.add(simpan);

        JPanel statistik = new JPanel(new GridLayout(1, 3, 16, 0));
        statistik.setOpaque(false);
        statistik.add(kMaks);
        statistik.add(kTerpakai);
        statistik.add(kSisa);

        PanelKartu kartuBar = new PanelKartu(new BorderLayout(14, 0), 16);
        kartuBar.add(Tema.subjudul("Okupansi"), BorderLayout.WEST);
        kartuBar.add(bar, BorderLayout.CENTER);

        PanelKartu kartuTabel = new PanelKartu(new BorderLayout(0, 12), 18);
        kartuTabel.add(DashboardAdminPanel.judulKartu("Kuota " + JUMLAH_HARI + " hari ke depan",
                "Klik baris untuk memilih tanggal"), BorderLayout.NORTH);
        tabel.getColumnModel().getColumn(4).setCellRenderer(new BarOkupansi.Renderer());
        TabelGaya.lebarKolom(tabel, 230, 100, 100, 100, 220);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int i = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && i >= 0) {
                inTanggal.setTanggal(LocalDate.now().plusDays(i));
            }
        });
        JScrollPane sp = TabelGaya.terapkan(tabel);
        sp.setPreferredSize(new Dimension(600, 330));
        kartuTabel.add(sp, BorderLayout.CENTER);

        JPanel atas = new JPanel(new BorderLayout(0, 16));
        atas.setOpaque(false);
        atas.add(filter, BorderLayout.NORTH);
        atas.add(statistik, BorderLayout.CENTER);
        atas.add(kartuBar, BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(atas, BorderLayout.NORTH);
        isi.add(kartuTabel, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
        isiJalur();
    }

    private void isiJalur() {
        cbJalur.removeAllItems();
        Gunung g = (Gunung) cbGunung.getSelectedItem();
        if (g != null) {
            for (JalurPendakian j : g.getDaftarJalur()) {
                cbJalur.addItem(j);
            }
        }
        tampilkan();
    }

    private void tampilkan() {
        JalurPendakian j = (JalurPendakian) cbJalur.getSelectedItem();
        model.setRowCount(0);
        if (j == null) {
            return;
        }
        KuotaHarian k = j.getKuota(inTanggal.getTanggal());
        kMaks.setNilai(Format.angka(k.getKuotaMaks()));
        kTerpakai.setNilai(Format.angka(k.getTerpakai()));
        kSisa.setNilai(Format.angka(k.hitungSisa()));
        spKuota.setValue(k.getKuotaMaks());
        bar.setPersen(k.hitungPersenOkupansi());
        for (int i = 0; i < JUMLAH_HARI; i++) {
            KuotaHarian h = j.getKuota(LocalDate.now().plusDays(i));
            model.addRow(new Object[]{Format.tanggalPanjang(h.getTanggal()), h.getKuotaMaks(), h.getTerpakai(),
                h.hitungSisa(), h.hitungPersenOkupansi()});
        }
        long idx = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), inTanggal.getTanggal());
        if (idx >= 0 && idx < JUMLAH_HARI) {
            tabel.setRowSelectionInterval((int) idx, (int) idx);
        }
    }

    private void simpan() {
        JalurPendakian j = (JalurPendakian) cbJalur.getSelectedItem();
        if (j == null) {
            Notifikasi.peringatan(this, "Pilih jalur terlebih dahulu.");
            return;
        }
        try {
            controller.aturKuota(j, inTanggal.getTanggal(), (Integer) spKuota.getValue());
            tampilkan();
            Notifikasi.sukses(this, "Kuota " + j.getNamaJalur() + " tanggal "
                    + Format.tanggal(inTanggal.getTanggal()) + " disimpan.");
        } catch (ValidasiException e) {
            Notifikasi.peringatan(this, e.getMessage());
        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());
        }
    }
}
