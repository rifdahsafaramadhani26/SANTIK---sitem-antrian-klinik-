
package handlers;

import java.net.InetSocketAddress;
import java.util.Scanner;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

public class AntreanWebSocketServer
        extends WebSocketServer {

    // =====================================
    // KONFIGURASI SERVER
    // =====================================

    private static final String HOST =
            "127.0.0.1";

    private static final int PORT = 8081;

    // =====================================
    // CONSTRUCTOR
    // =====================================

    public AntreanWebSocketServer() {

        super(new InetSocketAddress(
                HOST,
                PORT
        ));
    }

    // =====================================
    // SERVER BERHASIL DIJALANKAN
    // =====================================

    @Override
    public void onStart() {

        setConnectionLostTimeout(30);

        System.out.println(
                "===================================="
        );

        System.out.println(
                "SANTIK WEBSOCKET SERVER"
        );

        System.out.println(
                "Server berhasil dijalankan."
        );

        System.out.println(
                "Alamat: ws://" + HOST + ":" + PORT
        );

        System.out.println(
                "Ketik test untuk menguji broadcast."
        );

        System.out.println(
                "Ketik stop untuk menghentikan server."
        );

        System.out.println(
                "===================================="
        );
    }

    // =====================================
    // CLIENT TERHUBUNG
    // =====================================

    @Override
    public void onOpen(
            WebSocket conn,
            ClientHandshake handshake
    ) {

        System.out.println(
                "Client terhubung: "
                + conn.getRemoteSocketAddress()
        );

        System.out.println(
                "Jumlah client: "
                + getConnections().size()
        );

        conn.send(
                "{\"type\":\"CONNECTED\","
                + "\"message\":\"Terhubung ke server SANTIK\"}"
        );
    }

    // =====================================
    // CLIENT TERPUTUS
    // =====================================

    @Override
    public void onClose(
            WebSocket conn,
            int code,
            String reason,
            boolean remote
    ) {

        System.out.println(
                "Client terputus: "
                + conn.getRemoteSocketAddress()
        );

        System.out.println(
                "Jumlah client: "
                + getConnections().size()
        );
    }

    // =====================================
    // MENANGANI ERROR SERVER
    // =====================================

    @Override
    public void onError(
            WebSocket conn,
            Exception ex
    ) {

        System.err.println(
                "WebSocket error: "
                + ex.getMessage()
        );

        if (conn != null) {

            System.err.println(
                    "Client: "
                    + conn.getRemoteSocketAddress()
            );
        }
    }

    // =====================================
    // MENERIMA PESAN CLIENT
    // =====================================

    @Override
    public void onMessage(
            WebSocket conn,
            String message
    ) {

        // Cek koneksi
        if ("PING".equalsIgnoreCase(message)) {

            conn.send(
                    "{\"type\":\"PONG\"}"
            );

            return;
        }

        // Notifikasi perubahan data antrean
        if ("ANTREAN_CHANGED".equalsIgnoreCase(message)) {

            System.out.println(
                    "Perubahan antrean diterima dari client."
            );

            kirimPembaruanAntrean();

            return;
        }

        // Pesan tidak dikenal
        conn.send(
                "{\"type\":\"ERROR\","
                + "\"message\":\"Pesan tidak didukung\"}"
        );
    }

    // =====================================
    // BROADCAST PEMBARUAN ANTREAN
    // =====================================

    public void kirimPembaruanAntrean() {

        String pesan =
                "{\"type\":\"ANTREAN_UPDATED\"}";

        broadcast(pesan);

        System.out.println(
                "Pembaruan antrean dikirim ke "
                + getConnections().size()
                + " client."
        );
    }

    // =====================================
    // MAIN PROGRAM
    // =====================================

    public static void main(String[] args) {

        AntreanWebSocketServer server =
                new AntreanWebSocketServer();

        server.start();

        try (Scanner scanner =
                     new Scanner(System.in)) {

            while (scanner.hasNextLine()) {

                String perintah =
                        scanner.nextLine().trim();

                if ("test".equalsIgnoreCase(perintah)) {

                    server.kirimPembaruanAntrean();

                } else if (
                        "stop".equalsIgnoreCase(perintah)
                ) {

                    break;
                }
            }

        } finally {

            try {

                server.stop(1000);

                System.out.println(
                        "WebSocket Server dihentikan."
                );

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                System.err.println(
                        "Server gagal dihentikan: "
                        + e.getMessage()
                );
            }
        }
    }
}
