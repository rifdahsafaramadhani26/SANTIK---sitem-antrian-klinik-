<?php

// =============================================
// HEADER API
// =============================================

header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

// =============================================
// PREFLIGHT REQUEST
// =============================================

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

// =============================================
// KONEKSI DATABASE
// =============================================

require_once __DIR__ . "/../../config/database.php";

// =============================================
// RESPONSE JSON
// =============================================

function responseJson($status, $message, $data = null, $httpCode = 200) {

    http_response_code($httpCode);

    $response = [
        "status" => $status,
        "message" => $message
    ];

    if ($data !== null) {
        $response["data"] = $data;
    }

    echo json_encode($response, JSON_UNESCAPED_UNICODE);
    exit;
}

// =============================================
// MEMBACA INPUT JSON
// =============================================

function bacaInputJson() {

    $input = json_decode(file_get_contents("php://input"), true);

    if (!is_array($input) || json_last_error() !== JSON_ERROR_NONE) {
        throw new InvalidArgumentException("Format JSON tidak valid");
    }

    return $input;
}

// =============================================
// VALIDASI DATA POLI
// =============================================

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

// =============================================
// PROSES API
// =============================================

try {

    $database = new Database();
    $conn = $database->getConnection();

    $conn->set_charset("utf8mb4");

    $method = $_SERVER['REQUEST_METHOD'];

    // =========================================
    // GET: MENGAMBIL DATA POLI
    // =========================================

    if ($method === 'GET') {

        $keyword = trim($_GET['search'] ?? '');

        $limit = isset($_GET['limit']) ? (int)$_GET['limit'] : 50;
        $page = isset($_GET['page']) ? (int)$_GET['page'] : 1;

        $limit = max(1, min($limit, 10000));
        $page = max(1, $page);

        $offset = ($page - 1) * $limit;

        if ($keyword !== '') {

            $sql = "SELECT
                        id_poli,
                        kode_poli,
                        nama_poli,
                        keterangan,
                        aktif
                    FROM poli
                    WHERE kode_poli LIKE ?
                       OR nama_poli LIKE ?
                       OR keterangan LIKE ?
                    ORDER BY id_poli DESC
                    LIMIT ? OFFSET ?";

            $stmt = $conn->prepare($sql);

            $search = "%" . $keyword . "%";

            $stmt->bind_param(
                "sssii",
                $search,
                $search,
                $search,
                $limit,
                $offset
            );

        } else {

            $sql = "SELECT
                        id_poli,
                        kode_poli,
                        nama_poli,
                        keterangan,
                        aktif
                    FROM poli
                    ORDER BY id_poli DESC
                    LIMIT ? OFFSET ?";

            $stmt = $conn->prepare($sql);

            $stmt->bind_param("ii", $limit, $offset);
        }

        $stmt->execute();

        $result = $stmt->get_result();

        $data = $result->fetch_all(MYSQLI_ASSOC);

        $stmt->close();

        echo json_encode([
            "status" => true,
            "message" => "Data poli berhasil diambil",
            "page" => $page,
            "limit" => $limit,
            "total_data_ditampilkan" => count($data),
            "data" => $data
        ], JSON_UNESCAPED_UNICODE);

        exit;
    }

    // =========================================
    // POST: TAMBAH DATA POLI
    // =========================================

    elseif ($method === 'POST') {

        $input = bacaInputJson();
        $poli = validasiPoli($input);

        $sql = "INSERT INTO poli (
                    kode_poli,
                    nama_poli,
                    keterangan,
                    aktif
                ) VALUES (?, ?, ?, ?)";

        $stmt = $conn->prepare($sql);

        $stmt->bind_param(
            "sssi",
            $poli['kode_poli'],
            $poli['nama_poli'],
            $poli['keterangan'],
            $poli['aktif']
        );

        $stmt->execute();

        $idPoli = $conn->insert_id;

        $stmt->close();

        responseJson(
            true,
            "Poli berhasil ditambahkan",
            [
                "id_poli" => $idPoli,
                "nama_poli" => $poli['nama_poli']
            ],
            201
        );
    }

    // =========================================
    // PUT: UBAH DATA POLI
    // =========================================

    elseif ($method === 'PUT') {

        $input = bacaInputJson();

        $idPoli = isset($input['id_poli'])
            ? (int)$input['id_poli']
            : 0;

        if ($idPoli <= 0) {
            throw new InvalidArgumentException("ID poli tidak valid");
        }

        $poli = validasiPoli($input);

        $sql = "UPDATE poli SET
                    kode_poli = ?,
                    nama_poli = ?,
                    keterangan = ?,
                    aktif = ?
                WHERE id_poli = ?";

        $stmt = $conn->prepare($sql);

        $stmt->bind_param(
            "sssii",
            $poli['kode_poli'],
            $poli['nama_poli'],
            $poli['keterangan'],
            $poli['aktif'],
            $idPoli
        );

        $stmt->execute();

        if ($stmt->affected_rows === 0) {

            $stmt->close();

            $cek = $conn->prepare(
                "SELECT id_poli FROM poli WHERE id_poli = ?"
            );

            $cek->bind_param("i", $idPoli);
            $cek->execute();

            $hasil = $cek->get_result();

            $ada = $hasil->num_rows > 0;

            $cek->close();

            if (!$ada) {
                throw new InvalidArgumentException("Data poli tidak ditemukan");
            }

        } else {
            $stmt->close();
        }

        responseJson(
            true,
            "Data poli berhasil diperbarui",
            [
                "id_poli" => $idPoli,
                "nama_poli" => $poli['nama_poli']
            ]
        );
    }

    // =========================================
    // DELETE: HAPUS DATA POLI
    // =========================================

    elseif ($method === 'DELETE') {

        $input = bacaInputJson();

        $idPoli = isset($input['id_poli'])
            ? (int)$input['id_poli']
            : 0;

        if ($idPoli <= 0) {
            throw new InvalidArgumentException("ID poli tidak valid");
        }

        $sql = "DELETE FROM poli WHERE id_poli = ?";

        $stmt = $conn->prepare($sql);

        $stmt->bind_param("i", $idPoli);

        $stmt->execute();

        if ($stmt->affected_rows === 0) {
            $stmt->close();

            throw new InvalidArgumentException("Data poli tidak ditemukan");
        }

        $stmt->close();

        responseJson(
            true,
            "Data poli berhasil dihapus",
            [
                "id_poli" => $idPoli
            ]
        );
    }

    // =========================================
    // METHOD TIDAK DIIZINKAN
    // =========================================

    else {

        responseJson(
            false,
            "Method tidak diizinkan",
            null,
            405
        );
    }

}

// =============================================
// ERROR VALIDASI
// =============================================

catch (InvalidArgumentException $e) {

    responseJson(
        false,
        $e->getMessage(),
        null,
        400
    );
}

// =============================================
// ERROR SERVER
// =============================================

catch (Throwable $e) {

    error_log("Poli API Error: " . $e->getMessage());

    responseJson(
        false,
        "Terjadi kesalahan pada server: " . $e->getMessage(),
        null,
        500
    );
}

?>
