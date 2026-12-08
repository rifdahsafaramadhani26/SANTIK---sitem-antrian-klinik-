
<?php

header("Content-Type: application/json; charset=UTF-8");
header("Cache-Control: no-store");

if (session_status() !== PHP_SESSION_ACTIVE) {
    session_start();
}

require_once __DIR__ . "/../../config/database.php";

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

function queryPemeriksaan(
    mysqli $conn,
    string $sql,
    string $types = "",
    array $params = []
): array {

    $stmt = $conn->prepare($sql);

    if ($types !== "") {
        $stmt->bind_param($types, ...$params);
    }

    $stmt->execute();

    $data = $stmt->get_result()
        ->fetch_all(MYSQLI_ASSOC);

    $stmt->close();

    return $data;
}

function eksekusiPemeriksaan(
    mysqli $conn,
    string $sql,
    string $types,
    array $params
): void {

    $stmt = $conn->prepare($sql);

    $stmt->bind_param($types, ...$params);

    $stmt->execute();

    $stmt->close();
}

// ==========================================
// VALIDASI ID
// ==========================================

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

// ==========================================
// VALIDASI TANGGAL
// ==========================================

function validasiTanggal(string $tanggal): bool {

    $date = DateTime::createFromFormat(
        "!Y-m-d",
        $tanggal
    );

    return $date &&
        $date->format("Y-m-d") === $tanggal;
}

// ==========================================
// VALIDASI CATATAN
// ==========================================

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

// ==========================================
// IDENTITAS DOKTER LOGIN
// ==========================================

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

// ==========================================
// ID STATUS ANTREAN
// ==========================================

function cariIdStatusAntrean(
    mysqli $conn,
    string $kode
): int {

    $data = queryPemeriksaan(
        $conn,
        "
        SELECT id_status
        FROM status_antrean
        WHERE kode_status = ?
        LIMIT 1
        ",
        "s",
        [$kode]
    );

    if (!$data) {

        throw new RuntimeException(
            "Status antrean tidak ditemukan."
        );
    }

    return (int)$data[0]["id_status"];
}

// ==========================================
// QUERY DASAR PEMERIKSAAN
// ==========================================

function queryDasarPemeriksaan(): string {

    return "
        SELECT

            a.id_antrean,
            a.nomor_antrean,
            a.urutan_antrean,
            a.waktu_dipanggil,
            a.jumlah_panggilan,

            sa.kode_status AS kode_status_antrean,
            sa.nama_status AS nama_status_antrean,

            k.id_kunjungan,
            k.id_pasien AS id_pasien_kunjungan,
            k.tanggal_kunjungan,
            k.waktu_daftar,
            k.status_kunjungan,
            k.keluhan_singkat,

            p.id_pasien,
            p.nama_pasien,

            j.id_jadwal,
            j.id_dokter,
            j.id_poli,

            d.nama_dokter,
            po.nama_poli,

            pm.id_pemeriksaan,
            pm.id_dokter AS id_dokter_pemeriksaan,
            pm.waktu_mulai,
            pm.waktu_selesai,
            pm.status_pemeriksaan,
            pm.catatan_layanan

        FROM antrean a

        INNER JOIN status_antrean sa
            ON a.id_status = sa.id_status

        INNER JOIN kunjungan k
            ON a.id_kunjungan = k.id_kunjungan

        INNER JOIN pasien p
            ON k.id_pasien = p.id_pasien

        INNER JOIN jadwal_praktik j
            ON k.id_jadwal = j.id_jadwal

        INNER JOIN dokter d
            ON j.id_dokter = d.id_dokter

        INNER JOIN poli po
            ON j.id_poli = po.id_poli

        LEFT JOIN pemeriksaan pm
            ON a.id_antrean = pm.id_antrean
    ";
}

// ==========================================
// AKSES KHUSUS PENGUJIAN
// ==========================================

// Akses khusus demo: hanya akun Dokter_coba yang diizinkan secara lokal.
// File konfigurasi di luar web root dan repository; default: nonaktif.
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

// Untuk mode uji, identitas dokter tujuan diambil dari database, bukan request.
function dokterTujuanUji(mysqli $conn, int $idAntrean,
    int $idDokterLogin, bool $aksesUji): int {
    if (!$aksesUji) {
        return $idDokterLogin;
    }
    $data = queryPemeriksaan($conn,
        "SELECT j.id_dokter FROM antrean a
         INNER JOIN kunjungan k ON a.id_kunjungan = k.id_kunjungan
         INNER JOIN jadwal_praktik j ON k.id_jadwal = j.id_jadwal
         WHERE a.id_antrean = ? LIMIT 1", "i", [$idAntrean]);
    if (!$data) {
        throw new PemeriksaanValidationException("Antrean tidak ditemukan.", 404);
    }
    return (int)$data[0]["id_dokter"];
}

function dokterPemeriksaanUji(mysqli $conn, int $idPemeriksaan,
    int $idDokterLogin, bool $aksesUji): int {
    if (!$aksesUji) {
        return $idDokterLogin;
    }
    $data = queryPemeriksaan($conn,
        "SELECT id_dokter FROM pemeriksaan WHERE id_pemeriksaan = ? LIMIT 1",
        "i", [$idPemeriksaan]);
    if (!$data) {
        throw new PemeriksaanValidationException("Pemeriksaan tidak ditemukan.", 404);
    }
    return (int)$data[0]["id_dokter"];
}

function logAksiDokterUji(bool $aksesUji, array $user, string $action,
    int $idDokterTujuan, int $idAntrean): void {
    if ($aksesUji) {
        error_log(sprintf("SANTIK TEST: actor_id=%d action=%s dokter_tujuan=%d antrean=%d",
            (int)$user["id_pengguna"], $action, $idDokterTujuan, $idAntrean));
    }
}

// ==========================================
// DETAIL PELAYANAN PASIEN
// ==========================================

function ambilDetailAntrean(
    mysqli $conn,
    int $idAntrean,
    int $idDokter,
    bool $kunci = false
): array {

    $sql = queryDasarPemeriksaan() . "
        WHERE a.id_antrean = ?
          AND j.id_dokter = ?
          AND (
              pm.id_dokter IS NULL
              OR pm.id_dokter = ?
          )
        LIMIT 1
    ";

    if ($kunci) {
        $sql .= " FOR UPDATE";
    }

    $data = queryPemeriksaan(
        $conn,
        $sql,
        "iii",
        [
            $idAntrean,
            $idDokter,
            $idDokter
        ]
    );

    if (!$data) {

        throw new PemeriksaanValidationException(
            "Data pasien tidak ditemukan atau bukan pasien Anda.",
            404
        );
    }

    return $data[0];
}

// ==========================================
// MULAI PEMERIKSAAN
// ==========================================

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

// ==========================================
// UBAH STATUS DAN SELESAIKAN PEMERIKSAAN
// ==========================================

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

    $db = new Database();

    $conn = $db->getConnection();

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
