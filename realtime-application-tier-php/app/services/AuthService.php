<?php

function daftarModul() {
    return [
        "DASHBOARD",
        "PASIEN",
        "ANTRIAN",
        "PENGGUNA"
    ];
}

function cekLogin() {

    if (!isset($_SESSION["user"])) {
        response(
            false,
            "Silakan login terlebih dahulu.",
            null,
            401
        );
    }

    return $_SESSION["user"];
}

function cekAdmin() {

    $user = cekLogin();

    if (strtoupper($user["nama_role"]) !== "ADMIN") {
        response(
            false,
            "Anda tidak memiliki hak akses.",
            null,
            403
        );
    }

    return $user;
}

function cekHakAkses($conn, $namaModul, $jenisIzin) {

    $user = cekLogin();

    $kolomIzin = [
        "lihat" => "boleh_lihat",
        "tambah" => "boleh_tambah",
        "ubah" => "boleh_ubah",
        "hapus" => "boleh_hapus"
    ];

    if (!isset($kolomIzin[$jenisIzin])) {
        response(
            false,
            "Jenis izin tidak valid.",
            null,
            400
        );
    }

    if (strtoupper($user["nama_role"]) === "ADMIN") {
        return true;
    }

    $kolom = $kolomIzin[$jenisIzin];

    $stmt = $conn->prepare("
        SELECT $kolom AS diizinkan
        FROM hak_akses
        WHERE id_role = ?
        AND nama_modul = ?
        LIMIT 1
    ");

    $stmt->bind_param(
        "is",
        $user["id_role"],
        $namaModul
    );

    $stmt->execute();

    $result = $stmt->get_result();
    $akses = $result->fetch_assoc();

    if (!$akses || (int)$akses["diizinkan"] !== 1) {
        response(
            false,
            "Anda tidak memiliki izin untuk melakukan tindakan ini.",
            null,
            403
        );
    }

    return true;
}
