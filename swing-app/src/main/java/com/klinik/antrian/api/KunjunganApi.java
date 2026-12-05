package com.klinik.antrian.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;

public class KunjunganApi {

    private static final String BASE_URL =
        "http://localhost/SANTIK---sitem-antrian-klinik-/server-api/modules/kunjungan/";

    private final HttpClient client =
    AuthApi.getSharedClient();

    // GET DATA POLI
    public JsonObject getPoli() {
        return kirim("GET", "?action=poli", null);
    }

    // GET DOKTER BERDASARKAN POLI
    public JsonObject getDokter(int idPoli) {
        if (idPoli <= 0) {
            throw new IllegalArgumentException("ID poli tidak valid.");
        }

        return kirim(
            "GET",
            "?action=dokter&id_poli=" + idPoli,
            null
        );
    }

    // GET JADWAL PRAKTIK
    public JsonObject getJadwal(int idPoli, int idDokter) {
        String url = "?action=jadwal";

        if (idPoli > 0) {
            url += "&id_poli=" + idPoli;
        }

        if (idDokter > 0) {
            url += "&id_dokter=" + idDokter;
        }

        return kirim("GET", url, null);
    }

    // POST DAFTAR KUNJUNGAN
    public JsonObject daftarKunjungan(
        int idPasien,
        int idJadwal,
        String tanggal,
        String keluhan
    ) {
        JsonObject json = new JsonObject();

        json.addProperty("id_pasien", idPasien);
        json.addProperty("id_jadwal", idJadwal);
        json.addProperty("tanggal_kunjungan", tanggal);
        json.addProperty("keluhan_singkat", keluhan);

        return kirim("POST", "?action=daftar", json);
    }

    // GET RIWAYAT KUNJUNGAN
    public JsonObject getRiwayat(int idPasien) {
        if (idPasien <= 0) {
            throw new IllegalArgumentException("ID pasien tidak valid.");
        }

        return kirim(
            "GET",
            "?action=riwayat&id_pasien=" + idPasien,
            null
        );

    }


// GET SELURUH RIWAYAT KUNJUNGAN
public JsonObject getSemuaRiwayat() {
    return kirim(
        "GET",
        "?action=riwayat",
        null
    );
}


    // PUT BATALKAN KUNJUNGAN
    public JsonObject batalkanKunjungan(int idKunjungan) {
        if (idKunjungan <= 0) {
            throw new IllegalArgumentException("ID kunjungan tidak valid.");
        }

        JsonObject json = new JsonObject();
        json.addProperty("id_kunjungan", idKunjungan);

        return kirim("PUT", "?action=batalkan", json);
    }

    // KIRIM REQUEST
    private JsonObject kirim(
        String method,
        String endpoint,
        JsonObject body
    ) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json");

            if (body != null) {
                builder.header(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                );
            }

            HttpRequest request;

            if ("GET".equals(method)) {
                request = builder.GET().build();
            } else {
                request = builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(
                        body.toString(),
                        StandardCharsets.UTF_8
                    )
                ).build();
            }

            HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString(
                    StandardCharsets.UTF_8
                )
            );

            JsonElement element =
                JsonParser.parseString(response.body());

            if (!element.isJsonObject()) {
                throw new RuntimeException(
                    "Response API bukan objek JSON."
                );
            }

            JsonObject json = element.getAsJsonObject();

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
                !json.get("status").getAsBoolean()) {

                String pesan = json.has("message")
                    ? json.get("message").getAsString()
                    : "Permintaan gagal.";

                throw new RuntimeException(pesan);
            }

            return json;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                "Permintaan dihentikan.", e
            );

        } catch (Exception e) {
            throw new RuntimeException(
                "Gagal mengakses API kunjungan: "
                + e.getMessage(), e
            );
        }
    }
}
