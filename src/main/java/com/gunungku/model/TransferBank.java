package com.gunungku.model;

/** [Anggota 4 - Novena] Pembayaran via transfer bank (simulasi). */
public class TransferBank implements MetodePembayaran {
    private String namaBank;
    private String noRekening;
    private String pesanGagal = "";

    public TransferBank(String namaBank, String noRekening) {
        this.namaBank = namaBank;
        this.noRekening = noRekening;
    }

    public String getNamaBank() {
        return namaBank;
    }

    public void setNamaBank(String namaBank) {
        this.namaBank = namaBank;
    }

    public String getNoRekening() {
        return noRekening;
    }

    public void setNoRekening(String noRekening) {
        this.noRekening = noRekening;
    }

    @Override
    public boolean prosesBayar(double jumlah) {
        if (jumlah < BATAS_MINIMAL) {
            pesanGagal = "Nominal di bawah batas minimal pembayaran.";
            return false;
        }
        if (noRekening == null || !noRekening.matches("\\d{10,16}")) {
            pesanGagal = "Nomor rekening harus 10-16 digit angka.";
            return false;
        }
        return true;
    }

    @Override
    public String getNamaMetode() {
        return "Transfer Bank";
    }

    @Override
    public String getDetail() {
        return namaBank + " - " + noRekening;
    }

    @Override
    public String getPesanGagal() {
        return pesanGagal;
    }
}
