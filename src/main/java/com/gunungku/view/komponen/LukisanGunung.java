
package com.gunungku.view.komponen;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class LukisanGunung extends JPanel {

    private static final int[][] PALET = {
        {0x12352E, 0xF2A65A, 0xFFE29A, 0x4E7F6E, 0x2C5E4F, 0x15392F},
        {0x2B2D5C, 0xE87C6A, 0xFFD59E, 0x6A5C8A, 0x423F6E, 0x24234A},
        {0x2F6FA8, 0xA9D6E5, 0xFFF6D5, 0x6E9AB0, 0x3F7286, 0x1E4B5A},
        {0x1E4D45, 0x9CC5A1, 0xF6F1C9, 0x5D8C76, 0x37695A, 0x183F35},
        {0x3A2449, 0xF4B183, 0xFFE8B0, 0x8C5E6B, 0x5B3A55, 0x2A1C33},
        {0x0F2A3D, 0x5C8DA8, 0xE9F1F7, 0x4A6F85, 0x2C4E63, 0x142D3C},
    };

    private final String benih;
    private boolean tampilSalju = true;
    private int sudutAtas = 0;
    private boolean semuaSudut = false;
    private boolean bayangan = false;

    // Foto asli gunung
    private BufferedImage foto;

    public LukisanGunung(String benih) {
        this(benih, null);
    }

    public LukisanGunung(String benih, LayoutManager layout) {
        super(layout);
        this.benih = benih == null ? "GunungKu" : benih;
        setOpaque(false);
    }

    // Memuat foto gunung dari lokasi file
    public void setFoto(String path) {
        foto = null;

        if (path != null && !path.isBlank()) {
            try {
                File file = new File(path);

                if (file.exists()) {
                    foto = ImageIO.read(file);
                }
            } catch (IOException e) {
                System.err.println("Gagal memuat foto gunung: " + e.getMessage());
            }
        }

        repaint();
    }

    public void setSudutAtas(int sudut) {
        this.sudutAtas = sudut;
        repaint();
    }

    public void setSudutPenuh(int sudut) {
        this.sudutAtas = sudut;
        this.semuaSudut = true;
        repaint();
    }

    public void setBayangan(boolean bayangan) {
        this.bayangan = bayangan;
        repaint();
    }

    public void setTampilSalju(boolean tampil) {
        this.tampilSalju = tampil;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int w = getWidth();
        int h = getHeight();

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        if (sudutAtas > 0) {
            g2.clip(new RoundRectangle2D.Float(
                    0, 0, w,
                    semuaSudut ? h : h + sudutAtas,
                    sudutAtas, sudutAtas
            ));
        }

        // Jika tersedia foto asli, tampilkan foto tersebut
        if (foto != null) {
            gambarFoto(g2, w, h);
            
            if (bayangan) {
                g2.setPaint(new GradientPaint(
                        0, 0, new Color(0, 0, 0, 120),
                        0, h * 0.65f, new Color(0, 0, 0, 0)
                ));
                g2.fillRect(0, 0, w, h);
            }

            g2.dispose();
            return;
        }

        // Jika tidak ada foto, tampilkan ilustrasi lama
        Random acak = new Random(benih.hashCode());
        int hash = benih.hashCode();

        int[] p = PALET[Math.floorMod(
                hash ^ (hash >>> 9) ^ (hash >>> 17),
                PALET.length
        )];

        g2.setPaint(new GradientPaint(
                0, 0, new Color(p[0]),
                0, h * 0.85f, new Color(p[1])
        ));
        g2.fillRect(0, 0, w, h);

        float mx = w * (0.55f + acak.nextFloat() * 0.3f);
        float my = h * (0.30f + acak.nextFloat() * 0.15f);
        float r = Math.max(18, Math.min(w, h) * 0.11f);

        g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(mx, my),
                r * 3,
                new float[]{0f, 1f},
                new Color[]{
                    Tema.tint(new Color(p[2]), 150),
                    Tema.tint(new Color(p[2]), 0)
                }
        ));
        g2.fillOval(
                (int) (mx - r * 3),
                (int) (my - r * 3),
                (int) (r * 6),
                (int) (r * 6)
        );

        g2.setColor(new Color(p[2]));
        g2.fillOval(
                (int) (mx - r),
                (int) (my - r),
                (int) (r * 2),
                (int) (r * 2)
        );

        if (bayangan) {
            g2.setPaint(new GradientPaint(
                    0, 0, new Color(0, 0, 0, 120),
                    0, h * 0.65f, new Color(0, 0, 0, 0)
            ));
            g2.fillRect(0, 0, w, h);
        }

        lapisan(g2, acak, w, h, 0.38f, 0.62f,
                new Color(p[3]), 5, false);

        lapisan(g2, acak, w, h, 0.50f, 0.75f,
                new Color(p[4]), 4, tampilSalju);

        lapisan(g2, acak, w, h, 0.70f, 0.90f,
                new Color(p[5]), 6, false);

        g2.dispose();
    }

    // Menggambar foto dengan ukuran memenuhi panel tanpa mengubah proporsi
    private void gambarFoto(Graphics2D g2, int w, int h) {
        int lebarFoto = foto.getWidth();
        int tinggiFoto = foto.getHeight();

        double skala = Math.max(
                (double) w / lebarFoto,
                (double) h / tinggiFoto
        );

        int lebarBaru = (int) (lebarFoto * skala);
        int tinggiBaru = (int) (tinggiFoto * skala);

        int x = (w - lebarBaru) / 2;
        int y = (h - tinggiBaru) / 2;

        g2.drawImage(
                foto,
                x, y,
                lebarBaru, tinggiBaru,
                this
        );
    }

    private void lapisan(Graphics2D g2, Random acak,
            int w, int h, float puncakMin, float dasar,
            Color warna, int jumlahPuncak, boolean salju) {

        Polygon poly = new Polygon();
        poly.addPoint(0, h);

        int langkah = w / jumlahPuncak;
        int tertinggiX = 0;
        int tertinggiY = h;

        for (int i = 0; i <= jumlahPuncak; i++) {
            int x = i * langkah;

            int lembah = (int) (
                    h * (dasar - acak.nextFloat() * 0.08f)
            );

            int puncak = (int) (
                    h * (puncakMin
                    + acak.nextFloat() * (dasar - puncakMin) * 0.7f)
            );

            poly.addPoint(x, lembah);

            if (i < jumlahPuncak) {
                int px = x + langkah / 2
                        + (int) ((acak.nextFloat() - 0.5f)
                        * langkah * 0.4f);

                poly.addPoint(px, puncak);

                if (puncak < tertinggiY) {
                    tertinggiY = puncak;
                    tertinggiX = px;
                }
            }
        }

        poly.addPoint(w, h);
        g2.setColor(warna);
        g2.fillPolygon(poly);

        if (salju && tertinggiY < h) {
            int lebar = Math.max(10, langkah / 6);

            Polygon s = new Polygon();
            s.addPoint(tertinggiX, tertinggiY);
            s.addPoint(tertinggiX + lebar, tertinggiY + lebar);
            s.addPoint(tertinggiX + lebar / 3,
                    tertinggiY + (int) (lebar * 0.8));
            s.addPoint(tertinggiX - lebar / 4,
                    tertinggiY + lebar);
            s.addPoint(tertinggiX - lebar,
                    tertinggiY + (int) (lebar * 0.9));

            g2.setColor(new Color(255, 255, 255, 200));
            g2.fillPolygon(s);
        }
    }
}
