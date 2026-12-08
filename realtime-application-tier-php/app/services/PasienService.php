<?php

function validasiPasien($input) {

    // Mengambil data dari JSON

    $nama = trim(
        $input['nama_pasien'] ?? ''
    );

    $tanggalLahir = trim(
        $input['tanggal_lahir'] ?? ''
    );

    $jenisKelamin = trim(
        $input['jenis_kelamin'] ?? ''
    );

    $noTelepon = trim(
        $input['no_telepon'] ?? ''
    );

    $alamat = trim(
        $input['alamat'] ?? ''
    );


    // -----------------------------------------
    // VALIDASI NAMA PASIEN
    // -----------------------------------------

    if ($nama === '') {

        throw new InvalidArgumentException(
            "Nama pasien wajib diisi"
        );

    }

    if (mb_strlen($nama, 'UTF-8') > 100) {

        throw new InvalidArgumentException(
            "Nama maksimal 100 karakter"
        );

    }


    // -----------------------------------------
    // VALIDASI TANGGAL LAHIR
    // -----------------------------------------

    if ($tanggalLahir !== '') {

        $tanggal = DateTime::createFromFormat(
            '!Y-m-d',
            $tanggalLahir
        );

        if (
            !$tanggal ||
            $tanggal->format('Y-m-d') !== $tanggalLahir
        ) {

            throw new InvalidArgumentException(
                "Format tanggal harus YYYY-MM-DD"
            );

        }

    } else {

        $tanggalLahir = null;

    }


    // -----------------------------------------
    // VALIDASI JENIS KELAMIN
    // -----------------------------------------

    if (
        $jenisKelamin !== '' &&
        !in_array(
            $jenisKelamin,
            ['L', 'P'],
            true
        )
    ) {

        throw new InvalidArgumentException(
            "Jenis kelamin harus L atau P"
        );

    }

    if ($jenisKelamin === '') {

        $jenisKelamin = null;

    }


    // -----------------------------------------
    // VALIDASI NOMOR TELEPON
    // -----------------------------------------

    if ($noTelepon === '') {

        $noTelepon = null;

    }

    if (
        $noTelepon !== null &&
        strlen($noTelepon) > 20
    ) {

        throw new InvalidArgumentException(
            "Nomor telepon maksimal 20 karakter"
        );

    }


    // -----------------------------------------
    // VALIDASI ALAMAT
    // -----------------------------------------

    if ($alamat === '') {

        $alamat = null;

    }


    // -----------------------------------------
    // MENGEMBALIKAN DATA YANG VALID
    // -----------------------------------------

    return [

        "nama_pasien" => $nama,

        "tanggal_lahir" => $tanggalLahir,

        "jenis_kelamin" => $jenisKelamin,

        "no_telepon" => $noTelepon,

        "alamat" => $alamat

    ];

}
