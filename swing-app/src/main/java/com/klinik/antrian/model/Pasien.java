package com.klinik.antrian.model;

import java.time.LocalDate;

public class Pasien {

    private int idPasien;
    private Integer idPengguna;
    private String noRekamMedis;
    private String namaPasien;
    private LocalDate tanggalLahir;
    private String jenisKelamin;
    private String noTelepon;
    private String alamat;

    public Pasien() {
    }

    public Pasien(int idPasien, Integer idPengguna,
            String noRekamMedis, String namaPasien,
            LocalDate tanggalLahir, String jenisKelamin,
            String noTelepon, String alamat) {

        this.idPasien = idPasien;
        this.idPengguna = idPengguna;
        this.noRekamMedis = noRekamMedis;
        this.namaPasien = namaPasien;
        this.tanggalLahir = tanggalLahir;
        this.jenisKelamin = jenisKelamin;
        this.noTelepon = noTelepon;
        this.alamat = alamat;
    }

    public int getIdPasien() {
        return idPasien;
    }

    public void setIdPasien(int idPasien) {
        this.idPasien = idPasien;
    }

    public Integer getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(Integer idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNoRekamMedis() {
        return noRekamMedis;
    }

    public void setNoRekamMedis(String noRekamMedis) {
        this.noRekamMedis = noRekamMedis;
    }

    public String getNamaPasien() {
        return namaPasien;
    }

    public void setNamaPasien(String namaPasien) {
        this.namaPasien = namaPasien;
    }

    public LocalDate getTanggalLahir() {
        return tanggalLahir;
    }

    public void setTanggalLahir(LocalDate tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}