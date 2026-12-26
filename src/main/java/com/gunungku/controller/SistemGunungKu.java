package com.gunungku.controller;

import com.gunungku.database.GunungDAO;
import com.gunungku.database.LogPendakianDAO;
import com.gunungku.database.PembayaranDAO;
import com.gunungku.database.PenggunaDAO;
import com.gunungku.database.ReservasiDAO;
import com.gunungku.exception.AutentikasiException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.Gunung;
import com.gunungku.model.JalurPendakian;
import com.gunungku.model.LogPendakian;
import com.gunungku.model.Pendaki;
import com.gunungku.model.Pengguna;
import com.gunungku.model.Reservasi;
import com.gunungku.model.Tiket;
import com.gunungku.util.IdGenerator;
import com.gunungku.view.LoginFrame;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.SwingUtilities;
import com.gunungku.database.BannerDAO;
import com.gunungku.model.BannerBeranda;

/**
 * [Anggota 1 - Gracella] Controller utama aplikasi.
 * Menyimpan daftar data (Collection) dan sesi pengguna yang sedang login.
 * Memakai pola Singleton: hanya ada satu objek SistemGunungKu (atribut static).
 */
public class SistemGunungKu {
    private static SistemGunungKu instance;

    private final List<Pengguna> daftarPengguna = new ArrayList<>();
    private final List<Gunung> daftarGunung = new ArrayList<>();
    private final List<Reservasi> daftarReservasi = new ArrayList<>();
    private final List<LogPendakian> daftarLog = new ArrayList<>();
    private Pengguna penggunaAktif;
    private BannerBeranda bannerBeranda;

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    private SistemGunungKu() {
    }

    public static SistemGunungKu getInstance() {
        if (instance == null) {
            instance = new SistemGunungKu();
        }
        return instance;
    }

    /** Memuat seluruh data dari database ke dalam objek-objek Java. */
    public void muatData() {
        daftarPengguna.clear();
        daftarPengguna.addAll(penggunaDAO.semua());

        // Fitur 2 (Shafa): gunung, jalur, kuota
        daftarGunung.clear();
        daftarGunung.addAll(new GunungDAO().semua());
        
        // Fitur Banner Beranda
        bannerBeranda = new BannerDAO().ambilBanner();
        
        if (bannerBeranda == null) {
            bannerBeranda = new BannerBeranda(
                    1,
                    "Selamat Datang di GunungKu!",
                    "Temukan pengalaman pendakian terbaikmu.",
                    null
            );
        }

        // Fitur 3 (Inaba): reservasi + anggota
        Map<String, Pengguna> petaPengguna = new HashMap<>();
        for (Pengguna p : daftarPengguna) {
            petaPengguna.put(p.getIdPengguna(), p);
        }
        Map<String, JalurPendakian> petaJalur = new HashMap<>();
        for (Gunung g : daftarGunung) {
            for (JalurPendakian j : g.getDaftarJalur()) {
                petaJalur.put(j.getIdJalur(), j);
            }
        }
        daftarReservasi.clear();
        daftarReservasi.addAll(new ReservasiDAO().semua(petaPengguna, petaJalur));
        Map<String, Reservasi> petaReservasi = new HashMap<>();
        for (Reservasi r : daftarReservasi) {
            r.getKetua().tambahRiwayat(r);
            petaReservasi.put(r.getIdReservasi(), r);
        }

        // Fitur 4 (Novena): tiket
        new PembayaranDAO().muatTiket(petaReservasi);

        // Fitur 5 (Inaba): log pendakian
        Map<String, Tiket> petaTiket = new HashMap<>();
        for (Reservasi r : daftarReservasi) {
            if (r.getTiket() != null) {
                petaTiket.put(r.getTiket().getKodeTiket(), r.getTiket());
            }
        }
        daftarLog.clear();
        daftarLog.addAll(new LogPendakianDAO().semua(petaTiket, petaPengguna));
    }

