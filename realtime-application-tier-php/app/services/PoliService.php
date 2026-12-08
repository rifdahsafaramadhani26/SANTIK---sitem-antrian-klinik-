<?php

function validasiPoli($input) {

    $kode = trim($input['kode_poli'] ?? '');
    $nama = trim($input['nama_poli'] ?? '');
    $keterangan = trim($input['keterangan'] ?? '');
    $aktif = isset($input['aktif']) ? (int)$input['aktif'] : 1;

    if ($kode === '') {
        throw new InvalidArgumentException("Kode poli wajib diisi");
    }

    if ($nama === '') {
        throw new InvalidArgumentException("Nama poli wajib diisi");
    }

    if (!in_array($aktif, [0, 1], true)) {
        throw new InvalidArgumentException("Status aktif harus 0 atau 1");
    }

    return [
        "kode_poli" => $kode,
        "nama_poli" => $nama,
        "keterangan" => $keterangan !== '' ? $keterangan : null,
        "aktif" => $aktif
    ];
}
