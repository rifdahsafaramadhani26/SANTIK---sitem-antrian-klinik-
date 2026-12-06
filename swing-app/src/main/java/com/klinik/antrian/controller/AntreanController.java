
package com.klinik.antrian.controller;

import com.klinik.antrian.api.AntreanApi;
import com.klinik.antrian.realtime.AntreanWebSocketClient;
import com.klinik.antrian.model.Antrean;
import com.klinik.antrian.view.antrean.AntreanView;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class AntreanController {

    // =====================================
    // VIEW DAN API
    // =====================================

    private final AntreanView view;

    private final AntreanApi api =
        new AntreanApi();

    // =====================================
    // WEBSOCKET CLIENT
    // =====================================

    private AntreanWebSocketClient webSocketClient;

    private boolean refreshRealtimePending = false;

    // =====================================
    // HAK AKSES PENGGUNA
    // =====================================

    private boolean bolehAksesModulAntrean = false;

    // =====================================
    // CONSTRUCTOR
    // =====================================

    public AntreanController(AntreanView view) {

        this.view = view;

        // EVENT MUAT DATA
        view.getBtnMuat().addActionListener(e ->
            muatData()
        );

        // EVENT REFRESH
        view.getBtnRefresh().addActionListener(e ->
            muatData()
        );

        // EVENT FILTER HARI INI
        view.getBtnHariIni().addActionListener(e ->
            SwingUtilities.invokeLater(this::muatData)
        );

        // EVENT FILTER SEMUA TANGGAL
        view.getBtnSemuaTanggal().addActionListener(e ->
            SwingUtilities.invokeLater(this::muatData)
        );

        // EVENT ENTER PADA INPUT TANGGAL
        view.getTxtTanggal().addActionListener(e ->
            muatData()
        );

        // EVENT BUAT NOMOR ANTREAN
        view.getBtnBuat().addActionListener(e ->
            aksiBuatAntrean()
        );

        // EVENT PANGGIL PASIEN
        view.getBtnPanggil().addActionListener(e ->
            aksiPanggil()
        );

        // EVENT PANGGIL ULANG
        view.getBtnPanggilUlang().addActionListener(e ->
            aksiPanggilUlang()
        );

        // EVENT TIDAK HADIR
        view.getBtnTidakHadir().addActionListener(e ->
            aksiTidakHadir()
        );

        // EVENT BATALKAN ANTREAN
        view.getBtnBatalkan().addActionListener(e ->
            aksiBatalkan()
        );

        // WebSocket tidak langsung dihubungkan.
        // Tunggu sampai role pengguna diketahui.
    }

    // =====================================
    // PENGATURAN HAK AKSES PENGGUNA
    // =====================================

    public void setPenggunaLogin(String role) {

        String namaRole = role == null
            ? ""
            : role.trim().toUpperCase(Locale.ROOT);

        boolean bolehAkses =
            "ADMIN".equals(namaRole) ||
            "PETUGAS".equals(namaRole) ||
            "PETUGAS KLINIK".equals(namaRole);

        boolean bolehKelola =
            "PETUGAS".equals(namaRole) ||
            "PETUGAS KLINIK".equals(namaRole);

        bolehAksesModulAntrean = bolehAkses;

        // Mengatur tombol sesuai hak akses.
        view.aturHakAkses(bolehKelola);

        if (bolehAksesModulAntrean) {

            // WebSocket hanya untuk pengguna
            // yang diizinkan mengakses Modul Antrean.

            hubungkanWebSocket();

        } else {

            // Dokter tidak memuat data Antrean.
            refreshRealtimePending = false;
        }
    }

    // =====================================
    // KONEKSI WEBSOCKET SANTIK
    // =====================================

    private void hubungkanWebSocket() {

        if (!bolehAksesModulAntrean) {
            return;
        }

        if (webSocketClient != null) {

            if (!webSocketClient.isClosed()) {
                return;
            }

            webSocketClient = null;
        }

        try {

            webSocketClient =
                new AntreanWebSocketClient(() ->

                    SwingUtilities.invokeLater(
                        this::prosesPembaruanRealtime
                    )
                );

            webSocketClient.connect();

            System.out.println(
                "WebSocket antrean berhasil dimulai."
            );

        } catch (Exception e) {

            System.err.println(
                "Gagal menghubungkan WebSocket antrean: "
                + e.getMessage()
            );
        }
    }

    // =====================================
    // MENERIMA PEMBARUAN REALTIME
    // =====================================

    private void prosesPembaruanRealtime() {

        if (!bolehAksesModulAntrean) {
            return;
        }

        if (view.isSedangMemuat()) {

            refreshRealtimePending = true;

            return;
        }

        System.out.println(
            "Pembaruan antrean diterima."
        );

        muatData();
    }

    // =====================================
    // REFRESH TERTUNDA
    // =====================================

    private void prosesRefreshRealtimePending() {

        if (
            !bolehAksesModulAntrean ||
            !refreshRealtimePending ||
            view.isSedangMemuat()
        ) {

            return;
        }

        refreshRealtimePending = false;

        muatData();
    }

    // =====================================
    // MENGIRIM NOTIFIKASI PEMBARUAN
    // =====================================

    private void kirimNotifikasiPembaruanAntrean() {

        if (!bolehAksesModulAntrean) {
            return;
        }

        if (webSocketClient == null) {

            System.err.println(
                "WebSocket Client belum tersedia."
            );

            return;
        }

        if (!webSocketClient.isOpen()) {

            System.err.println(
                "WebSocket belum terhubung. "
                + "Notifikasi tidak terkirim."
            );

            return;
        }

        webSocketClient.kirimNotifikasiPembaruanAntrean();
    }

    // =====================================
    // MEMUAT DATA AWAL
    // =====================================

    public void muatAwal() {

        if (!bolehAksesModulAntrean) {
            return;
        }

        muatData(true);
    }

    // =====================================
    // MEMUAT ULANG DATA
    // =====================================

    public void muatData() {

        if (!bolehAksesModulAntrean) {
            return;
        }

        muatData(false);
    }

    private void muatData(boolean muatPoli) {

        if (!bolehAksesModulAntrean) {
            return;
        }

        if (view.isSedangMemuat()) {
            return;
        }

        String tanggal = view.getTanggal();

        int idPoli = view.getIdPoli();

        // VALIDASI FORMAT TANGGAL

        if (!tanggal.isEmpty()) {

            try {

                if (!tanggal.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    throw new IllegalArgumentException();
                }

                LocalDate.parse(tanggal);

            } catch (Exception e) {

                view.tampilkanError(
                    new RuntimeException(
                        "Format tanggal harus YYYY-MM-DD."
                    )
                );

                return;
            }
        }

        jalankan(

            () -> {

                JsonArray dataPoli = null;

                if (muatPoli) {

                    dataPoli = ambilArray(
                        api.getPoli()
                    );
                }

                JsonObject responseAntrean =
                    api.getDaftarAntrean(
                        tanggal,
                        idPoli
                    );

                JsonObject responseCalon =
                    api.getCalonAntrean(
                        tanggal,
                        idPoli
                    );

                List<Antrean> antrean =
                    konversiData(responseAntrean);

                List<Antrean> calon =
                    konversiData(responseCalon);

                return new DataAntrean(
                    dataPoli,
                    antrean,
                    calon
                );
            },

            hasil -> {

                if (hasil.poli != null) {

                    view.tampilkanPoli(
                        hasil.poli
                    );
                }

                view.tampilkanAntrean(
                    hasil.antrean
                );

                view.tampilkanCalon(
                    hasil.calon
                );
            }
        );
    }

    // =====================================
    // KONVERSI RESPONSE JSON
    // =====================================

    private JsonArray ambilArray(JsonObject response) {

        if (
            response == null ||
            !response.has("data") ||
            !response.get("data").isJsonArray()
        ) {

            throw new RuntimeException(
                "Format data API antrean tidak valid."
            );
        }

        return response.getAsJsonArray("data");
    }

    private List<Antrean> konversiData(JsonObject response) {

        List<Antrean> hasil = new ArrayList<>();

        JsonArray data = ambilArray(response);

        for (JsonElement item : data) {

            if (!item.isJsonObject()) {

                throw new RuntimeException(
                    "Format item antrean tidak valid."
                );
            }

            hasil.add(
                Antrean.fromJson(
                    item.getAsJsonObject()
                )
            );
        }

        return hasil;
    }

    // =====================================
    // VALIDASI HAK AKSES PENGELOLAAN
    // =====================================

    private boolean bolehMelakukanAksi() {

        if (
            !bolehAksesModulAntrean ||
            view.isSedangMemuat()
        ) {

            return false;
        }

        if (!view.isBolehKelola()) {

            view.tampilkanPesan(
                "Hanya petugas yang boleh mengelola antrean."
            );

            return false;
        }

        return true;
    }

    // =====================================
    // AKSI BUAT NOMOR ANTREAN
    // =====================================

    public void aksiBuatAntrean() {

        if (!bolehMelakukanAksi()) {
            return;
        }

        Antrean calon = view.getCalonTerpilih();

        if (calon == null) {

            view.tampilkanPesan(
                "Pilih calon antrean terlebih dahulu."
            );

            return;
        }

        boolean konfirmasi = view.konfirmasi(
            "Buat nomor antrean untuk kunjungan "
            + calon.getIdKunjungan()
            + "?\n\nPoli: "
            + calon.getNamaPoli()
            + "\nDokter: "
            + calon.getNamaDokter()
            + "\nTanggal: "
            + calon.getTanggalKunjungan()
        );

        if (!konfirmasi) {
            return;
        }

        jalankan(

            () -> api.buatAntrean(
                calon.getIdKunjungan()
            ),

            response -> {

                String pesan = ambilPesan(response);

                if (
                    response.has("data") &&
                    response.get("data").isJsonObject()
                ) {

                    JsonObject data =
                        response.getAsJsonObject("data");

                    if (
                        data.has("nomor_antrean") &&
                        !data.get("nomor_antrean").isJsonNull()
                    ) {

                        pesan +=
                            "\n\nNomor antrean: "
                            + data.get("nomor_antrean").getAsString();
                    }
                }

                view.tampilkanPesan(pesan);

                // BROADCAST KE CLIENT LAIN
                kirimNotifikasiPembaruanAntrean();

                // REFRESH DATA LOKAL
                muatData();
            }
        );
    }

    // =====================================
    // AKSI PANGGIL PASIEN
    // =====================================

    public void aksiPanggil() {

        if (!bolehMelakukanAksi()) {
            return;
        }

        Antrean antrean = ambilAntreanTerpilih();

        if (antrean == null) {
            return;
        }

        if (!antrean.isMenunggu()) {

            view.tampilkanPesan(
                "Antrean harus berstatus Menunggu."
            );

            return;
        }

        if (!view.konfirmasi(
            "Panggil pasien dengan nomor antrean "
            + antrean.getNomorAntrean() + "?"
        )) {

            return;
        }

        jalankan(

            () -> api.panggilAntrean(
                antrean.getIdAntrean()
            ),

            this::setelahAksiBerhasil
        );
    }

    // =====================================
    // AKSI PANGGIL ULANG
    // =====================================

    public void aksiPanggilUlang() {

        if (!bolehMelakukanAksi()) {
            return;
        }

        Antrean antrean = ambilAntreanTerpilih();

        if (antrean == null) {
            return;
        }

        if (!antrean.isDipanggil()) {

            view.tampilkanPesan(
                "Pasien harus berstatus Dipanggil."
            );

            return;
        }

        if (!view.konfirmasi(
            "Panggil ulang pasien dengan nomor "
            + antrean.getNomorAntrean() + "?"
        )) {

            return;
        }

        jalankan(

            () -> api.panggilUlang(
                antrean.getIdAntrean()
            ),

            this::setelahAksiBerhasil
        );
    }

    // =====================================
    // AKSI PASIEN TIDAK HADIR
    // =====================================

    public void aksiTidakHadir() {

        if (!bolehMelakukanAksi()) {
            return;
        }

        Antrean antrean = ambilAntreanTerpilih();

        if (antrean == null) {
            return;
        }

        if (!antrean.isDipanggil()) {

            view.tampilkanPesan(
                "Pasien harus dipanggil terlebih dahulu."
            );

            return;
        }

        if (!view.konfirmasi(
            "Tandai antrean "
            + antrean.getNomorAntrean()
            + " sebagai Tidak Hadir?"
        )) {

            return;
        }

        String catatan = view.mintaCatatan(
            "Masukkan catatan ketidakhadiran (opsional):"
        );

        if (catatan == null) {
            return;
        }

        jalankan(

            () -> api.tidakHadir(
                antrean.getIdAntrean(),
                catatan
            ),

            this::setelahAksiBerhasil
        );
    }

    // =====================================
    // AKSI BATALKAN ANTREAN
    // =====================================

    public void aksiBatalkan() {

        if (!bolehMelakukanAksi()) {
            return;
        }

        Antrean antrean = ambilAntreanTerpilih();

        if (antrean == null) {
            return;
        }

        if (
            !antrean.isMenunggu() &&
            !antrean.isDipanggil()
        ) {

            view.tampilkanPesan(
                "Antrean tidak dapat dibatalkan."
            );

            return;
        }

        boolean konfirmasi = view.konfirmasi(
            "Apakah kamu yakin ingin membatalkan antrean "
            + antrean.getNomorAntrean()
            + "?\n\nStatus kunjungan terkait juga "
            + "akan menjadi Dibatalkan."
        );

        if (!konfirmasi) {
            return;
        }

        String catatan = view.mintaCatatan(
            "Masukkan alasan pembatalan (opsional):"
        );

        if (catatan == null) {
            return;
        }

        jalankan(

            () -> api.batalkanAntrean(
                antrean.getIdAntrean(),
                catatan
            ),

            this::setelahAksiBerhasil
        );
    }

    // =====================================
    // MENGAMBIL ANTREAN TERPILIH
    // =====================================

    private Antrean ambilAntreanTerpilih() {

        Antrean antrean = view.getAntreanTerpilih();

        if (antrean == null) {

            view.tampilkanPesan(
                "Pilih data antrean terlebih dahulu."
            );
        }

        return antrean;
    }

    // =====================================
    // MENGAMBIL PESAN RESPONSE API
    // =====================================

    private String ambilPesan(JsonObject response) {

        if (
            response != null &&
            response.has("message") &&
            !response.get("message").isJsonNull()
        ) {

            return response.get("message").getAsString();
        }

        return "Proses berhasil.";
    }

    // =====================================
    // REFRESH SETELAH AKSI BERHASIL
    // =====================================

    private void setelahAksiBerhasil(JsonObject response) {

        view.tampilkanPesan(
            ambilPesan(response)
        );

        // KIRIM BROADCAST KE SEMUA CLIENT
        kirimNotifikasiPembaruanAntrean();

        // REFRESH DATA CLIENT SENDIRI
        muatData();
    }

    // =====================================
    // MENJALANKAN API DI BACKGROUND THREAD
    // =====================================

    private <T> void jalankan(
        Callable<T> pekerjaan,
        Consumer<T> ketikaBerhasil
    ) {

        if (
            !bolehAksesModulAntrean ||
            view.isSedangMemuat()
        ) {
            return;
        }

        view.setSedangMemuat(true);

        SwingWorker<T, Void> worker =
            new SwingWorker<T, Void>() {

                @Override
                protected T doInBackground() throws Exception {

                    return pekerjaan.call();
                }

                @Override
                protected void done() {

                    try {

                        T hasil = get();

                        view.setSedangMemuat(false);

                        try {

                            ketikaBerhasil.accept(hasil);

                        } catch (Exception e) {

                            view.tampilkanError(e);
                        }

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        view.setSedangMemuat(false);

                        view.tampilkanError(
                            new RuntimeException(
                                "Proses dihentikan.",
                                e
                            )
                        );

                    } catch (ExecutionException e) {

                        view.setSedangMemuat(false);

                        Throwable penyebab = e.getCause();

                        if (penyebab instanceof Exception) {

                            view.tampilkanError(
                                (Exception) penyebab
                            );

                        } else {

                            view.tampilkanError(
                                new RuntimeException(
                                    "Terjadi kesalahan.",
                                    penyebab
                                )
                            );
                        }

                    } finally {

                        prosesRefreshRealtimePending();
                    }
                }
            };

        worker.execute();
    }

    // =====================================
    // CLASS PENAMPUNG HASIL API
    // =====================================

    private static class DataAntrean {

        private final JsonArray poli;

        private final List<Antrean> antrean;

        private final List<Antrean> calon;

        public DataAntrean(
            JsonArray poli,
            List<Antrean> antrean,
            List<Antrean> calon
        ) {

            this.poli = poli;

            this.antrean = antrean;

            this.calon = calon;
        }
    }
}
