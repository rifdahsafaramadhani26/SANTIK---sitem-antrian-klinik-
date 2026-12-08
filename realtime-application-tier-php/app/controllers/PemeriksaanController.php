
<?php
require_once __DIR__ . '/../core/Model.php';
require_once __DIR__ . '/../models/PemeriksaanDao.php';
require_once __DIR__ . '/../services/PemeriksaanService.php';


header("Content-Type: application/json; charset=UTF-8");
header("Cache-Control: no-store");

if (session_status() !== PHP_SESSION_ACTIVE) {
    session_start();
}



date_default_timezone_set("Asia/Jakarta");

mysqli_report(
    MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT
);

// ==========================================
// RESPONSE JSON
// ==========================================

function response(
    $status,
    $message,
    $data = null,
    $httpCode = 200
) {
    http_response_code($httpCode);

    echo json_encode([
        "status" => $status,
        "message" => $message,
        "data" => $data
    ], JSON_UNESCAPED_UNICODE |
       JSON_INVALID_UTF8_SUBSTITUTE);

    exit;
}

// ==========================================
// EXCEPTION VALIDASI
// ==========================================

class PemeriksaanValidationException
    extends RuntimeException {}

// ==========================================
// HELPER DATABASE
// ==========================================





// ==========================================
// VALIDASI ID
// ==========================================



// ==========================================
// VALIDASI TANGGAL
// ==========================================



// ==========================================
// VALIDASI CATATAN
// ==========================================



// ==========================================
// IDENTITAS DOKTER LOGIN
// ==========================================



// ==========================================
// ID STATUS ANTREAN
// ==========================================



// ==========================================
// QUERY DASAR PEMERIKSAAN
// ==========================================



// ==========================================
// AKSES KHUSUS PENGUJIAN
// ==========================================

// Akses khusus demo: hanya akun Dokter_coba yang diizinkan secara lokal.
// File konfigurasi di luar web root dan repository; default: nonaktif.


// Untuk mode uji, identitas dokter tujuan diambil dari database, bukan request.






// ==========================================
// DETAIL PELAYANAN PASIEN
// ==========================================



// ==========================================
// MULAI PEMERIKSAAN
// ==========================================



// ==========================================
// UBAH STATUS DAN SELESAIKAN PEMERIKSAAN
// ==========================================



// ==========================================
// PROSES UTAMA API
// ==========================================

