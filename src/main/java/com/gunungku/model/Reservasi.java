package com.gunungku.model;

import com.gunungku.exception.KuotaPenuhException;
import com.gunungku.exception.ValidasiException;
import com.gunungku.util.IdGenerator;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** [Anggota 3 - Inaba] Satu pemesanan pendakian rombongan. */
public class Reservasi {
    public static final int MAKS_ANGGOTA = 10;
    public static final int MAKS_HARI = 5;

    private final String idReservasi;
    private final Pendaki ketua;
    private final JalurPendakian jalur;
    private LocalDate tanggalNaik;
    private LocalDate tanggalTurun;
    private final List<AnggotaRombongan> daftarAnggota = new ArrayList<>();
    private StatusReservasi status; // null = masih draf (belum diajukan)
    private double totalBiaya;
    private Tiket tiket;

    public Reservasi(Pendaki ketua, JalurPendakian jalur, LocalDate tglNaik, LocalDate tglTurun) {
        this.idReservasi = IdGenerator.buat("RSV");
        this.ketua = ketua;
        this.jalur = jalur;
        this.tanggalNaik = tglNaik;
        this.tanggalTurun = tglTurun;
    }

    /** Overloading konstruktor: langsung dengan daftar anggota. */
    public Reservasi(Pendaki ketua, JalurPendakian jalur, LocalDate tglNaik, LocalDate tglTurun,
                     List<AnggotaRombongan> anggota) {
        this(ketua, jalur, tglNaik, tglTurun);
        for (AnggotaRombongan a : anggota) {
            tambahAnggota(a);
        }
    }

    /** Konstruktor untuk memuat reservasi yang sudah tersimpan di database. */
    public Reservasi(String id, Pendaki ketua, JalurPendakian jalur, LocalDate tglNaik, LocalDate tglTurun,
                     StatusReservasi status, double totalBiaya) {
        this.idReservasi = id;
        this.ketua = ketua;
        this.jalur = jalur;
        this.tanggalNaik = tglNaik;
        this.tanggalTurun = tglTurun;
        this.status = status;
        this.totalBiaya = totalBiaya;
    }

    public List<AnggotaRombongan> getDaftarAnggota() {
        return daftarAnggota;
    }

    public String getIdReservasi() {
        return idReservasi;
    }

    public Pendaki getKetua() {
        return ketua;
    }

    public JalurPendakian getJalur() {
        return jalur;
    }

    public LocalDate getTanggalNaik() {
        return tanggalNaik;
    }

    public void setTanggalNaik(LocalDate tgl) {
        this.tanggalNaik = tgl;
    }

    public LocalDate getTanggalTurun() {
        return tanggalTurun;
    }

    public void setTanggalTurun(LocalDate tgl) {
        this.tanggalTurun = tgl;
    }

    /** Menambah anggota; gagal jika rombongan penuh atau NIK sudah terdaftar. */
    public boolean tambahAnggota(AnggotaRombongan a) {
        if (a == null || daftarAnggota.size() >= MAKS_ANGGOTA) {
            return false;
        }
        for (AnggotaRombongan x : daftarAnggota) {
            if (x.getNik().equals(a.getNik())) {
                return false;
            }
        }
        daftarAnggota.add(a);
        return true;
    }

    public boolean hapusAnggota(String nik) {
        return daftarAnggota.removeIf(a -> a.getNik().equals(nik));
    }

    public int getJumlahAnggota() {
        return daftarAnggota.size();
    }

    public long getLamaHari() {
        return ChronoUnit.DAYS.between(tanggalNaik, tanggalTurun) + 1;
    }

    /**
     * Memvalidasi seluruh data lalu memakai kuota.
     * Melempar exception (checked) jika ada aturan yang dilanggar.
     */
    public boolean ajukan() throws ValidasiException, KuotaPenuhException {
        if (status != null) {
            throw new ValidasiException("Reservasi sudah pernah diajukan.");
        }
        validasiTanggal();
        validasiAnggota();

        KuotaHarian kuota = jalur.getKuota(tanggalNaik);
        int jumlah = daftarAnggota.size();
        if (!kuota.isTersedia(jumlah)) {
            throw new KuotaPenuhException("Kuota jalur " + jalur.getNamaJalur()
                    + " tidak cukup. Sisa kuota: " + kuota.hitungSisa() + " orang.", kuota.hitungSisa());
        }
        kuota.kurangiKuota(jumlah);
        hitungTotalBiaya();
        status = StatusReservasi.MENUNGGU_PEMBAYARAN;
        return true;
    }

