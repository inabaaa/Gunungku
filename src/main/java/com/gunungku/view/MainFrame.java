package com.gunungku.view;

import com.gunungku.controller.SistemGunungKu;
import com.gunungku.model.Admin;
import com.gunungku.model.Gunung;
import com.gunungku.model.Pendaki;
import com.gunungku.model.Pengguna;
import com.gunungku.model.PetugasBasecamp;
import com.gunungku.model.Reservasi;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.Avatar;
import com.gunungku.view.komponen.IkonGaris;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * [Anggota 1 - Gracella] Jendela utama setelah login: sidebar menu + area konten.
 * Menu di sidebar diambil dari pengguna.getDaftarMenu() (polymorphism),
 * sehingga Pendaki, Admin, dan Petugas melihat menu yang berbeda.
 */
public class MainFrame extends JFrame {
    private final Pengguna pengguna;
    private final JPanel konten = new JPanel(new BorderLayout());
    private final JLabel lblLokasi = new JLabel();
    private final Map<String, TombolMenu> daftarTombol = new LinkedHashMap<>();
    private String halamanAktif;

    public MainFrame(Pengguna pengguna) {
        super("GunungKu - Sistem Reservasi Pendakian Gunung");
        this.pengguna = pengguna;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1320, 820);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        JPanel akar = new JPanel(new BorderLayout());
        akar.add(buatSidebar(), BorderLayout.WEST);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.add(buatHeader(), BorderLayout.NORTH);
        konten.setOpaque(false);
        kanan.add(konten, BorderLayout.CENTER);
        akar.add(kanan, BorderLayout.CENTER);
        setContentPane(akar);

