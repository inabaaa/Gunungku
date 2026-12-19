package com.gunungku.model;

import com.gunungku.util.Format;
import com.gunungku.util.IdGenerator;
import java.time.LocalDateTime;

/** [Anggota 4 - Novena] Proses pembayaran satu reservasi dan penerbitan tiket. */
public class Pembayaran {
    private final String idPembayaran;
    private final Reservasi reservasi;
    private final MetodePembayaran metode;
    private final double jumlah;
    private LocalDateTime waktuBayar;
    private boolean berhasil;

    public Pembayaran(Reservasi reservasi, MetodePembayaran metode) {
        this.idPembayaran = IdGenerator.buat("PAY");
        this.reservasi = reservasi;
        this.metode = metode;
        this.jumlah = reservasi.getTotalBiaya();
    }

    public String getIdPembayaran() {
        return idPembayaran;
    }

    public Reservasi getReservasi() {
        return reservasi;
    }

    public MetodePembayaran getMetode() {
        return metode;
    }

    public double getJumlah() {
        return jumlah;
    }

    public LocalDateTime getWaktuBayar() {
        return waktuBayar;
    }

    public boolean isBerhasil() {
        return berhasil;
    }

    /**
     * Memanggil prosesBayar() milik metode yang dipilih (polymorphism).
     * Jika berhasil: status reservasi menjadi LUNAS dan tiket diterbitkan.
     */
    public boolean bayar() {
        if (reservasi.getStatus() != StatusReservasi.MENUNGGU_PEMBAYARAN) {
            return false;
        }
        berhasil = metode.prosesBayar(jumlah);
        if (berhasil) {
            waktuBayar = LocalDateTime.now();
            reservasi.konfirmasiPembayaran();
            reservasi.setTiket(new Tiket(reservasi));
        }
        return berhasil;
    }

    public String getBuktiTeks() {
        StringBuilder sb = new StringBuilder();
        sb.append("BUKTI PEMBAYARAN GUNUNGKU\n");
        sb.append("ID Pembayaran : ").append(idPembayaran).append('\n');
        sb.append("ID Reservasi  : ").append(reservasi.getIdReservasi()).append('\n');
        sb.append("Metode        : ").append(metode.getNamaMetode()).append(" (").append(metode.getDetail()).append(")\n");
        sb.append("Jumlah        : ").append(Format.rupiah(jumlah)).append('\n');
        if (metode instanceof Tunai) {
            sb.append("Kembalian     : ").append(Format.rupiah(((Tunai) metode).hitungKembalian(jumlah))).append('\n');
        }
        sb.append("Waktu         : ").append(Format.waktu(waktuBayar)).append('\n');
        sb.append("Status        : ").append(berhasil ? "BERHASIL" : "GAGAL").append('\n');
        if (berhasil && reservasi.getTiket() != null) {
            sb.append("Kode Tiket    : ").append(reservasi.getTiket().getKodeTiket()).append('\n');
        }
        return sb.toString();
    }

    public void cetakBukti() {
        System.out.println(getBuktiTeks());
    }
}
