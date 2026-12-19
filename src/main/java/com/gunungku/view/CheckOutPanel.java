package com.gunungku.view;

import com.gunungku.controller.PendakianController;
import com.gunungku.exception.DatabaseException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.BarangBawaan;
import com.gunungku.model.LogPendakian;
import com.gunungku.model.PetugasBasecamp;
import com.gunungku.model.Reservasi;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.KartuStatistik;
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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** [Anggota 3 - Inaba] Mencatat rombongan turun dan memeriksa kesesuaian sampah. */
public class CheckOutPanel extends Halaman {
    private final PendakianController controller = new PendakianController();
    private final List<LogPendakian> data;
    private final DefaultTableModel model = TabelGaya.modelBacaSaja(
            "Kode Tiket", "Ketua", "Gunung • Jalur", "Check-in", "Pendaki", "Sampah Naik");
    private final JTable tabel = new JTable(model);
    private final JLabel lblDipilih = Tema.subjudul("Pilih rombongan pada tabel");
    private final JLabel lblBarang = Tema.redup(" ");
    private final JSpinner spSampah = new JSpinner(new SpinnerNumberModel(0, 0, 9999, 1));

    public CheckOutPanel(MainFrame frame) {
        super(frame);
        setKepala("Check-out Pendaki", "Rombongan yang sedang berada di jalur pendakian");
        data = controller.logSedangNaik();

        int pendaki = 0;
        int sampah = 0;
        for (LogPendakian l : data) {
            pendaki += l.getTiket().getReservasi().getJumlahAnggota();
            sampah += l.hitungSampahNaik();
        }
        JPanel statistik = new JPanel(new GridLayout(1, 3, 16, 0));
        statistik.setOpaque(false);
        statistik.add(new KartuStatistik("Rombongan di jalur", String.valueOf(data.size()), "belum check-out", Tema.BIRU, "R"));
        statistik.add(new KartuStatistik("Pendaki di jalur", String.valueOf(pendaki), "orang", Tema.HIJAU, "P"));
        statistik.add(new KartuStatistik("Potensi sampah plastik", String.valueOf(sampah), "item wajib dibawa turun",
                Tema.JINGGA, "S"));

        for (LogPendakian l : data) {
            Reservasi r = l.getTiket().getReservasi();
            model.addRow(new Object[]{l.getTiket().getKodeTiket(), r.getKetua().getNama(),
                TiketDialog.namaGunung(l.getTiket()) + " • " + r.getJalur().getNamaJalur(),
                Format.waktu(l.getWaktuCheckIn()), r.getJumlahAnggota() + " orang", l.hitungSampahNaik() + " item"});
        }
        tabel.getSelectionModel().addListSelectionListener(e -> tampilkanPilihan());
        TabelGaya.lebarKolom(tabel, 130, 140, 230, 150, 90, 100);

        PanelKartu kartuTabel = new PanelKartu(new BorderLayout(0, 12), 18);
        JScrollPane sp = TabelGaya.terapkan(tabel);
        sp.setPreferredSize(new Dimension(600, 300));
        kartuTabel.add(sp, BorderLayout.CENTER);

        PanelKartu kartuAksi = new PanelKartu(new BorderLayout(16, 6), 18);
        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        teks.add(lblDipilih);
        teks.add(lblBarang);
        kartuAksi.add(teks, BorderLayout.CENTER);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        aksi.add(Tema.redup("Sampah plastik dibawa turun:"));
        spSampah.setPreferredSize(new Dimension(90, 38));
        aksi.add(spSampah);
        JButton keluar = Tema.tombolUtama("Catat Check-out");
        keluar.addActionListener(e -> checkOut());
        aksi.add(keluar);
        kartuAksi.add(aksi, BorderLayout.EAST);

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(statistik, BorderLayout.NORTH);
        isi.add(kartuTabel, BorderLayout.CENTER);
        isi.add(kartuAksi, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);
        if (!data.isEmpty()) {
            tabel.setRowSelectionInterval(0, 0);
        } else {
            lblDipilih.setText("Tidak ada rombongan yang sedang mendaki.");
        }
    }

    private LogPendakian terpilih() {
        int i = tabel.getSelectedRow();
        return i < 0 ? null : data.get(i);
    }

    private void tampilkanPilihan() {
        LogPendakian l = terpilih();
        if (l == null) {
            return;
        }
        lblDipilih.setText(l.getTiket().getKodeTiket() + " - " + l.getTiket().getReservasi().getKetua().getNama());
        StringBuilder sb = new StringBuilder("Barang plastik: ");
        boolean ada = false;
        for (BarangBawaan b : l.getDaftarBarang()) {
            if (b.isSampahPlastik()) {
                sb.append(ada ? ", " : "").append(b.getNamaBarang()).append(" x").append(b.getJumlah());
                ada = true;
            }
        }
        lblBarang.setText(ada ? sb.toString() : "Tidak ada barang berpotensi sampah plastik.");
        spSampah.setValue(l.hitungSampahNaik());
    }

    private void checkOut() {
        LogPendakian l = terpilih();
        if (l == null) {
            Notifikasi.peringatan(this, "Pilih rombongan yang akan check-out.");
            return;
        }
        try {
            controller.checkOut(l, (PetugasBasecamp) frame.getPengguna(), (Integer) spSampah.getValue());
            int naik = l.hitungSampahNaik();
            if (l.sampahSesuai()) {
                Notifikasi.sukses(this, "Check-out tercatat. Sampah SESUAI (" + l.getSampahTurun() + " dari "
                        + naik + " item dibawa turun). Terima kasih telah menjaga gunung!");
            } else {
                Notifikasi.peringatan(this, "Check-out tercatat, tetapi sampah TIDAK SESUAI.\n"
                        + "Dibawa naik: " + naik + " item, dibawa turun: " + l.getSampahTurun()
                        + " item (kurang " + (naik - l.getSampahTurun()) + ").");
            }
            frame.segarkan();
        } catch (ValidasiException e) {
            Notifikasi.peringatan(this, e.getMessage());
        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());
        }
    }
}
