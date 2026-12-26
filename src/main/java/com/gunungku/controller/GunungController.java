package com.gunungku.controller;

import com.gunungku.database.GunungDAO;
import com.gunungku.exception.ValidasiException;
import com.gunungku.model.Gunung;
import com.gunungku.model.JalurPendakian;
import com.gunungku.model.KuotaHarian;
import com.gunungku.model.Reservasi;
import com.gunungku.model.StatusGunung;
import com.gunungku.util.IdGenerator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** [Anggota 2 - Shafa] Logika pengelolaan gunung, jalur, kuota, dan laporan okupansi. */
public class GunungController {
    private final SistemGunungKu sistem = SistemGunungKu.getInstance();
    private final GunungDAO dao = new GunungDAO();

    /** Satu baris laporan okupansi (gunung + jalur + kuota pada suatu tanggal). */
    public static class BarisOkupansi {
        private final Gunung gunung;
        private final JalurPendakian jalur;
        private final KuotaHarian kuota;

        public BarisOkupansi(Gunung gunung, JalurPendakian jalur, KuotaHarian kuota) {
            this.gunung = gunung;
            this.jalur = jalur;
            this.kuota = kuota;
        }

        public Gunung getGunung() {
            return gunung;
        }

        public JalurPendakian getJalur() {
            return jalur;
        }

        public KuotaHarian getKuota() {
            return kuota;
        }
    }

    public List<Gunung> semuaGunung() {
        return sistem.getDaftarGunung();
    }

    private void validasiGunung(String nama, String lokasi, int mdpl) throws ValidasiException {
        if (nama == null || nama.isBlank() || lokasi == null || lokasi.isBlank()) {
            throw new ValidasiException("Nama dan lokasi gunung wajib diisi.");
        }
        if (mdpl < 100 || mdpl > 9000) {
            throw new ValidasiException("Ketinggian harus antara 100 dan 9000 mdpl.");
        }
    }

    public Gunung tambahGunung(String nama, String lokasi, int mdpl, String fotoPath) throws ValidasiException {
        validasiGunung(nama, lokasi, mdpl);
        Gunung g = new Gunung(IdGenerator.buat("GNG"), nama.trim(), lokasi.trim(), mdpl);
        g.setFotoPath(fotoPath);
        dao.simpanGunung(g);
        sistem.getDaftarGunung().add(g);
        return g;
    }

    public void ubahGunung(Gunung g, String nama, String lokasi, int mdpl, String fotoPath) throws ValidasiException {
        validasiGunung(nama, lokasi, mdpl);
        g.setNama(nama.trim());
        g.setLokasi(lokasi.trim());
        g.setKetinggianMdpl(mdpl);
        g.setFotoPath(fotoPath);
        dao.ubahGunung(g);
    }

    /** Mengubah status gunung memakai method bukaGunung/tutupSementara/tutupGunung. */
    public void ubahStatus(Gunung g, StatusGunung status) {
        switch (status) {
            case BUKA:
                g.bukaGunung();
                break;
            case TUTUP_SEMENTARA:
                g.tutupSementara();
                break;
            default:
                g.tutupGunung();
        }
        dao.ubahGunung(g);
    }

    private boolean adaReservasi(JalurPendakian j) {
        for (Reservasi r : sistem.getDaftarReservasi()) {
            if (r.getJalur() == j) {
                return true;
            }
        }
        return false;
    }

    public void hapusGunung(Gunung g) throws ValidasiException {
        for (JalurPendakian j : g.getDaftarJalur()) {
            if (adaReservasi(j)) {
                throw new ValidasiException("Gunung " + g.getNama() + " memiliki riwayat reservasi. "
                        + "Ubah statusnya menjadi Ditutup sebagai gantinya.");
            }
        }
        dao.hapusGunung(g.getIdGunung());
        sistem.getDaftarGunung().remove(g);
    }

    private void validasiJalur(String nama, int jam, double harga, int kuota) throws ValidasiException {
        if (nama == null || nama.isBlank()) {
            throw new ValidasiException("Nama jalur wajib diisi.");
        }
        if (jam <= 0 || jam > 72) {
            throw new ValidasiException("Estimasi waktu harus 1-72 jam.");
        }
        if (harga < 0) {
            throw new ValidasiException("Harga tiket tidak boleh negatif.");
        }
        if (kuota <= 0) {
            throw new ValidasiException("Kuota default harus lebih dari 0.");
        }
    }

    public JalurPendakian tambahJalur(Gunung g, String nama, String kesulitan, int jam, double harga, int kuota)
            throws ValidasiException {
        validasiJalur(nama, jam, harga, kuota);
        JalurPendakian j = new JalurPendakian(IdGenerator.buat("JLR"), nama.trim(), kesulitan, jam, harga);
        j.setKuotaDefault(kuota);
        dao.simpanJalur(g.getIdGunung(), j);
        g.tambahJalur(j);
        return j;
    }

    public void ubahJalur(JalurPendakian j, String nama, String kesulitan, int jam, double harga, int kuota)
            throws ValidasiException {
        validasiJalur(nama, jam, harga, kuota);
        j.setNamaJalur(nama.trim());
        j.setTingkatKesulitan(kesulitan);
        j.setEstimasiJam(jam);
        j.setHargaTiket(harga);
        j.setKuotaDefault(kuota);
        dao.ubahJalur(j);
    }

    public void hapusJalur(Gunung g, JalurPendakian j) throws ValidasiException {
        if (adaReservasi(j)) {
            throw new ValidasiException("Jalur " + j.getNamaJalur() + " sudah memiliki reservasi dan tidak bisa dihapus.");
        }
        dao.hapusJalur(j.getIdJalur());
        g.hapusJalur(j.getIdJalur());
    }

    /** Mengatur kuota maksimum jalur untuk tanggal tertentu. */
    public KuotaHarian aturKuota(JalurPendakian j, LocalDate tanggal, int kuotaMaks) throws ValidasiException {
        if (tanggal.isBefore(LocalDate.now())) {
            throw new ValidasiException("Tidak bisa mengubah kuota tanggal yang sudah lewat.");
        }
        KuotaHarian k = j.getKuota(tanggal);
        try {
            k.setKuotaMaks(kuotaMaks);
        } catch (IllegalArgumentException e) {
            throw new ValidasiException(e.getMessage());
        }
        dao.simpanKuota(j.getIdJalur(), k);
        return k;
    }

    /** Laporan okupansi semua jalur pada satu tanggal. */
    public List<BarisOkupansi> laporanOkupansi(LocalDate tanggal) {
        List<BarisOkupansi> hasil = new ArrayList<>();
        for (Gunung g : sistem.getDaftarGunung()) {
            for (JalurPendakian j : g.getDaftarJalur()) {
                hasil.add(new BarisOkupansi(g, j, j.getKuota(tanggal)));
            }
        }
        return hasil;
    }

    public int jumlahJalur() {
        int total = 0;
        for (Gunung g : sistem.getDaftarGunung()) {
            total += g.getDaftarJalur().size();
        }
        return total;
    }
}
