package com.gunungku.view.komponen;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Utilitas agar semua JTable tampil seragam dan modern. */
public final class TabelGaya {
    private TabelGaya() { }

    /** Model tabel yang tidak bisa diedit langsung oleh pengguna. */
    public static DefaultTableModel modelBacaSaja(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Mengatur lebar awal kolom secara berurutan. */
    public static void lebarKolom(JTable tabel, int... lebar) {
        for (int i = 0; i < lebar.length && i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    public static JScrollPane terapkan(JTable tabel) {
        tabel.setRowHeight(40);
        tabel.setShowGrid(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(Tema.garis());
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setFillsViewportHeight(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setFont(Tema.font(Font.BOLD, 12f));
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 38));
        tabel.setBackground(Tema.kartu());
        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, r, c);
                l.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return l;
            }
        });
        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(BorderFactory.createLineBorder(Tema.garis()));
        sp.getViewport().setBackground(Tema.kartu());
        return sp;
    }
}
