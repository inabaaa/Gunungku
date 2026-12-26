package com.gunungku.view;

import com.gunungku.controller.ReservasiController;
import com.gunungku.exception.DatabaseException;
import com.gunungku.exception.KuotaPenuhException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.AnggotaRombongan;
import com.gunungku.model.Gunung;
import com.gunungku.model.JalurPendakian;
import com.gunungku.model.KuotaHarian;
import com.gunungku.model.Pendaki;
import com.gunungku.model.Reservasi;
import com.gunungku.util.Format;
import com.gunungku.view.komponen.BarOkupansi;
import com.gunungku.view.komponen.InputTanggal;
import com.gunungku.view.komponen.LukisanGunung;
import com.gunungku.view.komponen.Notifikasi;
import com.gunungku.view.komponen.PanelKartu;
import com.gunungku.view.komponen.TabelGaya;
import com.gunungku.view.komponen.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** [Anggota 3 - Inaba] Form reservasi rombongan: pilih jalur, tanggal, dan isi anggota. */
public class FormReservasiDialog extends JDialog {
    private final ReservasiController controller = new ReservasiController();
    private final Pendaki ketua;
    private final Gunung gunung;
    private Reservasi hasil;

    private final JComboBox<JalurPendakian> cbJalur = new JComboBox<>();
    private final InputTanggal inNaik = new InputTanggal(LocalDate.now().plusDays(1));
    private final InputTanggal inTurun = new InputTanggal(LocalDate.now().plusDays(2));
    private final JLabel lblKuota = Tema.redup("-");
    private final BarOkupansi barKuota = new BarOkupansi(0);

    private final JTextField txtNama = new JTextField();
    private final JTextField txtNik = new JTextField();
    private final JSpinner spUsia = new JSpinner(new SpinnerNumberModel(20, 1, 99, 1));
    private final JTextField txtKontak = new JTextField();
    private final DefaultTableModel model = TabelGaya.modelBacaSaja("Nama", "NIK", "Usia", "Kategori", "Kontak Darurat");
    private final JTable tabel = new JTable(model);
    private final List<AnggotaRombongan> anggota = new ArrayList<>();

    private final JLabel rJalur = nilai();
    private final JLabel rTanggal = nilai();
    private final JLabel rAnggota = nilai();
    private final JLabel rHarga = nilai();
    private final JLabel rTotal = new JLabel();

    public FormReservasiDialog(Window induk, Pendaki ketua, Gunung gunung) {
        super(induk, "Reservasi " + gunung.getNama(), ModalityType.APPLICATION_MODAL);
        this.ketua = ketua;
        this.gunung = gunung;

        JPanel akar = new JPanel(new BorderLayout());
        akar.add(buatBanner(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBorder(BorderFactory.createEmptyBorder(18, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridx = 0;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 16);
        isi.add(buatKiri(), c);
        c.gridx = 1;
        c.weightx = 0;
        c.insets = new Insets(0, 0, 0, 0);
        isi.add(buatRingkasan(), c);
        akar.add(isi, BorderLayout.CENTER);
        setContentPane(akar);

        for (JalurPendakian j : gunung.getDaftarJalur()) {
            cbJalur.addItem(j);
        }
        cbJalur.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof JalurPendakian) {
                    JalurPendakian j = (JalurPendakian) v;
                    setText(j.getNamaJalur() + "  •  " + j.getTingkatKesulitan() + "  •  " + j.getEstimasiJam()
                            + " jam  •  " + Format.rupiah(j.getHargaTiket()));
                }
                return this;
            }
        });
        cbJalur.addActionListener(e -> perbarui());
        inNaik.addChangeListener(e -> {
            if (inTurun.getTanggal().isBefore(inNaik.getTanggal())) {
                inTurun.setTanggal(inNaik.getTanggal().plusDays(1));
            }
            perbarui();
        });
        inTurun.addChangeListener(e -> perbarui());

        // Data ketua diisikan otomatis sebagai anggota pertama
        txtNama.setText(ketua.getNama());
        txtNik.setText(ketua.getNoKtp());
        txtKontak.setText(ketua.getKontakDarurat() == null ? "" : ketua.getKontakDarurat());

