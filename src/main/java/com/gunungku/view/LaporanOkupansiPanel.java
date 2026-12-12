package com.gunungku.view;

import com.gunungku.controller.GunungController;
import com.gunungku.controller.GunungController.BarisOkupansi;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.BarOkupansi;
import com.gunungku.view.komponen.InputTanggal;
import com.gunungku.view.komponen.KartuStatistik;
import com.gunungku.view.komponen.LabelStatus;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.TabelGaya;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** [Anggota 2 - Shafa] Laporan okupansi semua jalur pada tanggal tertentu + ekspor CSV. */
public class LaporanOkupansiPanel extends Halaman {
    private final GunungController controller = new GunungController();
    private final InputTanggal inTanggal = new InputTanggal(LocalDate.now());
    private final DefaultTableModel model = TabelGaya.modelBacaSaja(
            "Gunung", "Jalur", "Status Gunung", "Kuota", "Terpakai", "Sisa", "Okupansi");
    private final JTable tabel = new JTable(model);
    private final KartuStatistik kKuota = new KartuStatistik("Total kuota", "-", "seluruh jalur", Tema.HIJAU, "K");
    private final KartuStatistik kTerpakai = new KartuStatistik("Total terpakai", "-", "pendaki terdaftar", Tema.JINGGA, "T");
    private final KartuStatistik kRata = new KartuStatistik("Okupansi", "-", "rata-rata tertimbang", Tema.MERAH, "%");
    private final KartuStatistik kPenuh = new KartuStatistik("Jalur hampir penuh", "-", "okupansi >= 85%", Tema.BIRU, "!");
    private List<BarisOkupansi> data;

    public LaporanOkupansiPanel(MainFrame frame) {
        super(frame);
        inTanggal.setPreferredSize(new Dimension(150, 38));
        inTanggal.addChangeListener(e -> muat());
        JButton ekspor = Tema.tombolBiasa("Ekspor CSV");
        ekspor.addActionListener(e -> eksporCsv());
        setKepala("Laporan Okupansi", "Perbandingan kuota maksimum dan jumlah pendaki per jalur", inTanggal, ekspor);

        JPanel statistik = new JPanel(new GridLayout(1, 4, 16, 0));
        statistik.setOpaque(false);
        statistik.add(kKuota);
        statistik.add(kTerpakai);
        statistik.add(kRata);
        statistik.add(kPenuh);

        PanelKartu kartu = new PanelKartu(new BorderLayout(0, 12), 18);
        tabel.getColumnModel().getColumn(2).setCellRenderer(new LabelStatus.Renderer());
        tabel.getColumnModel().getColumn(6).setCellRenderer(new BarOkupansi.Renderer());
        TabelGaya.lebarKolom(tabel, 130, 150, 150, 70, 80, 70, 200);
        JScrollPane sp = TabelGaya.terapkan(tabel);
        sp.setPreferredSize(new Dimension(600, 430));
        kartu.add(sp, BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(statistik, BorderLayout.NORTH);
        isi.add(kartu, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
        muat();
    }

    private void muat() {
        data = controller.laporanOkupansi(inTanggal.getTanggal());
        model.setRowCount(0);
        int maks = 0;
        int pakai = 0;
        int penuh = 0;
        for (BarisOkupansi b : data) {
            double persen = b.getKuota().hitungPersenOkupansi();
            model.addRow(new Object[]{b.getGunung().getNama(), b.getJalur().getNamaJalur(), b.getGunung().getStatus(),
                b.getKuota().getKuotaMaks(), b.getKuota().getTerpakai(), b.getKuota().hitungSisa(), persen});
            maks += b.getKuota().getKuotaMaks();
            pakai += b.getKuota().getTerpakai();
            if (persen >= 85) {
                penuh++;
            }
        }
        kKuota.setNilai(Format.angka(maks));
        kTerpakai.setNilai(Format.angka(pakai));
        kRata.setNilai(Format.persen(maks == 0 ? 0 : pakai * 100.0 / maks));
        kPenuh.setNilai(String.valueOf(penuh));
    }

    private void eksporCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("laporan-okupansi-" + inTanggal.getTanggal() + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try (PrintWriter w = new PrintWriter(fc.getSelectedFile(), StandardCharsets.UTF_8)) {
            w.println("Tanggal;Gunung;Jalur;Status;Kuota;Terpakai;Sisa;Okupansi(%)");
            for (BarisOkupansi b : data) {
                w.printf("%s;%s;%s;%s;%d;%d;%d;%.1f%n", inTanggal.getTanggal(), b.getGunung().getNama(),
                        b.getJalur().getNamaJalur(), b.getGunung().getStatus(), b.getKuota().getKuotaMaks(),
                        b.getKuota().getTerpakai(), b.getKuota().hitungSisa(), b.getKuota().hitungPersenOkupansi());
            }
            Notifikasi.sukses(this, "Laporan disimpan ke " + fc.getSelectedFile().getAbsolutePath());
        } catch (IOException e) {
            Notifikasi.galat(this, "Gagal menyimpan file: " + e.getMessage());
        }
    }
}
