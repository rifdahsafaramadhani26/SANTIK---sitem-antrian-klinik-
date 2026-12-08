<?php

function buatAntrean(mysqli $conn, int $idKunjungan): array {

    // Cari poli berdasarkan kunjungan.
    $stmt = $conn->prepare(
        "SELECT j.id_poli
         FROM kunjungan k
         INNER JOIN jadwal_praktik j
             ON k.id_jadwal = j.id_jadwal
         WHERE k.id_kunjungan = ?"
    );

    $stmt->bind_param("i", $idKunjungan);
    $stmt->execute();

    $awal = $stmt->get_result()->fetch_assoc();

    $stmt->close();

    if (!$awal) {

        throw new AntreanValidationException(
            "Kunjungan tidak ditemukan.",
            404
        );
    }

    $idPoli = (int)$awal["id_poli"];

    $conn->begin_transaction();

    try {

        // Mengunci poli untuk mencegah benturan nomor.
        $stmt = $conn->prepare(
            "SELECT id_poli
             FROM poli
             WHERE id_poli = ?
             FOR UPDATE"
        );

        $stmt->bind_param("i", $idPoli);
        $stmt->execute();

        $poli = $stmt->get_result()->fetch_assoc();

        $stmt->close();

        if (!$poli) {

            throw new AntreanValidationException(
                "Poli tidak ditemukan.",
                404
            );
        }

        // Periksa kembali data kunjungan.
        $stmt = $conn->prepare(
            "SELECT
                k.tanggal_kunjungan,
                k.status_kunjungan,
                j.id_poli
             FROM kunjungan k
             INNER JOIN jadwal_praktik j
                 ON k.id_jadwal = j.id_jadwal
             WHERE k.id_kunjungan = ?
             FOR UPDATE"
        );

        $stmt->bind_param("i", $idKunjungan);
        $stmt->execute();

        $kunjungan = $stmt->get_result()->fetch_assoc();

        $stmt->close();

        if (!$kunjungan ||
            (int)$kunjungan["id_poli"] !== $idPoli) {

            throw new AntreanValidationException(
                "Data kunjungan berubah. Muat ulang data.",
                409
            );
        }

        // Hanya kunjungan aktif yang boleh mendapat antrean.
        if ($kunjungan["status_kunjungan"] !== "Terdaftar") {

            throw new AntreanValidationException(
                "Kunjungan harus berstatus Terdaftar.",
                409
            );
        }

        $tanggal = $kunjungan["tanggal_kunjungan"];

        $hariIni = (
            new DateTimeImmutable(
                "now",
                new DateTimeZone("Asia/Jakarta")
            )
        )->format("Y-m-d");

        if ($tanggal < $hariIni) {

            throw new AntreanValidationException(
                "Tanggal kunjungan sudah lewat.",
                409
            );
        }

        // =====================================
        // CEGAH ANTREAN GANDA
        // =====================================

        $stmt = $conn->prepare(
            "SELECT id_antrean
             FROM antrean
             WHERE id_kunjungan = ?"
        );

        $stmt->bind_param("i", $idKunjungan);
        $stmt->execute();

        $sudahAda = $stmt->get_result()->fetch_assoc();

        $stmt->close();

        if ($sudahAda) {

            throw new AntreanValidationException(
                "Kunjungan sudah memiliki nomor antrean.",
                409
            );
        }

        // =====================================
        // AMBIL STATUS AWAL MENUNGGU
        // =====================================

        $stmt = $conn->prepare(
            "SELECT id_status
             FROM status_antrean
             WHERE kode_status = 'MENUNGGU'"
        );

        $stmt->execute();

        $status = $stmt->get_result()->fetch_assoc();

        $stmt->close();

        if (!$status) {

            throw new RuntimeException(
                "Status MENUNGGU tidak ditemukan."
            );
        }

        $idStatus = (int)$status["id_status"];

        // =====================================
        // HITUNG URUTAN ANTREAN
        // =====================================

        $stmt = $conn->prepare(
            "SELECT
                COALESCE(MAX(a.urutan_antrean), 0)
                    AS terakhir
             FROM antrean a
             INNER JOIN kunjungan k
                 ON a.id_kunjungan = k.id_kunjungan
             INNER JOIN jadwal_praktik j
                 ON k.id_jadwal = j.id_jadwal
             WHERE j.id_poli = ?
               AND k.tanggal_kunjungan = ?"
        );

        $stmt->bind_param(
            "is",
            $idPoli,
            $tanggal
        );

        $stmt->execute();

        $urutan = (int)$stmt
            ->get_result()
            ->fetch_assoc()["terakhir"] + 1;

        $stmt->close();

        // Format: ID POLI - TANGGAL - URUTAN
        // Contoh: 01-261207-001

        $nomor = sprintf(
            "%02d-%s-%03d",
            $idPoli,
            (new DateTimeImmutable($tanggal))->format("ymd"),
            $urutan
        );

        // Pastikan nomor antrean belum digunakan.
        $stmt = $conn->prepare(
            "SELECT id_antrean
             FROM antrean
             WHERE nomor_antrean = ?
             LIMIT 1"
        );

        $stmt->bind_param("s", $nomor);
        $stmt->execute();

        $nomorSudahAda = $stmt
            ->get_result()
            ->fetch_assoc();

        $stmt->close();

        if ($nomorSudahAda) {

            throw new AntreanValidationException(
                "Nomor antrean sudah digunakan. "
                . "Periksa format nomor lama.",
                409
            );
        }

        // =====================================
        // SIMPAN ANTREAN KE DATABASE
        // =====================================

        $stmt = $conn->prepare(
            "INSERT INTO antrean (
                id_kunjungan,
                id_status,
                nomor_antrean,
                urutan_antrean,
                jumlah_panggilan
             )
             VALUES (?, ?, ?, ?, 0)"
        );

        $stmt->bind_param(
            "iisi",
            $idKunjungan,
            $idStatus,
            $nomor,
            $urutan
        );

        $stmt->execute();

        $idAntrean = $conn->insert_id;

        $stmt->close();

        $conn->commit();

        return [
            "id_antrean" => $idAntrean,
            "id_kunjungan" => $idKunjungan,
            "id_status" => $idStatus,
            "nomor_antrean" => $nomor,
            "urutan_antrean" => $urutan,
            "kode_status" => "MENUNGGU",
            "tanggal_kunjungan" => $tanggal
        ];

    } catch (Throwable $e) {

        $conn->rollback();

        throw $e;
    }
}

