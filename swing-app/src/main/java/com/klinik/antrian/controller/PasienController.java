
package com.klinik.antrian.controller;

import com.klinik.antrian.api.PasienApi;
import com.klinik.antrian.view.pasien.PasienView;

import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.concurrent.ExecutionException;

public class PasienController {

    private final PasienView view;
    private final PasienApi api;

    public PasienController(PasienView view) {

        this.view = view;
        this.api = new PasienApi();

        // =================================
        // TOMBOL HAPUS PASIEN
        // =================================

        view.getBtnHapus().addActionListener(e -> hapusPasien());

    }

    // =================================
    // PROSES HAPUS PASIEN
    // =================================

    private void hapusPasien() {

        // Memastikan pasien dipilih

        int selectedRow =
            view.getTabelPasien().getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                view,
                "Silakan pilih pasien yang ingin dihapus terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Mengambil baris model
        // Aman jika tabel menggunakan sorting

        int modelRow =
            view.getTabelPasien().convertRowIndexToModel(
                selectedRow
            );

        DefaultTableModel model = view.getModel();

        // Mengambil ID pasien

        int idPasien;

        try {

            idPasien = Integer.parseInt(
                model.getValueAt(modelRow, 0).toString()
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                view,
                "ID pasien tidak valid!",
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Mengambil nama pasien

        String namaPasien =
            model.getValueAt(modelRow, 2).toString();

        // =================================
        // KONFIRMASI PENGHAPUSAN
        // =================================

        int konfirmasi = JOptionPane.showConfirmDialog(
            view,
            "Apakah kamu yakin ingin menghapus data pasien ini?\n\n"
                + "ID Pasien: " + idPasien
                + "\nNama Pasien: " + namaPasien
                + "\n\nData yang dihapus tidak dapat dikembalikan.",
            "Konfirmasi Hapus Pasien",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        // =================================
        // MENJALANKAN PROSES HAPUS
        // =================================

        prosesHapusPasien(idPasien, namaPasien);
    }

    // =================================
    // MENGIRIM PERMINTAAN HAPUS KE API
    // =================================

    private void prosesHapusPasien(
        int idPasien,
        String namaPasien
    ) {

        // Nonaktifkan tombol selama proses berlangsung

        view.getBtnHapus().setEnabled(false);
        view.getBtnUbah().setEnabled(false);
        view.getBtnTambah().setEnabled(false);
        view.getBtnCari().setEnabled(false);
        view.getBtnRefresh().setEnabled(false);

        SwingWorker<JsonObject, Void> worker =
            new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                throws Exception {

                return api.hapusPasien(idPasien);
            }

            @Override
            protected void done() {

                try {

                    // Ambil response API

                    JsonObject response = get();

                    // =================================
                    // BERHASIL MENGHAPUS
                    // =================================

                    JOptionPane.showMessageDialog(
                        view,
                        "Data pasien berhasil dihapus!\n\n"
                            + "ID Pasien: " + idPasien
                            + "\nNama Pasien: " + namaPasien,
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    // Muat ulang tabel setelah penghapusan

                    view.muatDataPasien(
                        view.getKeyword()
                    );

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    JOptionPane.showMessageDialog(
                        view,
                        "Proses penghapusan data terhenti.",
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                } catch (ExecutionException e) {

                    JOptionPane.showMessageDialog(
                        view,
                        "Gagal menghapus data pasien:\n"
                            + pesanError(e),
                        "Kesalahan API",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    // Aktifkan kembali tombol

                    view.getBtnHapus().setEnabled(true);
                    view.getBtnUbah().setEnabled(true);
                    view.getBtnTambah().setEnabled(true);
                    view.getBtnCari().setEnabled(true);
                    view.getBtnRefresh().setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    // =================================
    // MENGAMBIL PESAN ERROR
    // =================================

    private String pesanError(Exception e) {

        Throwable penyebab = e;

        while (penyebab.getCause() != null) {
            penyebab = penyebab.getCause();
        }

        return penyebab.getMessage() != null
            ? penyebab.getMessage()
            : e.getMessage();
    }
}
