
package com.klinik.antrian.controller;

import com.klinik.antrian.api.PemeriksaanApi;
import com.klinik.antrian.model.Pemeriksaan;
import com.klinik.antrian.view.pemeriksaan.PemeriksaanView;
import com.klinik.antrian.realtime.AntreanWebSocketClient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import java.time.LocalDate;
import java.time.ZoneId;

import java.util.ArrayList;
import java.util.List;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class PemeriksaanController {

    // =====================================
    // ATRIBUT CONTROLLER
    // =====================================

    private final PemeriksaanView view;

    private final PemeriksaanApi api =
        new PemeriksaanApi();

    private AntreanWebSocketClient webSocketClient;

    private boolean refreshRealtimePending = false;

    private int idDokter = 0;

    private int versiSesi = 0;

    // =====================================
    // CONSTRUCTOR
    // =====================================

    public PemeriksaanController(
        PemeriksaanView view
    ) {

        this.view = view;

        pasangEvent();

        view.aturHakAkses(false);
    }

    // =====================================
    // EVENT TOMBOL
    // =====================================

    private void pasangEvent() {

        view.getBtnMuat().addActionListener(e ->
            muatData()
        );

        view.getBtnRefresh().addActionListener(e ->
            muatData()
        );

        view.getBtnHariIni().addActionListener(e ->

            SwingUtilities.invokeLater(
                this::muatData
            )
        );

        view.getBtnSemuaTanggal()
            .addActionListener(e ->

                SwingUtilities.invokeLater(
                    this::muatData
                )
            );

        view.getTxtTanggal().addActionListener(e ->
            muatData()
        );

        view.getBtnDetail().addActionListener(e ->
            aksiDetail()
        );

        view.getBtnMulai().addActionListener(e ->
            aksiMulai()
        );

        view.getBtnUbahStatus().addActionListener(e ->
            aksiUbahStatus()
        );

        view.getBtnSelesai().addActionListener(e ->
            aksiSelesai()
        );
    }

    // =====================================
    // PENGATURAN HAK AKSES DOKTER
    // =====================================

    public void setPenggunaLogin(
        String role,
        int idDokterLogin
    ) {

        boolean dokter = role != null
            && "DOKTER".equalsIgnoreCase(
                role.trim()
            );

        int idBaru = dokter && idDokterLogin > 0
            ? idDokterLogin
            : 0;

        if (this.idDokter != idBaru) {

            nonaktifkan();

            this.idDokter = idBaru;
        }

        view.aturHakAkses(
            this.idDokter > 0
        );
    }

    // =====================================
    // MEMUAT DATA AWAL
    // =====================================

    public void muatAwal() {

        if (idDokter <= 0) {

            view.tampilkanPesan(
                "Identitas dokter belum tersedia. "
                + "Silakan login menggunakan akun dokter."
            );

            return;
        }

        hubungkanWebSocket();

        muatData();
    }

    // =====================================
    // MEMUAT DATA PEMERIKSAAN
    // =====================================

    public void muatData() {

        if (
            idDokter <= 0 ||
            view.isSedangMemuat()
        ) {

            return;
        }

        String tanggal = view.getTanggal();

        if (!tanggal.isEmpty()) {

            try {

                if (!tanggal.matches(
                    "\\d{4}-\\d{2}-\\d{2}"
                )) {

                    throw new IllegalArgumentException();
                }

                LocalDate.parse(tanggal);

            } catch (Exception e) {

                view.tampilkanPesan(
                    "Format tanggal harus YYYY-MM-DD."
                );

                return;
            }
        }

        final String filterTanggal =
            tanggal.isEmpty()
                ? "semua"
                : tanggal;

        final int dokterLogin = idDokter;

        jalankan(

            () -> {

                JsonObject responseDaftar =
                    api.getDaftarPemeriksaan(
                        filterTanggal,
                        dokterLogin
                    );

                JsonObject responseRiwayat =
                    api.getRiwayatPemeriksaan(
                        filterTanggal,
                        dokterLogin
                    );

                List<Pemeriksaan> daftar =
                    konversiData(responseDaftar);

                List<Pemeriksaan> riwayat =
                    konversiData(responseRiwayat);

                return new DataPemeriksaan(
                    daftar,
                    riwayat
                );
            },

            hasil -> {

                view.tampilkanPemeriksaan(
                    hasil.daftar
                );

                view.tampilkanRiwayat(
                    hasil.riwayat
                );
            }
        );
    }

    // =====================================
    // KONVERSI RESPONSE JSON
    // =====================================

    private List<Pemeriksaan> konversiData(
        JsonObject response
    ) {

        List<Pemeriksaan> hasil =
            new ArrayList<>();

        if (
            response == null ||
            !response.has("data") ||
            !response.get("data").isJsonArray()
        ) {

            throw new IllegalArgumentException(
                "Format data pemeriksaan tidak valid."
            );
        }

        JsonArray data =
            response.getAsJsonArray("data");

        for (JsonElement item : data) {

            if (!item.isJsonObject()) {

                throw new IllegalArgumentException(
                    "Format item pemeriksaan tidak valid."
                );
            }

            hasil.add(

                Pemeriksaan.fromJson(
                    item.getAsJsonObject()
                )
            );
        }

        return hasil;
    }

    // =====================================
    // VALIDASI HAK AKSES AKSI
    // =====================================

    private boolean bolehMelakukanAksi() {

        if (view.isSedangMemuat()) {

            return false;
        }

        if (
            idDokter <= 0 ||
            !view.isBolehKelola()
        ) {

            view.tampilkanPesan(
                "Hanya dokter yang berwenang "
                + "mengelola pemeriksaan."
            );

            return false;
        }

        return true;
    }

    // =====================================
    // AMBIL PEMERIKSAAN TERPILIH
    // =====================================

    private Pemeriksaan ambilTerpilih() {

        Pemeriksaan p =
            view.getPemeriksaanTerpilih();

        if (p == null) {

            view.tampilkanPesan(
                "Pilih pasien terlebih dahulu."
            );

            return null;
        }

        if (p.getIdDokter() != idDokter) {

            view.tampilkanPesan(
                "Pasien bukan bagian dari jadwal Anda."
            );

            return null;
        }

        return p;
    }

    // =====================================
    // LIHAT DETAIL PELAYANAN PASIEN
    // =====================================

    public void aksiDetail() {

        if (
            idDokter <= 0 ||
            view.isSedangMemuat()
        ) {

            return;
        }

        Pemeriksaan p =
            view.getDataTerpilih();

        if (p == null) {

            view.tampilkanPesan(
                "Pilih data pasien terlebih dahulu."
            );

            return;
        }

        if (p.getIdDokter() != idDokter) {

            view.tampilkanPesan(
                "Anda tidak memiliki akses "
                + "ke data pasien tersebut."
            );

            return;
        }

        jalankan(

            () -> api.getDetailPemeriksaan(
                p.getIdAntrean()
            ),

            response -> {

                if (
                    !response.has("data") ||
                    !response.get("data").isJsonObject()
                ) {

                    throw new IllegalArgumentException(
                        "Detail pemeriksaan tidak valid."
                    );
                }

                Pemeriksaan detail =
                    Pemeriksaan.fromJson(

                        response.getAsJsonObject(
                            "data"
                        )
                    );

                if (detail.getIdDokter() != idDokter) {

                    throw new IllegalArgumentException(
                        "Akses detail pasien ditolak."
                    );
                }

                view.tampilkanDetail(detail);
            }
        );
    }

    // =====================================
    // MULAI PEMERIKSAAN PASIEN
    // =====================================

    public void aksiMulai() {

        if (!bolehMelakukanAksi()) {

            return;
        }

        Pemeriksaan p = ambilTerpilih();

        if (p == null) {

            return;
        }

        if (!p.bisaMulaiPemeriksaan()) {

            view.tampilkanPesan(
                "Pasien harus berstatus Dipanggil "
                + "dan pemeriksaan belum dimulai."
            );

            return;
        }

        String hariIni = LocalDate.now(
            ZoneId.of("Asia/Jakarta")
        ).toString();

        if (!hariIni.equals(
            p.getTanggalKunjungan()
        )) {

            view.tampilkanPesan(
                "Pemeriksaan hanya dapat dimulai "
                + "pada tanggal kunjungan."
            );

            return;
        }

        boolean konfirmasi = view.konfirmasi(

            "Mulai pemeriksaan pasien berikut?\n\n"

            + "Nama: "
            + p.getNamaPasien()

            + "\nNomor Antrean: "
            + p.getNomorAntrean()

            + "\nPoli: "
            + p.getNamaPoli()
        );

        if (!konfirmasi) {

            return;
        }

        jalankan(

            () -> api.mulaiPemeriksaan(
                p.getIdAntrean()
            ),

            this::setelahAksiBerhasil
        );
    }

    // =====================================
    // UBAH STATUS PEMERIKSAAN
    // =====================================

    public void aksiUbahStatus() {

        if (!bolehMelakukanAksi()) {

            return;
        }

        Pemeriksaan p = ambilTerpilih();

        if (p == null) {

            return;
        }

        if (!p.bisaSelesaikanPemeriksaan()) {

            view.tampilkanPesan(
                "Pemeriksaan harus sedang berlangsung."
            );

            return;
        }

        String statusBaru =
            view.pilihStatus();

        if (statusBaru == null) {

            return;
        }

        if (
            !"Sedang Berlangsung".equals(statusBaru) &&
            !"Selesai".equals(statusBaru)
        ) {

            view.tampilkanPesan(
                "Status pemeriksaan tidak valid."
            );

            return;
        }

        if ("Selesai".equals(statusBaru)) {

            selesaikanPemeriksaan(p);

            return;
        }

        String catatan = view.mintaCatatan(

            "Perbarui Catatan Layanan",

            p.getCatatanLayanan()
        );

        if (catatan == null) {

            return;
        }

        jalankan(

            () -> api.ubahStatusPemeriksaan(

                p.getIdPemeriksaan(),

                statusBaru,

                catatan
            ),

            this::setelahAksiBerhasil
        );
    }

    // =====================================
    // SELESAIKAN PEMERIKSAAN
    // =====================================

    public void aksiSelesai() {

        if (!bolehMelakukanAksi()) {

            return;
        }

        Pemeriksaan p = ambilTerpilih();

        if (p == null) {

            return;
        }

        selesaikanPemeriksaan(p);
    }

    private void selesaikanPemeriksaan(
        Pemeriksaan p
    ) {

        if (!p.bisaSelesaikanPemeriksaan()) {

            view.tampilkanPesan(
                "Pemeriksaan belum dimulai "
                + "atau sudah selesai."
            );

            return;
        }

        boolean konfirmasi = view.konfirmasi(

            "Selesaikan pemeriksaan pasien?\n\n"

            + "Nama: "
            + p.getNamaPasien()

            + "\nNomor Antrean: "
            + p.getNomorAntrean()

            + "\n\nStatus pemeriksaan dan antrean "
            + "akan menjadi Selesai."
        );

        if (!konfirmasi) {

            return;
        }

        String catatan = view.mintaCatatan(

            "Catatan Akhir Pemeriksaan",

            p.getCatatanLayanan()
        );

        if (catatan == null) {

            return;
        }

        jalankan(

            () -> api.selesaiPemeriksaan(

                p.getIdPemeriksaan(),

                catatan
            ),

            this::setelahAksiBerhasil
        );
    }

    // =====================================
    // SETELAH AKSI BERHASIL
    // =====================================

    private void setelahAksiBerhasil(
        JsonObject response
    ) {

        String pesan = "Proses berhasil.";

        if (
            response != null &&
            response.has("message") &&
            !response.get("message").isJsonNull()
        ) {

            pesan = response.get("message")
                .getAsString();
        }

        // Kirim pembaruan ke Modul 5.
        kirimNotifikasiPembaruan();

        // Muat ulang setelah proses selesai.
        refreshRealtimePending = true;

        view.tampilkanPesan(pesan);
    }

    // =====================================
    // KONEKSI WEBSOCKET
    // =====================================

    private void hubungkanWebSocket() {

        if (webSocketClient != null) {

            if (!webSocketClient.isClosed()) {

                return;
            }

            webSocketClient = null;
        }

        final int sesi = versiSesi;

        try {

            webSocketClient =
                new AntreanWebSocketClient(() ->

                    SwingUtilities.invokeLater(() -> {

                        if (
                            sesi == versiSesi &&
                            idDokter > 0 &&
                            view.isShowing()
                        ) {

                            prosesPembaruanRealtime();
                        }
                    })
                );

            webSocketClient.connect();

            System.out.println(
                "WebSocket pemeriksaan dimulai."
            );

        } catch (Exception e) {

            System.err.println(

                "Gagal menghubungkan WebSocket: "

                + e.getMessage()
            );
        }
    }

    // =====================================
    // PEMBARUAN REALTIME
    // =====================================

    private void prosesPembaruanRealtime() {

        if (view.isSedangMemuat()) {

            refreshRealtimePending = true;

            return;
        }

        muatData();
    }

    private void kirimNotifikasiPembaruan() {

        if (
            webSocketClient != null &&
            webSocketClient.isOpen()
        ) {

            webSocketClient
                .kirimNotifikasiPembaruanAntrean();

        } else {

            System.err.println(
                "WebSocket pemeriksaan belum terhubung."
            );
        }
    }

    private void prosesRefreshPending() {

        if (
            !refreshRealtimePending ||
            view.isSedangMemuat() ||
            idDokter <= 0
        ) {

            return;
        }

        refreshRealtimePending = false;

        muatData();
    }

    // =====================================
    // NONAKTIFKAN SAAT LOGOUT
    // =====================================

    public void nonaktifkan() {

        versiSesi++;

        idDokter = 0;

        refreshRealtimePending = false;

        if (webSocketClient != null) {

            webSocketClient.close();

            webSocketClient = null;
        }

        view.setSedangMemuat(false);

        view.aturHakAkses(false);

        view.tampilkanPemeriksaan(
            new ArrayList<>()
        );

        view.tampilkanRiwayat(
            new ArrayList<>()
        );
    }

    // =====================================
    // MENJALANKAN API DI BACKGROUND THREAD
    // =====================================

    private <T> void jalankan(

        Callable<T> pekerjaan,

        Consumer<T> ketikaBerhasil

    ) {

        if (
            idDokter <= 0 ||
            view.isSedangMemuat()
        ) {

            return;
        }

        final int sesi = versiSesi;

        view.setSedangMemuat(true);

        SwingWorker<T, Void> worker =
            new SwingWorker<T, Void>() {

                @Override
                protected T doInBackground()
                    throws Exception {

                    return pekerjaan.call();
                }

                @Override
                protected void done() {

                    if (sesi != versiSesi) {

                        return;
                    }

                    try {

                        T hasil = get();

                        ketikaBerhasil.accept(hasil);

                    } catch (InterruptedException e) {

                        Thread.currentThread()
                            .interrupt();

                        view.tampilkanError(

                            new RuntimeException(

                                "Proses dihentikan.",

                                e
                            )
                        );

                    } catch (ExecutionException e) {

                        Throwable penyebab =
                            e.getCause();

                        if (
                            penyebab instanceof Exception
                        ) {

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

                    } catch (Exception e) {

                        view.tampilkanError(e);

                    } finally {

                        if (sesi == versiSesi) {

                            view.setSedangMemuat(false);

                            prosesRefreshPending();
                        }
                    }
                }
            };

        worker.execute();
    }

    // =====================================
    // CLASS PENAMPUNG DATA
    // =====================================

    private static class DataPemeriksaan {

        private final List<Pemeriksaan> daftar;

        private final List<Pemeriksaan> riwayat;

        public DataPemeriksaan(

            List<Pemeriksaan> daftar,

            List<Pemeriksaan> riwayat

        ) {

            this.daftar = daftar;

            this.riwayat = riwayat;
        }
    }
}
