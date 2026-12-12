package com.gunungku.view.komponen;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;

/** [Anggota 2 - Shafa] Grafik batang horizontal okupansi per jalur (dilukis manual). */
public class GrafikOkupansi extends JComponent {
    private final List<String> label = new ArrayList<>();
    private final List<Integer> terpakai = new ArrayList<>();
    private final List<Integer> maks = new ArrayList<>();

    public void tambah(String namaJalur, int jumlahTerpakai, int kuotaMaks) {
        label.add(namaJalur);
        terpakai.add(jumlahTerpakai);
        maks.add(kuotaMaks);
        setPreferredSize(new Dimension(400, 30 + label.size() * 34));
        repaint();
    }

    public void bersihkan() {
        label.clear();
        terpakai.clear();
        maks.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(Tema.font(Font.PLAIN, 12f));
        FontMetrics fm = g2.getFontMetrics();
        int kiri = 0;
        for (String s : label) {
            kiri = Math.max(kiri, fm.stringWidth(s));
        }
        kiri = Math.min(kiri + 16, (int) (getWidth() * 0.42));
        int kananTeks = 120;
        int lebarBar = Math.max(40, getWidth() - kiri - kananTeks);

        if (label.isEmpty()) {
            g2.setColor(Tema.teksRedup());
            g2.drawString("Belum ada data jalur.", 0, 20);
        }
        for (int i = 0; i < label.size(); i++) {
            int y = 8 + i * 34;
            double persen = maks.get(i) == 0 ? 0 : terpakai.get(i) * 100.0 / maks.get(i);
            g2.setColor(Tema.teks());
            String nama = label.get(i);
            while (fm.stringWidth(nama) > kiri - 12 && nama.length() > 3) {
                nama = nama.substring(0, nama.length() - 2);
            }
            g2.drawString(nama, 0, y + 16);
            g2.setColor(Tema.garis());
            g2.fillRoundRect(kiri, y + 4, lebarBar, 16, 16, 16);
            int isi = (int) (lebarBar * Math.min(100, persen) / 100.0);
            if (isi > 0) {
                g2.setColor(BarOkupansi.warnaUntuk(persen));
                g2.fillRoundRect(kiri, y + 4, Math.max(16, isi), 16, 16, 16);
            }
            g2.setColor(Tema.teksRedup());
            g2.drawString(terpakai.get(i) + "/" + maks.get(i) + "  (" + Math.round(persen) + "%)",
                    kiri + lebarBar + 10, y + 16);
        }
        g2.dispose();
    }
}