    /** Menyimpan pengguna baru setelah memastikan email belum dipakai. */
    public boolean registrasi(Pengguna p) throws ValidasiException {
        for (Pengguna x : daftarPengguna) {
            if (x.getEmail().equalsIgnoreCase(p.getEmail())) {
                throw new ValidasiException("Email " + p.getEmail() + " sudah terdaftar.");
            }
        }
        penggunaDAO.simpan(p);
        daftarPengguna.add(p);
        return true;
    }

    /** Membuat akun pendaki baru dari data form registrasi beserta validasinya. */
    public Pendaki registrasiPendaki(String nama, String email, String password, String konfirmasi,
                                     String noKtp, String noHp, String kontakDarurat) throws ValidasiException {
        if (nama.isBlank() || email.isBlank() || password.isEmpty()) {
            throw new ValidasiException("Nama, email, dan password wajib diisi.");
        }
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new ValidasiException("Format email tidak valid.");
        }
        if (password.length() < 6) {
            throw new ValidasiException("Password minimal 6 karakter.");
        }
        if (!password.equals(konfirmasi)) {
            throw new ValidasiException("Konfirmasi password tidak sama.");
        }
        if (!noKtp.matches("\\d{16}")) {
            throw new ValidasiException("Nomor KTP harus 16 digit angka.");
        }
        if (!noHp.matches("08\\d{8,11}")) {
            throw new ValidasiException("Nomor HP harus diawali 08 dan berisi 10-13 digit.");
        }
        Pendaki p = new Pendaki(IdGenerator.buat("PDK"), nama.trim(), email.trim().toLowerCase(),
                password, noKtp, noHp);
        p.setKontakDarurat(kontakDarurat.trim());
        registrasi(p);
        return p;
    }

    public Pengguna login(String email, String password) throws AutentikasiException {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            throw new AutentikasiException("Email dan password wajib diisi.");
        }
        for (Pengguna p : daftarPengguna) {
            if (p.getEmail().equalsIgnoreCase(email.trim())) {
                if (p.cekPassword(password)) {
                    penggunaAktif = p;
                    p.tampilkanMenu(); // polymorphism: output berbeda sesuai jenis pengguna
                    return p;
                }
                throw new AutentikasiException("Password salah.");
            }
        }
        throw new AutentikasiException("Akun dengan email tersebut tidak ditemukan.");
    }

    public void logout() {
        penggunaAktif = null;
    }

    public Gunung cariGunung(String id) {
        for (Gunung g : daftarGunung) {
            if (g.getIdGunung().equals(id)) {
                return g;
            }
        }
        return null;
    }

    /** Mencari gunung pemilik suatu jalur. */
    public Gunung cariGunungDariJalur(JalurPendakian jalur) {
        for (Gunung g : daftarGunung) {
            if (g.getDaftarJalur().contains(jalur)) {
                return g;
            }
        }
        return null;
    }

    /** Titik awal aplikasi: memuat data lalu menampilkan halaman login. */
    public void jalankan() {
        muatData();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    public List<Pengguna> getDaftarPengguna() {
        return daftarPengguna;
    }

    public List<Reservasi> getDaftarReservasi() {
        return daftarReservasi;
    }

    public List<Gunung> getDaftarGunung() {
        return daftarGunung;
    }

    public List<LogPendakian> getDaftarLog() {
        return daftarLog;
    }

    public Pengguna getPenggunaAktif() {
        return penggunaAktif;
    }
    
    /**
     * Mengambil pengaturan banner beranda.
    */
    public BannerBeranda getBannerBeranda() {
        return bannerBeranda;
    }

    /**
     * Menyimpan perubahan pengaturan banner.
    */
    public void simpanBannerBeranda(BannerBeranda banner) {
        new BannerDAO().simpanBanner(banner);
        this.bannerBeranda = banner;
    }

}
