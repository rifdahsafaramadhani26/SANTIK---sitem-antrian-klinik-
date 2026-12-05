package com.klinik.antrian.model;

public class Kunjungan {

    private int idKunjungan;
    private int idPasien;
    private int idJadwal;

    private String tanggalKunjungan;
    private String waktuDaftar;
    private String keluhanSingkat;
    private String statusKunjungan;

    private String namaDokter;
    private String namaPoli;
    private String hari;
    private String jamMulai;
    private String jamSelesai;

    public Kunjungan(
        int idKunjungan,
        int idPasien,
        int idJadwal,
        String tanggalKunjungan,
        String waktuDaftar,
        String keluhanSingkat,
        String statusKunjungan,
        String namaDokter,
        String namaPoli,
        String hari,
        String jamMulai,
        String jamSelesai
    ) {
        this.idKunjungan = idKunjungan;
        this.idPasien = idPasien;
        this.idJadwal = idJadwal;
        this.tanggalKunjungan = tanggalKunjungan;
        this.waktuDaftar = waktuDaftar;
        this.keluhanSingkat = keluhanSingkat;
        this.statusKunjungan = statusKunjungan;
        this.namaDokter = namaDokter;
        this.namaPoli = namaPoli;
        this.hari = hari;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
    }

    public int getIdKunjungan() {
        return idKunjungan;
    }

    public int getIdPasien() {
        return idPasien;
    }

    public int getIdJadwal() {
        return idJadwal;
    }

    public String getTanggalKunjungan() {
        return tanggalKunjungan;
    }

    public String getWaktuDaftar() {
        return waktuDaftar;
    }

    public String getKeluhanSingkat() {
        return keluhanSingkat;
    }

    public String getStatusKunjungan() {
        return statusKunjungan;
    }

    public String getNamaDokter() {
        return namaDokter;
    }

    public String getNamaPoli() {
        return namaPoli;
    }

    public String getHari() {
        return hari;
    }

    public String getJamMulai() {
        return jamMulai;
    }

    public String getJamSelesai() {
        return jamSelesai;
    }
}