    private void validasiTanggal() throws ValidasiException {
        if (tanggalNaik == null || tanggalTurun == null) {
            throw new ValidasiException("Tanggal naik dan turun wajib diisi.");
        }
        if (tanggalNaik.isBefore(LocalDate.now())) {
            throw new ValidasiException("Tanggal naik tidak boleh sebelum hari ini.");
        }
        if (tanggalTurun.isBefore(tanggalNaik)) {
            throw new ValidasiException("Tanggal turun tidak boleh sebelum tanggal naik.");
        }
        if (getLamaHari() > MAKS_HARI) {
            throw new ValidasiException("Lama pendakian maksimal " + MAKS_HARI + " hari.");
        }
    }

    private void validasiAnggota() throws ValidasiException {
        if (daftarAnggota.isEmpty()) {
            throw new ValidasiException("Rombongan minimal berisi 1 anggota.");
        }
        if (daftarAnggota.size() > MAKS_ANGGOTA) {
            throw new ValidasiException("Anggota rombongan maksimal " + MAKS_ANGGOTA + " orang.");
        }
        boolean adaDewasa = false;
        for (AnggotaRombongan a : daftarAnggota) {
            if (a.getNama() == null || a.getNama().isBlank()) {
                throw new ValidasiException("Nama anggota tidak boleh kosong.");
            }
            if (!a.isNikValid()) {
                throw new ValidasiException("NIK " + a.getNama() + " harus 16 digit angka.");
            }
            if (a.getUsia() < AnggotaRombongan.USIA_MINIMAL || a.getUsia() > 80) {
                throw new ValidasiException("Usia " + a.getNama() + " harus antara "
                        + AnggotaRombongan.USIA_MINIMAL + " dan 80 tahun.");
            }
            if (a.isDewasa()) {
                adaDewasa = true;
            }
        }
        if (!adaDewasa) {
            throw new ValidasiException("Rombongan wajib memiliki minimal 1 anggota dewasa (>= "
                    + AnggotaRombongan.USIA_DEWASA + " tahun).");
        }
    }

    /** Total biaya = harga tiket jalur x jumlah anggota. */
    public double hitungTotalBiaya() {
        totalBiaya = jalur.getHargaTiket() * daftarAnggota.size();
        return totalBiaya;
    }

    public void konfirmasiPembayaran() {
        if (status == StatusReservasi.MENUNGGU_PEMBAYARAN) {
            status = StatusReservasi.LUNAS;
        }
    }

    /** Apakah reservasi masih boleh dibatalkan oleh pendaki. */
    public boolean bisaDibatalkan() {
        if (status == StatusReservasi.MENUNGGU_PEMBAYARAN) {
            return true;
        }
        return status == StatusReservasi.LUNAS
                && LocalDate.now().isBefore(tanggalNaik)
                && (tiket == null || tiket.getStatusTiket() == StatusTiket.BELUM_DIGUNAKAN);
    }

    /** Membatalkan reservasi dan mengembalikan kuota yang dipakai. */
    public void batalkan() throws ValidasiException {
        if (!bisaDibatalkan()) {
            throw new ValidasiException("Reservasi tidak dapat dibatalkan. Pembatalan reservasi lunas "
                    + "hanya bisa paling lambat H-1 sebelum tanggal naik.");
        }
        jalur.getKuota(tanggalNaik).kembalikanKuota(daftarAnggota.size());
        status = StatusReservasi.DIBATALKAN;
    }

    public void selesaikan() {
        if (status == StatusReservasi.LUNAS) {
            status = StatusReservasi.SELESAI;
        }
    }

    public void setTiket(Tiket t) {
        this.tiket = t;
    }

    public Tiket getTiket() {
        return tiket;
    }

    public StatusReservasi getStatus() {
        return status;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    @Override
    public String toString() {
        return idReservasi + " - " + jalur.getNamaJalur() + " (" + status + ")";
    }
}
