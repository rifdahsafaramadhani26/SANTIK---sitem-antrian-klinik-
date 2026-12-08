<?php

function validasiJadwal($input) {

    $idDokter = (int)($input['id_dokter'] ?? 0);
    $idPoli = (int)($input['id_poli'] ?? 0);
    $hari = trim($input['hari'] ?? '');
    $mulai = trim($input['jam_mulai'] ?? '');
    $selesai = trim($input['jam_selesai'] ?? '');
    $kuota = isset($input['kuota_antrian'])
        ? (int)$input['kuota_antrian'] : 20;
    $aktif = isset($input['aktif'])
        ? (int)$input['aktif'] : 1;

    $daftarHari = [
        'Senin', 'Selasa', 'Rabu',
        'Kamis', 'Jumat', 'Sabtu', 'Minggu'
    ];

    if ($idDokter <= 0 || $idPoli <= 0) {
        throw new InvalidArgumentException(
            "Dokter dan poli wajib dipilih"
        );
    }

    if (!in_array($hari, $daftarHari, true)) {
        throw new InvalidArgumentException("Hari tidak valid");
    }

    foreach ([$mulai, $selesai] as $jam) {
        if (!preg_match('/^(?:[01]\d|2[0-3]):[0-5]\d(?::[0-5]\d)?$/', $jam)) {
            throw new InvalidArgumentException("Format jam tidak valid");
        }
    }

    if (strlen($mulai) === 5) $mulai .= ':00';
    if (strlen($selesai) === 5) $selesai .= ':00';

    if ($mulai >= $selesai) {
        throw new InvalidArgumentException(
            "Jam selesai harus setelah jam mulai"
        );
    }

    if ($kuota <= 0) {
        throw new InvalidArgumentException(
            "Kuota antrean harus lebih dari 0"
        );
    }

    if (!in_array($aktif, [0, 1], true)) {
        throw new InvalidArgumentException("Status tidak valid");
    }

    return [
        "id_dokter" => $idDokter,
        "id_poli" => $idPoli,
        "hari" => $hari,
        "jam_mulai" => $mulai,
        "jam_selesai" => $selesai,
        "kuota_antrian" => $kuota,
        "aktif" => $aktif
    ];
}
