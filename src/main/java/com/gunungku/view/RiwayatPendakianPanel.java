package com.gunungku.view;

import com.gunungku.controller.PendakianController;
import com.gunungku.model.LogPendakian;
import com.gunungku.model.Reservasi;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.KartuStatistik;
import com.gunungku.view.komponen.LabelStatus;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.TabelGaya;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** [Anggota 3 - Inaba] Riwayat log pendakian dan kepatuhan membawa turun sampah. */
public class RiwayatPendakianPanel extends Halaman {

    public RiwayatPendakianPanel(MainFrame frame) {
        super(frame);
        setKepala("Riwayat Pendakian", "Semua catatan check-in dan check-out");
        List<LogPendakian> data = new PendakianController().semuaLog();

        DefaultTableModel model = TabelGaya.modelBacaSaja("Kode Tiket", "Ketua", "Jalur", "Check-in", "Check-out",
                "Sampah Naik", "Sampah Turun", "Kesesuaian");
        int selesai = 0;
        int sesuai = 0;
        int totalTurun = 0;
        for (LogPendakian l : data) {
            Reservasi r = l.getTiket().getReservasi();
            String status;
            String label;
            if (l.isSedangNaik()) {
                status = "SEDANG_NAIK";
                label = "Sedang Naik";
            } else {
                selesai++;
                totalTurun += l.getSampahTurun();
                if (l.sampahSesuai()) {
                    sesuai++;
                    status = "SESUAI";
                    label = "Sesuai";
                } else {
                    status = "TIDAK_SESUAI";
                    label = "Tidak Sesuai";
                }
            }
            model.addRow(new Object[]{l.getTiket().getKodeTiket(), r.getKetua().getNama(),
                TiketDialog.namaGunung(l.getTiket()) + " • " + r.getJalur().getNamaJalur(),
                Format.waktu(l.getWaktuCheckIn()), Format.waktu(l.getWaktuCheckOut()), l.hitungSampahNaik(),
                l.isSedangNaik() ? "-" : String.valueOf(l.getSampahTurun()), new String[]{status, label}});
        }

        JPanel statistik = new JPanel(new GridLayout(1, 3, 16, 0));
        statistik.setOpaque(false);
        statistik.add(new KartuStatistik("Total pendakian", String.valueOf(data.size()),
                selesai + " sudah turun", Tema.HIJAU, "L"));
        statistik.add(new KartuStatistik("Kepatuhan sampah", selesai == 0 ? "-" : Format.persen(sesuai * 100.0 / selesai),
                sesuai + " rombongan sesuai", Tema.HIJAU_MUDA, "%"));
        statistik.add(new KartuStatistik("Sampah dibawa turun", String.valueOf(totalTurun), "item plastik",
                Tema.JINGGA, "S"));

        JTable tabel = new JTable(model);
        tabel.getColumnModel().getColumn(7).setCellRenderer((t, v, sel, f, row, col) -> {
            String[] s = (String[]) v;
            JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 7));
            p.setBackground(sel ? t.getSelectionBackground() : t.getBackground());
            p.add(new LabelStatus(s[0], s[1]));
            return p;
        });
        TabelGaya.lebarKolom(tabel, 130, 120, 200, 150, 150, 90, 100, 130);
        PanelKartu kartu = new PanelKartu(new BorderLayout(), 18);
        JScrollPane sp = TabelGaya.terapkan(tabel);
        sp.setPreferredSize(new Dimension(600, 420));
        kartu.add(sp);

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(statistik, BorderLayout.NORTH);
        isi.add(kartu, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
    }
}
