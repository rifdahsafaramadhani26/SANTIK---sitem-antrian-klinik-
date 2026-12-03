
package com.klinik.antrian.controller;

import com.klinik.antrian.api.AuthApi;
import com.google.gson.JsonObject;

public class AuthController {

    private final AuthApi authApi;

    public AuthController() {
        authApi = new AuthApi();
    }

    // ==============================
    // PROSES LOGIN
    // ==============================

    public JsonObject login(
        String username,
        String password
    ) {

        try {

            if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {

                JsonObject result = new JsonObject();
                result.addProperty("success", false);
                result.addProperty(
                    "message",
                    "Username dan password wajib diisi."
                );

                return result;
            }

            return authApi.login(
                username.trim(),
                password
            );

        } catch (Exception e) {

            JsonObject result = new JsonObject();
            result.addProperty("success", false);
            result.addProperty(
                "message",
                "Gagal menghubungi server: " + e.getMessage()
            );

            return result;
        }
    }

    // ==============================
    // CEK SESI LOGIN
    // ==============================

    public JsonObject cekSesi() {

        try {
            return authApi.cekSesi();

        } catch (Exception e) {

            JsonObject result = new JsonObject();
            result.addProperty("success", false);
            result.addProperty("message", e.getMessage());

            return result;
        }
    }

    // ==============================
    // PROSES LOGOUT
    // ==============================

    public JsonObject logout() {

        try {
            return authApi.logout();

        } catch (Exception e) {

            JsonObject result = new JsonObject();
            result.addProperty("success", false);
            result.addProperty("message", e.getMessage());

            return result;
        }
    }
}
