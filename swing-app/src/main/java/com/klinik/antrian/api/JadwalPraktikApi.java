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

public class JadwalPraktikApi {

    private static final String BASE_URL =
        "http://localhost/SANTIK---sitem-antrian-klinik-/server-api/modules/jadwal_praktik/";

    private final HttpClient client =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    // GET DATA JADWAL
    public JsonObject getJadwal(
        int page, int limit, String search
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
            throw new RuntimeException("Pengambilan jadwal dihentikan.", e);

        } catch (Exception e) {
            throw new RuntimeException(
                "Gagal mengambil jadwal: " + e.getMessage(), e
            );
        }
    }

    // POST TAMBAH JADWAL
    public JsonObject tambahJadwal(
        int idDokter,
        int idPoli,
        String hari,
        String jamMulai,
        String jamSelesai,
        int kuota,
        int aktif
    ) {
        JsonObject json = new JsonObject();

        json.addProperty("id_dokter", idDokter);
        json.addProperty("id_poli", idPoli);
        json.addProperty("hari", hari);
        json.addProperty("jam_mulai", jamMulai);
        json.addProperty("jam_selesai", jamSelesai);
        json.addProperty("kuota_antrian", kuota);
        json.addProperty("aktif", aktif);

        return kirimJson("POST", json);
    }

    // PUT UBAH JADWAL
    public JsonObject ubahJadwal(
        int idJadwal,
        int idDokter,
        int idPoli,
        String hari,
        String jamMulai,
        String jamSelesai,
        int kuota,
        int aktif
    ) {
        if (idJadwal <= 0) {
            throw new IllegalArgumentException("ID jadwal tidak valid.");
        }

        JsonObject json = new JsonObject();

        json.addProperty("id_jadwal", idJadwal);
        json.addProperty("id_dokter", idDokter);
        json.addProperty("id_poli", idPoli);
        json.addProperty("hari", hari);
        json.addProperty("jam_mulai", jamMulai);
        json.addProperty("jam_selesai", jamSelesai);
        json.addProperty("kuota_antrian", kuota);
        json.addProperty("aktif", aktif);

        return kirimJson("PUT", json);
    }

    // DELETE HAPUS JADWAL
    public JsonObject hapusJadwal(int idJadwal) {
        if (idJadwal <= 0) {
            throw new IllegalArgumentException("ID jadwal tidak valid.");
        }

        JsonObject json = new JsonObject();
        json.addProperty("id_jadwal", idJadwal);

        return kirimJson("DELETE", json);
    }

    // KIRIM JSON
    private JsonObject kirimJson(
        String method, JsonObject json
    ) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Accept", "application/json")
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
            throw new RuntimeException("Proses jadwal dihentikan.", e);

        } catch (Exception e) {
            throw new RuntimeException(
                "Gagal menjalankan " + method + ": " + e.getMessage(), e
            );
        }
    }

    // VALIDASI RESPONSE
    private JsonObject periksaResponse(
        HttpResponse<String> response
    ) {
        JsonObject json;

        try {
            JsonElement element = JsonParser.parseString(response.body());

            if (!element.isJsonObject()) {
                throw new RuntimeException("Response bukan objek JSON.");
            }

            json = element.getAsJsonObject();

        } catch (Exception e) {
            throw new RuntimeException(
                "Response API tidak valid. HTTP "
                + response.statusCode()
                + ": " + response.body(), e
            );
        }

        if (response.statusCode() < 200 ||
            response.statusCode() >= 300) {

            String pesan = json.has("message")
                ? json.get("message").getAsString()
                : "Kesalahan server.";

            throw new RuntimeException(
                "HTTP " + response.statusCode() + ": " + pesan
            );
        }

        if (!json.has("status") ||
            json.get("status").isJsonNull() ||
            !json.get("status").getAsBoolean()) {

            String pesan = json.has("message")
                ? json.get("message").getAsString()
                : "Kesalahan API.";

            throw new RuntimeException(pesan);
        }

        return json;
    }
}
