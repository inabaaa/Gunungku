package com.gunungku.view;

import com.gunungku.controller.PembayaranController;
import com.gunungku.controller.SistemGunungKu;
import com.gunungku.exception.DatabaseException;
import com.gunungku.exception.PembayaranException;
import com.gunungku.model.EWallet;
import com.gunungku.model.Gunung;
import com.gunungku.model.MetodePembayaran;
import com.gunungku.model.Pembayaran;
import com.gunungku.model.Reservasi;
import com.gunungku.model.TransferBank;
import com.gunungku.model.Tunai;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;

/** [Anggota 4 - Novena] Dialog pembayaran dengan 3 metode (polymorphism MetodePembayaran). */
public class PembayaranDialog extends JDialog {
    private final PembayaranController controller = new PembayaranController();
    private final Reservasi reservasi;
    private boolean berhasil;

    private final CardLayout kartuMetode = new CardLayout();
    private final JPanel panelMetode = new JPanel(kartuMetode);
    private String metodeAktif = "Transfer Bank";

    // Transfer bank
    private final JComboBox<String> cbBank = new JComboBox<>(new String[]{"BCA", "BNI", "BRI", "Mandiri", "BSI"});
    private final JTextField txtRekening = new JTextField();
    // E-Wallet
    private final JComboBox<String> cbWallet = new JComboBox<>(new String[]{"GoPay", "OVO", "DANA", "ShopeePay"});
    private final JTextField txtNoWallet = new JTextField();
    private final JSpinner spSaldo = new JSpinner(new SpinnerNumberModel(500000, 0, 100_000_000, 50000));
    // Tunai
    private final JComboBox<String> cbLoket = new JComboBox<>(new String[]{"LKT-01", "LKT-02", "LKT-03"});
    private final JSpinner spUang;
    private final JLabel lblKembalian = Tema.redup("Kembalian: Rp 0");

    public PembayaranDialog(Window induk, Reservasi reservasi) {
        super(induk, "Pembayaran " + reservasi.getIdReservasi(), ModalityType.APPLICATION_MODAL);
        this.reservasi = reservasi;
        double total = reservasi.getTotalBiaya();
        spUang = new JSpinner(new SpinnerNumberModel((int) Math.ceil(total / 50000.0) * 50000, 0, 100_000_000, 10000));

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.weightx = 0.4;
        c.insets = new Insets(0, 0, 0, 16);
        isi.add(buatTagihan(), c);
        c.gridx = 1;
        c.weightx = 0.6;
        c.insets = new Insets(0, 0, 0, 0);
        isi.add(buatPilihanMetode(), c);
        setContentPane(isi);

        txtNoWallet.setText(reservasi.getKetua().getNoHp());
        spUang.addChangeListener(e -> hitungKembalian());
        hitungKembalian();
        setSize(900, 560);
        setLocationRelativeTo(induk);
    }

    public boolean isBerhasil() {
        return berhasil;
    }

    private JPanel buatTagihan() {
        JPanel k = new JPanel(new BorderLayout(0, 16)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new java.awt.GradientPaint(0, 0, Tema.HIJAU_TUA, getWidth(), getHeight(), Tema.HIJAU));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        k.setOpaque(false);
        k.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        JLabel judul = new JLabel("Total tagihan");
        judul.setForeground(new Color(255, 255, 255, 190));
        JLabel total = new JLabel(Format.rupiah(reservasi.getTotalBiaya()));
        total.setFont(Tema.font(Font.BOLD, 30f));
        total.setForeground(Color.WHITE);
        JPanel atas = new JPanel(new GridLayout(2, 1));
        atas.setOpaque(false);
        atas.add(judul);
        atas.add(total);
        k.add(atas, BorderLayout.NORTH);

        Gunung g = SistemGunungKu.getInstance().cariGunungDariJalur(reservasi.getJalur());
        JPanel rinci = new JPanel(new GridLayout(0, 1, 0, 4));
        rinci.setOpaque(false);
        String[][] baris = {
            {"ID Reservasi", reservasi.getIdReservasi()},
            {"Gunung", g == null ? "-" : g.getNama()},
            {"Jalur", reservasi.getJalur().getNamaJalur()},
            {"Tanggal", Format.tanggal(reservasi.getTanggalNaik()) + " - " + Format.tanggal(reservasi.getTanggalTurun())},
            {"Rombongan", reservasi.getJumlahAnggota() + " x " + Format.rupiah(reservasi.getJalur().getHargaTiket())}};
        for (String[] b : baris) {
            JLabel l1 = new JLabel(b[0]);
            l1.setForeground(new Color(255, 255, 255, 160));
            l1.setFont(Tema.font(Font.PLAIN, 11.5f));
            JLabel l2 = new JLabel(b[1]);
            l2.setForeground(Color.WHITE);
            l2.setFont(Tema.font(Font.BOLD, 13.5f));
            rinci.add(l1);
            rinci.add(l2);
        }
        k.add(rinci, BorderLayout.CENTER);
        JLabel catatan = new JLabel("<html>Pembayaran pada aplikasi ini adalah simulasi.</html>");
        catatan.setForeground(new Color(255, 255, 255, 150));
        catatan.setFont(Tema.font(Font.PLAIN, 11f));
        k.add(catatan, BorderLayout.SOUTH);
        return k;
    }

