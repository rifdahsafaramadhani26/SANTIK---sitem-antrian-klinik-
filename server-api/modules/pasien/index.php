
<?php

// =============================================
// HEADER API
// =============================================

header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");

header(
    "Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS"
);

header(
    "Access-Control-Allow-Headers: Content-Type"
);


// =============================================
// MENANGANI PREFLIGHT REQUEST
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
// FUNGSI RESPONSE JSON
// =============================================

function responseJson(
    $status,
    $message,
    $data = null,
    $httpCode = 200
) {

    http_response_code($httpCode);

    $response = [
        "status" => $status,
        "message" => $message
    ];

    if ($data !== null) {

        $response["data"] = $data;

    }

    echo json_encode(
        $response,
        JSON_UNESCAPED_UNICODE
    );

    exit;

}


// =============================================
// MEMBACA INPUT JSON
// =============================================

function bacaInputJson() {

    $rawInput = file_get_contents("php://input");

    $input = json_decode(
        $rawInput,
        true
    );

    if (
        !is_array($input) ||
        json_last_error() !== JSON_ERROR_NONE
    ) {

        throw new InvalidArgumentException(
            "Format data JSON tidak valid"
        );

    }

    return $input;

}


// =============================================
// VALIDASI DATA PASIEN
// =============================================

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


// =============================================
// PROSES API
// =============================================

