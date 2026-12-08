<?php

function hariIndonesia($tanggal) {
    $hari = [
        1 => "Senin",
        2 => "Selasa",
        3 => "Rabu",
        4 => "Kamis",
        5 => "Jumat",
        6 => "Sabtu",
        7 => "Minggu"
    ];
    return $hari[(int)date("N", strtotime($tanggal))];
}

function penggunaLogin() {
    if (!isset($_SESSION["user"]) || !is_array($_SESSION["user"])) {
        response(false, "Sesi login tidak ditemukan. Silakan login kembali.", null, 401);
    }
    return $_SESSION["user"];
}

function roleDiizinkan($user) {
    $role = strtoupper(trim($user["nama_role"] ?? ""));
    if (!in_array($role, ["ADMIN", "PETUGAS", "PETUGAS KLINIK", "PASIEN"], true)) {
        response(false, "Role tidak memiliki akses ke Modul Kunjungan.", null, 403);
    }
    return $role;
}
