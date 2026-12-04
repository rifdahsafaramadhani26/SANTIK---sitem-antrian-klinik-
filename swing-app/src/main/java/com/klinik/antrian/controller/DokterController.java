package com.klinik.antrian.controller;

import com.klinik.antrian.view.dokter.DokterView;

public class DokterController {

    private final DokterView view;

    public DokterController(DokterView view) {

        this.view = view;

        // =========================
        // EVENT TOMBOL CARI
        // =========================

        view.getBtnCari().addActionListener(e ->
            view.aksiCari()
        );

        // =========================
        // EVENT ENTER PADA PENCARIAN
        // =========================

        view.getTxtCari().addActionListener(e ->
            view.aksiCari()
        );

        // =========================
        // EVENT TOMBOL REFRESH
        // =========================

        view.getBtnRefresh().addActionListener(e ->
            view.aksiRefresh()
        );

        // =========================
        // EVENT TOMBOL TAMBAH
        // =========================

        view.getBtnTambah().addActionListener(e ->
            view.aksiTambah()
        );

        // =========================
        // EVENT TOMBOL DETAIL
        // =========================

        view.getBtnDetail().addActionListener(e ->
            view.aksiDetail()
        );

        // =========================
        // EVENT TOMBOL UBAH
        // =========================

        view.getBtnUbah().addActionListener(e ->
            view.aksiUbah()
        );

        // =========================
        // EVENT TOMBOL HAPUS
        // =========================

        view.getBtnHapus().addActionListener(e ->
            view.aksiHapus()
        );

        // =========================
        // EVENT PAGINATION
        // =========================

        view.getBtnSebelumnya().addActionListener(e ->
            view.aksiSebelumnya()
        );

        view.getBtnBerikutnya().addActionListener(e ->
            view.aksiBerikutnya()
        );
    }
}
