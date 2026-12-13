package com.gunungku.view;

import com.gunungku.controller.ReservasiController;
import com.gunungku.exception.DatabaseException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.AnggotaRombongan;
import com.gunungku.model.Gunung;
import com.gunungku.model.Pendaki;
import com.gunungku.model.Reservasi;
import com.gunungku.model.StatusReservasi;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.KartuStatistik;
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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** [Anggota 3 - Inaba] Riwayat reservasi pendaki beserta aksi bayar, lihat tiket, dan batal. */
public class ReservasiSayaPanel extends Halaman {
    private final ReservasiController controller = new ReservasiController();
    private final List<Reservasi> data;
    private final DefaultTableModel model = TabelGaya.modelBacaSaja(
            "ID Reservasi", "Gunung • Jalur", "Tanggal Naik", "Tanggal Turun", "Pendaki", "Total", "Status");
    private final JTable tabel = new JTable(model);
    private final JPanel detail = new JPanel(new BorderLayout(0, 10));
    private final JButton btnBayar = Tema.tombolAksen("Bayar Sekarang");
    private final JButton btnTiket = Tema.tombolUtama("Lihat Tiket");
    private final JButton btnBatal = Tema.tombolBiasa("Batalkan");

    public ReservasiSayaPanel(MainFrame frame) {
        super(frame);
        JButton baru = Tema.tombolUtama("+ Reservasi Baru");
        baru.addActionListener(e -> frame.bukaHalaman("Jelajah Gunung"));
        setKepala("Reservasi Saya", "Riwayat pemesanan pendakian rombonganmu", baru);
        data = controller.reservasiPendaki((Pendaki) frame.getPengguna());

        int menunggu = 0;
        int lunas = 0;
        int selesai = 0;
        for (Reservasi r : data) {
            if (r.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN) {
                menunggu++;
            } else if (r.getStatus() == StatusReservasi.LUNAS) {
                lunas++;
            } else if (r.getStatus() == StatusReservasi.SELESAI) {
                selesai++;
            }
        }
        JPanel statistik = new JPanel(new GridLayout(1, 4, 16, 0));
        statistik.setOpaque(false);
        statistik.add(new KartuStatistik("Total reservasi", String.valueOf(data.size()), "sepanjang waktu", Tema.HIJAU, "R"));
        statistik.add(new KartuStatistik("Menunggu bayar", String.valueOf(menunggu), "segera selesaikan", Tema.JINGGA, "$"));
        statistik.add(new KartuStatistik("Siap mendaki", String.valueOf(lunas), "tiket sudah terbit", Tema.BIRU, "T"));
        statistik.add(new KartuStatistik("Selesai", String.valueOf(selesai), "pendakian tuntas", Tema.HIJAU_MUDA, "S"));

        PanelKartu kartuTabel = new PanelKartu(new BorderLayout(0, 12), 18);
        tabel.getColumnModel().getColumn(6).setCellRenderer(new LabelStatus.Renderer());
        TabelGaya.lebarKolom(tabel, 130, 230, 110, 110, 80, 100, 190);
        for (Reservasi r : data) {
            Gunung g = controller.gunungDari(r);
            model.addRow(new Object[]{r.getIdReservasi(), (g == null ? "-" : g.getNama()) + " • "
                + r.getJalur().getNamaJalur(), Format.tanggal(r.getTanggalNaik()), Format.tanggal(r.getTanggalTurun()),
                r.getJumlahAnggota() + " orang", Format.rupiah(r.getTotalBiaya()), r.getStatus()});
        }
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail();
            }
        });
        JScrollPane sp = TabelGaya.terapkan(tabel);
        sp.setPreferredSize(new Dimension(600, 280));
        kartuTabel.add(sp, BorderLayout.CENTER);

        PanelKartu kartuDetail = new PanelKartu(new BorderLayout(0, 12), 18);
        detail.setOpaque(false);
        kartuDetail.add(detail, BorderLayout.CENTER);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        aksi.add(btnBatal);
        aksi.add(btnTiket);
        aksi.add(btnBayar);
        kartuDetail.add(aksi, BorderLayout.SOUTH);
        btnBayar.addActionListener(e -> frame.bukaPembayaran(terpilih()));
        btnTiket.addActionListener(e -> frame.bukaTiket(terpilih()));
        btnBatal.addActionListener(e -> batalkan());

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(statistik, BorderLayout.NORTH);
        isi.add(kartuTabel, BorderLayout.CENTER);
        isi.add(kartuDetail, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);

        if (!data.isEmpty()) {
            tabel.setRowSelectionInterval(0, 0);
        }
        tampilkanDetail();
    }

    private Reservasi terpilih() {
        int i = tabel.getSelectedRow();
        return i < 0 ? null : data.get(i);
    }

    private void tampilkanDetail() {
        detail.removeAll();
        Reservasi r = terpilih();
        btnBayar.setVisible(r != null && r.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN);
        btnTiket.setVisible(r != null && r.getTiket() != null && r.getStatus() != StatusReservasi.DIBATALKAN);
        btnBatal.setVisible(r != null && r.bisaDibatalkan());
        if (r == null) {
            detail.add(Tema.redup(data.isEmpty() ? "Belum ada reservasi. Yuk mulai dari menu Jelajah Gunung!"
                    : "Pilih reservasi untuk melihat detail."), BorderLayout.CENTER);
        } else {
            JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            atas.setOpaque(false);
            atas.add(Tema.subjudul("Detail " + r.getIdReservasi()));
            atas.add(new LabelStatus(r.getStatus()));
            if (r.getTiket() != null) {
                atas.add(Tema.redup("Kode tiket: " + r.getTiket().getKodeTiket()));
            }
            detail.add(atas, BorderLayout.NORTH);
            JPanel daftar = new JPanel(new GridLayout(0, 2, 16, 4));
            daftar.setOpaque(false);
            for (AnggotaRombongan a : r.getDaftarAnggota()) {
                JLabel l = new JLabel("• " + a.getNama() + "  (" + a.getUsia() + " th, NIK " + a.getNik() + ")");
                daftar.add(l);
            }
            detail.add(daftar, BorderLayout.CENTER);
        }
        detail.revalidate();
        detail.repaint();
    }

    private void batalkan() {
        Reservasi r = terpilih();
        if (r == null || !Notifikasi.konfirmasi(this, "Batalkan reservasi " + r.getIdReservasi()
                + "? Kuota " + r.getJumlahAnggota() + " orang akan dikembalikan.")) {
            return;
        }
        try {
            controller.batalkan(r);
            Notifikasi.sukses(this, "Reservasi dibatalkan.");
            frame.segarkan();
        } catch (ValidasiException e) {
            Notifikasi.peringatan(this, e.getMessage());
        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());
        }
    }
}
