package com.klinik.antrian.model;

public class JadwalPraktik {

    private int idJadwal;
    private int idDokter;
    private int idPoli;
    private String namaDokter;
    private String namaPoli;
    private String hari;
    private String jamMulai;
    private String jamSelesai;
    private int kuotaAntrian;
    private Boolean aktif;

    public JadwalPraktik() {
    }

    public JadwalPraktik(
            int idJadwal,
            int idDokter,
            int idPoli,
            String namaDokter,
            String namaPoli,
            String hari,
            String jamMulai,
            String jamSelesai,
            int kuotaAntrian,
            Boolean aktif) {

        this.idJadwal = idJadwal;
        this.idDokter = idDokter;
        this.idPoli = idPoli;
        this.namaDokter = namaDokter;
        this.namaPoli = namaPoli;
        this.hari = hari;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.kuotaAntrian = kuotaAntrian;
        this.aktif = aktif;
    }

    public int getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal(int idJadwal) {
        this.idJadwal = idJadwal;
    }

    public int getIdDokter() {
        return idDokter;
    }

    public void setIdDokter(int idDokter) {
        this.idDokter = idDokter;
    }

    public int getIdPoli() {
        return idPoli;
    }

    public void setIdPoli(int idPoli) {
        this.idPoli = idPoli;
    }

    public String getNamaDokter() {
        return namaDokter;
    }

    public void setNamaDokter(String namaDokter) {
        this.namaDokter = namaDokter;
    }

    public String getNamaPoli() {
        return namaPoli;
    }

    public void setNamaPoli(String namaPoli) {
        this.namaPoli = namaPoli;
    }

    public String getHari() {
        return hari;
    }

    public void setHari(String hari) {
        this.hari = hari;
    }

    public String getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(String jamMulai) {
        this.jamMulai = jamMulai;
    }

    public String getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(String jamSelesai) {
        this.jamSelesai = jamSelesai;
    }

    public int getKuotaAntrian() {
        return kuotaAntrian;
    }

    public void setKuotaAntrian(int kuotaAntrian) {
        this.kuotaAntrian = kuotaAntrian;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public void setAktif(Boolean aktif) {
        this.aktif = aktif;
    }
}
