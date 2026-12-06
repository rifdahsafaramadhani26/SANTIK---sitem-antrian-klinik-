package com.klinik.antrian.model;

import com.google.gson.JsonObject;

public class Pemeriksaan {

    // =====================================
    // ATRIBUT PEMERIKSAAN
    // =====================================

    private final int idPemeriksaan;
    private final int idAntrean;
    private final int idKunjungan;
    private final int idPasien;
    private final int idDokter;
    private final int idPoli;

    private final String nomorAntrean;
    private final String namaPasien;
    private final String namaDokter;
    private final String namaPoli;

    private final String tanggalKunjungan;
    private final String waktuDipanggil;
    private final String waktuMulai;
    private final String waktuSelesai;

    private final String kodeStatusAntrean;
    private final String namaStatusAntrean;
    private final String statusKunjungan;
    private final String statusPemeriksaan;

    private final String catatanLayanan;

    // =====================================
    // CONSTRUCTOR
    // =====================================

    public Pemeriksaan(JsonObject json) {

        this.idPemeriksaan =
            ambilInt(json, "id_pemeriksaan");

        this.idAntrean =
            ambilInt(json, "id_antrean");

        this.idKunjungan =
            ambilInt(json, "id_kunjungan");

        this.idPasien =
            ambilInt(json, "id_pasien_kunjungan");

        this.idDokter =
            ambilInt(json, "id_dokter");

        this.idPoli =
            ambilInt(json, "id_poli");

        this.nomorAntrean =
            ambilString(json, "nomor_antrean");

        String nama =
            ambilString(json, "nama_pasien");

        if (nama.isEmpty()) {

            nama = ambilString(
                json,
                "nama_lengkap"
            );
        }

        this.namaPasien = nama;

        this.namaDokter =
            ambilString(json, "nama_dokter");

        this.namaPoli =
            ambilString(json, "nama_poli");

        this.tanggalKunjungan =
            ambilString(json, "tanggal_kunjungan");

        this.waktuDipanggil =
            ambilString(json, "waktu_dipanggil");

        this.waktuMulai =
            ambilString(json, "waktu_mulai");

        this.waktuSelesai =
            ambilString(json, "waktu_selesai");

        this.kodeStatusAntrean =
            ambilString(json, "kode_status_antrean");

        this.namaStatusAntrean =
            ambilString(json, "nama_status_antrean");

        this.statusKunjungan =
            ambilString(json, "status_kunjungan");

        String status =
            ambilString(json, "status_pemeriksaan");

        this.statusPemeriksaan =
            status.isEmpty()
                ? "Belum Dimulai"
                : status;

        this.catatanLayanan =
            ambilString(json, "catatan_layanan");
    }

    // =====================================
    // KONVERSI JSON KE MODEL
    // =====================================

    public static Pemeriksaan fromJson(
        JsonObject json
    ) {

        return new Pemeriksaan(json);
    }

    // =====================================
    // GETTER ID
    // =====================================

    public int getIdPemeriksaan() {
        return idPemeriksaan;
    }

    public int getIdAntrean() {
        return idAntrean;
    }

    public int getIdKunjungan() {
        return idKunjungan;
    }

    public int getIdPasien() {
        return idPasien;
    }

    public int getIdDokter() {
        return idDokter;
    }

    public int getIdPoli() {
        return idPoli;
    }

    // =====================================
    // GETTER DATA PASIEN DAN ANTREAN
    // =====================================

    public String getNomorAntrean() {
        return nomorAntrean;
    }

    public String getNamaPasien() {
        return namaPasien;
    }

    public String getNamaDokter() {
        return namaDokter;
    }

    public String getNamaPoli() {
        return namaPoli;
    }

    public String getTanggalKunjungan() {
        return tanggalKunjungan;
    }

    // =====================================
    // GETTER WAKTU PEMERIKSAAN
    // =====================================

    public String getWaktuDipanggil() {
        return waktuDipanggil;
    }

    public String getWaktuMulai() {
        return waktuMulai;
    }

    public String getWaktuSelesai() {
        return waktuSelesai;
    }

    // =====================================
    // GETTER STATUS
    // =====================================

    public String getKodeStatusAntrean() {
        return kodeStatusAntrean;
    }

    public String getNamaStatusAntrean() {
        return namaStatusAntrean;
    }

    public String getStatusKunjungan() {
        return statusKunjungan;
    }

    public String getStatusPemeriksaan() {
        return statusPemeriksaan;
    }

    public String getCatatanLayanan() {
        return catatanLayanan;
    }

    // =====================================
    // VALIDASI STATUS ANTREAN
    // =====================================

    public boolean isDipanggil() {

        return "DIPANGGIL".equalsIgnoreCase(
            kodeStatusAntrean
        );
    }

    public boolean isSedangDiperiksa() {

        return "SEDANG_DIPERIKSA".equalsIgnoreCase(
            kodeStatusAntrean
        ) || "DIPERIKSA".equalsIgnoreCase(
            kodeStatusAntrean
        );
    }

    public boolean isKunjunganAktif() {

        return "Terdaftar".equalsIgnoreCase(
            statusKunjungan
        );
    }

    // =====================================
    // VALIDASI STATUS PEMERIKSAAN
    // =====================================

    public boolean isBelumDimulai() {

        return "Belum Dimulai".equalsIgnoreCase(
            statusPemeriksaan
        );
    }

    public boolean isSedangBerlangsung() {

        return "Sedang Berlangsung".equalsIgnoreCase(
            statusPemeriksaan
        );
    }

    public boolean isSelesai() {

        return "Selesai".equalsIgnoreCase(
            statusPemeriksaan
        );
    }

    // =====================================
    // VALIDASI AKSI PEMERIKSAAN
    // =====================================

    public boolean bisaMulaiPemeriksaan() {

        return idAntrean > 0
            && isDipanggil()
            && isKunjunganAktif()
            && isBelumDimulai();
    }

    public boolean bisaSelesaikanPemeriksaan() {

        return idPemeriksaan > 0
            && isKunjunganAktif()
            && isSedangDiperiksa()
            && isSedangBerlangsung();
    }

    // =====================================
    // MEMBACA STRING JSON
    // =====================================

    private static String ambilString(
        JsonObject json,
        String key
    ) {

        if (
            json == null ||
            !json.has(key) ||
            json.get(key).isJsonNull()
        ) {

            return "";
        }

        return json.get(key).getAsString();
    }

    // =====================================
    // MEMBACA INTEGER JSON
    // =====================================

    private static int ambilInt(
        JsonObject json,
        String key
    ) {

        if (
            json == null ||
            !json.has(key) ||
            json.get(key).isJsonNull()
        ) {

            return 0;
        }

        return json.get(key).getAsInt();
    }

    // =====================================
    // REPRESENTASI OBJEK
    // =====================================

    @Override
    public String toString() {

        return nomorAntrean
            + " - "
            + namaPasien;
    }
}
