package com.gunungku.view;

import com.gunungku.controller.GunungController;
import com.gunungku.controller.GunungController.BarisOkupansi;
import com.gunungku.model.Gunung;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.GrafikOkupansi;
import com.gunungku.view.komponen.KartuStatistik;
import com.gunungku.view.komponen.LabelStatus;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** [Anggota 2 - Shafa] Ringkasan operasional untuk admin. */
public class DashboardAdminPanel extends Halaman {
    private final GunungController controller = new GunungController();

    public DashboardAdminPanel(MainFrame frame) {
        super(frame);
        JButton kelola = Tema.tombolUtama("Kelola Gunung");
        kelola.addActionListener(e -> frame.bukaHalaman("Kelola Gunung"));
        setKepala("Halo, " + frame.getPengguna().getNama(), "Ringkasan operasional pendakian hari ini", kelola);

        LocalDate hariIni = LocalDate.now();
        List<Gunung> gunung = controller.semuaGunung();
        List<BarisOkupansi> laporan = controller.laporanOkupansi(hariIni);
        int buka = 0;
        for (Gunung g : gunung) {
            if (g.isBuka()) {
                buka++;
            }
        }
        int totalMaks = 0;
        int totalTerpakai = 0;
        for (BarisOkupansi b : laporan) {
            totalMaks += b.getKuota().getKuotaMaks();
            totalTerpakai += b.getKuota().getTerpakai();
        }
        double rata = totalMaks == 0 ? 0 : totalTerpakai * 100.0 / totalMaks;

        JPanel isi = new JPanel(new BorderLayout(0, 18));
        isi.setOpaque(false);

        JPanel statistik = new JPanel(new GridLayout(1, 4, 16, 0));
        statistik.setOpaque(false);
        statistik.add(new KartuStatistik("Gunung terdaftar", String.valueOf(gunung.size()),
                buka + " sedang dibuka", Tema.HIJAU, "G"));
        statistik.add(new KartuStatistik("Jalur pendakian", String.valueOf(controller.jumlahJalur()),
                "di seluruh gunung", Tema.BIRU, "J"));
        statistik.add(new KartuStatistik("Pendaki hari ini", Format.angka(totalTerpakai),
                "dari kuota " + Format.angka(totalMaks), Tema.JINGGA, "P"));
        statistik.add(new KartuStatistik("Okupansi rata-rata", Format.persen(rata),
                "seluruh jalur hari ini", Tema.MERAH, "%"));
        isi.add(statistik, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new GridBagLayout());
        bawah.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 16);

        PanelKartu kartuGrafik = new PanelKartu(new BorderLayout(0, 14), 20);
        kartuGrafik.add(judulKartu("Okupansi jalur hari ini", Format.tanggalPanjang(hariIni)), BorderLayout.NORTH);
        GrafikOkupansi grafik = new GrafikOkupansi();
        for (BarisOkupansi b : laporan) {
            grafik.tambah(b.getGunung().getNama() + " - " + b.getJalur().getNamaJalur(),
                    b.getKuota().getTerpakai(), b.getKuota().getKuotaMaks());
        }
        kartuGrafik.add(grafik, BorderLayout.CENTER);
        c.gridx = 0;
        c.weightx = 0.62;
        bawah.add(kartuGrafik, c);

        PanelKartu kartuStatus = new PanelKartu(new BorderLayout(0, 14), 20);
        kartuStatus.add(judulKartu("Status gunung", "Atur di menu Kelola Gunung"), BorderLayout.NORTH);
        JPanel daftar = new JPanel();
        daftar.setOpaque(false);
        daftar.setLayout(new BoxLayout(daftar, BoxLayout.Y_AXIS));
        for (Gunung g : gunung) {
            JPanel baris = new JPanel(new BorderLayout());
            baris.setOpaque(false);
            baris.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.garis()),
                    BorderFactory.createEmptyBorder(9, 0, 9, 0)));
            JPanel teks = new JPanel(new GridLayout(2, 1));
            teks.setOpaque(false);
            JLabel nama = new JLabel(g.getNama());
            nama.setFont(Tema.font(java.awt.Font.BOLD, 13f));
            teks.add(nama);
            teks.add(Tema.redup(Format.angka(g.getKetinggianMdpl()) + " mdpl • " + g.getLokasi()));
            baris.add(teks, BorderLayout.CENTER);
            JPanel lencana = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 6));
            lencana.setOpaque(false);
            lencana.add(new LabelStatus(g.getStatus()));
            baris.add(lencana, BorderLayout.EAST);
            daftar.add(baris);
        }
        kartuStatus.add(daftar, BorderLayout.CENTER);
        c.gridx = 1;
        c.weightx = 0.38;
        c.insets = new Insets(0, 0, 0, 0);
        bawah.add(kartuStatus, c);

        isi.add(bawah, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
    }

    static JPanel judulKartu(String judul, String sub) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setOpaque(false);
        p.add(Tema.subjudul(judul));
        p.add(Tema.redup(sub));
        return p;
    }
}