function kelolaAntrean(
    mysqli $conn,
    int $idAntrean,
    string $aksi,
    ?string $catatan = null
): array {

    // Cari kunjungan yang terhubung dengan antrean.
    $stmt = $conn->prepare(
        "SELECT id_kunjungan
         FROM antrean
         WHERE id_antrean = ?"
    );

    $stmt->bind_param("i", $idAntrean);
    $stmt->execute();

    $awal = $stmt->get_result()->fetch_assoc();

    $stmt->close();

    if (!$awal) {

        throw new AntreanValidationException(
            "Data antrean tidak ditemukan.",
            404
        );
    }

    $idKunjungan = (int)$awal["id_kunjungan"];

    $conn->begin_transaction();

    try {

        // =====================================
        // KUNCI DATA KUNJUNGAN
        // =====================================

        $stmt = $conn->prepare(
            "SELECT
                tanggal_kunjungan,
                status_kunjungan
             FROM kunjungan
             WHERE id_kunjungan = ?
             FOR UPDATE"
        );

        $stmt->bind_param("i", $idKunjungan);
        $stmt->execute();

        $kunjungan = $stmt->get_result()->fetch_assoc();

        $stmt->close();

        if (!$kunjungan) {

            throw new AntreanValidationException(
                "Data kunjungan tidak ditemukan.",
                404
            );
        }

        // =====================================
        // KUNCI DATA ANTREAN
        // =====================================

        $stmt = $conn->prepare(
            "SELECT
                id_antrean,
                id_status,
                nomor_antrean
             FROM antrean
             WHERE id_antrean = ?
               AND id_kunjungan = ?
             FOR UPDATE"
        );

        $stmt->bind_param(
            "ii",
            $idAntrean,
            $idKunjungan
        );

        $stmt->execute();

        $antrean = $stmt->get_result()->fetch_assoc();

        $stmt->close();

        if (!$antrean) {

            throw new AntreanValidationException(
                "Data antrean tidak ditemukan.",
                404
            );
        }

        // =====================================
        // AMBIL STATUS DARI DATABASE
        // =====================================

        $result = $conn->query(
            "SELECT id_status, kode_status
             FROM status_antrean"
        );

        $statusMap = [];

        while ($row = $result->fetch_assoc()) {

            $statusMap[$row["kode_status"]] =
                (int)$row["id_status"];
        }

        foreach ([
            "MENUNGGU",
            "DIPANGGIL",
            "TIDAK_HADIR",
            "DIBATALKAN"
        ] as $kode) {

            if (!isset($statusMap[$kode])) {

                throw new RuntimeException(
                    "Status antrean tidak lengkap."
                );
            }
        }

        $statusLama = (int)$antrean["id_status"];

        // =====================================
        // WAKTU INDONESIA BARAT
        // =====================================

        $sekarang = new DateTimeImmutable(
            "now",
            new DateTimeZone("Asia/Jakarta")
        );

        $hariIni = $sekarang->format("Y-m-d");

        $statusKunjungan =
            $kunjungan["status_kunjungan"];

        // =====================================
        // VALIDASI STATUS KUNJUNGAN
        // =====================================

        if (
            $statusKunjungan !== "Terdaftar" &&
            !(
                $aksi === "batalkan" &&
                $statusKunjungan === "Dibatalkan"
            )
        ) {

            throw new AntreanValidationException(
                "Kunjungan sudah tidak aktif.",
                409
            );
        }

        // Pemanggilan hanya pada tanggal kunjungan.
        if (
            $aksi !== "batalkan" &&
            $kunjungan["tanggal_kunjungan"] !== $hariIni
        ) {

            throw new AntreanValidationException(
                "Antrean hanya dapat diproses "
                . "pada tanggal kunjungan.",
                409
            );
        }

        $waktu = null;

        $tambahPanggilan = 0;

        switch ($aksi) {

            // =====================================
            // PANGGIL PASIEN
            // =====================================

            case "panggil":

                if (
                    $statusLama !==
                    $statusMap["MENUNGGU"]
                ) {

                    throw new AntreanValidationException(
                        "Antrean harus berstatus Menunggu.",
                        409
                    );
                }

                $kodeBaru = "DIPANGGIL";

                $waktu = $sekarang->format(
                    "Y-m-d H:i:s"
                );

                $tambahPanggilan = 1;

                $pesan = "Pasien berhasil dipanggil.";

                break;

            // =====================================
            // PANGGIL ULANG PASIEN
            // =====================================

            case "panggil_ulang":

                if (
                    $statusLama !==
                    $statusMap["DIPANGGIL"]
                ) {

                    throw new AntreanValidationException(
                        "Pasien belum pernah dipanggil "
                        . "atau status sudah berubah.",
                        409
                    );
                }

                $kodeBaru = "DIPANGGIL";

                $waktu = $sekarang->format(
                    "Y-m-d H:i:s"
                );

                $tambahPanggilan = 1;

                $pesan = "Pasien berhasil dipanggil ulang.";

                break;

            // =====================================
            // PASIEN TIDAK HADIR
            // =====================================

            case "tidak_hadir":

                if (
                    $statusLama !==
                    $statusMap["DIPANGGIL"]
                ) {

                    throw new AntreanValidationException(
                        "Pasien harus dipanggil terlebih dahulu.",
                        409
                    );
                }

                $kodeBaru = "TIDAK_HADIR";

                $pesan = "Pasien ditandai tidak hadir.";

                break;

            // =====================================
            // BATALKAN ANTREAN
            // =====================================

            case "batalkan":

                if (!in_array($statusLama, [
                    $statusMap["MENUNGGU"],
                    $statusMap["DIPANGGIL"]
                ], true)) {

                    throw new AntreanValidationException(
                        "Antrean tidak dapat dibatalkan.",
                        409
                    );
                }

                $kodeBaru = "DIBATALKAN";

                $pesan = "Antrean berhasil dibatalkan.";

                break;

            default:

                throw new AntreanValidationException(
                    "Aksi antrean tidak valid.",
                    400
                );
        }

        $idStatusBaru = $statusMap[$kodeBaru];

        // =====================================
        // SIMPAN PERUBAHAN ANTREAN
        // =====================================

        $stmt = $conn->prepare(
            "UPDATE antrean
             SET id_status = ?,
                 waktu_dipanggil =
                    COALESCE(?, waktu_dipanggil),
                 catatan_petugas =
                    COALESCE(?, catatan_petugas),
                 jumlah_panggilan =
                    COALESCE(jumlah_panggilan, 0) + ?
             WHERE id_antrean = ?"
        );

        $stmt->bind_param(
            "issii",
            $idStatusBaru,
            $waktu,
            $catatan,
            $tambahPanggilan,
            $idAntrean
        );

        $stmt->execute();

        $stmt->close();

        // =====================================
        // SINKRONISASI PEMBATALAN KUNJUNGAN
        // =====================================

        if ($aksi === "batalkan") {

            $stmt = $conn->prepare(
                "UPDATE kunjungan
                 SET status_kunjungan = 'Dibatalkan'
                 WHERE id_kunjungan = ?
                   AND status_kunjungan = 'Terdaftar'"
            );

            $stmt->bind_param(
                "i",
                $idKunjungan
            );

            $stmt->execute();

            $stmt->close();
        }

        // =====================================
        // AMBIL DATA ANTREAN TERBARU
        // =====================================

        $stmt = $conn->prepare(
            "SELECT *
             FROM antrean
             WHERE id_antrean = ?"
        );

        $stmt->bind_param("i", $idAntrean);
        $stmt->execute();

        $data = $stmt->get_result()->fetch_assoc();

        $stmt->close();

        $data["kode_status"] = $kodeBaru;

        $conn->commit();

        return [
            "message" => $pesan,
            "data" => $data
        ];

    } catch (Throwable $e) {

        $conn->rollback();

        throw $e;
    }
}
