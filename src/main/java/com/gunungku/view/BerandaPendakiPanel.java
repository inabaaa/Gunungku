package com.gunungku.view;

import com.gunungku.model.BannerBeranda;
import com.gunungku.controller.SistemGunungKu;
import com.gunungku.model.Gunung;
import com.gunungku.model.Pendaki;
import com.gunungku.model.Reservasi;
import com.gunungku.model.StatusReservasi;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.KartuStatistik;
import com.gunungku.view.komponen.LabelStatus;
import com.gunungku.view.komponen.LukisanGunung;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** [Anggota 1 - Gracella] Beranda pendaki: sapaan, ringkasan, dan pendakian terdekat. */
public class BerandaPendakiPanel extends Halaman {

    public BerandaPendakiPanel(MainFrame frame) {
        super(frame);
        Pendaki p = (Pendaki) frame.getPengguna();

        int aktif = 0;
        int menunggu = 0;
        int selesai = 0;
        double belanja = 0;
        Reservasi terdekat = null;
        for (Reservasi r : p.getRiwayatReservasi()) {
            StatusReservasi s = r.getStatus();
            if (s == StatusReservasi.MENUNGGU_PEMBAYARAN) {
                menunggu++;
            }
            if (s == StatusReservasi.LUNAS || s == StatusReservasi.MENUNGGU_PEMBAYARAN) {
                aktif++;
                if (!r.getTanggalTurun().isBefore(LocalDate.now())
                        && (terdekat == null || r.getTanggalNaik().isBefore(terdekat.getTanggalNaik()))) {
                    terdekat = r;
                }
            }
            if (s == StatusReservasi.SELESAI) {
                selesai++;
            }
            if (s == StatusReservasi.LUNAS || s == StatusReservasi.SELESAI) {
                belanja += r.getTotalBiaya();
            }
        }

        JPanel isi = new JPanel(new BorderLayout(0, 18));
        isi.setOpaque(false);
        isi.add(buatHero(p), BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 18));
        tengah.setOpaque(false);
        JPanel statistik = new JPanel(new GridLayout(1, 4, 16, 0));
        statistik.setOpaque(false);
        statistik.add(new KartuStatistik("Reservasi aktif", String.valueOf(aktif), "akan datang", Tema.HIJAU, "R"));
        statistik.add(new KartuStatistik("Menunggu bayar", String.valueOf(menunggu), "perlu diselesaikan", Tema.JINGGA, "$"));
        statistik.add(new KartuStatistik("Pendakian selesai", String.valueOf(selesai), "puncak tercapai", Tema.BIRU, "P"));
        statistik.add(new KartuStatistik("Total pembayaran", Format.rupiah(belanja), "tiket lunas", Tema.MERAH, "Rp"));
        tengah.add(statistik, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new GridBagLayout());
        bawah.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.weightx = 0.5;
        c.insets = new Insets(0, 0, 0, 16);
        bawah.add(buatTerdekat(terdekat), c);
        c.gridx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        bawah.add(buatRekomendasi(), c);
        tengah.add(bawah, BorderLayout.CENTER);
        isi.add(tengah, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
    }
    
