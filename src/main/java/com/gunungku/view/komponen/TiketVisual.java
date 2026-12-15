package com.gunungku.view.komponen;

import com.gunungku.model.Reservasi;
import com.gunungku.model.Tiket;
import com.gunungku.util.Format;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.JComponent;

/** [Anggota 4 - Novena] Tampilan tiket seperti boarding pass, lengkap dengan kode pola mirip QR. */
public class TiketVisual extends JComponent {
    public static final int LEBAR = 680;
    public static final int TINGGI = 250;

    private final Tiket tiket;
    private final String namaGunung;

    public TiketVisual(Tiket tiket, String namaGunung) {
        this.tiket = tiket;
        this.namaGunung = namaGunung;
        setPreferredSize(new Dimension(LEBAR, TINGGI));
        setMinimumSize(new Dimension(LEBAR, TINGGI));
    }

    /** Menggambar tiket ke dalam BufferedImage (untuk disimpan sebagai PNG). */
    public BufferedImage keGambar() {
        BufferedImage img = new BufferedImage(LEBAR, TINGGI, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        lukis(g2);
        g2.dispose();
        return img;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(Math.max(0, (getWidth() - LEBAR) / 2), 0);
        lukis(g2);
        g2.dispose();
    }

    private void lukis(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Reservasi r = tiket.getReservasi();
        int potong = 470; // posisi garis sobek

        // Bentuk tiket dengan lekukan setengah lingkaran di garis sobek
        Area bentuk = new Area(new RoundRectangle2D.Float(0, 0, LEBAR - 1, TINGGI - 1, 26, 26));
        bentuk.subtract(new Area(new Ellipse2D.Float(potong - 14, -14, 28, 28)));
        bentuk.subtract(new Area(new Ellipse2D.Float(potong - 14, TINGGI - 15, 28, 28)));

        // Bagian kiri (hijau) dan kanan (putih)
        g2.setClip(bentuk);
        g2.setPaint(new GradientPaint(0, 0, Tema.HIJAU_TUA, potong, TINGGI, Tema.HIJAU));
        g2.fillRect(0, 0, potong, TINGGI);
        g2.setColor(Color.WHITE);
        g2.fillRect(potong, 0, LEBAR - potong, TINGGI);

        // Siluet gunung di bagian kiri
        Polygon p = new Polygon(new int[]{0, 90, 150, 230, 300, 370, potong, potong, 0},
                new int[]{TINGGI - 40, TINGGI - 110, TINGGI - 70, TINGGI - 140, TINGGI - 85, TINGGI - 120,
                    TINGGI - 60, TINGGI, TINGGI}, 9);
        g2.setColor(new Color(255, 255, 255, 28));
        g2.fillPolygon(p);
        g2.setClip(null);
        g2.setColor(new Color(0, 0, 0, 40));
        g2.draw(bentuk);

        // Garis sobek putus-putus
        g2.setColor(new Color(0, 0, 0, 60));
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6, 6}, 0));
        g2.drawLine(potong, 18, potong, TINGGI - 18);
        g2.setStroke(new BasicStroke(1f));

        // Teks bagian kiri
        g2.setColor(Tema.JINGGA);
        g2.setFont(Tema.font(Font.BOLD, 12f));
        g2.drawString("GUNUNGKU  •  TIKET PENDAKIAN", 28, 36);
        g2.setColor(Color.WHITE);
        g2.setFont(Tema.font(Font.BOLD, 30f));
        g2.drawString(namaGunung, 28, 76);
        g2.setFont(Tema.font(Font.PLAIN, 14f));
        g2.setColor(new Color(255, 255, 255, 210));
        g2.drawString("Jalur " + r.getJalur().getNamaJalur() + "  •  " + r.getJalur().getTingkatKesulitan(), 28, 100);

        kolom(g2, 28, 140, "NAIK", Format.tanggal(r.getTanggalNaik()));
        kolom(g2, 168, 140, "TURUN", Format.tanggal(r.getTanggalTurun()));
        kolom(g2, 308, 140, "ROMBONGAN", r.getJumlahAnggota() + " orang");
        kolom(g2, 28, 196, "KETUA", r.getKetua().getNama());
        kolom(g2, 308, 196, "TOTAL", Format.rupiah(r.getTotalBiaya()));

        // Bagian kanan: pola kode + kode tiket + status
        int kx = potong + 44;
        lukisPolaKode(g2, kx, 26, 122);
        g2.setColor(new Color(0x1C2B27));
        g2.setFont(Tema.font(Font.BOLD, 13f));
        String kode = tiket.getKodeTiket();
        int sw = g2.getFontMetrics().stringWidth(kode);
        g2.drawString(kode, potong + (LEBAR - potong - sw) / 2, 176);

        String status = tiket.getStatusTiket().toString().toUpperCase();
        g2.setFont(Tema.font(Font.BOLD, 11f));
        int lw = g2.getFontMetrics().stringWidth(status) + 22;
        int lx = potong + (LEBAR - potong - lw) / 2;
        Color w = Tema.warnaStatus(tiket.getStatusTiket().name());
        g2.setColor(Tema.tint(w, 45));
        g2.fillRoundRect(lx, 192, lw, 24, 24, 24);
        g2.setColor(w.darker());
        g2.drawString(status, lx + 11, 208);
    }

    private void kolom(Graphics2D g2, int x, int y, String label, String nilai) {
        g2.setFont(Tema.font(Font.BOLD, 10.5f));
        g2.setColor(new Color(255, 255, 255, 150));
        g2.drawString(label, x, y);
        g2.setFont(Tema.font(Font.BOLD, 15f));
        g2.setColor(Color.WHITE);
        g2.drawString(nilai, x, y + 22);
    }

    /** Pola kotak-kotak deterministik dari kode tiket (bukan QR asli, hanya visual). */
    private void lukisPolaKode(Graphics2D g2, int x, int y, int ukuran) {
        int n = 21;
        int sel = ukuran / n;
        Random acak = new Random(tiket.getKodeTiket().hashCode());
        g2.setColor(new Color(0x1C2B27));
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                boolean diPenanda = (i < 7 && j < 7) || (i < 7 && j >= n - 7) || (i >= n - 7 && j < 7);
                if (!diPenanda && acak.nextBoolean()) {
                    g2.fillRect(x + j * sel, y + i * sel, sel, sel);
                }
            }
        }
        penanda(g2, x, y, sel);
        penanda(g2, x + (n - 7) * sel, y, sel);
        penanda(g2, x, y + (n - 7) * sel, sel);
    }

    private void penanda(Graphics2D g2, int x, int y, int sel) {
        g2.fillRect(x, y, 7 * sel, 7 * sel);
        g2.setColor(Color.WHITE);
        g2.fillRect(x + sel, y + sel, 5 * sel, 5 * sel);
        g2.setColor(new Color(0x1C2B27));
        g2.fillRect(x + 2 * sel, y + 2 * sel, 3 * sel, 3 * sel);
    }
}
