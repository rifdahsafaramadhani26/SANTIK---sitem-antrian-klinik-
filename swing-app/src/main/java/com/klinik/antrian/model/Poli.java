package com.klinik.antrian.model;

public class Poli {

    private int idPoli;
    private String kodePoli;
    private String namaPoli;
    private String keterangan;
    private Boolean aktif;

    public Poli() {
    }

    public Poli(
            int idPoli,
            String kodePoli,
            String namaPoli,
            String keterangan,
            Boolean aktif) {

        this.idPoli = idPoli;
        this.kodePoli = kodePoli;
        this.namaPoli = namaPoli;
        this.keterangan = keterangan;
        this.aktif = aktif;
    }

    public int getIdPoli() {
        return idPoli;
    }

    public void setIdPoli(int idPoli) {
        this.idPoli = idPoli;
    }

    public String getKodePoli() {
        return kodePoli;
    }

    public void setKodePoli(String kodePoli) {
        this.kodePoli = kodePoli;
    }

    public String getNamaPoli() {
        return namaPoli;
    }

    public void setNamaPoli(String namaPoli) {
        this.namaPoli = namaPoli;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public void setAktif(Boolean aktif) {
        this.aktif = aktif;
    }
}
