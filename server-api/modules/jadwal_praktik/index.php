<?php

header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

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
// INPUT JSON
// =============================================

function bacaInputJson() {
    $input = json_decode(file_get_contents("php://input"), true);

    if (!is_array($input) || json_last_error() !== JSON_ERROR_NONE) {
        throw new InvalidArgumentException("Format JSON tidak valid");
    }

    return $input;
}

// =============================================
// VALIDASI JADWAL
// =============================================

function validasiJadwal($input) {

    $idDokter = (int)($input['id_dokter'] ?? 0);
    $idPoli = (int)($input['id_poli'] ?? 0);
    $hari = trim($input['hari'] ?? '');
    $mulai = trim($input['jam_mulai'] ?? '');
    $selesai = trim($input['jam_selesai'] ?? '');
    $kuota = isset($input['kuota_antrian'])
        ? (int)$input['kuota_antrian'] : 20;
    $aktif = isset($input['aktif'])
        ? (int)$input['aktif'] : 1;

    $daftarHari = [
        'Senin', 'Selasa', 'Rabu',
        'Kamis', 'Jumat', 'Sabtu', 'Minggu'
    ];

    if ($idDokter <= 0 || $idPoli <= 0) {
        throw new InvalidArgumentException(
            "Dokter dan poli wajib dipilih"
        );
    }

    if (!in_array($hari, $daftarHari, true)) {
        throw new InvalidArgumentException("Hari tidak valid");
    }

    foreach ([$mulai, $selesai] as $jam) {
        if (!preg_match('/^(?:[01]\d|2[0-3]):[0-5]\d(?::[0-5]\d)?$/', $jam)) {
            throw new InvalidArgumentException("Format jam tidak valid");
        }
    }

    if (strlen($mulai) === 5) $mulai .= ':00';
    if (strlen($selesai) === 5) $selesai .= ':00';

    if ($mulai >= $selesai) {
        throw new InvalidArgumentException(
            "Jam selesai harus setelah jam mulai"
        );
    }

    if ($kuota <= 0) {
        throw new InvalidArgumentException(
            "Kuota antrean harus lebih dari 0"
        );
    }

    if (!in_array($aktif, [0, 1], true)) {
        throw new InvalidArgumentException("Status tidak valid");
    }

    return [
        "id_dokter" => $idDokter,
        "id_poli" => $idPoli,
        "hari" => $hari,
        "jam_mulai" => $mulai,
        "jam_selesai" => $selesai,
        "kuota_antrian" => $kuota,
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
    // GET: DAFTAR DAN PENCARIAN JADWAL
    // =========================================

    if ($method === 'GET') {

        $keyword = trim($_GET['search'] ?? '');

        $idDokter = (int)($_GET['id_dokter'] ?? 0);
        $idPoli = (int)($_GET['id_poli'] ?? 0);

        $page = max(1, (int)($_GET['page'] ?? 1));
        $limit = max(1, min(100, (int)($_GET['limit'] ?? 10)));
        $offset = ($page - 1) * $limit;

        
// Pastikan kolom kuota diperiksa pada database yang benar
$cekKuota = $conn->query(
    "SHOW COLUMNS FROM `db_antrian_klinik`.`jadwal_praktik`
     LIKE 'kuota_antrean'"
);

if (!$cekKuota) {
    throw new RuntimeException(
        "Gagal memeriksa kolom kuota: " . $conn->error
    );
}

// Jika kolom tersedia, ambil nilainya.
// Jika tidak tersedia, gunakan nilai default 20.
$kolomKuota = $cekKuota->num_rows > 0
    ? "j.kuota_antrean"
    : "20";
$cekKuota->free();

$sql = "SELECT
            j.id_jadwal,
            j.id_dokter,
            j.id_poli,
            d.nama_dokter,
            p.nama_poli,
            j.hari,
            j.jam_mulai,
            j.jam_selesai,
            $kolomKuota AS kuota_antrian,
            j.aktif
        FROM `db_antrian_klinik`.`jadwal_praktik` j
        INNER JOIN `db_antrian_klinik`.`dokter` d
            ON j.id_dokter = d.id_dokter
        INNER JOIN `db_antrian_klinik`.`poli` p
            ON j.id_poli = p.id_poli
        WHERE 1=1";


        $params = [];
        $types = "";

        if ($keyword !== '') {
            $sql .= " AND (
                d.nama_dokter LIKE ?
                OR p.nama_poli LIKE ?
                OR j.hari LIKE ?
            )";

            $search = "%$keyword%";

            $params[] = $search;
            $params[] = $search;
            $params[] = $search;

            $types .= "sss";
        }

        if ($idDokter > 0) {
            $sql .= " AND j.id_dokter = ?";
            $params[] = $idDokter;
            $types .= "i";
        }

        if ($idPoli > 0) {
            $sql .= " AND j.id_poli = ?";
            $params[] = $idPoli;
            $types .= "i";
        }

        $sql .= " ORDER BY j.id_jadwal DESC LIMIT ? OFFSET ?";

        $params[] = $limit;
        $params[] = $offset;
        $types .= "ii";

        $stmt = $conn->prepare($sql);

if (!$stmt) {
    throw new RuntimeException(
        "Query GET gagal: " . $conn->error
    );
}

$stmt->bind_param($types, ...$params);
        $stmt->execute();

        $result = $stmt->get_result();
        $data = $result->fetch_all(MYSQLI_ASSOC);

        $stmt->close();

        responseJson(true, "Data jadwal berhasil diambil", [
            "page" => $page,
            "limit" => $limit,
            "total_data_ditampilkan" => count($data),
            "data" => $data
        ]);
    }

    // =========================================
    // POST: TAMBAH JADWAL
    // =========================================


    // =========================================
    // POST: TAMBAH JADWAL
    // =========================================

    elseif ($method === 'POST') {

        $input = bacaInputJson();
        $jadwal = validasiJadwal($input);

        $sql = "INSERT INTO `db_antrian_klinik`.`jadwal_praktik` (
    id_dokter,
    id_poli,
    hari,
    jam_mulai,
    jam_selesai,
    kuota_antrean,
    aktif
) VALUES (?, ?, ?, ?, ?, ?, ?)";

        $stmt = $conn->prepare($sql);

        if (!$stmt) {
            throw new RuntimeException(
                "Gagal menyiapkan INSERT: " . $conn->error
            );
        }

        $stmt->bind_param(
            "iisssii",
            $jadwal['id_dokter'],
            $jadwal['id_poli'],
            $jadwal['hari'],
            $jadwal['jam_mulai'],
            $jadwal['jam_selesai'],
            $jadwal['kuota_antrian'],
            $jadwal['aktif']
        );

        if (!$stmt->execute()) {
            $error = $stmt->error;
            $stmt->close();

            throw new RuntimeException(
                "Gagal menyimpan jadwal: " . $error
            );
        }

        $idJadwal = $conn->insert_id;
        $stmt->close();

        responseJson(true, "Jadwal berhasil ditambahkan", [
            "id_jadwal" => $idJadwal
        ], 201);
    }

    // =========================================
    // PUT: UBAH JADWAL
    // =========================================

    
