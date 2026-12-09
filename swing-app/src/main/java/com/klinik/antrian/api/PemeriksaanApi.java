
package com.klinik.antrian.api;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class PemeriksaanApi {

    // ==========================================
    // ALAMAT API PEMERIKSAAN
    // ==========================================

    private static final String BASE_URL =
        "http://localhost/SANTIK---sitem-antrian-klinik-/"
        + "server-api/modules/pemeriksaan/index.php";

    // ==========================================
    // HTTP CLIENT DAN SESSION LOGIN BERSAMA
    // ==========================================

    private final HttpClient client =
        AuthApi.getSharedClient();


// ==========================================
// IDENTITAS DOKTER LOGIN
// ==========================================

public JsonObject getDokterLogin()
    throws IOException, InterruptedException {

    return getJson("dokter_login");
}


    // ==========================================
    // DAFTAR PASIEN DIPANGGIL
    // ==========================================

    public JsonObject getDaftarPemeriksaan(
        String tanggal,
        int idDokter
    ) throws IOException, InterruptedException {

        String query = "daftar"
            + "&tanggal=" + encode(tanggal)
            + "&id_dokter=" + idDokter;

        return getJson(query);
    }

    // ==========================================
    // DETAIL PELAYANAN PASIEN
    // ==========================================

    public JsonObject getDetailPemeriksaan(
        int idAntrean
    ) throws IOException, InterruptedException {

        return getJson(
            "detail&id_antrean=" + idAntrean
        );
    }

    // ==========================================
    // MULAI PEMERIKSAAN
    // ==========================================

    public JsonObject mulaiPemeriksaan(
        int idAntrean
    ) throws IOException, InterruptedException {

        JsonObject data = new JsonObject();

        data.addProperty(
            "id_antrean",
            idAntrean
        );

        return postJson(
            "mulai",
            data
        );
    }

    // ==========================================
    // UBAH STATUS PEMERIKSAAN
    // ==========================================

    public JsonObject ubahStatusPemeriksaan(
        int idPemeriksaan,
        String status,
        String catatan
    ) throws IOException, InterruptedException {

        JsonObject data = new JsonObject();

        data.addProperty(
            "id_pemeriksaan",
            idPemeriksaan
        );

        data.addProperty(
            "status_pemeriksaan",
            status
        );

        if (catatan != null) {

            data.addProperty(
                "catatan_layanan",
                catatan
            );
        }

        return postJson(
            "ubah_status",
            data
        );
    }

    // ==========================================
    // SELESAIKAN PEMERIKSAAN
    // ==========================================

    public JsonObject selesaiPemeriksaan(
        int idPemeriksaan,
        String catatan
    ) throws IOException, InterruptedException {

        JsonObject data = new JsonObject();

        data.addProperty(
            "id_pemeriksaan",
            idPemeriksaan
        );

        if (catatan != null) {

            data.addProperty(
                "catatan_layanan",
                catatan
            );
        }

        return postJson(
            "selesai",
            data
        );
    }

    // ==========================================
    // RIWAYAT PEMERIKSAAN
    // ==========================================

    public JsonObject getRiwayatPemeriksaan(
        String tanggal,
        int idDokter
    ) throws IOException, InterruptedException {

        String query = "riwayat"
            + "&tanggal=" + encode(tanggal)
            + "&id_dokter=" + idDokter;

        return getJson(query);
    }

    // ==========================================
    // REQUEST GET
    // ==========================================

    private JsonObject getJson(
        String action
    ) throws IOException, InterruptedException {

        HttpRequest request =
            HttpRequest.newBuilder()

                .uri(URI.create(
                    BASE_URL + "?action=" + action
                ))

                .timeout(Duration.ofSeconds(30))

                .header(
                    "Accept",
                    "application/json"
                )

                .GET()

                .build();

        return kirimRequest(request);
    }

    // ==========================================
    // REQUEST POST
    // ==========================================

    private JsonObject postJson(
        String action,
        JsonObject data
    ) throws IOException, InterruptedException {

        HttpRequest request =
            HttpRequest.newBuilder()

                .uri(URI.create(
                    BASE_URL + "?action=" + action
                ))

                .timeout(Duration.ofSeconds(30))

                .header(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                )

                .header(
                    "Accept",
                    "application/json"
                )

                .POST(
                    HttpRequest.BodyPublishers.ofString(
                        data.toString(),
                        StandardCharsets.UTF_8
                    )
                )

                .build();

        return kirimRequest(request);
    }

    // ==========================================
    // MENGIRIM REQUEST KE SERVER
    // ==========================================

    private JsonObject kirimRequest(
        HttpRequest request
    ) throws IOException, InterruptedException {

        HttpResponse<String> response =
            client.send(
                request,
                HttpResponse.BodyHandlers.ofString(
                    StandardCharsets.UTF_8
                )
            );

        JsonObject hasil;

        try {

            hasil = JsonParser
                .parseString(response.body())
                .getAsJsonObject();

        } catch (Exception e) {

            throw new IOException(
                "Respons API pemeriksaan bukan JSON valid.",
                e
            );
        }

        String pesan = "Terjadi kesalahan pada API.";

        if (
            hasil.has("message") &&
            !hasil.get("message").isJsonNull()
        ) {

            pesan = hasil
                .get("message")
                .getAsString();
        }

        // VALIDASI HTTP STATUS

        if (
            response.statusCode() < 200 ||
            response.statusCode() >= 300
        ) {

            throw new IOException(
                "HTTP "
                + response.statusCode()
                + ": "
                + pesan
            );
        }

        // VALIDASI STATUS RESPONSE JSON

        if (
            !hasil.has("status") ||
            hasil.get("status").isJsonNull() ||
            !hasil.get("status").getAsBoolean()
        ) {

            throw new IOException(pesan);
        }

        return hasil;
    }

    // ==========================================
    // ENCODE PARAMETER URL
    // ==========================================

    private String encode(String nilai) {

        return URLEncoder.encode(
            nilai == null ? "" : nilai.trim(),
            StandardCharsets.UTF_8
        );
    }
}
