package com.gunungku.model;

/** [Anggota 4 - Novena] Pembayaran via dompet digital dengan pengecekan saldo. */
public class EWallet implements MetodePembayaran {
    private String penyedia;
    private String noAkun;
    private double saldo;
    private String pesanGagal = "";

    public EWallet(String penyedia, String noAkun, double saldo) {
        this.penyedia = penyedia;
        this.noAkun = noAkun;
        this.saldo = saldo;
    }

    public String getPenyedia() {
        return penyedia;
    }

    public void setPenyedia(String penyedia) {
        this.penyedia = penyedia;
    }

    public String getNoAkun() {
        return noAkun;
    }

    public void setNoAkun(String noAkun) {
        this.noAkun = noAkun;
    }

    public double getSaldo() {
        return saldo;
    }

    public void isiSaldo(double nominal) {
        if (nominal > 0) {
            saldo += nominal;
        }
    }

    @Override
    public boolean prosesBayar(double jumlah) {
        if (jumlah < BATAS_MINIMAL) {
            pesanGagal = "Nominal di bawah batas minimal pembayaran.";
            return false;
        }
        if (noAkun == null || !noAkun.matches("08\\d{8,11}")) {
            pesanGagal = "Nomor akun e-wallet harus nomor HP yang diawali 08.";
            return false;
        }
        if (saldo < jumlah) {
            pesanGagal = "Saldo " + penyedia + " tidak mencukupi.";
            return false;
        }
        saldo -= jumlah;
        return true;
    }

    @Override
    public String getNamaMetode() {
        return "E-Wallet";
    }

    @Override
    public String getDetail() {
        return penyedia + " - " + noAkun;
    }

    @Override
    public String getPesanGagal() {
        return pesanGagal;
    }
}
