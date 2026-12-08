<?php

function validasiId($nilai): int {

    $id = filter_var(
        $nilai,
        FILTER_VALIDATE_INT,
        [
            "options" => [
                "min_range" => 1
            ]
        ]
    );

    if ($id === false) {

        throw new PemeriksaanValidationException(
            "ID tidak valid.",
            400
        );
    }

    return (int)$id;
}

function validasiTanggal(string $tanggal): bool {

    $date = DateTime::createFromFormat(
        "!Y-m-d",
        $tanggal
    );

    return $date &&
        $date->format("Y-m-d") === $tanggal;
}

function validasiCatatan($catatan): ?string {

    if ($catatan === null) {
        return null;
    }

    if (
        !is_string($catatan) ||
        strlen($catatan) > 20000
    ) {

        throw new PemeriksaanValidationException(
            "Catatan layanan tidak valid.",
            400
        );
    }

    return trim($catatan);
}

function ambilDokterLogin(
    mysqli $conn,
    array $user
): array {

    $idPengguna = (int)(
        $user["id_pengguna"] ?? 0
    );

    if ($idPengguna <= 0) {

        throw new PemeriksaanValidationException(
            "Silakan login kembali.",
            401
        );
    }

    $data = queryPemeriksaan(
        $conn,
        "
        SELECT
            d.id_dokter,
            d.nama_dokter

        FROM dokter d

        INNER JOIN pengguna u
            ON d.id_pengguna = u.id_pengguna

        INNER JOIN role r
            ON u.id_role = r.id_role

        WHERE d.id_pengguna = ?
          AND d.aktif = 1
          AND u.aktif = 1
          AND r.aktif = 1
          AND UPPER(r.nama_role) = 'DOKTER'

        LIMIT 2
        ",
        "i",
        [$idPengguna]
    );

    if (count($data) !== 1) {

        throw new PemeriksaanValidationException(
            "Akun belum terhubung ke dokter aktif.",
            403
        );
    }

    return $data[0];
}

function aksesDokterUji(mysqli $conn, array $user): bool {
    if (!in_array($_SERVER["REMOTE_ADDR"] ?? "", ["127.0.0.1", "::1"], true)) {
        return false;
    }

    $file = "C:/laragon/santik-pemeriksaan-test.ini";
    if (!is_file($file) || !is_readable($file)) {
        return false;
    }

    $config = @parse_ini_file($file, false, INI_SCANNER_RAW);
    if (!is_array($config) || ($config["enabled"] ?? "") !== "1") {
        return false;
    }

    $idUji = filter_var($config["id_pengguna"] ?? null,
        FILTER_VALIDATE_INT, ["options" => ["min_range" => 1]]);
    if ($idUji === false || (int)($user["id_pengguna"] ?? 0) !== $idUji) {
        return false;
    }

    $akun = queryPemeriksaan($conn,
        "SELECT id_pengguna FROM pengguna
         WHERE id_pengguna = ? AND LOWER(username) = 'dokter_coba' AND aktif = 1",
        "i", [$idUji]);

    return count($akun) === 1;
}

function logAksiDokterUji(bool $aksesUji, array $user, string $action,
    int $idDokterTujuan, int $idAntrean): void {
    if ($aksesUji) {
        error_log(sprintf("SANTIK TEST: actor_id=%d action=%s dokter_tujuan=%d antrean=%d",
            (int)$user["id_pengguna"], $action, $idDokterTujuan, $idAntrean));
    }
}

function mulaiPemeriksaan(
    mysqli $conn,
    int $idAntrean,
    int $idDokter
): array {

    $conn->begin_transaction();

    try {

        $data = ambilDetailAntrean(
            $conn,
            $idAntrean,
            $idDokter,
            true
        );

        if (
            $data["tanggal_kunjungan"]
            !== date("Y-m-d")
        ) {

            throw new PemeriksaanValidationException(
                "Pemeriksaan hanya dapat dimulai pada tanggal kunjungan.",
                409
            );
        }

        if (
            $data["kode_status_antrean"]
            !== "DIPANGGIL"
        ) {

            throw new PemeriksaanValidationException(
                "Pasien harus dipanggil terlebih dahulu.",
                409
            );
        }

        if (
            $data["status_kunjungan"]
            !== "Terdaftar"
        ) {

            throw new PemeriksaanValidationException(
                "Kunjungan pasien sudah tidak aktif.",
                409
            );
        }

        $waktu = date("Y-m-d H:i:s");

        $idPemeriksaan = (int)(
            $data["id_pemeriksaan"] ?? 0
        );

        if ($idPemeriksaan <= 0) {

            eksekusiPemeriksaan(
                $conn,
                "
                INSERT INTO pemeriksaan (
                    id_antrean,
                    id_dokter,
                    waktu_mulai,
                    status_pemeriksaan
                )
                VALUES (
                    ?, ?, ?,
                    'Sedang Berlangsung'
                )
                ",
                "iis",
                [
                    $idAntrean,
                    $idDokter,
                    $waktu
                ]
            );

        } else {

            if (
                $data["status_pemeriksaan"]
                !== "Belum Dimulai"
            ) {

                throw new PemeriksaanValidationException(
                    "Pemeriksaan sudah pernah dimulai.",
                    409
                );
            }

            eksekusiPemeriksaan(
                $conn,
                "
                UPDATE pemeriksaan

                SET
                    waktu_mulai = ?,
                    waktu_selesai = NULL,
                    status_pemeriksaan =
                        'Sedang Berlangsung'

                WHERE id_pemeriksaan = ?
                  AND id_dokter = ?
                ",
                "sii",
                [
                    $waktu,
                    $idPemeriksaan,
                    $idDokter
                ]
            );
        }

        // Perbarui status Modul 5.

        $idStatus = cariIdStatusAntrean(
            $conn,
            "DIPERIKSA"
        );

        eksekusiPemeriksaan(
            $conn,
            "
            UPDATE antrean
            SET id_status = ?
            WHERE id_antrean = ?
            ",
            "ii",
            [
                $idStatus,
                $idAntrean
            ]
        );

        $hasil = ambilDetailAntrean(
            $conn,
            $idAntrean,
            $idDokter
        );

        $conn->commit();

        return $hasil;

    } catch (Throwable $e) {

        $conn->rollback();

        throw $e;
    }
}

