package com.klinik.antrian.model;

public class Dokter {

    private int idDokter;
    private Integer idPengguna;
    private String namaDokter;
    private String noSip;
    private String spesialisasi;
    private Boolean aktif;

    public Dokter() {
    }

    public Dokter(
            int idDokter,
            Integer idPengguna,
            String namaDokter,
            String noSip,
            String spesialisasi,
            Boolean aktif) {

        this.idDokter = idDokter;
        this.idPengguna = idPengguna;
        this.namaDokter = namaDokter;
        this.noSip = noSip;
        this.spesialisasi = spesialisasi;
        this.aktif = aktif;
    }

    public int getIdDokter() {
        return idDokter;
    }

    public void setIdDokter(int idDokter) {
        this.idDokter = idDokter;
    }

    public Integer getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(Integer idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNamaDokter() {
        return namaDokter;
    }

    public void setNamaDokter(String namaDokter) {
        this.namaDokter = namaDokter;
    }

    public String getNoSip() {
        return noSip;
    }

    public void setNoSip(String noSip) {
        this.noSip = noSip;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public void setSpesialisasi(String spesialisasi) {
        this.spesialisasi = spesialisasi;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public void setAktif(Boolean aktif) {
        this.aktif = aktif;
    }
}
