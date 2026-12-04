package com.klinik.antrian.api;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;

public class DokterApi {

    private static final String BASE_URL =
        "http://localhost/SANTIK---sitem-antrian-klinik-/server-api/modules/dokter/";

    private final HttpClient client =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    // =================================
    // GET: MENGAMBIL DATA DOKTER
    // =================================

    public JsonObject getDokter(
        int page,
        int limit,
        String search
    ) {

        try {

            String url = BASE_URL
                + "?page=" + page
                + "&limit=" + limit;

            if (search != null && !search.trim().isEmpty()) {

                url += "&search=" + URLEncoder.encode(
                    search.trim(),
                    StandardCharsets.UTF_8
                );
            }

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .GET()
                .build();

            HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString(
                    StandardCharsets.UTF_8
                )
            );

            return periksaResponse(response);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                "Pengambilan data dokter dihentikan.",
                e
            );

        } catch (Exception e) {

            throw new RuntimeException(
                "Gagal mengambil data dokter: " + e.getMessage(),
                e
            );
        }
    }

    // =================================
    // POST: TAMBAH DATA DOKTER
    // =================================

    public JsonObject tambahDokter(
        Integer idPengguna,
        String nama,
        String noSip,
        String spesialisasi,
        int aktif
    ) {

        JsonObject json = new JsonObject();

        if (idPengguna == null) {
            json.add("id_pengguna", null);
        } else {
            json.addProperty("id_pengguna", idPengguna);
        }

        json.addProperty("nama_dokter", nama);
        json.addProperty("no_sip", noSip);
        json.addProperty("spesialisasi", spesialisasi);
        json.addProperty("aktif", aktif);

        return kirimJson("POST", json);
    }

    // =================================
    // PUT: UBAH DATA DOKTER
    // =================================

    public JsonObject ubahDokter(
        int id,
        Integer idPengguna,
        String nama,
        String noSip,
        String spesialisasi,
        int aktif
    ) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "ID dokter tidak valid."
            );
        }

        JsonObject json = new JsonObject();

        json.addProperty("id_dokter", id);

        if (idPengguna == null) {
            json.add("id_pengguna", null);
        } else {
            json.addProperty("id_pengguna", idPengguna);
        }

        json.addProperty("nama_dokter", nama);
        json.addProperty("no_sip", noSip);
        json.addProperty("spesialisasi", spesialisasi);
        json.addProperty("aktif", aktif);

        return kirimJson("PUT", json);
    }

    // =================================
    // DELETE: HAPUS DATA DOKTER
    // =================================

    public JsonObject hapusDokter(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "ID dokter tidak valid."
            );
        }

        JsonObject json = new JsonObject();

        json.addProperty("id_dokter", id);

        return kirimJson("DELETE", json);
    }

    // =================================
    // MENGIRIM REQUEST JSON
    // =================================

    private JsonObject kirimJson(
        String method,
        JsonObject json
    ) {

        try {

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .timeout(Duration.ofSeconds(30))
                .header(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                )
                .header(
                    "Accept",
                    "application/json"
                )
                .method(
                    method,
                    HttpRequest.BodyPublishers.ofString(
                        json.toString(),
                        StandardCharsets.UTF_8
                    )
                )
                .build();

            HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString(
                    StandardCharsets.UTF_8
                )
            );

            return periksaResponse(response);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                "Proses " + method + " dokter dihentikan.",
                e
            );

        } catch (Exception e) {

            throw new RuntimeException(
                "Gagal menjalankan " + method
                + " dokter: " + e.getMessage(),
                e
            );
        }
    }

    // =================================
    // MEMERIKSA RESPONSE API
    // =================================

    private JsonObject periksaResponse(
        HttpResponse<String> response
    ) {

        JsonObject json;

        String body = response.body();

        try {

            JsonElement element = JsonParser.parseString(body);

            if (!element.isJsonObject()) {
                throw new RuntimeException(
                    "Response bukan objek JSON."
                );
            }

            json = element.getAsJsonObject();

        } catch (Exception e) {

            throw new RuntimeException(
                "Response API bukan JSON yang valid.\n"
                + "HTTP Status: " + response.statusCode()
                + "\nResponse: " + body,
                e
            );
        }

        if (
            response.statusCode() < 200 ||
            response.statusCode() >= 300
        ) {

            String pesan = json.has("message")
                && !json.get("message").isJsonNull()
                ? json.get("message").getAsString()
                : "Terjadi kesalahan pada server.";

            throw new RuntimeException(
                "HTTP " + response.statusCode() + ": " + pesan
            );
        }

        if (
            !json.has("status") ||
            json.get("status").isJsonNull() ||
            !json.get("status").getAsBoolean()
        ) {

            String pesan = json.has("message")
                && !json.get("message").isJsonNull()
                ? json.get("message").getAsString()
                : "Terjadi kesalahan pada API.";

            throw new RuntimeException(pesan);
        }

        return json;
    }
}