try {

    // ======================================
    // VALIDASI LOGIN
    // ======================================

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

    if ($role !== "DOKTER") {

        response(
            false,
            "Hanya dokter yang memiliki akses pemeriksaan.",
            null,
            403
        );
    }

    session_write_close();

    // ======================================
    // KONEKSI DATABASE
    // ======================================

    $conn = Model::connection();

    $conn->set_charset("utf8mb4");

    $dokter = ambilDokterLogin(
        $conn,
        $user
    );

    $idDokter = (int)$dokter["id_dokter"];
    $aksesUji = aksesDokterUji($conn, $user);

    $method = $_SERVER["REQUEST_METHOD"];

    $action = $_GET["action"] ?? "daftar";

    if (!in_array($method, [
        "GET",
        "POST"
    ], true)) {

        header("Allow: GET, POST");

        response(
            false,
            "Metode tidak didukung.",
            null,
            405
        );
    }

    // ======================================
    // IDENTITAS DOKTER
    // ======================================

    if (
        $method === "GET" &&
        $action === "dokter_login"
    ) {

        response(
            true,
            "Identitas dokter berhasil diambil.",
            $dokter
        );
    }

    // ======================================
    // POST REQUEST
    // ======================================

    if ($method === "POST") {

        if (!in_array($action, [
            "mulai",
            "ubah_status",
            "selesai"
        ], true)) {

            response(
                false,
                "Endpoint tidak ditemukan.",
                null,
                404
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

        // MULAI PEMERIKSAAN

        if ($action === "mulai") {

            $idAntrean = validasiId(
                $input["id_antrean"] ?? null
            );

            $idDokterAksi = dokterTujuanUji($conn, $idAntrean, $idDokter, $aksesUji);
            $data = mulaiPemeriksaan(
                $conn,
                $idAntrean,
                $idDokterAksi
            );
            logAksiDokterUji($aksesUji, $user, "mulai", $idDokterAksi, $idAntrean);

            response(
                true,
                "Pemeriksaan pasien berhasil dimulai.",
                $data
            );
        }

        // UBAH STATUS DAN SELESAIKAN

        $idPemeriksaan = validasiId(
            $input["id_pemeriksaan"] ?? null
        );

        $catatan = validasiCatatan(
            $input["catatan_layanan"] ?? null
        );

        $statusBaru = "Selesai";

        if ($action === "ubah_status") {

            $statusBaru =
                $input["status_pemeriksaan"] ?? "";

            if (!is_string($statusBaru)) {

                response(
                    false,
                    "Status tidak valid.",
                    null,
                    400
                );
            }

            $statusBaru = trim($statusBaru);
        }

        $idDokterAksi = dokterPemeriksaanUji($conn, $idPemeriksaan, $idDokter, $aksesUji);
        $data = ubahStatusPemeriksaan(
            $conn,
            $idPemeriksaan,
            $idDokterAksi,
            $statusBaru,
            $catatan
        );
        logAksiDokterUji($aksesUji, $user, $action, $idDokterAksi, (int)$data["id_antrean"]);

        response(
            true,
            $statusBaru === "Selesai"
                ? "Pemeriksaan pasien berhasil diselesaikan."
                : "Pemeriksaan berhasil diperbarui.",
            $data
        );
    }

    // ======================================
    // GET DETAIL
    // ======================================

    if ($action === "detail") {

        if (isset($_GET["id_antrean"])) {

            $idAntrean = validasiId(
                $_GET["id_antrean"]
            );

        } elseif (isset($_GET["id_pemeriksaan"])) {

            $idPemeriksaan = validasiId(
                $_GET["id_pemeriksaan"]
            );

            $row = queryPemeriksaan(
                $conn,
                "
                SELECT id_antrean
                FROM pemeriksaan

                WHERE id_pemeriksaan = ?
                  AND (id_dokter = ? OR ? = 1)
                ",
                "iii",
                [
                    $idPemeriksaan,
                    $idDokter,
                    (int)$aksesUji
                ]
            );

            if (!$row) {

                response(
                    false,
                    "Pemeriksaan tidak ditemukan.",
                    null,
                    404
                );
            }

            $idAntrean = (int)$row[0]["id_antrean"];

        } else {

            response(
                false,
                "ID antrean atau pemeriksaan wajib diisi.",
                null,
                400
            );
        }

        $idDokterAksi = dokterTujuanUji($conn, $idAntrean, $idDokter, $aksesUji);
        $data = ambilDetailAntrean(
            $conn,
            $idAntrean,
            $idDokterAksi
        );

        response(
            true,
            "Detail pemeriksaan berhasil diambil.",
            $data
        );
    }

    // ======================================
    // VALIDASI ENDPOINT
    // ======================================

    if (!in_array($action, [
        "daftar",
        "pasien_dipanggil",
        "riwayat"
    ], true)) {

        response(
            false,
            "Endpoint tidak ditemukan.",
            null,
            404
        );
    }

    // ======================================
    // FILTER TANGGAL
    // ======================================

    $tanggal = trim($_GET["tanggal"] ?? "");

    if (
        $tanggal === "" &&
        $action !== "riwayat"
    ) {
        $tanggal = date("Y-m-d");
    }

    if (
        $tanggal !== "" &&
        $tanggal !== "semua" &&
        !validasiTanggal($tanggal)
    ) {

        response(
            false,
            "Format tanggal harus YYYY-MM-DD.",
            null,
            400
        );
    }

    // ======================================
    // FILTER DOKTER BERDASARKAN SESI LOGIN
    // ======================================

    $sql = queryDasarPemeriksaan() . "
        WHERE (j.id_dokter = ? OR ? = 1)
          AND (
              pm.id_dokter IS NULL
              OR pm.id_dokter = j.id_dokter
          )
    ";

    $types = "ii";

    $params = [
        $idDokter,
        (int)$aksesUji
    ];

    // ======================================
    // DAFTAR PASIEN DIPANGGIL
    // ======================================

    if ($action !== "riwayat") {

        $sql .= "
            AND sa.kode_status IN (
                'DIPANGGIL',
                'DIPERIKSA'
            )

            AND k.status_kunjungan = 'Terdaftar'
        ";

    } else {

        // RIWAYAT PEMERIKSAAN

        $sql .= "
            AND pm.id_pemeriksaan IS NOT NULL
        ";
    }

    if (
        $tanggal !== "" &&
        $tanggal !== "semua"
    ) {

        $sql .= "
            AND k.tanggal_kunjungan = ?
        ";

        $types .= "s";

        $params[] = $tanggal;
    }

    if ($action === "riwayat") {

        $sql .= "
            ORDER BY
                pm.waktu_mulai DESC,
                pm.id_pemeriksaan DESC

            LIMIT 200
        ";

    } else {

        $sql .= "
            ORDER BY
                a.waktu_dipanggil ASC,
                a.id_antrean ASC

            LIMIT 200
        ";
    }

    $data = queryPemeriksaan(
        $conn,
        $sql,
        $types,
        $params
    );

    response(
        true,
        $action === "riwayat"
            ? "Riwayat pemeriksaan berhasil diambil."
            : "Daftar pasien pemeriksaan berhasil diambil.",
        $data
    );

} catch (PemeriksaanValidationException $e) {

    response(
        false,
        $e->getMessage(),
        null,
        $e->getCode() ?: 400
    );

} catch (Throwable $e) {

    error_log(
        "API Pemeriksaan: " . $e->getMessage()
    );

    response(
        false,
        "Terjadi kesalahan server. Periksa log PHP.",
        null,
        500
    );
}