    private JPanel buatHero(Pendaki p) {
        BannerBeranda banner = SistemGunungKu.getInstance()
                .getBannerBeranda();

        LukisanGunung hero = new LukisanGunung(
                "Beranda" + p.getNama(),
                new BorderLayout()
        );
        
        if (banner != null && banner.getFotoPath() != null) {
        hero.setFoto(banner.getFotoPath());
        }
        
        hero.setPreferredSize(new Dimension(800, 190));
        hero.setSudutPenuh(20);
        hero.setBayangan(true);
        hero.setBorder(BorderFactory.createEmptyBorder(30, 32, 26, 32));

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));

        String judul = banner != null
                ? banner.getJudul()
                : "Selamat Datang di GunungKu!";
        
        String deskripsi = banner != null
                ? banner.getDeskripsi()
                : "Temukan pengalaman pendakian terbaikmu.";

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Tema.font(Font.BOLD, 28f));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblDeskripsi = new JLabel(deskripsi);
        lblDeskripsi.setFont(Tema.font(Font.PLAIN, 15f));
        lblDeskripsi.setForeground(new Color(255, 255, 255, 220));

        teks.add(lblJudul);
        teks.add(javax.swing.Box.createVerticalStrut(6));
        teks.add(lblDeskripsi);
        teks.add(javax.swing.Box.createVerticalStrut(16));

        JButton cari = Tema.tombolAksen("Jelajah Gunung");
        cari.addActionListener(e ->
                frame.bukaHalaman("Jelajah Gunung")
        );
        
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tombol.setOpaque(false);
        tombol.setAlignmentX(LEFT_ALIGNMENT);
        tombol.add(cari);

        lblJudul.setAlignmentX(LEFT_ALIGNMENT);
        lblDeskripsi.setAlignmentX(LEFT_ALIGNMENT);

        teks.add(tombol);

        hero.add(teks, BorderLayout.WEST);

        return hero;
    }


    private JPanel buatTerdekat(Reservasi r) {
        PanelKartu k = new PanelKartu(new BorderLayout(0, 14), 20);
        k.add(DashboardAdminPanel.judulKartu("Pendakian terdekat", "Jangan lupa cek perlengkapan"), BorderLayout.NORTH);
        if (r == null) {
            k.add(Tema.redup("Belum ada jadwal pendakian. Yuk pesan tiket!"), BorderLayout.CENTER);
            return k;
        }
        Gunung g = SistemGunungKu.getInstance().cariGunungDariJalur(r.getJalur());
        JPanel info = new JPanel(new BorderLayout(16, 0));
        info.setOpaque(false);
        long hari = ChronoUnit.DAYS.between(LocalDate.now(), r.getTanggalNaik());
        JLabel hitung = new JLabel(hari <= 0 ? "Hari ini" : "H-" + hari, JLabel.CENTER);
        hitung.setFont(Tema.font(Font.BOLD, 22f));
        hitung.setForeground(Color.WHITE);
        hitung.setOpaque(true);
        hitung.setBackground(Tema.JINGGA);
        hitung.setPreferredSize(new Dimension(100, 90));
        info.add(hitung, BorderLayout.WEST);
        JPanel teks = new JPanel(new GridLayout(4, 1, 0, 2));
        teks.setOpaque(false);
        JLabel nama = new JLabel((g == null ? "" : g.getNama()) + " via " + r.getJalur().getNamaJalur());
        nama.setFont(Tema.font(Font.BOLD, 16f));
        teks.add(nama);
        teks.add(Tema.redup(Format.tanggalPanjang(r.getTanggalNaik())));
        teks.add(Tema.redup(r.getJumlahAnggota() + " pendaki • " + Format.rupiah(r.getTotalBiaya())));
        JPanel s = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        s.setOpaque(false);
        s.add(new LabelStatus(r.getStatus()));
        teks.add(s);
        info.add(teks, BorderLayout.CENTER);
        JPanel atasInfo = new JPanel(new BorderLayout());
        atasInfo.setOpaque(false);
        atasInfo.add(info, BorderLayout.NORTH);
        k.add(atasInfo, BorderLayout.CENTER);

        JButton aksi;
        if (r.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN) {
            aksi = Tema.tombolAksen("Bayar Sekarang");
            aksi.addActionListener(e -> frame.bukaPembayaran(r));
        } else {
            aksi = Tema.tombolUtama("Lihat Tiket");
            aksi.addActionListener(e -> frame.bukaTiket(r));
        }
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bawah.setOpaque(false);
        bawah.add(aksi);
        k.add(bawah, BorderLayout.SOUTH);
        return k;
    }

    private JPanel buatRekomendasi() {
        PanelKartu k = new PanelKartu(new BorderLayout(0, 12), 20);
        k.add(DashboardAdminPanel.judulKartu("Gunung yang sedang dibuka", "Kuota terbatas, pesan lebih awal"),
                BorderLayout.NORTH);
        JPanel daftar = new JPanel(new GridLayout(0, 1, 0, 8));
        daftar.setOpaque(false);
        int n = 0;
        for (Gunung g : SistemGunungKu.getInstance().getDaftarGunung()) {
            if (!g.isBuka() || g.getDaftarJalur().isEmpty() || n >= 3) {
                continue;
            }
            n++;
            JPanel baris = new JPanel(new BorderLayout(12, 0));
            baris.setOpaque(false);
            LukisanGunung mini = new LukisanGunung(g.getNama());
            mini.setPreferredSize(new Dimension(64, 44));
            mini.setTampilSalju(false);
            mini.setFoto(g.getFotoPath());
            baris.add(mini, BorderLayout.WEST);
            JPanel teks = new JPanel(new GridLayout(2, 1));
            teks.setOpaque(false);
            JLabel nama = new JLabel(g.getNama());
            nama.setFont(Tema.font(Font.BOLD, 13.5f));
            teks.add(nama);
            teks.add(Tema.redup(Format.angka(g.getKetinggianMdpl()) + " mdpl • mulai "
                    + Format.rupiah(g.getHargaTermurah())));
            baris.add(teks, BorderLayout.CENTER);
            JButton pesan = Tema.tombolBiasa("Pesan");
            pesan.addActionListener(e -> frame.bukaFormReservasi(g));
            JPanel wadahPesan = new JPanel(new java.awt.GridBagLayout());
            wadahPesan.setOpaque(false);
            wadahPesan.add(pesan);
            baris.add(wadahPesan, BorderLayout.EAST);
            daftar.add(baris);
        }
        k.add(daftar, BorderLayout.CENTER);
        JLabel tips = new JLabel("<html><div style='width:360px'><b>Tips:</b> semua kemasan plastik yang kamu "
                + "bawa naik akan dicatat petugas dan dicek saat turun. Bawa kantong sampah sendiri ya!</div></html>");
        tips.setForeground(Tema.teksRedup());
        k.add(tips, BorderLayout.SOUTH);
        return k;
    }
}
