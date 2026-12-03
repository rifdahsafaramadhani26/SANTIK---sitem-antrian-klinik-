
package com.klinik.antrian.api;

import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class AuthApi {

    private static final String BASE_URL =
    "http://localhost/SANTIK---sitem-antrian-klinik-/server-api/modules/auth/index.php";

    private static final CookieManager cookieManager =
        new CookieManager(null, CookiePolicy.ACCEPT_ALL);

    private static final HttpClient client =
        HttpClient.newBuilder()
            .cookieHandler(cookieManager)
            .build();

    private static final Gson gson = new Gson();

    // =================================
    // LOGIN
    // =================================

    public JsonObject login(
        String username,
        String password
    ) throws IOException, InterruptedException {

        JsonObject data = new JsonObject();

        data.addProperty("username", username);
        data.addProperty("password", password);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "?action=login"))
            .header("Content-Type", "application/json")
            .POST(
                HttpRequest.BodyPublishers.ofString(
                    gson.toJson(data)
                )
            )
            .build();

        return kirimRequest(request);
    }

    // =================================
    // CEK STATUS LOGIN
    // =================================

    public JsonObject cekSesi()
        throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "?action=me"))
            .GET()
            .build();

        return kirimRequest(request);
    }

    // =================================
    // LOGOUT
    // =================================

    public JsonObject logout()
        throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "?action=logout"))
            .GET()
            .build();

        return kirimRequest(request);
    }

    // =================================
    // KIRIM REQUEST KE PHP
    // =================================

    private JsonObject kirimRequest(
        HttpRequest request
    ) throws IOException, InterruptedException {

        HttpResponse<String> response =
            client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

        return JsonParser.parseString(
            response.body()
        ).getAsJsonObject();
    }
}
