package com.gunungku.model;

import com.gunungku.util.Keamanan;

/**
 * [Anggota 1 - Gracella] Superclass abstrak untuk semua akun.
 * Konsep: abstraction, encapsulation (atribut private + getter/setter).
 */
public abstract class Pengguna {
    private String idPengguna;
    private String nama;
    private String email;
    private String password; // disimpan dalam bentuk hash SHA-256

    public Pengguna() {
    }

    public Pengguna(String id, String nama, String email, String password) {
        this.idPengguna = id;
        this.nama = nama;
        this.email = email;
        setPassword(password);
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /** Menerima password asli lalu menyimpannya sebagai hash. */
    public void setPassword(String pw) {
        this.password = (pw == null) ? null : Keamanan.hash(pw);
    }

    /** Dipakai DAO saat memuat akun dari database (password sudah berupa hash). */
    public void setPasswordHash(String hash) {
        this.password = hash;
    }

    public String getPasswordHash() {
        return password;
    }

    public boolean cekPassword(String pw) {
        return password != null && pw != null && password.equals(Keamanan.hash(pw));
    }

    /** Inisial nama untuk avatar, contoh "Raka Pratama" -> "RP". */
    public String getInisial() {
        String[] kata = nama.trim().split("\\s+");
        String hasil = kata[0].substring(0, 1);
        if (kata.length > 1) {
            hasil += kata[kata.length - 1].substring(0, 1);
        }
        return hasil.toUpperCase();
    }

    /** Polymorphism: setiap jenis pengguna menampilkan menu yang berbeda. */
    public abstract void tampilkanMenu();

    /** Daftar menu yang dipakai sidebar GUI (hasil dari override di subclass). */
    public abstract String[] getDaftarMenu();

    /** Nama peran: PENDAKI, ADMIN, atau PETUGAS. */
    public abstract String getPeran();

    @Override
    public String toString() {
        return nama + " <" + email + ">";
    }
}
