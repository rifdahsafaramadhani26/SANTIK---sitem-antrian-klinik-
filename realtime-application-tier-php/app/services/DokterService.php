<?php

function validasiDokter($input) {

    $idPengguna = $input['id_pengguna'] ?? null;
    $nama = trim($input['nama_dokter'] ?? '');
    $noSip = trim($input['no_sip'] ?? '');
    $spesialisasi = trim($input['spesialisasi'] ?? '');
    $aktif = isset($input['aktif']) ? (int)$input['aktif'] : 1;

    if ($nama === '') {
        throw new InvalidArgumentException("Nama dokter wajib diisi");
    }

    if (mb_strlen($nama, 'UTF-8') > 100) {
        throw new InvalidArgumentException("Nama dokter maksimal 100 karakter");
    }

    if ($noSip !== '' && mb_strlen($noSip, 'UTF-8') > 50) {
        throw new InvalidArgumentException("Nomor SIP maksimal 50 karakter");
    }

    if ($spesialisasi !== '' && mb_strlen($spesialisasi, 'UTF-8') > 100) {
        throw new InvalidArgumentException("Spesialisasi maksimal 100 karakter");
    }

    if ($idPengguna !== null && $idPengguna !== '') {

        if (!filter_var($idPengguna, FILTER_VALIDATE_INT) || (int)$idPengguna <= 0) {
            throw new InvalidArgumentException("ID pengguna tidak valid");
        }

        $idPengguna = (int)$idPengguna;

    } else {
        $idPengguna = null;
    }

    if (!in_array($aktif, [0, 1], true)) {
        throw new InvalidArgumentException("Status aktif harus 0 atau 1");
    }

    return [
        "id_pengguna" => $idPengguna,
        "nama_dokter" => $nama,
        "no_sip" => $noSip !== '' ? $noSip : null,
        "spesialisasi" => $spesialisasi !== '' ? $spesialisasi : null,
        "aktif" => $aktif
    ];
}