        bukaHalaman(pengguna.getDaftarMenu()[0]);
    }

    public Pengguna getPengguna() {
        return pengguna;
    }

    // ===================== NAVIGASI =====================

    public void bukaHalaman(String menu) {
        halamanAktif = menu;
        for (Map.Entry<String, TombolMenu> e : daftarTombol.entrySet()) {
            e.getValue().setAktif(e.getKey().equals(menu));
        }
        lblLokasi.setText("GunungKu  /  " + menu);
        konten.removeAll();
        JComponent halaman = buatHalaman(menu);
        JScrollPane gulir = new JScrollPane(halaman);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getVerticalScrollBar().setUnitIncrement(18);
        gulir.getViewport().setBackground(Tema.latar());
        konten.add(gulir, BorderLayout.CENTER);
        konten.revalidate();
        konten.repaint();
    }

    /** Memuat ulang halaman yang sedang dibuka (dipakai setelah data berubah). */
    public void segarkan() {
        bukaHalaman(halamanAktif);
    }

    /**
     * Pemetaan nama menu -> halaman.
     * Setiap anggota menambahkan "case" untuk halaman fiturnya pada gilirannya.
     */
    private JComponent buatHalaman(String menu) {
        switch (menu) {
            // ---- Fitur 1 (Gracella) ----
            case "Beranda":
                return new BerandaPendakiPanel(this);
            // ---- Fitur 2 (Shafa) ----
            case "Dashboard":
                ((Admin) pengguna).lihatLaporanOkupansi();
                return new DashboardAdminPanel(this);
            case "Kelola Gunung":
                ((Admin) pengguna).kelolaGunung();
                return new KelolaGunungPanel(this);
            case "Kelola Banner Beranda":
                return new KelolaBannerPanel(this);
            case "Kuota Harian":
                ((Admin) pengguna).aturKuota();
                return new KuotaHarianPanel(this);
            case "Laporan Okupansi":
                return new LaporanOkupansiPanel(this);
            case "Jelajah Gunung":
                return new JelajahGunungPanel(this);
            // ---- Fitur 3 (Inaba) ----
            case "Reservasi Saya":
                return new ReservasiSayaPanel(this);
            // ---- Fitur 4 (Novena) ----
            case "Tiket Saya":
                return new TiketSayaPanel(this);
            // ---- Fitur 5 (Inaba) ----
            case "Check-in":
                return new CheckInPanel(this);
            case "Check-out":
                return new CheckOutPanel(this);
            case "Riwayat Pendakian":
                return new RiwayatPendakianPanel(this);
            default:
                return new PanelSegeraHadir(this, menu);
        }
    }

    // ============ JEMBATAN ANTAR FITUR (diisi sesuai giliran) ============

    /** Fitur 3 (Inaba): membuka form reservasi untuk gunung terpilih. */
    public void bukaFormReservasi(Gunung g) {
        if (!(pengguna instanceof Pendaki)) {
            return;
        }
        FormReservasiDialog dlg = new FormReservasiDialog(this, (Pendaki) pengguna, g);
        dlg.setVisible(true);
        Reservasi baru = dlg.getHasil();
        if (baru != null) {
            if (Notifikasi.konfirmasi(this, "Reservasi " + baru.getIdReservasi() + " berhasil dibuat.\n"
                    + "Total tagihan " + Format.rupiah(baru.getTotalBiaya()) + ". Bayar sekarang?")) {
                bukaPembayaran(baru);
            } else {
                bukaHalaman("Reservasi Saya");
            }
        }
    }

    /** Fitur 4 (Novena): membuka dialog pembayaran. */
    public void bukaPembayaran(Reservasi r) {
        PembayaranDialog dlg = new PembayaranDialog(this, r);
        dlg.setVisible(true);
        if (dlg.isBerhasil()) {
            bukaTiket(r);
            bukaHalaman("Tiket Saya");
        } else {
            segarkan();
        }
    }

    /** Fitur 4 (Novena): menampilkan tiket. */
    public void bukaTiket(Reservasi r) {
        if (r.getTiket() != null) {
            new TiketDialog(this, r.getTiket()).setVisible(true);
        }
    }

    // ===================== SIDEBAR & HEADER =====================

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, Tema.HIJAU_TUA, 0, getHeight(), new Color(0x0C2621)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 16, 18, 16));

        // Logo
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel("GunungKu");
        logo.setIcon(new IkonGaris("gunung", 26, Tema.JINGGA));
        logo.setIconTextGap(10);
        logo.setFont(Tema.font(Font.BOLD, 21f));
        logo.setForeground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 8, 22, 0));
        logo.setAlignmentX(LEFT_ALIGNMENT);
        atas.add(logo);

        // Kartu profil
        JPanel profil = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        profil.setOpaque(false);
        profil.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        profil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        profil.setAlignmentX(LEFT_ALIGNMENT);
        profil.add(new Avatar(pengguna.getInisial(), Tema.JINGGA, 40), BorderLayout.WEST);
        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        JLabel nama = new JLabel(pengguna.getNama());
        nama.setForeground(Color.WHITE);
        nama.setFont(Tema.font(Font.BOLD, 13f));
        JLabel peran = new JLabel(keteranganPeran());
        peran.setForeground(new Color(255, 255, 255, 150));
        peran.setFont(Tema.font(Font.PLAIN, 11.5f));
        info.add(nama);
        info.add(peran);
        profil.add(info, BorderLayout.CENTER);
        atas.add(profil);
        atas.add(Box.createVerticalStrut(22));

        JLabel menuLabel = new JLabel("MENU");
        menuLabel.setFont(Tema.font(Font.BOLD, 10.5f));
        menuLabel.setForeground(new Color(255, 255, 255, 110));
        menuLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 0));
        menuLabel.setAlignmentX(LEFT_ALIGNMENT);
        atas.add(menuLabel);

        // Tombol menu dari polymorphism getDaftarMenu()
        for (String menu : pengguna.getDaftarMenu()) {
            TombolMenu t = new TombolMenu(menu, IkonGaris.jenisUntukMenu(menu));
            t.addActionListener(e -> bukaHalaman(menu));
            daftarTombol.put(menu, t);
            atas.add(t);
            atas.add(Box.createVerticalStrut(4));
        }
        sidebar.add(atas, BorderLayout.NORTH);

        // Bawah: mode gelap & keluar
        JPanel bawah = new JPanel(new GridLayout(2, 1, 0, 4));
        bawah.setOpaque(false);
        TombolMenu mode = new TombolMenu(Tema.isGelap() ? "Mode Terang" : "Mode Gelap", "bulan");
        mode.addActionListener(e -> gantiMode());
        TombolMenu keluar = new TombolMenu("Keluar", "keluar");
        keluar.addActionListener(e -> keluar());
        bawah.add(mode);
        bawah.add(keluar);
        sidebar.add(bawah, BorderLayout.SOUTH);
        return sidebar;
    }

    private String keteranganPeran() {
        if (pengguna instanceof Admin) {
            return "Admin • " + ((Admin) pengguna).getKodeAdmin();
        } else if (pengguna instanceof PetugasBasecamp) {
            return "Petugas • " + ((PetugasBasecamp) pengguna).getNamaPos();
        }
        return "Pendaki";
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.garis()),
                BorderFactory.createEmptyBorder(14, 26, 14, 26)));
        header.setBackground(Tema.kartu());
        lblLokasi.setFont(Tema.font(Font.BOLD, 13f));
        lblLokasi.setForeground(Tema.teksRedup());
        header.add(lblLokasi, BorderLayout.WEST);
        JLabel tgl = new JLabel(Format.tanggalPanjang(LocalDate.now()), SwingConstants.RIGHT);
        tgl.setForeground(Tema.teksRedup());
        header.add(tgl, BorderLayout.EAST);
        return header;
    }

    private void gantiMode() {
        Tema.gantiMode();
        // Bangun ulang jendela agar semua warna kustom ikut berganti
        String aktif = halamanAktif;
        MainFrame baru = new MainFrame(pengguna);
        baru.setBounds(getBounds());
        baru.bukaHalaman(aktif);
        baru.setVisible(true);
        dispose();
    }

    private void keluar() {
        if (Notifikasi.konfirmasi(this, "Keluar dari akun " + pengguna.getNama() + "?")) {
            SistemGunungKu.getInstance().logout();
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }

    /** Tombol menu sidebar dengan penanda aktif berwarna jingga. */
    private static class TombolMenu extends JButton {
        private boolean aktif;

        TombolMenu(String teks, String ikon) {
            super(teks);
            setIcon(new IkonGaris(ikon, 18, new Color(255, 255, 255, 220)));
            setIconTextGap(12);
            setHorizontalAlignment(LEFT);
            setForeground(new Color(255, 255, 255, 220));
            setFont(Tema.font(Font.PLAIN, 13.5f));
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setAlignmentX(LEFT_ALIGNMENT);
            getModel().addChangeListener(e -> repaint());
        }

        void setAktif(boolean aktif) {
            this.aktif = aktif;
            setFont(Tema.font(aktif ? Font.BOLD : Font.PLAIN, 13.5f));
            setForeground(aktif ? Color.WHITE : new Color(255, 255, 255, 200));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (aktif) {
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Tema.JINGGA);
                g2.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
