package com.klinik.antrian.controller;

import com.klinik.antrian.view.kunjungan.KunjunganView;

public class KunjunganController {

    private final KunjunganView view;

    public KunjunganController(KunjunganView view) {

        this.view = view;

        // EVENT CARI PASIEN
        view.getBtnCariPasien().addActionListener(e -> {
            view.aksiCariPasien();
        });

        // EVENT PILIH POLI DAN MUAT DOKTER
        view.getCbPoli().addActionListener(e -> {
            view.aksiMuatDokter();
        });

        // EVENT MUAT JADWAL
        view.getBtnMuatJadwal().addActionListener(e -> {
            view.aksiMuatJadwal();
        });

        // EVENT DAFTAR KUNJUNGAN
        view.getBtnDaftar().addActionListener(e -> {
            view.aksiDaftar();
        });

        // EVENT LIHAT RIWAYAT
        view.getBtnRiwayat().addActionListener(e -> {
            view.aksiRiwayat();
        });

        // EVENT BATALKAN KUNJUNGAN
        view.getBtnBatalkan().addActionListener(e -> {
            view.aksiBatalkan();
        });

        // EVENT REFRESH
        view.getBtnRefresh().addActionListener(e -> {
            view.aksiRefresh();
        });
    }
}
