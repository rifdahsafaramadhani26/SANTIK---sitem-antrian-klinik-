package com.klinik.antrian.controller;

import com.klinik.antrian.view.poli.PoliView;

public class PoliController {

    private final PoliView view;

    public PoliController(PoliView view) {

        this.view = view;

        // EVENT TOMBOL CARI
        view.getBtnCari().addActionListener(e ->
            view.aksiCari()
        );

        // EVENT ENTER PENCARIAN
        view.getTxtCari().addActionListener(e ->
            view.aksiCari()
        );

        // EVENT REFRESH
        view.getBtnRefresh().addActionListener(e ->
            view.aksiRefresh()
        );

        // EVENT TAMBAH
        view.getBtnTambah().addActionListener(e ->
            view.aksiTambah()
        );

        // EVENT DETAIL
        view.getBtnDetail().addActionListener(e ->
            view.aksiDetail()
        );

        // EVENT UBAH
        view.getBtnUbah().addActionListener(e ->
            view.aksiUbah()
        );

        // EVENT HAPUS
        view.getBtnHapus().addActionListener(e ->
            view.aksiHapus()
        );

        // EVENT PAGINATION
        view.getBtnSebelumnya().addActionListener(e ->
            view.aksiSebelumnya()
        );

        view.getBtnBerikutnya().addActionListener(e ->
            view.aksiBerikutnya()
        );
    }
}
