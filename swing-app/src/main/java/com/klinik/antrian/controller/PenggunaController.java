
package com.klinik.antrian.controller;

import com.klinik.antrian.api.AuthApi;
import com.google.gson.JsonObject;

public class PenggunaController {

    private final AuthApi authApi;

    public PenggunaController() {
        authApi = new AuthApi();
    }

    // =================================
    // DAFTAR AKUN
    // =================================

    public JsonObject getDaftarAkun() {

        try {
            return authApi.getDaftarAkun();

        } catch (Exception e) {
            return error(
                "Gagal mengambil daftar akun: " + e.getMessage()
            );
        }
    }

    // =================================
    // DAFTAR ROLE
    // =================================

    public JsonObject getDaftarRole() {

        try {
            return authApi.getDaftarRole();

        } catch (Exception e) {
            return error(
                "Gagal mengambil daftar role: " + e.getMessage()
            );
        }
    }

    // =================================
    // TAMBAH AKUN
    // =================================

    public JsonObject tambahAkun(
        String username,
        String password,
        String namaLengkap,
        int idRole
    ) {

        if (username == null || username.trim().isEmpty()
            || password == null || password.isEmpty()
            || namaLengkap == null || namaLengkap.trim().isEmpty()
            || idRole <= 0) {

            return error("Semua data akun wajib diisi.");
        }

        try {

            return authApi.tambahAkun(
                username.trim(),
                password,
                namaLengkap.trim(),
                idRole
            );

        } catch (Exception e) {

            return error(
                "Gagal menambahkan akun: " + e.getMessage()
            );
        }
    }

    // =================================
    // UBAH AKUN
    // =================================

    public JsonObject ubahAkun(
        int idPengguna,
        String username,
        String namaLengkap,
        int idRole,
        String password
    ) {

        if (idPengguna <= 0
            || username == null || username.trim().isEmpty()
            || namaLengkap == null || namaLengkap.trim().isEmpty()
            || idRole <= 0) {

            return error("Data akun tidak lengkap.");
        }

        try {

            return authApi.ubahAkun(
                idPengguna,
                username.trim(),
                namaLengkap.trim(),
                idRole,
                password == null ? "" : password
            );

        } catch (Exception e) {

            return error(
                "Gagal mengubah akun: " + e.getMessage()
            );
        }
    }

    // =================================
    // NONAKTIFKAN AKUN
    // =================================

    public JsonObject nonaktifkanAkun(int idPengguna) {

        if (idPengguna <= 0) {
            return error("ID pengguna tidak valid.");
        }

        try {

            return authApi.nonaktifkanAkun(idPengguna);

        } catch (Exception e) {

            return error(
                "Gagal menonaktifkan akun: " + e.getMessage()
            );
        }
    }

    // =================================
    // AKTIFKAN KEMBALI AKUN
    // =================================

    public JsonObject aktifkanAkun(int idPengguna) {

        if (idPengguna <= 0) {
            return error("ID pengguna tidak valid.");
        }

        try {

            return authApi.aktifkanAkun(idPengguna);

        } catch (Exception e) {

            return error(
                "Gagal mengaktifkan akun: " + e.getMessage()
            );
        }
    }

    // =================================
    // RESPONSE ERROR
    // =================================

    private JsonObject error(String pesan) {

        JsonObject result = new JsonObject();

        result.addProperty("success", false);
        result.addProperty("message", pesan);

        return result;
    }
}
