package com.klinik.antrian.api;

import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class AuthApi {

    // ==========================================
    // BASE URL API
    // ==========================================

    private static final String BASE_URL =
        "http://localhost/SANTIK---sitem-antrian-klinik-/server-api/modules/auth/index.php";

    // ==========================================
    // SESSION COOKIE
    // ==========================================

    private static final CookieManager cookieManager =
        new CookieManager(null, CookiePolicy.ACCEPT_ALL);

    private static final HttpClient client =
        HttpClient.newBuilder()
            .cookieHandler(cookieManager)
            .connectTimeout(Duration.ofSeconds(15))
            .build();

            // ==========================================
// HTTP CLIENT BERSAMA UNTUK SEMUA API
// ==========================================

public static HttpClient getSharedClient() {
    return client;
}

            // ==========================================
// HTTP CLIENT BERSAMA UNTUK SEMUA API
// ==========================================

public static HttpClient getSharedClient() {
    return client;
}

    private static final Gson gson = new Gson();

    // ==========================================
    // LOGIN
    // ==========================================

    public JsonObject login(
        String username,
        String password
    ) throws IOException, InterruptedException {

        JsonObject data = new JsonObject();

        data.addProperty("username", username);
        data.addProperty("password", password);

        return postJson("login", data);
    }

    // ==========================================
    // CEK SESSION LOGIN
    // ==========================================

    public JsonObject cekSesi()
        throws IOException, InterruptedException {

        return getJson("me");
    }

    // ==========================================
    // LOGOUT
    // ==========================================

   public JsonObject logout()
    throws IOException, InterruptedException {

    try {
        return getJson("logout");
    } finally {
        // Hapus cookie session setelah logout
        cookieManager.getCookieStore().removeAll();
    }
}

    // ==========================================
    // DAFTAR AKUN
    // ==========================================

    public JsonObject getDaftarAkun()
        throws IOException, InterruptedException {

        return getJson("list");
    }

    // ==========================================
    // DAFTAR ROLE
    // ==========================================

    public JsonObject getDaftarRole()
        throws IOException, InterruptedException {

        return getJson("roles");
    }

    // ==========================================
    // TAMBAH AKUN
    // ==========================================

    public JsonObject tambahAkun(
        String username,
        String password,
        String namaLengkap,
        int idRole
    ) throws IOException, InterruptedException {

        JsonObject data = new JsonObject();

        data.addProperty("username", username);
        data.addProperty("password", password);
        data.addProperty("nama_lengkap", namaLengkap);
        data.addProperty("id_role", idRole);

        return postJson("create", data);
    }

    // ==========================================
    // UBAH AKUN
    // ==========================================

    public JsonObject ubahAkun(
        int idPengguna,
        String username,
        String namaLengkap,
        int idRole,
        String password
    ) throws IOException, InterruptedException {

        JsonObject data = new JsonObject();

        data.addProperty("id_pengguna", idPengguna);
        data.addProperty("username", username);
        data.addProperty("nama_lengkap", namaLengkap);
        data.addProperty("id_role", idRole);

        if (password != null && !password.isEmpty()) {
            data.addProperty("password", password);
        }

        return postJson("update", data);
    }

    // ==========================================
    // NONAKTIFKAN AKUN
    // ==========================================

    public JsonObject nonaktifkanAkun(
        int idPengguna
    ) throws IOException, InterruptedException {

        JsonObject data = new JsonObject();

        data.addProperty("id_pengguna", idPengguna);

        return postJson("deactivate", data);
    }

    // ==========================================
    // AKTIFKAN KEMBALI AKUN
    // ==========================================

    public JsonObject aktifkanAkun(
        int idPengguna
    ) throws IOException, InterruptedException {

        JsonObject data = new JsonObject();

        data.addProperty("id_pengguna", idPengguna);

        return postJson("activate", data);
    }

    // ==========================================
    // KELOLA HAK AKSES
    // MENGAMBIL SEMUA DATA
    // ==========================================

    public JsonObject getDaftarHakAkses()
        throws IOException, InterruptedException {

        return getJson("hak_akses_list");
    }

    // ==========================================
    // KELOLA HAK AKSES
    // MENGAMBIL DATA BERDASARKAN ROLE
    // ==========================================

    public JsonObject getDaftarHakAkses(
        int idRole
    ) throws IOException, InterruptedException {

        if (idRole <= 0) {
            throw new IllegalArgumentException(
                "ID role harus lebih dari 0."
            );
        }

        return getJson(
            "hak_akses_list&id_role=" + idRole
        );
    }

    // ==========================================
    // KELOLA HAK AKSES
    // SIMPAN / PERBARUI DATA
    // ==========================================

    public JsonObject simpanHakAkses(
        int idRole,
        String namaModul,
        boolean bolehLihat,
        boolean bolehTambah,
        boolean bolehUbah,
        boolean bolehHapus
    ) throws IOException, InterruptedException {

        if (idRole <= 0) {
            throw new IllegalArgumentException(
                "ID role tidak valid."
            );
        }

        if (namaModul == null || namaModul.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Nama modul wajib diisi."
            );
        }

        JsonObject data = new JsonObject();

        data.addProperty("id_role", idRole);

        data.addProperty(
            "nama_modul",
            namaModul.trim().toUpperCase()
        );

        data.addProperty("boleh_lihat", bolehLihat ? 1 : 0);
        data.addProperty("boleh_tambah", bolehTambah ? 1 : 0);
        data.addProperty("boleh_ubah", bolehUbah ? 1 : 0);
        data.addProperty("boleh_hapus", bolehHapus ? 1 : 0);

        return postJson("hak_akses_simpan", data);
    }

    // ==========================================
    // GET REQUEST
    // ==========================================

    private JsonObject getJson(
        String action
    ) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "?action=" + action))
            .timeout(Duration.ofSeconds(30))
            .header("Accept", "application/json")
            .GET()
            .build();

        return kirimRequest(request);
    }

    // ==========================================
    // POST REQUEST
    // ==========================================

    private JsonObject postJson(
        String action,
        JsonObject data
    ) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "?action=" + action))
            .timeout(Duration.ofSeconds(30))
            .header("Accept", "application/json")
            .header(
                "Content-Type",
                "application/json; charset=UTF-8"
            )
            .POST(
                HttpRequest.BodyPublishers.ofString(
                    gson.toJson(data),
                    StandardCharsets.UTF_8
                )
            )
            .build();

        return kirimRequest(request);
    }

    // ==========================================
    // KIRIM REQUEST KE SERVER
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

        String body = response.body();

        try {

            JsonObject json = JsonParser
                .parseString(body)
                .getAsJsonObject();

            if (!json.has("success")) {
                throw new IOException(
                    "Format response API tidak valid."
                );
            }

            return json;

        } catch (Exception e) {

            if (e instanceof IOException) {
                throw (IOException) e;
            }

            String detail = body == null || body.isEmpty()
                ? "(Respons kosong)"
                : body.substring(
                    0,
                    Math.min(body.length(), 300)
                );

            throw new IOException(
                "Gagal membaca response API."
                + " HTTP Status: "
                + response.statusCode()
                + ". Response: "
                + detail,
                e
            );
        }
    }
}