elseif ($method === 'PUT') {

    $input = bacaInputJson();

    $idJadwal = (int)($input['id_jadwal'] ?? 0);

    if ($idJadwal <= 0) {
        throw new InvalidArgumentException(
            "ID jadwal tidak valid"
        );
    }

    $jadwal = validasiJadwal($input);

    $sql = "UPDATE `db_antrian_klinik`.`jadwal_praktik`
    SET
        id_dokter = ?,
        id_poli = ?,
        hari = ?,
        jam_mulai = ?,
        jam_selesai = ?,
        kuota_antrean = ?,
        aktif = ?
    WHERE id_jadwal = ?";

    $stmt = $conn->prepare($sql);

    if (!$stmt) {
        throw new RuntimeException(
            "Gagal menyiapkan UPDATE jadwal: " . $conn->error
        );
    }

    $stmt->bind_param(
        "iisssiii",
        $jadwal['id_dokter'],
        $jadwal['id_poli'],
        $jadwal['hari'],
        $jadwal['jam_mulai'],
        $jadwal['jam_selesai'],
        $jadwal['kuota_antrian'],
        $jadwal['aktif'],
        $idJadwal
    );

    if (!$stmt->execute()) {
        $pesanError = $stmt->error;
        $stmt->close();

        throw new RuntimeException(
            "Gagal memperbarui jadwal: " . $pesanError
        );
    }

    $stmt->close();

    responseJson(
        true,
        "Jadwal praktik berhasil diperbarui",
        [
            "id_jadwal" => $idJadwal
        ]
    );
}


    // =========================================
    // DELETE: HAPUS JADWAL
    // =========================================

    elseif ($method === 'DELETE') {

        $input = bacaInputJson();
        $idJadwal = (int)($input['id_jadwal'] ?? 0);

        if ($idJadwal <= 0) {
            throw new InvalidArgumentException("ID jadwal tidak valid");
        }

        $stmt = $conn->prepare(
            "DELETE FROM jadwal_praktik WHERE id_jadwal = ?"
        );

        $stmt->bind_param("i", $idJadwal);
        $stmt->execute();

        if ($stmt->affected_rows === 0) {
            $stmt->close();

            throw new InvalidArgumentException(
                "Jadwal tidak ditemukan"
            );
        }

        $stmt->close();

        responseJson(true, "Jadwal praktik berhasil dihapus", [
            "id_jadwal" => $idJadwal
        ]);
    }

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

    responseJson(false, $e->getMessage(), null, 400);
}

// =============================================
// ERROR SERVER
// =============================================

catch (Throwable $e) {

    error_log("Jadwal Praktik API Error: " . $e->getMessage());

    responseJson(
        false,
        "Terjadi kesalahan pada server: " . $e->getMessage(),
        null,
        500
    );
}

?>