        setSize(1060, 720);
        setLocationRelativeTo(induk);
        perbarui();
    }

    public Reservasi getHasil() {
        return hasil;
    }

    private JPanel buatBanner() {
        LukisanGunung banner = new LukisanGunung(gunung.getNama(), new BorderLayout());
        banner.setPreferredSize(new Dimension(800, 110));
        banner.setFoto(gunung.getFotoPath());
        banner.setTampilSalju(false);
        banner.setBayangan(true);
        banner.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));
        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        JLabel nama = new JLabel("Reservasi " + gunung.getNama());
        nama.setFont(Tema.font(Font.BOLD, 24f));
        nama.setForeground(Color.WHITE);
        JLabel lokasi = new JLabel(gunung.getLokasi() + "  •  " + Format.angka(gunung.getKetinggianMdpl()) + " mdpl");
        lokasi.setForeground(new Color(255, 255, 255, 220));
        teks.add(nama);
        teks.add(lokasi);
        banner.add(teks, BorderLayout.WEST);
        return banner;
    }

    private JPanel buatKiri() {
        JPanel kiri = new JPanel(new BorderLayout(0, 14));
        kiri.setOpaque(false);

        // 1. Jalur & tanggal
        PanelKartu k1 = new PanelKartu(new BorderLayout(0, 12), 16);
        k1.add(Tema.subjudul("1. Jalur & tanggal"), BorderLayout.NORTH);
        JPanel f1 = new JPanel(new GridLayout(2, 3, 10, 4));
        f1.setOpaque(false);
        f1.add(Tema.redup("Jalur pendakian"));
        f1.add(Tema.redup("Tanggal naik"));
        f1.add(Tema.redup("Tanggal turun"));
        f1.add(cbJalur);
        f1.add(inNaik);
        f1.add(inTurun);
        k1.add(f1, BorderLayout.CENTER);
        JPanel kuota = new JPanel(new BorderLayout(12, 0));
        kuota.setOpaque(false);
        kuota.add(lblKuota, BorderLayout.WEST);
        kuota.add(barKuota, BorderLayout.CENTER);
        k1.add(kuota, BorderLayout.SOUTH);
        kiri.add(k1, BorderLayout.NORTH);

        // 2. Anggota rombongan
        PanelKartu k2 = new PanelKartu(new BorderLayout(0, 10), 16);
        k2.add(Tema.subjudul("2. Anggota rombongan (maks. " + Reservasi.MAKS_ANGGOTA + " orang, termasuk ketua)"),
                BorderLayout.NORTH);
        JPanel input = new JPanel(new GridBagLayout());
        input.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 0, 2, 8);
        c.gridy = 0;
        String[] label = {"Nama", "NIK (16 digit)", "Usia", "Kontak darurat", ""};
        double[] bobot = {0.3, 0.3, 0.08, 0.3, 0};
        for (int i = 0; i < label.length; i++) {
            c.gridx = i;
            c.weightx = bobot[i];
            input.add(Tema.redup(label[i]), c);
        }
        c.gridy = 1;
        java.awt.Component[] field = {txtNama, txtNik, spUsia, txtKontak};
        for (int i = 0; i < field.length; i++) {
            c.gridx = i;
            c.weightx = bobot[i];
            field[i].setPreferredSize(new Dimension(80, 36));
            input.add(field[i], c);
        }
        JButton tambah = Tema.tombolAksen("+ Tambah");
        tambah.addActionListener(e -> tambahAnggota());
        c.gridx = 4;
        c.weightx = 0;
        c.insets = new Insets(2, 0, 2, 0);
        input.add(tambah, c);

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setOpaque(false);
        tengah.add(input, BorderLayout.NORTH);
        JScrollPane sp = TabelGaya.terapkan(tabel);
        sp.setPreferredSize(new Dimension(500, 170));
        tengah.add(sp, BorderLayout.CENTER);
        k2.add(tengah, BorderLayout.CENTER);
        JButton hapus = Tema.tombolBiasa("Hapus anggota terpilih");
        hapus.addActionListener(e -> hapusAnggota());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bawah.setOpaque(false);
        bawah.add(hapus);
        k2.add(bawah, BorderLayout.SOUTH);
        kiri.add(k2, BorderLayout.CENTER);
        return kiri;
    }

    private JPanel buatRingkasan() {
        PanelKartu k = new PanelKartu(new BorderLayout(0, 14), 20);
        k.setPreferredSize(new Dimension(330, 400));
        k.add(Tema.subjudul("Ringkasan pesanan"), BorderLayout.NORTH);

        JPanel daftar = new JPanel(new GridLayout(0, 1, 0, 2));
        daftar.setOpaque(false);
        daftar.add(Tema.redup("Gunung"));
        daftar.add(nilai(gunung.getNama()));
        daftar.add(Tema.redup("Jalur"));
        daftar.add(rJalur);
        daftar.add(Tema.redup("Tanggal"));
        daftar.add(rTanggal);
        daftar.add(Tema.redup("Jumlah pendaki"));
        daftar.add(rAnggota);
        daftar.add(Tema.redup("Harga per orang"));
        daftar.add(rHarga);

        JPanel tengah = new JPanel(new BorderLayout(0, 14));
        tengah.setOpaque(false);
        tengah.add(daftar, BorderLayout.NORTH);
        JLabel aturan = new JLabel("<html><div style='width:270px;color:#6B7C77'>"
                + "• Minimal 1 anggota dewasa (≥ 17 tahun)<br>"
                + "• Usia anggota 10–80 tahun<br>"
                + "• Lama pendakian maks. " + Reservasi.MAKS_HARI + " hari<br>"
                + "• Pembatalan tiket lunas paling lambat H-1</div></html>");
        aturan.setFont(Tema.font(Font.PLAIN, 12f));
        tengah.add(aturan, BorderLayout.CENTER);
        k.add(tengah, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(0, 10));
        bawah.setOpaque(false);
        JPanel total = new JPanel(new BorderLayout());
        total.setOpaque(false);
        total.add(Tema.subjudul("Total"), BorderLayout.WEST);
        rTotal.setFont(Tema.font(Font.BOLD, 22f));
        rTotal.setForeground(Tema.JINGGA);
        total.add(rTotal, BorderLayout.EAST);
        bawah.add(total, BorderLayout.NORTH);
        JButton ajukan = Tema.tombolUtama("Ajukan Reservasi");
        ajukan.setPreferredSize(new Dimension(200, 44));
        ajukan.addActionListener(e -> ajukan());
        bawah.add(ajukan, BorderLayout.SOUTH);
        k.add(bawah, BorderLayout.SOUTH);
        return k;
    }

    private static JLabel nilai() {
        return nilai("-");
    }

    private static JLabel nilai(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Tema.font(Font.BOLD, 14f));
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        return l;
    }

    /** Memperbarui info kuota dan ringkasan biaya setiap ada perubahan input. */
    private void perbarui() {
        JalurPendakian j = (JalurPendakian) cbJalur.getSelectedItem();
        if (j == null) {
            return;
        }
        KuotaHarian k = controller.cekKuota(j, inNaik.getTanggal());
        lblKuota.setText("Sisa kuota " + Format.tanggal(k.getTanggal()) + ": " + k.hitungSisa()
                + " dari " + k.getKuotaMaks() + " orang");
        barKuota.setPersen(k.hitungPersenOkupansi());

        long hari = ChronoUnit.DAYS.between(inNaik.getTanggal(), inTurun.getTanggal()) + 1;
        rJalur.setText(j.getNamaJalur() + " (" + j.getTingkatKesulitan() + ")");
        rTanggal.setText(Format.tanggal(inNaik.getTanggal()) + " - " + Format.tanggal(inTurun.getTanggal())
                + "  (" + Math.max(hari, 0) + " hari)");
        rAnggota.setText(anggota.size() + " orang");
        rHarga.setText(Format.rupiah(j.getHargaTiket()));
        rTotal.setText(Format.rupiah(j.getHargaTiket() * anggota.size()));
    }

    private void tambahAnggota() {
        String nama = txtNama.getText().trim();
        String nik = txtNik.getText().trim();
        int usia = (Integer) spUsia.getValue();
        if (nama.isEmpty() || nik.isEmpty()) {
            Notifikasi.peringatan(this, "Nama dan NIK anggota wajib diisi.");
            return;
        }
        if (!nik.matches("\\d{16}")) {
            Notifikasi.peringatan(this, "NIK harus 16 digit angka.");
            return;
        }
        if (anggota.size() >= Reservasi.MAKS_ANGGOTA) {
            Notifikasi.peringatan(this, "Rombongan sudah mencapai batas " + Reservasi.MAKS_ANGGOTA + " orang.");
            return;
        }
        for (AnggotaRombongan a : anggota) {
            if (a.getNik().equals(nik)) {
                Notifikasi.peringatan(this, "NIK " + nik + " sudah ada di daftar.");
                return;
            }
        }
        AnggotaRombongan a = new AnggotaRombongan(nama, nik, usia, txtKontak.getText().trim());
        anggota.add(a);
        model.addRow(new Object[]{a.getNama(), a.getNik(), a.getUsia(), a.isDewasa() ? "Dewasa" : "Anak",
            a.getKontakDarurat()});
        txtNama.setText("");
        txtNik.setText("");
        spUsia.setValue(20);
        txtNama.requestFocus();
        perbarui();
    }

    private void hapusAnggota() {
        int i = tabel.getSelectedRow();
        if (i < 0) {
            Notifikasi.peringatan(this, "Pilih anggota yang ingin dihapus.");
            return;
        }
        anggota.remove(i);
        model.removeRow(i);
        perbarui();
    }

    private void ajukan() {
        try {
            hasil = controller.buatReservasi(ketua, gunung, (JalurPendakian) cbJalur.getSelectedItem(),
                    inNaik.getTanggal(), inTurun.getTanggal(), anggota);
            dispose();
        } catch (KuotaPenuhException e) {
            Notifikasi.peringatan(this, e.getMessage() + "\nCoba tanggal atau jalur lain.");
        } catch (ValidasiException e) {
            Notifikasi.peringatan(this, e.getMessage());
        } catch (DatabaseException e) {
            Notifikasi.galat(this, e.getMessage());
        }
    }
}
