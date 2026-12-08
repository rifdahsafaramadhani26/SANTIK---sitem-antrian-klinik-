<?php
require_once __DIR__ . '/../core/Model.php';
require_once __DIR__ . '/../services/DokterService.php';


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
// VALIDASI DATA DOKTER
// =============================================



// =============================================
// PROSES API
// =============================================

try {

    $conn = Model::connection();

    $conn->set_charset("utf8mb4");

    $method = $_SERVER['REQUEST_METHOD'];

    // =========================================
    // GET: MENGAMBIL DATA DOKTER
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
                        id_dokter,
                        id_pengguna,
                        nama_dokter,
                        no_sip,
                        spesialisasi,
                        aktif
                    FROM dokter
                    WHERE nama_dokter LIKE ?
                       OR no_sip LIKE ?
                       OR spesialisasi LIKE ?
                    ORDER BY id_dokter DESC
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
                        id_dokter,
                        id_pengguna,
                        nama_dokter,
                        no_sip,
                        spesialisasi,
                        aktif
                    FROM dokter
                    ORDER BY id_dokter DESC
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
            "message" => "Data dokter berhasil diambil",
            "page" => $page,
            "limit" => $limit,
            "total_data_ditampilkan" => count($data),
            "data" => $data
        ], JSON_UNESCAPED_UNICODE);

        exit;
    }

    // =========================================
    // POST: TAMBAH DATA DOKTER
    // =========================================

    elseif ($method === 'POST') {

        $input = bacaInputJson();
        $dokter = validasiDokter($input);

        $sql = "INSERT INTO dokter (
                    id_pengguna,
                    nama_dokter,
                    no_sip,
                    spesialisasi,
                    aktif
                ) VALUES (?, ?, ?, ?, ?)";

        $stmt = $conn->prepare($sql);

        $stmt->bind_param(
            "isssi",
            $dokter['id_pengguna'],
            $dokter['nama_dokter'],
            $dokter['no_sip'],
            $dokter['spesialisasi'],
            $dokter['aktif']
        );

        $stmt->execute();

        $idDokter = $conn->insert_id;

        $stmt->close();

        responseJson(
            true,
            "Dokter berhasil ditambahkan",
            [
                "id_dokter" => $idDokter,
                "nama_dokter" => $dokter['nama_dokter']
            ],
            201
        );
    }

    // =========================================
    // PUT: UBAH DATA DOKTER
    // =========================================

    elseif ($method === 'PUT') {

        $input = bacaInputJson();

        $idDokter = isset($input['id_dokter'])
            ? (int)$input['id_dokter']
            : 0;

        if ($idDokter <= 0) {
            throw new InvalidArgumentException("ID dokter tidak valid");
        }

        $dokter = validasiDokter($input);

        $sql = "UPDATE dokter SET
                    id_pengguna = ?,
                    nama_dokter = ?,
                    no_sip = ?,
                    spesialisasi = ?,
                    aktif = ?
                WHERE id_dokter = ?";

        $stmt = $conn->prepare($sql);

        $stmt->bind_param(
            "isssii",
            $dokter['id_pengguna'],
            $dokter['nama_dokter'],
            $dokter['no_sip'],
            $dokter['spesialisasi'],
            $dokter['aktif'],
            $idDokter
        );

        $stmt->execute();

        if ($stmt->affected_rows === 0) {

            $stmt->close();

            $cek = $conn->prepare(
                "SELECT id_dokter FROM dokter WHERE id_dokter = ?"
            );

            $cek->bind_param("i", $idDokter);
            $cek->execute();

            $hasil = $cek->get_result();

            $ada = $hasil->num_rows > 0;

            $cek->close();

            if (!$ada) {
                throw new InvalidArgumentException("Data dokter tidak ditemukan");
            }
        } else {
            $stmt->close();
        }

        responseJson(
            true,
            "Data dokter berhasil diperbarui",
            [
                "id_dokter" => $idDokter,
                "nama_dokter" => $dokter['nama_dokter']
            ]
        );
    }

    // =========================================
    // DELETE: HAPUS DATA DOKTER
    // =========================================

    elseif ($method === 'DELETE') {

        $input = bacaInputJson();

        $idDokter = isset($input['id_dokter'])
            ? (int)$input['id_dokter']
            : 0;

        if ($idDokter <= 0) {
            throw new InvalidArgumentException("ID dokter tidak valid");
        }

        $sql = "DELETE FROM dokter WHERE id_dokter = ?";

        $stmt = $conn->prepare($sql);

        $stmt->bind_param("i", $idDokter);

        $stmt->execute();

        if ($stmt->affected_rows === 0) {
            $stmt->close();
            throw new InvalidArgumentException("Data dokter tidak ditemukan");
        }

        $stmt->close();

        responseJson(
            true,
            "Data dokter berhasil dihapus",
            [
                "id_dokter" => $idDokter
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

    error_log("Dokter API Error: " . $e->getMessage());

    responseJson(
        false,
        "Terjadi kesalahan pada server: " . $e->getMessage(),
        null,
        500
    );
}

?>
