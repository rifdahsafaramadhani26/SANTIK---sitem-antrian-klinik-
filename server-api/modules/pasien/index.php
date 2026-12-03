
<?php

header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

// =================================
// MENANGANI PREFLIGHT REQUEST
// =================================

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

require_once __DIR__ . "/../../config/database.php";

try {

    $database = new Database();
    $conn = $database->getConnection();

    $conn->set_charset("utf8mb4");

    $method = $_SERVER['REQUEST_METHOD'];

    // =================================
    // GET: MENGAMBIL DATA PASIEN
    // =================================

    if ($method === 'GET') {

        $keyword = trim($_GET['search'] ?? '');

        $limit = isset($_GET['limit'])
            ? (int) $_GET['limit'] : 50;

        $page = isset($_GET['page'])
            ? (int) $_GET['page'] : 1;

        $limit = max(1, min($limit, 100));
        $page = max(1, $page);

        $offset = ($page - 1) * $limit;

        if ($keyword !== '') {

            $sql = "SELECT
                        id_pasien,
                        no_rekam_medis,
                        nama_pasien,
                        tanggal_lahir,
                        jenis_kelamin,
                        no_telepon,
                        alamat
                    FROM pasien
                    WHERE nama_pasien LIKE ?
                       OR no_rekam_medis LIKE ?
                    ORDER BY id_pasien DESC
                    LIMIT ? OFFSET ?";

            $stmt = $conn->prepare($sql);

            $search = "%" . $keyword . "%";

            $stmt->bind_param(
                "ssii",
                $search,
                $search,
                $limit,
                $offset
            );

        } else {

            $sql = "SELECT
                        id_pasien,
                        no_rekam_medis,
                        nama_pasien,
                        tanggal_lahir,
                        jenis_kelamin,
                        no_telepon,
                        alamat
                    FROM pasien
                    ORDER BY id_pasien DESC
                    LIMIT ? OFFSET ?";

            $stmt = $conn->prepare($sql);

            $stmt->bind_param(
                "ii",
                $limit,
                $offset
            );
        }

        $stmt->execute();

        $result = $stmt->get_result();

        $data = $result->fetch_all(MYSQLI_ASSOC);

        echo json_encode([
            "status" => true,
            "message" => "Data pasien berhasil diambil",
            "page" => $page,
            "limit" => $limit,
            "total_data_ditampilkan" => count($data),
            "data" => $data
        ], JSON_UNESCAPED_UNICODE);

        $stmt->close();
    }

    // =================================
    // POST: TAMBAH DATA PASIEN
    // =================================

    elseif ($method === 'POST') {

        $input = json_decode(
            file_get_contents("php://input"),
            true
        );

        if (!is_array($input)) {
            throw new Exception("Format data tidak valid");
        }

        $nama = trim($input['nama_pasien'] ?? '');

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

        // Validasi nama
        if ($nama === '') {
            throw new Exception("Nama pasien wajib diisi");
        }

        if (mb_strlen($nama) > 100) {
            throw new Exception("Nama maksimal 100 karakter");
        }

        // Validasi tanggal lahir
        if ($tanggalLahir !== '') {

            $tanggal = DateTime::createFromFormat(
                '!Y-m-d',
                $tanggalLahir
            );

            if (
                !$tanggal ||
                $tanggal->format('Y-m-d') !== $tanggalLahir
            ) {
                throw new Exception(
                    "Format tanggal harus YYYY-MM-DD"
                );
            }

        } else {
            $tanggalLahir = null;
        }

        // Validasi jenis kelamin
        if (
            $jenisKelamin !== '' &&
            !in_array($jenisKelamin, ['L', 'P'], true)
        ) {
            throw new Exception(
                "Jenis kelamin harus L atau P"
            );
        }

        if ($jenisKelamin === '') {
            $jenisKelamin = null;
        }

        if ($noTelepon === '') {
            $noTelepon = null;
        }

        if ($alamat === '') {
            $alamat = null;
        }

        if (
            $noTelepon !== null &&
            strlen($noTelepon) > 20
        ) {
            throw new Exception(
                "Nomor telepon maksimal 20 karakter"
            );
        }

        // Mulai transaksi
        $conn->begin_transaction();

        try {

            // Nomor sementara
            $nomorSementara = "TMP-" . bin2hex(
                random_bytes(12)
            );

            $sql = "INSERT INTO pasien (
                        no_rekam_medis,
                        nama_pasien,
                        tanggal_lahir,
                        jenis_kelamin,
                        no_telepon,
                        alamat
                    ) VALUES (?, ?, ?, ?, ?, ?)";

            $stmt = $conn->prepare($sql);

            $stmt->bind_param(
                "ssssss",
                $nomorSementara,
                $nama,
                $tanggalLahir,
                $jenisKelamin,
                $noTelepon,
                $alamat
            );

            $stmt->execute();

            // Ambil ID otomatis
            $idPasien = $conn->insert_id;

            $stmt->close();

            // Buat nomor rekam medis
            $noRekamMedis = "RM-" . $idPasien;

            $sqlUpdate = "UPDATE pasien
                          SET no_rekam_medis = ?
                          WHERE id_pasien = ?";

            $stmtUpdate = $conn->prepare($sqlUpdate);

            $stmtUpdate->bind_param(
                "si",
                $noRekamMedis,
                $idPasien
            );

            $stmtUpdate->execute();
            $stmtUpdate->close();

            // Simpan transaksi
            $conn->commit();

            echo json_encode([
                "status" => true,
                "message" => "Pasien berhasil ditambahkan",
                "data" => [
                    "id_pasien" => $idPasien,
                    "no_rekam_medis" => $noRekamMedis,
                    "nama_pasien" => $nama
                ]
            ], JSON_UNESCAPED_UNICODE);

        } catch (Throwable $e) {

            $conn->rollback();

            throw $e;
        }
    }

    // =================================
    // PUT: UBAH DATA PASIEN
    // =================================

    elseif ($method === 'PUT') {

        $input = json_decode(
            file_get_contents("php://input"),
            true
        );

        if (!is_array($input)) {
            throw new Exception("Format data tidak valid");
        }

        $id = (int) ($input['id_pasien'] ?? 0);

        $nama = trim($input['nama_pasien'] ?? '');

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

        // Validasi ID
        if ($id <= 0) {
            throw new Exception("ID pasien tidak valid");
        }

        // Validasi nama
        if ($nama === '') {
            throw new Exception("Nama pasien wajib diisi");
        }

        if (mb_strlen($nama) > 100) {
            throw new Exception("Nama maksimal 100 karakter");
        }

        // Validasi tanggal
        if ($tanggalLahir !== '') {

            $tanggal = DateTime::createFromFormat(
                '!Y-m-d',
                $tanggalLahir
            );

            if (
                !$tanggal ||
                $tanggal->format('Y-m-d') !== $tanggalLahir
            ) {
                throw new Exception(
                    "Format tanggal harus YYYY-MM-DD"
                );
            }

        } else {
            $tanggalLahir = null;
        }

        // Validasi jenis kelamin
        if (
            $jenisKelamin !== '' &&
            !in_array($jenisKelamin, ['L', 'P'], true)
        ) {
            throw new Exception(
                "Jenis kelamin harus L atau P"
            );
        }

        if ($jenisKelamin === '') {
            $jenisKelamin = null;
        }

        if ($noTelepon === '') {
            $noTelepon = null;
        }

        if ($alamat === '') {
            $alamat = null;
        }

        if (
            $noTelepon !== null &&
            strlen($noTelepon) > 20
        ) {
            throw new Exception(
                "Nomor telepon maksimal 20 karakter"
            );
        }

        // Periksa keberadaan pasien
        $cek = $conn->prepare(
            "SELECT id_pasien
             FROM pasien
             WHERE id_pasien = ?"
        );

        $cek->bind_param("i", $id);

        $cek->execute();

        $hasilCek = $cek->get_result();

        if ($hasilCek->num_rows === 0) {

            $cek->close();

            throw new Exception("Pasien tidak ditemukan");
        }

        $cek->close();

        // Update data pasien
        $sql = "UPDATE pasien SET
                    nama_pasien = ?,
                    tanggal_lahir = ?,
                    jenis_kelamin = ?,
                    no_telepon = ?,
                    alamat = ?
                WHERE id_pasien = ?";

        $stmt = $conn->prepare($sql);

        $stmt->bind_param(
            "sssssi",
            $nama,
            $tanggalLahir,
            $jenisKelamin,
            $noTelepon,
            $alamat,
            $id
        );

        $stmt->execute();

        $stmt->close();

        echo json_encode([
            "status" => true,
            "message" => "Data pasien berhasil diubah",
            "id_pasien" => $id
        ], JSON_UNESCAPED_UNICODE);
    }

    // =================================
    // DELETE: HAPUS DATA PASIEN
    // =================================

    elseif ($method === 'DELETE') {

        $input = json_decode(
            file_get_contents("php://input"),
            true
        );

        if (!is_array($input)) {
            throw new Exception("Format data tidak valid");
        }

        $id = (int) ($input['id_pasien'] ?? 0);

        if ($id <= 0) {
            throw new Exception("ID pasien tidak valid");
        }

        $sql = "DELETE FROM pasien
                WHERE id_pasien = ?";

        $stmt = $conn->prepare($sql);

        $stmt->bind_param("i", $id);

        $stmt->execute();

        if ($stmt->affected_rows === 0) {

            $stmt->close();

            throw new Exception("Pasien tidak ditemukan");
        }

        $stmt->close();

        echo json_encode([
            "status" => true,
            "message" => "Pasien berhasil dihapus",
            "id_pasien" => $id
        ], JSON_UNESCAPED_UNICODE);
    }

    // =================================
    // METHOD TIDAK DIIZINKAN
    // =================================

    else {

        http_response_code(405);

        echo json_encode([
            "status" => false,
            "message" => "Method tidak diizinkan"
        ], JSON_UNESCAPED_UNICODE);
    }

    $conn->close();

} catch (Throwable $e) {

    if (isset($conn)) {
        $conn->close();
    }

    if (http_response_code() < 400) {
        http_response_code(400);
    }

    echo json_encode([
        "status" => false,
        "message" => $e->getMessage()
    ], JSON_UNESCAPED_UNICODE);
}
