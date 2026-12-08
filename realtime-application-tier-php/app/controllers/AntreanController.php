
<?php
require_once __DIR__ . '/../core/Model.php';
require_once __DIR__ . '/../services/AntreanService.php';

header("Content-Type: application/json; charset=UTF-8");
header("Cache-Control: no-store");

if (session_status() !== PHP_SESSION_ACTIVE) {
    session_start();
}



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



// =====================================
// PENGELOLAAN STATUS ANTREAN
// =====================================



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

    $conn = Model::connection();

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
