package com.gunungku.model;

import com.gunungku.util.IdGenerator;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** [Anggota 4 - Novena] Tiket pendakian berkode unik yang terbit setelah pembayaran berhasil. */
public class Tiket {
    private final String kodeTiket;
    private final Reservasi reservasi;
    private StatusTiket statusTiket;

    public Tiket(Reservasi reservasi) {
        this.reservasi = reservasi;
        this.kodeTiket = generateKode();
        this.statusTiket = StatusTiket.BELUM_DIGUNAKAN;
    }

    /** Konstruktor untuk memuat tiket dari database. */
    public Tiket(String kodeTiket, Reservasi reservasi, StatusTiket status) {
        this.kodeTiket = kodeTiket;
        this.reservasi = reservasi;
        this.statusTiket = status;
    }

    /** Contoh kode: GK-261207-7QXM2A */
    private String generateKode() {
        String tgl = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        return "GK-" + tgl + "-" + IdGenerator.acak(6);
    }

    public String getKodeTiket() {
        return kodeTiket;
    }

    public Reservasi getReservasi() {
        return reservasi;
    }

    public StatusTiket getStatusTiket() {
        return statusTiket;
    }

    /** Tiket valid untuk check-in jika belum dipakai, lunas, dan hari ini dalam rentang pendakian. */
    public boolean validasi() {
        return getAlasanTidakValid() == null;
    }

    /** Mengembalikan alasan tiket tidak valid, atau null jika valid. */
    public String getAlasanTidakValid() {
        if (statusTiket != StatusTiket.BELUM_DIGUNAKAN) {
            return "Tiket sudah digunakan (status: " + statusTiket + ").";
        }
        if (reservasi.getStatus() != StatusReservasi.LUNAS) {
            return "Reservasi berstatus " + reservasi.getStatus() + ".";
        }
        LocalDate hariIni = LocalDate.now();
        if (hariIni.isBefore(reservasi.getTanggalNaik())) {
            return "Belum waktunya. Jadwal naik: " + reservasi.getTanggalNaik() + ".";
        }
        if (hariIni.isAfter(reservasi.getTanggalTurun())) {
            return "Tiket sudah kedaluwarsa.";
        }
        return null;
    }

    public void tandaiSedangNaik() {
        statusTiket = StatusTiket.SEDANG_NAIK;
    }

    public void tandaiSelesai() {
        statusTiket = StatusTiket.SELESAI;
    }
}
