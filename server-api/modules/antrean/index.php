
<?php
header("Content-Type: application/json; charset=UTF-8");
header("Cache-Control: no-store");

if (session_status() !== PHP_SESSION_ACTIVE) {
    session_start();
}

require_once __DIR__ . "/../../config/database.php";

// =====================================
// RESPONSE JSON
// =====================================

function response($status, $message, $data = null, $httpCode = 200) {

    http_response_code($httpCode);

    echo json_encode([
        "status" => $status,
        "message" => $message,
        "data" => $data
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

// =====================================
// VALIDASI ANTREAN
// =====================================

class AntreanValidationException extends RuntimeException {}

// =====================================
// MEMBUAT NOMOR ANTREAN OTOMATIS
// =====================================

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

// =====================================
// PENGELOLAAN STATUS ANTREAN
// =====================================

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

// =====================================
// PROSES UTAMA API ANTREAN
// =====================================

try {

    // =====================================
    // CEK SESSION LOGIN
    // =====================================

    $user = $_SESSION["user"] ?? null;

    if (!is_array($user)) {

        response(
            false,
            "Silakan login kembali.",
            null,
            401
        );
    }

    $role = strtoupper(
        trim($user["nama_role"] ?? "")
    );

    // =====================================
    // VALIDASI HAK AKSES
    // =====================================

    if (!in_array($role, [
        "ADMIN",
        "PETUGAS",
        "PETUGAS KLINIK"
    ], true)) {

        response(
            false,
            "Role tidak memiliki akses ke Modul Antrean.",
            null,
            403
        );
    }

    session_write_close();

    // =====================================
    // VALIDASI METHOD
    // =====================================

    $method = $_SERVER["REQUEST_METHOD"];

    if (!in_array($method, [
        "GET",
        "POST"
    ], true)) {

        header("Allow: GET, POST");

        response(
            false,
            "Metode belum didukung.",
            null,
            405
        );
    }

    // =====================================
    // KONEKSI DATABASE
    // =====================================

    mysqli_report(
        MYSQLI_REPORT_ERROR |
        MYSQLI_REPORT_STRICT
    );

    $db = new Database();

    $conn = $db->getConnection();

    $action = $_GET["action"] ?? "daftar";

    // =====================================
    // POST: PENGELOLAAN ANTREAN
    // =====================================

    if ($method === "POST") {

        if (!in_array($action, [
            "buat",
            "panggil",
            "panggil_ulang",
            "tidak_hadir",
            "batalkan"
        ], true)) {

            response(
                false,
                "Endpoint tidak ditemukan.",
                null,
                404
            );
        }

        // Hanya petugas yang boleh mengelola antrean.
        if (!in_array($role, [
            "PETUGAS",
            "PETUGAS KLINIK"
        ], true)) {

            response(
                false,
                "Hanya petugas yang boleh mengelola antrean.",
                null,
                403
            );
        }

        $input = json_decode(
            file_get_contents("php://input"),
            true
        );

        if (!is_array($input)) {

            response(
                false,
                "Format JSON tidak valid.",
                null,
                400
            );
        }

        // =====================================
        // POST: MEMBUAT NOMOR ANTREAN
        // =====================================

        if ($action === "buat") {

            $idKunjungan = filter_var(
                $input["id_kunjungan"] ?? null,
                FILTER_VALIDATE_INT,
                [
                    "options" => [
                        "min_range" => 1
                    ]
                ]
            );

            if ($idKunjungan === false) {

                response(
                    false,
                    "ID kunjungan tidak valid.",
                    null,
                    400
                );
            }

            $data = buatAntrean(
                $conn,
                $idKunjungan
            );

            response(
                true,
                "Nomor antrean berhasil dibuat.",
                $data,
                201
            );
        }

        // =====================================
        // POST: PERUBAHAN STATUS ANTREAN
        // =====================================

        $idAntrean = filter_var(
            $input["id_antrean"] ?? null,
            FILTER_VALIDATE_INT,
            [
                "options" => [
                    "min_range" => 1
                ]
            ]
        );

        if ($idAntrean === false) {

            response(
                false,
                "ID antrean tidak valid.",
                null,
                400
            );
        }

        $catatan = $input["catatan_petugas"] ?? null;

        if ($catatan !== null) {

            if (!is_string($catatan) ||
                strlen($catatan) > 2000) {

                response(
                    false,
                    "Catatan petugas tidak valid.",
                    null,
                    400
                );
            }

            $catatan = trim($catatan);
        }

        $hasil = kelolaAntrean(
            $conn,
            $idAntrean,
            $action,
            $catatan
        );

        response(
            true,
            $hasil["message"],
            $hasil["data"]
        );
    }

    // =====================================
    // GET STATUS ANTREAN
    // =====================================

    if ($action === "status") {

        $result = $conn->query(
            "SELECT
                id_status,
                kode_status,
                nama_status,
                keterangan
             FROM status_antrean
             ORDER BY id_status"
        );

        response(
            true,
            "Status antrean berhasil diambil.",
            $result->fetch_all(MYSQLI_ASSOC)
        );
    }

    // =====================================
    // GET DATA POLI
    // =====================================

    if ($action === "poli") {

        $result = $conn->query(
            "SELECT
                id_poli,
                nama_poli
             FROM poli
             ORDER BY nama_poli"
        );

        response(
            true,
            "Data poli berhasil diambil.",
            $result->fetch_all(MYSQLI_ASSOC)
        );
    }

    // =====================================
    // VALIDASI ENDPOINT
    // =====================================

    if (!in_array($action, [
        "daftar",
        "calon"
    ], true)) {

        response(
            false,
            "Endpoint tidak ditemukan.",
            null,
            404
        );
    }

    // =====================================
    // FILTER TANGGAL DAN POLI
    // =====================================

    $tanggal = trim($_GET["tanggal"] ?? "");

    $idPoli = filter_var(
        $_GET["id_poli"] ?? 0,
        FILTER_VALIDATE_INT
    );

    if ($idPoli === false || $idPoli < 0) {

        response(
            false,
            "ID poli tidak valid.",
            null,
            400
        );
    }

    if ($tanggal !== "") {

        $date = DateTime::createFromFormat(
            "!Y-m-d",
            $tanggal
        );

        if (!$date ||
            $date->format("Y-m-d") !== $tanggal) {

            response(
                false,
                "Format tanggal harus YYYY-MM-DD.",
                null,
                400
            );
        }
    }

    // =====================================
    // DATA KUNJUNGAN DAN ANTREAN
    // =====================================

    $sql = "SELECT
                k.id_kunjungan,
                k.id_pasien,
                k.id_jadwal,
                k.tanggal_kunjungan,
                k.waktu_daftar,
                k.status_kunjungan,
                j.id_poli,
                p.nama_poli,
                j.id_dokter,
                d.nama_dokter";

    if ($action === "daftar") {

        $sql .= ",
                a.id_antrean,
                a.id_status,
                a.nomor_antrean,
                a.urutan_antrean,
                a.waktu_dipanggil,
                a.jumlah_panggilan,
                a.catatan_petugas,
                s.kode_status,
                s.nama_status";
    }

    $sql .= " FROM kunjungan k
              INNER JOIN jadwal_praktik j
                  ON k.id_jadwal = j.id_jadwal
              INNER JOIN poli p
                  ON j.id_poli = p.id_poli
              INNER JOIN dokter d
                  ON j.id_dokter = d.id_dokter";

    // =====================================
    // GET DAFTAR ANTREAN
    // =====================================

    if ($action === "daftar") {

        $sql .= " INNER JOIN antrean a
                      ON k.id_kunjungan = a.id_kunjungan
                  INNER JOIN status_antrean s
                      ON a.id_status = s.id_status
                  WHERE 1 = 1";

    } else {

        // =====================================
        // KUNJUNGAN YANG BELUM MEMILIKI ANTREAN
        // =====================================

        $sql .= " LEFT JOIN antrean a
                      ON k.id_kunjungan = a.id_kunjungan
                  WHERE a.id_antrean IS NULL
                    AND k.status_kunjungan = 'Terdaftar'";
    }

    $params = [];

    $types = "";

    // =====================================
    // FILTER BERDASARKAN TANGGAL
    // =====================================

    if ($tanggal !== "") {

        $sql .= " AND k.tanggal_kunjungan = ?";

        $params[] = $tanggal;

        $types .= "s";
    }

    // =====================================
    // FILTER BERDASARKAN POLI
    // =====================================

    if ($idPoli > 0) {

        $sql .= " AND j.id_poli = ?";

        $params[] = $idPoli;

        $types .= "i";
    }

    // =====================================
    // URUTKAN DATA
    // =====================================

    if ($action === "daftar") {

        $sql .= " ORDER BY
                    k.tanggal_kunjungan DESC,
                    j.id_poli,
                    a.urutan_antrean,
                    a.id_antrean";

    } else {

        $sql .= " ORDER BY
                    k.tanggal_kunjungan DESC,
                    k.waktu_daftar,
                    k.id_kunjungan";
    }

    // Batasi jumlah data yang ditampilkan.
    $sql .= " LIMIT 200";

    $stmt = $conn->prepare($sql);

    if ($params) {

        $stmt->bind_param(
            $types,
            ...$params
        );
    }

    $stmt->execute();

    $data = $stmt
        ->get_result()
        ->fetch_all(MYSQLI_ASSOC);

    $stmt->close();

    response(
        true,
        "Data berhasil diambil.",
        $data
    );

} catch (AntreanValidationException $e) {

    response(
        false,
        $e->getMessage(),
        null,
        $e->getCode()
    );

} catch (Throwable $e) {

    error_log(
        "API Antrean: " . $e->getMessage()
    );

    response(
        false,
        "Terjadi kesalahan server. Periksa log PHP.",
        null,
        500
    );
}
