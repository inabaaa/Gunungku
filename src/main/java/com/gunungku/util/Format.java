package com.gunungku.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Kumpulan method static untuk memformat angka dan tanggal (materi Static). */
public final class Format {
    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd MMM yyyy", ID);
    private static final DateTimeFormatter TGL_PANJANG = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", ID);
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", ID);

    private Format() { }

    public static String rupiah(double nilai) {
        NumberFormat nf = NumberFormat.getNumberInstance(ID);
        nf.setMaximumFractionDigits(0);
        return "Rp " + nf.format(nilai);
    }

    public static String angka(double nilai) {
        NumberFormat nf = NumberFormat.getNumberInstance(ID);
        nf.setMaximumFractionDigits(0);
        return nf.format(nilai);
    }

    public static String tanggal(LocalDate tgl) {
        return tgl == null ? "-" : tgl.format(TGL);
    }

    public static String tanggalPanjang(LocalDate tgl) {
        return tgl == null ? "-" : tgl.format(TGL_PANJANG);
    }

    public static String waktu(LocalDateTime w) {
        return w == null ? "-" : w.format(WAKTU);
    }

    public static String persen(double nilai) {
        return String.format(ID, "%.1f%%", nilai);
    }
}
