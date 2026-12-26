
package com.gunungku.model;

/**
 * Menyimpan pengaturan banner pada halaman Beranda Pendaki.
 */
public class BannerBeranda {

    private int id;
    private String judul;
    private String deskripsi;
    private String fotoPath;

    public BannerBeranda(int id, String judul, String deskripsi, String fotoPath) {
        this.id = id;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.fotoPath = fotoPath;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getFotoPath() {
        return fotoPath;
    }

    public void setFotoPath(String fotoPath) {
        this.fotoPath = fotoPath;
    }
}