function ubahStatusPemeriksaan(
    mysqli $conn,
    int $idPemeriksaan,
    int $idDokter,
    string $statusBaru,
    ?string $catatan
): array {

    if (!in_array($statusBaru, [
        "Sedang Berlangsung",
        "Selesai"
    ], true)) {

        throw new PemeriksaanValidationException(
            "Status pemeriksaan tidak valid.",
            400
        );
    }

    $conn->begin_transaction();

    try {

        $row = queryPemeriksaan(
            $conn,
            "
            SELECT id_antrean
            FROM pemeriksaan

            WHERE id_pemeriksaan = ?
              AND id_dokter = ?

            LIMIT 1
            ",
            "ii",
            [
                $idPemeriksaan,
                $idDokter
            ]
        );

        if (!$row) {

            throw new PemeriksaanValidationException(
                "Pemeriksaan tidak ditemukan.",
                404
            );
        }

        $idAntrean = (int)$row[0]["id_antrean"];

        $data = ambilDetailAntrean(
            $conn,
            $idAntrean,
            $idDokter,
            true
        );

        if (
            (int)$data["id_pemeriksaan"]
            !== $idPemeriksaan
        ) {

            throw new PemeriksaanValidationException(
                "Identitas pemeriksaan tidak sesuai.",
                409
            );
        }

        if (
            $data["status_pemeriksaan"]
                !== "Sedang Berlangsung" ||

            $data["kode_status_antrean"]
                !== "DIPERIKSA" ||

            $data["status_kunjungan"]
                !== "Terdaftar"
        ) {

            throw new PemeriksaanValidationException(
                "Pemeriksaan tidak sedang berlangsung.",
                409
            );
        }

        // ==================================
        // PERBARUI CATATAN LAYANAN
        // ==================================

        if ($statusBaru === "Sedang Berlangsung") {

            eksekusiPemeriksaan(
                $conn,
                "
                UPDATE pemeriksaan

                SET catatan_layanan =
                    COALESCE(?, catatan_layanan)

                WHERE id_pemeriksaan = ?
                  AND id_dokter = ?
                ",
                "sii",
                [
                    $catatan,
                    $idPemeriksaan,
                    $idDokter
                ]
            );

        } else {

            // ==================================
            // SELESAIKAN PEMERIKSAAN
            // ==================================

            $waktu = date("Y-m-d H:i:s");

            eksekusiPemeriksaan(
                $conn,
                "
                UPDATE pemeriksaan

                SET
                    status_pemeriksaan = 'Selesai',
                    waktu_selesai = ?,

                    catatan_layanan =
                        COALESCE(?, catatan_layanan)

                WHERE id_pemeriksaan = ?
                  AND id_dokter = ?
                ",
                "ssii",
                [
                    $waktu,
                    $catatan,
                    $idPemeriksaan,
                    $idDokter
                ]
            );

            // ==================================
            // SELESAIKAN ANTREAN MODUL 5
            // ==================================

            $idStatus = cariIdStatusAntrean(
                $conn,
                "SELESAI"
            );

            eksekusiPemeriksaan(
                $conn,
                "
                UPDATE antrean

                SET id_status = ?

                WHERE id_antrean = ?
                ",
                "ii",
                [
                    $idStatus,
                    $idAntrean
                ]
            );

            // ==================================
            // SELESAIKAN KUNJUNGAN MODUL 4
            // ==================================

            $idKunjungan = (int)(
                $data["id_kunjungan"]
            );

            eksekusiPemeriksaan(
                $conn,
                "
                UPDATE kunjungan

                SET status_kunjungan = 'Selesai'

                WHERE id_kunjungan = ?
                  AND status_kunjungan = 'Terdaftar'
                ",
                "i",
                [$idKunjungan]
            );
        }

        $hasil = ambilDetailAntrean(
            $conn,
            $idAntrean,
            $idDokter
        );

        $conn->commit();

        return $hasil;

    } catch (Throwable $e) {

        $conn->rollback();

        throw $e;
    }
}
