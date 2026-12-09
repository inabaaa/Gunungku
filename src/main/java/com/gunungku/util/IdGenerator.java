package com.gunungku.util;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Pembuat ID unik. Memakai atribut dan method static sehingga
 * dapat dipanggil tanpa membuat objek: IdGenerator.buat("RSV").
 */
public final class IdGenerator {
    private static final String HURUF = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom ACAK = new SecureRandom();
    private static int jumlahDibuat = 0; // contoh atribut static (dimiliki kelas, bukan objek)

    private IdGenerator() { }

    /** Contoh hasil: RSV-261207-K8QZ */
    public static String buat(String prefix) {
        jumlahDibuat++;
        String tgl = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        return prefix + "-" + tgl + "-" + acak(4);
    }

    public static String acak(int panjang) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < panjang; i++) {
            sb.append(HURUF.charAt(ACAK.nextInt(HURUF.length())));
        }
        return sb.toString();
    }

    public static int getJumlahDibuat() {
        return jumlahDibuat;
    }
}
