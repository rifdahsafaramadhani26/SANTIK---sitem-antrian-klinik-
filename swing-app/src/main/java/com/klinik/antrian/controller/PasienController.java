
package com.klinik.antrian.controller;

import com.klinik.antrian.api.PasienApi;
import com.klinik.antrian.view.pasien.PasienView;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import javax.swing.*;
import java.util.concurrent.ExecutionException;

public class PasienController {

    private final PasienView view;
    private final PasienApi api;

    private static final int LIMIT = 50;

    public PasienController(PasienView view) {

        this.view = view;
        this.api = new PasienApi();

        // Tombol pencarian
        view.getBtnCari().addActionListener(e -> {
            muatPasien(view.getKeyword());
        });

        // Tombol refresh
        view.getBtnRefresh().addActionListener(e -> {
            muatPasien("");
        });

        // Tampilkan data pertama kali
        muatPasien("");
    }

    // Mengambil data pasien dari API
    public void muatPasien(String keyword) {

        view.getBtnCari().setEnabled(false);
        view.getBtnRefresh().setEnabled(false);

        SwingWorker<JsonObject, Void> worker =
            new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground() {

                return api.getPasien(1, LIMIT, keyword);
            }

            @Override
            protected void done() {

                try {

                    JsonObject hasil = get();

                    JsonArray data =
                        hasil.getAsJsonArray("data");

                    view.kosongkanTabel();

                    for (JsonElement element : data) {

                        JsonObject pasien =
                            element.getAsJsonObject();

                        Object[] baris = {

                            ambilNilai(pasien, "id_pasien"),

                            ambilNilai(pasien, "no_rekam_medis"),

                            ambilNilai(pasien, "nama_pasien"),

                            ambilNilai(pasien, "tanggal_lahir"),

                            ambilNilai(pasien, "jenis_kelamin"),

                            ambilNilai(pasien, "no_telepon"),

                            ambilNilai(pasien, "alamat")
                        };

                        view.tambahBaris(baris);
                    }

                    System.out.println(
                        "Data pasien berhasil ditampilkan: "
                        + data.size()
                    );

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    JOptionPane.showMessageDialog(
                        view,
                        "Proses pengambilan data terhenti."
                    );

                } catch (ExecutionException e) {

                    JOptionPane.showMessageDialog(
                        view,
                        "Gagal mengambil data pasien:\n"
                        + e.getCause().getMessage(),
                        "Kesalahan API",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    view.getBtnCari().setEnabled(true);
                    view.getBtnRefresh().setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    // Mengambil nilai JSON dengan aman
    private String ambilNilai(
        JsonObject objek,
        String namaKolom
    ) {

        if (objek.has(namaKolom)
            && !objek.get(namaKolom).isJsonNull()) {

            return objek.get(namaKolom).getAsString();
        }

        return "";
    }
}
