
package com.klinik.antrian.api;

import com.google.gson.JsonObject;

public class TesPasienApi {

    public static void main(String[] args) {

        PasienApi api = new PasienApi();

        try {
            JsonObject hasil = api.getPasien(1, 50, "");

            System.out.println("=== TES API PASIEN ===");

            System.out.println(
                "Status: " + hasil.get("status")
            );

            System.out.println(
                "Pesan: " + hasil.get("message")
            );

            System.out.println(
                "Jumlah data: "
                + hasil.getAsJsonArray("data").size()
            );

            System.out.println("KONEKSI BERHASIL!");

        } catch (Exception e) {
            System.out.println("KONEKSI GAGAL!");
            e.printStackTrace();
        }
    }
}
