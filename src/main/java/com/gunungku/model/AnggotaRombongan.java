package com.gunungku.model;

/** [Anggota 3 - Inaba] Identitas satu anggota rombongan. */
public class AnggotaRombongan {
    public static final int USIA_DEWASA = 17;
    public static final int USIA_MINIMAL = 10;

    private final String nama;
    private final String nik;
    private int usia;
    private String kontakDarurat;

    public AnggotaRombongan(String nama, String nik, int usia, String kontakDarurat) {
        this.nama = nama;
        this.nik = nik;
        this.usia = usia;
        this.kontakDarurat = kontakDarurat;
    }

    public String getNama() {
        return nama;
    }

    public String getNik() {
        return nik;
    }

    public int getUsia() {
        return usia;
    }

    public void setUsia(int usia) {
        this.usia = usia;
    }

    public String getKontakDarurat() {
        return kontakDarurat;
    }

    public void setKontakDarurat(String kontakDarurat) {
        this.kontakDarurat = kontakDarurat;
    }

    public boolean isDewasa() {
        return usia >= USIA_DEWASA;
    }

    /** NIK valid jika tepat 16 digit angka. */
    public boolean isNikValid() {
        return nik != null && nik.matches("\\d{16}");
    }
}
