
package com.klinik.antrian.model;

import com.google.gson.JsonObject;
import com.google.gson.JsonElement;

public class Antrean {

    // =====================================
    // ATRIBUT DATA ANTREAN
    // =====================================

    private final int idAntrean;
    private final int idKunjungan;
    private final int idPasien;
    private final int idJadwal;
    private final int idStatus;
    private final int idPoli;
    private final int idDokter;

    private final String nomorAntrean;
    private final int urutanAntrean;

    private final String tanggalKunjungan;
    private final String waktuDaftar;
    private final String waktuDipanggil;

    private final int jumlahPanggilan;
    private final String catatanPetugas;

    private final String namaPoli;
    private final String namaDokter;

    private final String kodeStatus;
    private final String namaStatus;
    private final String statusKunjungan;

    // =====================================
    // CONSTRUCTOR
    // =====================================

    public Antrean(JsonObject json) {

        this.idAntrean =
            ambilInt(json, "id_antrean");

        this.idKunjungan =
            ambilInt(json, "id_kunjungan");

        this.idPasien =
            ambilInt(json, "id_pasien");

        this.idJadwal =
            ambilInt(json, "id_jadwal");

        this.idStatus =
            ambilInt(json, "id_status");

        this.idPoli =
            ambilInt(json, "id_poli");

        this.idDokter =
            ambilInt(json, "id_dokter");

        this.nomorAntrean =
            ambilString(json, "nomor_antrean");

        this.urutanAntrean =
            ambilInt(json, "urutan_antrean");

        this.tanggalKunjungan =
            ambilString(json, "tanggal_kunjungan");

        this.waktuDaftar =
            ambilString(json, "waktu_daftar");

        this.waktuDipanggil =
            ambilString(json, "waktu_dipanggil");

        this.jumlahPanggilan =
            ambilInt(json, "jumlah_panggilan");

        this.catatanPetugas =
            ambilString(json, "catatan_petugas");

        this.namaPoli =
            ambilString(json, "nama_poli");

        this.namaDokter =
            ambilString(json, "nama_dokter");

        this.kodeStatus =
            ambilString(json, "kode_status");

        this.namaStatus =
            ambilString(json, "nama_status");

        this.statusKunjungan =
            ambilString(json, "status_kunjungan");
    }

    // =====================================
    // KONVERSI DATA JSON
    // =====================================

    public static Antrean fromJson(JsonObject json) {

        return new Antrean(json);
    }

    // =====================================
    // MEMBACA DATA STRING
    // =====================================

    private static String ambilString(
        JsonObject json,
        String key
    ) {

        if (json == null || !json.has(key)) {
            return "";
        }

        JsonElement element = json.get(key);

        if (element == null || element.isJsonNull()) {
            return "";
        }

        return element.getAsString();
    }

    // =====================================
    // MEMBACA DATA INTEGER
    // =====================================

    private static int ambilInt(
        JsonObject json,
        String key
    ) {

        if (json == null || !json.has(key)) {
            return 0;
        }

        JsonElement element = json.get(key);

        if (element == null || element.isJsonNull()) {
            return 0;
        }

        return element.getAsInt();
    }

    // =====================================
    // GETTER
    // =====================================

    public int getIdAntrean() {
        return idAntrean;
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

    public int getIdStatus() {
        return idStatus;
    }

    public int getIdPoli() {
        return idPoli;
    }

    public int getIdDokter() {
        return idDokter;
    }

    public String getNomorAntrean() {
        return nomorAntrean;
    }

    public int getUrutanAntrean() {
        return urutanAntrean;
    }

    public String getTanggalKunjungan() {
        return tanggalKunjungan;
    }

    public String getWaktuDaftar() {
        return waktuDaftar;
    }

    public String getWaktuDipanggil() {
        return waktuDipanggil;
    }

    public int getJumlahPanggilan() {
        return jumlahPanggilan;
    }

    public String getCatatanPetugas() {
        return catatanPetugas;
    }

    public String getNamaPoli() {
        return namaPoli;
    }

    public String getNamaDokter() {
        return namaDokter;
    }

    public String getKodeStatus() {
        return kodeStatus;
    }

    public String getNamaStatus() {
        return namaStatus;
    }

    public String getStatusKunjungan() {
        return statusKunjungan;
    }

    // =====================================
    // PEMERIKSAAN STATUS ANTREAN
    // =====================================

    public boolean sudahMemilikiAntrean() {
        return idAntrean > 0;
    }

    public boolean isMenunggu() {
        return "MENUNGGU".equalsIgnoreCase(kodeStatus);
    }

    public boolean isDipanggil() {
        return "DIPANGGIL".equalsIgnoreCase(kodeStatus);
    }

    public boolean isDiperiksa() {
        return "DIPERIKSA".equalsIgnoreCase(kodeStatus);
    }

    public boolean isSelesai() {
        return "SELESAI".equalsIgnoreCase(kodeStatus);
    }

    public boolean isTidakHadir() {
        return "TIDAK_HADIR".equalsIgnoreCase(kodeStatus);
    }

    public boolean isDibatalkan() {
        return "DIBATALKAN".equalsIgnoreCase(kodeStatus);
    }

    public boolean isKunjunganAktif() {
        return "Terdaftar".equalsIgnoreCase(
            statusKunjungan
        );
    }

    // =====================================
    // REPRESENTASI DATA
    // =====================================

    @Override
    public String toString() {

        if (sudahMemilikiAntrean()) {

            return nomorAntrean
                + " - "
                + namaPoli;
        }

        return "Kunjungan "
            + idKunjungan
            + " - "
            + namaPoli;
    }
}