    private JPanel buatPilihanMetode() {
        PanelKartu k = new PanelKartu(new BorderLayout(0, 16), 20);
        k.add(Tema.subjudul("Pilih metode pembayaran"), BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 16));
        tengah.setOpaque(false);
        JPanel pilihan = new JPanel(new GridLayout(1, 3, 10, 0));
        pilihan.setOpaque(false);
        ButtonGroup grup = new ButtonGroup();
        String[][] metode = {{"Transfer Bank", "BCA, BNI, BRI"}, {"E-Wallet", "GoPay, OVO, DANA"},
            {"Tunai", "Bayar di loket"}};
        for (String[] m : metode) {
            KartuPilihan t = new KartuPilihan(m[0], m[1]);
            t.addActionListener(e -> {
                metodeAktif = m[0];
                kartuMetode.show(panelMetode, m[0]);
            });
            grup.add(t);
            pilihan.add(t);
            if (m[0].equals(metodeAktif)) {
                t.setSelected(true);
            }
        }
        tengah.add(pilihan, BorderLayout.NORTH);

        panelMetode.setOpaque(false);
        panelMetode.add(diAtas(form(new String[]{"Bank", "Nomor rekening pengirim"}, cbBank, txtRekening)),
                "Transfer Bank");
        panelMetode.add(diAtas(form(new String[]{"Penyedia", "Nomor HP akun", "Saldo e-wallet (simulasi)"},
                cbWallet, txtNoWallet, spSaldo)), "E-Wallet");
        JPanel tunai = form(new String[]{"Kode loket", "Uang diterima (Rp)"}, cbLoket, spUang);
        tunai.add(lblKembalian);
        panelMetode.add(diAtas(tunai), "Tunai");
        txtRekening.putClientProperty("JTextField.placeholderText", "10-16 digit angka");
        tengah.add(panelMetode, BorderLayout.CENTER);
        k.add(tengah, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new BorderLayout(10, 0));
        tombol.setOpaque(false);
        JButton batal = Tema.tombolBiasa("Nanti saja");
        batal.addActionListener(e -> dispose());
        JButton bayar = Tema.tombolAksen("Bayar " + Format.rupiah(reservasi.getTotalBiaya()));
        bayar.setPreferredSize(new Dimension(220, 44));
        bayar.addActionListener(e -> bayar());
        tombol.add(batal, BorderLayout.WEST);
        tombol.add(bayar, BorderLayout.EAST);
        k.add(tombol, BorderLayout.SOUTH);
        return k;
    }

    private JPanel form(String[] label, JComponent... input) {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 6));
        p.setOpaque(false);
        for (int i = 0; i < label.length; i++) {
            p.add(Tema.redup(label[i]));
            input[i].setPreferredSize(new Dimension(200, 36));
            p.add(input[i]);
        }
        return p;
    }

    /** Membungkus panel agar tidak melar memenuhi tinggi (menempel di atas). */
    private static JPanel diAtas(JPanel p) {
        JPanel wadah = new JPanel(new BorderLayout());
        wadah.setOpaque(false);
        wadah.add(p, BorderLayout.NORTH);
        return wadah;
    }

    private void hitungKembalian() {
        double uang = ((Number) spUang.getValue()).doubleValue();
        Tunai t = new Tunai("-", uang);
        lblKembalian.setText("Kembalian: " + Format.rupiah(t.hitungKembalian(reservasi.getTotalBiaya())));
    }

    /** Membuat objek metode sesuai pilihan -> polymorphism saat prosesBayar() dipanggil. */
    private MetodePembayaran buatMetode() {
        switch (metodeAktif) {
            case "E-Wallet":
                return new EWallet((String) cbWallet.getSelectedItem(), txtNoWallet.getText().trim(),
                        ((Number) spSaldo.getValue()).doubleValue());
            case "Tunai":
                return new Tunai((String) cbLoket.getSelectedItem(), ((Number) spUang.getValue()).doubleValue());
            default:
                return new TransferBank((String) cbBank.getSelectedItem(), txtRekening.getText().trim());
        }
    }

    private void bayar() {
        try {
            Pembayaran p = controller.bayar(reservasi, buatMetode());
            berhasil = true;
            JTextArea bukti = new JTextArea(p.getBuktiTeks());
            bukti.setEditable(false);
            bukti.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            bukti.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            javax.swing.JOptionPane.showMessageDialog(this, new JScrollPane(bukti),
                    "Pembayaran Berhasil", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (PembayaranException e) {
            Notifikasi.peringatan(this, "Pembayaran gagal: " + e.getMessage());
        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());
        }
    }

    /** Tombol pilihan metode berbentuk kartu. */
    private static class KartuPilihan extends JToggleButton {
        KartuPilihan(String judul, String sub) {
            super("<html><b style='font-size:11px'>" + judul + "</b><br><span style='color:#6B7C77'>"
                    + sub + "</span></html>");
            setHorizontalAlignment(LEFT);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
            getModel().addChangeListener(e -> repaint());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isSelected() ? Tema.tint(Tema.HIJAU, 28) : Tema.kartu());
            g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 14, 14);
            g2.setColor(isSelected() ? Tema.HIJAU : Tema.garis());
            g2.setStroke(new java.awt.BasicStroke(isSelected() ? 2f : 1f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