try {

    // -----------------------------------------
    // MEMBUAT KONEKSI DATABASE
    // -----------------------------------------

    $database = new Database();

    $conn = $database->getConnection();

    $conn->set_charset("utf8mb4");

    $method = $_SERVER['REQUEST_METHOD'];


    // =========================================
    // GET: MENGAMBIL DATA PASIEN
    // =========================================

    if ($method === 'GET') {

        // -------------------------------------
        // PARAMETER PENCARIAN
        // -------------------------------------

        $keyword = trim(
            $_GET['search'] ?? ''
        );


        // -------------------------------------
        // PARAMETER PAGINATION
        // -------------------------------------

        $limit = isset($_GET['limit'])
            ? (int) $_GET['limit']
            : 50;

        $page = isset($_GET['page'])
            ? (int) $_GET['page']
            : 1;

        $limit = max(
            1,
            min($limit, 10000)
        );

        $page = max(
            1,
            $page
        );

        $offset = ($page - 1) * $limit;


        // -------------------------------------
        // QUERY PENCARIAN PASIEN
        // -------------------------------------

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

            // ---------------------------------
            // QUERY SEMUA DATA PASIEN
            // ---------------------------------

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


        // -------------------------------------
        // MENJALANKAN QUERY
        // -------------------------------------

        $stmt->execute();

        $result = $stmt->get_result();

        $data = $result->fetch_all(
            MYSQLI_ASSOC
        );

        $stmt->close();


        // -------------------------------------
        // RESPONSE GET
        //
        // PENTING:
        // data HARUS LANGSUNG BERUPA ARRAY.
        // Jangan membungkus data di dalam objek
        // yang memiliki data lagi.
        // -------------------------------------

        http_response_code(200);

        echo json_encode([

            "status" => true,

            "message" => "Data pasien berhasil diambil",

            "page" => $page,

            "limit" => $limit,

            "total_data_ditampilkan" => count($data),

            "data" => $data

        ], JSON_UNESCAPED_UNICODE);

        exit;

    }


    // =========================================
    // POST: TAMBAH DATA PASIEN
    // =========================================

    elseif ($method === 'POST') {

        // -------------------------------------
        // MEMBACA INPUT
        // -------------------------------------

        $input = bacaInputJson();

        $pasien = validasiPasien($input);


        // -------------------------------------
        // MEMULAI TRANSAKSI
        // -------------------------------------

        $conn->begin_transaction();

        try {

            // ---------------------------------
            // NOMOR REKAM MEDIS SEMENTARA
            // ---------------------------------

            $nomorSementara = "TMP-" . bin2hex(
                random_bytes(12)
            );


            // ---------------------------------
            // INSERT DATA PASIEN
            // ---------------------------------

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

                $pasien['nama_pasien'],

                $pasien['tanggal_lahir'],

                $pasien['jenis_kelamin'],

                $pasien['no_telepon'],

                $pasien['alamat']
            );

            $stmt->execute();

            // Mengambil ID otomatis dari database

            $idPasien = $conn->insert_id;

            $stmt->close();


            // ---------------------------------
            // MEMBUAT NOMOR REKAM MEDIS
            // ---------------------------------

            $noRekamMedis = "RM-" . $idPasien;

            $sqlUpdate = "UPDATE pasien

                          SET no_rekam_medis = ?

                          WHERE id_pasien = ?";

            $stmtUpdate = $conn->prepare(
                $sqlUpdate
            );

            $stmtUpdate->bind_param(
                "si",
                $noRekamMedis,
                $idPasien
            );

            $stmtUpdate->execute();

            $stmtUpdate->close();


            // ---------------------------------
            // SIMPAN TRANSAKSI
            // ---------------------------------

            $conn->commit();


            // ---------------------------------
            // RESPONSE POST
            // ---------------------------------

            responseJson(

                true,

                "Pasien berhasil ditambahkan",

                [

                    "id_pasien" => $idPasien,

                    "no_rekam_medis" => $noRekamMedis,

                    "nama_pasien" => $pasien['nama_pasien']

                ],

                201

            );

        } catch (Throwable $e) {

            $conn->rollback();

            throw $e;

        }

    }


    // =========================================
    // PUT: UBAH / UPDATE DATA PASIEN
    // =========================================

    elseif ($method === 'PUT') {

        // -------------------------------------
        // MEMBACA INPUT JSON
        // -------------------------------------

        $input = bacaInputJson();


        // -------------------------------------
        // MENGAMBIL ID PASIEN
        // -------------------------------------

        $idPasien = isset($input['id_pasien'])
            ? (int) $input['id_pasien']
            : 0;

        if ($idPasien <= 0) {

            throw new InvalidArgumentException(
                "ID pasien tidak valid"
            );

        }


        // -------------------------------------
        // VALIDASI DATA PASIEN
        // -------------------------------------

        $pasien = validasiPasien($input);


        // -------------------------------------
        // MEMULAI TRANSAKSI
        // -------------------------------------

        $conn->begin_transaction();

        try {

            // ---------------------------------
            // CEK DATA PASIEN BERDASARKAN ID
            // ---------------------------------

            $sqlCek = "SELECT id_pasien

                       FROM pasien

                       WHERE id_pasien = ?";

            $stmtCek = $conn->prepare(
                $sqlCek
            );

            $stmtCek->bind_param(
                "i",
                $idPasien
            );

            $stmtCek->execute();

            $hasilCek = $stmtCek->get_result();

            if ($hasilCek->num_rows === 0) {

                $stmtCek->close();

                throw new InvalidArgumentException(
                    "Data pasien tidak ditemukan"
                );

            }

            $stmtCek->close();


            // ---------------------------------
            // QUERY UPDATE DATA PASIEN
            // ---------------------------------

            $sqlUpdate = "UPDATE pasien SET

                            nama_pasien = ?,

                            tanggal_lahir = ?,

                            jenis_kelamin = ?,

                            no_telepon = ?,

                            alamat = ?

                          WHERE id_pasien = ?";

            $stmtUpdate = $conn->prepare(
                $sqlUpdate
            );

            $stmtUpdate->bind_param(
                "sssssi",

                $pasien['nama_pasien'],

                $pasien['tanggal_lahir'],

                $pasien['jenis_kelamin'],

                $pasien['no_telepon'],

                $pasien['alamat'],

                $idPasien
            );

            $stmtUpdate->execute();

            $stmtUpdate->close();


            // ---------------------------------
            // SIMPAN PERUBAHAN
            // ---------------------------------

            $conn->commit();


            // ---------------------------------
            // RESPONSE PUT
            // ---------------------------------

            responseJson(

                true,

                "Data pasien berhasil diperbarui",

                [

                    "id_pasien" => $idPasien,

                    "nama_pasien" => $pasien['nama_pasien'],

                    "tanggal_lahir" => $pasien['tanggal_lahir'],

                    "jenis_kelamin" => $pasien['jenis_kelamin'],

                    "no_telepon" => $pasien['no_telepon'],

                    "alamat" => $pasien['alamat']

                ]

            );

        } catch (Throwable $e) {

            $conn->rollback();

            throw $e;

        }

    }


    // =========================================
    // DELETE: HAPUS DATA PASIEN
    // =========================================

    elseif ($method === 'DELETE') {

        // -------------------------------------
        // MEMBACA INPUT JSON
        // -------------------------------------

        $input = bacaInputJson();


        // -------------------------------------
        // MENGAMBIL ID PASIEN
        // -------------------------------------

        $idPasien = isset($input['id_pasien'])
            ? (int) $input['id_pasien']
            : 0;

        if ($idPasien <= 0) {

            throw new InvalidArgumentException(
                "ID pasien tidak valid"
            );

        }


        // -------------------------------------
        // MEMULAI TRANSAKSI
        // -------------------------------------

        $conn->begin_transaction();

        try {

            // ---------------------------------
            // CEK DATA PASIEN
            // ---------------------------------

            $sqlCek = "SELECT id_pasien

                       FROM pasien

                       WHERE id_pasien = ?";

            $stmtCek = $conn->prepare(
                $sqlCek
            );

            $stmtCek->bind_param(
                "i",
                $idPasien
            );

            $stmtCek->execute();

            $hasilCek = $stmtCek->get_result();

            if ($hasilCek->num_rows === 0) {

                $stmtCek->close();

                throw new InvalidArgumentException(
                    "Data pasien tidak ditemukan"
                );

            }

            $stmtCek->close();


            // ---------------------------------
            // DELETE DATA PASIEN
            // ---------------------------------

            $sqlDelete = "DELETE FROM pasien

                          WHERE id_pasien = ?";

            $stmtDelete = $conn->prepare(
                $sqlDelete
            );

            $stmtDelete->bind_param(
                "i",
                $idPasien
            );

            $stmtDelete->execute();

            $stmtDelete->close();


            // ---------------------------------
            // SIMPAN TRANSAKSI
            // ---------------------------------

            $conn->commit();


            // ---------------------------------
            // RESPONSE DELETE
            // ---------------------------------

            responseJson(

                true,

                "Data pasien berhasil dihapus",

                [

                    "id_pasien" => $idPasien

                ]

            );

        } catch (Throwable $e) {

            $conn->rollback();

            throw $e;

        }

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
// PENANGANAN ERROR VALIDASI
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
// PENANGANAN ERROR SERVER
// =============================================

catch (Throwable $e) {

    error_log(
        "Pasien API Error: " . $e->getMessage()
    );

    responseJson(

        false,

        "Terjadi kesalahan pada server: " . $e->getMessage(),

        null,

        500

    );

}

?>
