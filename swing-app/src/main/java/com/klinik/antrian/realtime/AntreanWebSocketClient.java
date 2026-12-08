
package com.klinik.antrian.realtime;

import java.net.URI;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class AntreanWebSocketClient
    extends WebSocketClient {

    private static final String SERVER_URL =
        "ws://127.0.0.1:8081";

    private final Runnable onAntreanUpdated;

    public AntreanWebSocketClient(
        Runnable onAntreanUpdated
    ) {

        super(URI.create(SERVER_URL));

        this.onAntreanUpdated =
            onAntreanUpdated;
    }

    // =====================================
    // KONEKSI BERHASIL
    // =====================================

    @Override
    public void onOpen(ServerHandshake handshake) {

        System.out.println(
            "WebSocket SANTIK terhubung."
        );
    }

    // =====================================
    // MENERIMA PESAN SERVER
    // =====================================

    @Override
    public void onMessage(String message) {

        try {

            JsonObject json =
                JsonParser.parseString(message)
                    .getAsJsonObject();

            if (
                !json.has("type") ||
                json.get("type").isJsonNull()
            ) {
                return;
            }

            String type =
                json.get("type").getAsString();

            switch (type) {

                case "CONNECTED":

                    System.out.println(
                        "Terhubung ke server SANTIK."
                    );

                    break;

                case "ANTREAN_UPDATED":

                    System.out.println(
                        "Pembaruan antrean diterima."
                    );

                    if (onAntreanUpdated != null) {

                        onAntreanUpdated.run();
                    }

                    break;

                case "PONG":

                    System.out.println(
                        "Server aktif."
                    );

                    break;

                case "ERROR":

                    System.err.println(
                        "Pesan ditolak server."
                    );

                    break;

                default:

                    System.out.println(
                        "Tipe pesan tidak dikenal: "
                        + type
                    );

                    break;
            }

        } catch (Exception e) {

            System.err.println(
                "Gagal memproses pesan: "
                + e.getMessage()
            );
        }
    }

    // =====================================
    // MENGIRIM NOTIFIKASI PERUBAHAN ANTREAN
    // =====================================

    public void kirimNotifikasiPembaruanAntrean() {

        if (!isOpen()) {

            System.err.println(
                "WebSocket belum terhubung."
            );

            return;
        }

        try {

            send("ANTREAN_CHANGED");

            System.out.println(
                "Notifikasi perubahan antrean dikirim."
            );

        } catch (Exception e) {

            System.err.println(
                "Gagal mengirim notifikasi: "
                + e.getMessage()
            );
        }
    }

    // =====================================
    // CEK KONEKSI
    // =====================================

    public void cekKoneksi() {

        if (isOpen()) {

            send("PING");
        }
    }

    // =====================================
    // KONEKSI TERPUTUS
    // =====================================

  @Override
public void onClose(
    int code,
    String reason,
    boolean remote
) {

    System.out.println(
        "Koneksi WebSocket terputus."
    );

    System.out.println("Kode: " + code);
    System.out.println("Alasan: " + reason);
    System.out.println("Ditutup oleh remote: " + remote);
}

    // =====================================
    // ERROR
    // =====================================

    @Override
    public void onError(Exception ex) {

        System.err.println(
            "WebSocket error: "
            + ex.getMessage()
        );
    }

    // =====================================
    // PENGUJIAN CLIENT
    // =====================================

    public static void main(String[] args)
        throws InterruptedException {

        AntreanWebSocketClient client =
            new AntreanWebSocketClient(() -> {

                System.out.println(
                    "Data antrean berhasil diperbarui."
                );
            });

        boolean terhubung =
            client.connectBlocking(
                10,
                TimeUnit.SECONDS
            );

        if (!terhubung) {

            System.err.println(
                "Gagal terhubung ke server."
            );

            client.close();

            return;
        }

        System.out.println("Perintah:");
        System.out.println("ping = cek koneksi");
        System.out.println("update = kirim pembaruan");
        System.out.println("stop = keluar");

        try (Scanner scanner =
                new Scanner(System.in)) {

            while (scanner.hasNextLine()) {

                String perintah =
                    scanner.nextLine().trim();

                if ("ping".equalsIgnoreCase(perintah)) {

                    client.cekKoneksi();

                } else if (
                    "update".equalsIgnoreCase(perintah)
                ) {

                    client.kirimNotifikasiPembaruanAntrean();

                } else if (
                    "stop".equalsIgnoreCase(perintah)
                ) {

                    break;
                }
            }

        } finally {

            client.closeBlocking();
        }
    }
}
