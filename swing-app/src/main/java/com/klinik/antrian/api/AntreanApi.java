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

public class AntreanApi {

    // =====================================
    // BASE URL API ANTREAN
    // =====================================

    private static final String BASE_URL =
        "http://localhost/SANTIK---sitem-antrian-klinik-/server-api/modules/antrean/index.php";

    // Menggunakan session login yang sama
    // dengan modul lainnya.

    private final HttpClient client =
        AuthApi.getSharedClient();

    // =====================================
    // GET DAFTAR ANTREAN
    // =====================================

    public JsonObject getDaftarAntrean(
        String tanggal,
        int idPoli
    ) {

        String endpoint = "?action=daftar";

        if (tanggal != null &&
            !tanggal.trim().isEmpty()) {

            endpoint += "&tanggal=" +
                URLEncoder.encode(
                    tanggal.trim(),
                    StandardCharsets.UTF_8
                );
        }

        if (idPoli > 0) {

            endpoint += "&id_poli=" + idPoli;
        }

        return kirim(
            "GET",
            endpoint,
            null
        );
    }

    // =====================================
    // GET CALON ANTREAN
    // =====================================

    public JsonObject getCalonAntrean(
        String tanggal,
        int idPoli
    ) {

        String endpoint = "?action=calon";

        if (tanggal != null &&
            !tanggal.trim().isEmpty()) {

            endpoint += "&tanggal=" +
                URLEncoder.encode(
                    tanggal.trim(),
                    StandardCharsets.UTF_8
                );
        }

        if (idPoli > 0) {

            endpoint += "&id_poli=" + idPoli;
        }

        return kirim(
            "GET",
            endpoint,
            null
        );
    }

    // =====================================
    // GET DATA STATUS ANTREAN
    // =====================================

    public JsonObject getStatusAntrean() {

        return kirim(
            "GET",
            "?action=status",
            null
        );
    }

    // =====================================
    // GET DATA POLI
    // =====================================

    public JsonObject getPoli() {

        return kirim(
            "GET",
            "?action=poli",
            null
        );
    }

    // =====================================
    // POST BUAT NOMOR ANTREAN
    // =====================================

    public JsonObject buatAntrean(
        int idKunjungan
    ) {

        if (idKunjungan <= 0) {

            throw new IllegalArgumentException(
                "ID kunjungan tidak valid."
            );
        }

        JsonObject json = new JsonObject();

        json.addProperty(
            "id_kunjungan",
            idKunjungan
        );

        return kirim(
            "POST",
            "?action=buat",
            json
        );
    }

    // =====================================
    // POST PANGGIL PASIEN
    // =====================================

    public JsonObject panggilAntrean(
        int idAntrean
    ) {

        return kelolaAntrean(
            "panggil",
            idAntrean,
            null
        );
    }

    // =====================================
    // POST PANGGIL ULANG PASIEN
    // =====================================

    public JsonObject panggilUlang(
        int idAntrean
    ) {

        return kelolaAntrean(
            "panggil_ulang",
            idAntrean,
            null
        );
    }

    // =====================================
    // POST PASIEN TIDAK HADIR
    // =====================================

    public JsonObject tidakHadir(
        int idAntrean,
        String catatan
    ) {

        return kelolaAntrean(
            "tidak_hadir",
            idAntrean,
            catatan
        );
    }

    // =====================================
    // POST BATALKAN ANTREAN
    // =====================================

    public JsonObject batalkanAntrean(
        int idAntrean,
        String catatan
    ) {

        return kelolaAntrean(
            "batalkan",
            idAntrean,
            catatan
        );
    }

    // =====================================
    // PENGELOLAAN STATUS ANTREAN
    // =====================================

    private JsonObject kelolaAntrean(
        String action,
        int idAntrean,
        String catatan
    ) {

        if (idAntrean <= 0) {

            throw new IllegalArgumentException(
                "ID antrean tidak valid."
            );
        }

        JsonObject json = new JsonObject();

        json.addProperty(
            "id_antrean",
            idAntrean
        );

        if (catatan != null &&
            !catatan.trim().isEmpty()) {

            json.addProperty(
                "catatan_petugas",
                catatan.trim()
            );
        }

        return kirim(
            "POST",
            "?action=" + action,
            json
        );
    }

    // =====================================
    // MENGIRIM REQUEST KE SERVER
    // =====================================

    private JsonObject kirim(
        String method,
        String endpoint,
        JsonObject body
    ) {

        try {

            HttpRequest.Builder builder =
                HttpRequest.newBuilder()
                    .uri(
                        URI.create(
                            BASE_URL + endpoint
                        )
                    )
                    .timeout(
                        Duration.ofSeconds(30)
                    )
                    .header(
                        "Accept",
                        "application/json"
                    );

            HttpRequest request;

            if ("GET".equals(method)) {

                request = builder
                    .GET()
                    .build();

            } else {

                builder.header(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                );

                request = builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(
                        body == null
                            ? "{}"
                            : body.toString(),
                        StandardCharsets.UTF_8
                    )
                ).build();
            }

            HttpResponse<String> response =
                client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(
                        StandardCharsets.UTF_8
                    )
                );

            return periksaResponse(response);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                "Permintaan API antrean dihentikan.",
                e
            );

        } catch (RuntimeException e) {

            throw e;

        } catch (Exception e) {

            throw new RuntimeException(
                "Gagal mengakses API antrean: "
                + e.getMessage(),
                e
            );
        }
    }

    // =====================================
    // MEMERIKSA RESPONSE API
    // =====================================

    private JsonObject periksaResponse(
        HttpResponse<String> response
    ) {

        JsonObject json;

        try {

            JsonElement element =
                JsonParser.parseString(
                    response.body()
                );

            if (!element.isJsonObject()) {

                throw new RuntimeException(
                    "Response bukan objek JSON."
                );
            }

            json = element.getAsJsonObject();

        } catch (Exception e) {

            throw new RuntimeException(
                "Response API antrean tidak valid."
                + "\nHTTP Status: "
                + response.statusCode(),
                e
            );
        }

        String pesan = json.has("message")
            && !json.get("message").isJsonNull()
            ? json.get("message").getAsString()
            : "Terjadi kesalahan pada API antrean.";

        // Periksa HTTP status.

        if (
            response.statusCode() < 200 ||
            response.statusCode() >= 300
        ) {

            throw new RuntimeException(
                "HTTP "
                + response.statusCode()
                + ": "
                + pesan
            );
        }

        // Periksa status dari response JSON.

        if (
            !json.has("status") ||
            json.get("status").isJsonNull() ||
            !json.get("status").getAsBoolean()
        ) {

            throw new RuntimeException(pesan);
        }

        return json;
    }
}
