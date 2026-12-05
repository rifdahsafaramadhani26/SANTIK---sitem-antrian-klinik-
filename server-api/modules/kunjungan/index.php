<?php
header("Content-Type: application/json; charset=UTF-8");

// Menggunakan session PHP yang sama dengan endpoint auth.
if (session_status() !== PHP_SESSION_ACTIVE) {
    session_start();
}

require_once __DIR__ . "/../../config/database.php";

function response($status, $message, $data = null, $httpCode = 200) {
    http_response_code($httpCode);

    echo json_encode([
        "status" => $status,
        "message" => $message,
        "data" => $data
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

function inputJson() {
    $raw = file_get_contents("php://input");
    $data = json_decode($raw, true);

    if (!is_array($data)) {
        response(false, "Format JSON tidak valid.", null, 400);
    }

    return $data;
}

function hariIndonesia($tanggal) {
    $hari = [
        1 => "Senin",
        2 => "Selasa",
        3 => "Rabu",
        4 => "Kamis",
        5 => "Jumat",
        6 => "Sabtu",
        7 => "Minggu"
    ];
    return $hari[(int)date("N", strtotime($tanggal))];
}

function penggunaLogin() {
    if (!isset($_SESSION["user"]) || !is_array($_SESSION["user"])) {
        response(false, "Sesi login tidak ditemukan. Silakan login kembali.", null, 401);
    }
    return $_SESSION["user"];
}

function roleDiizinkan($user) {
    $role = strtoupper(trim($user["nama_role"] ?? ""));
    if (!in_array($role, ["ADMIN", "PETUGAS", "PETUGAS KLINIK", "PASIEN"], true)) {
        response(false, "Role tidak memiliki akses ke Modul Kunjungan.", null, 403);
    }
    return $role;
}

try {
    $user = penggunaLogin();
    $role = roleDiizinkan($user);
    $db = new Database();
    $conn = $db->getConnection();

    $method = $_SERVER["REQUEST_METHOD"];
    $action = $_GET["action"] ?? "";

    // =====================================
    // GET DATA POLI
    // =====================================
    if ($method === "GET" && $action === "poli") {

        $sql = "SELECT id_poli, nama_poli
                FROM poli
                ORDER BY nama_poli";

        $result = $conn->query($sql);

        if (!$result) {
            throw new Exception($conn->error);
        }

        response(true, "Data poli berhasil diambil.",
            $result->fetch_all(MYSQLI_ASSOC));
    }

    // =====================================
    // GET DATA DOKTER BERDASARKAN POLI
    // =====================================
    if ($method === "GET" && $action === "dokter") {

        $idPoli = (int)($_GET["id_poli"] ?? 0);

        if ($idPoli <= 0) {
            response(false, "ID poli tidak valid.", null, 400);
        }

        $sql = "SELECT DISTINCT d.id_dokter, d.nama_dokter
                FROM dokter d
                INNER JOIN jadwal_praktik j
                    ON d.id_dokter = j.id_dokter
                WHERE j.id_poli = ?
                  AND j.aktif = 1
                ORDER BY d.nama_dokter";

        $stmt = $conn->prepare($sql);

        if (!$stmt) {
            throw new Exception($conn->error);
        }

        $stmt->bind_param("i", $idPoli);
        $stmt->execute();

        $result = $stmt->get_result()->fetch_all(MYSQLI_ASSOC);

        $stmt->close();

        response(true, "Data dokter berhasil diambil.", $result);
    }

    // =====================================
    // GET JADWAL PRAKTIK
    // =====================================
    if ($method === "GET" && $action === "jadwal") {

        $idPoli = (int)($_GET["id_poli"] ?? 0);
        $idDokter = (int)($_GET["id_dokter"] ?? 0);

        $sql = "SELECT
                    j.id_jadwal,
                    j.id_dokter,
                    j.id_poli,
                    d.nama_dokter,
                    p.nama_poli,
                    j.hari,
                    j.jam_mulai,
                    j.jam_selesai,
                    j.kuota_antrean,
                    j.aktif
                FROM jadwal_praktik j
                INNER JOIN dokter d
                    ON j.id_dokter = d.id_dokter
                INNER JOIN poli p
                    ON j.id_poli = p.id_poli
                WHERE j.aktif = 1";

        $params = [];
        $types = "";

        if ($idPoli > 0) {
            $sql .= " AND j.id_poli = ?";
            $params[] = $idPoli;
            $types .= "i";
        }

        if ($idDokter > 0) {
            $sql .= " AND j.id_dokter = ?";
            $params[] = $idDokter;
            $types .= "i";
        }

        $sql .= " ORDER BY
                    FIELD(j.hari,
                    'Senin','Selasa','Rabu','Kamis',
                    'Jumat','Sabtu','Minggu'),
                    j.jam_mulai";

        $stmt = $conn->prepare($sql);

        if (!$stmt) {
            throw new Exception($conn->error);
        }

        if (!empty($params)) {
            $stmt->bind_param($types, ...$params);
        }

        $stmt->execute();

        $result = $stmt->get_result()->fetch_all(MYSQLI_ASSOC);

        $stmt->close();

        response(true, "Jadwal praktik berhasil diambil.", $result);
    }

    // =====================================
    // POST PENDAFTARAN KUNJUNGAN
    // =====================================
    if ($method === "POST" && $action === "daftar") {

        $input = inputJson();

        // Pasien tidak boleh mengirim/mengganti ID pasien milik orang lain.
        if ($role === "PASIEN") {
            $idPasien = (int)($user["id_pasien"] ?? 0);
            if ($idPasien <= 0) {
                response(false, "Akun login belum terhubung dengan data pasien.", null, 403);
            }
        } else {
            $idPasien = (int)($input["id_pasien"] ?? 0);
        }
        $idJadwal = (int)($input["id_jadwal"] ?? 0);
        $tanggal = trim($input["tanggal_kunjungan"] ?? "");
        $keluhan = trim($input["keluhan_singkat"] ?? "");

        if ($idPasien <= 0 || $idJadwal <= 0 || $tanggal === "") {
            response(false, "Pasien, jadwal, dan tanggal wajib diisi.", null, 400);
        }

        $date = DateTime::createFromFormat("!Y-m-d", $tanggal);

        if (!$date || $date->format("Y-m-d") !== $tanggal) {
            response(false, "Format tanggal harus YYYY-MM-DD.", null, 400);
        }

        if ($tanggal < date("Y-m-d")) {
            response(false, "Tanggal kunjungan tidak boleh sudah lewat.", null, 400);
        }

        // Pastikan pasien tersedia
        $stmt = $conn->prepare(
            "SELECT id_pasien FROM pasien WHERE id_pasien = ?"
        );

        $stmt->bind_param("i", $idPasien);
        $stmt->execute();

        if (!$stmt->get_result()->fetch_assoc()) {
            $stmt->close();
            response(false, "Data pasien tidak ditemukan.", null, 404);
        }

        $stmt->close();

        // Periksa jadwal dan kuota
        $sql = "SELECT id_jadwal, hari, kuota_antrean
                FROM jadwal_praktik
                WHERE id_jadwal = ? AND aktif = 1";

        $stmt = $conn->prepare($sql);
        $stmt->bind_param("i", $idJadwal);
        $stmt->execute();

        $jadwal = $stmt->get_result()->fetch_assoc();
        $stmt->close();

        if (!$jadwal) {
            response(false, "Jadwal tidak ditemukan atau tidak aktif.", null, 404);
        }

        if ($jadwal["hari"] !== hariIndonesia($tanggal)) {
            response(false, "Tanggal tidak sesuai hari praktik dokter.", null, 400);
        }

        // Cegah pendaftaran ganda
        $sql = "SELECT id_kunjungan
                FROM kunjungan
                WHERE id_pasien = ?
                  AND id_jadwal = ?
                  AND tanggal_kunjungan = ?
                  AND status_kunjungan = 'Terdaftar'";

        $stmt = $conn->prepare($sql);
        $stmt->bind_param("iis", $idPasien, $idJadwal, $tanggal);
        $stmt->execute();

        if ($stmt->get_result()->fetch_assoc()) {
            $stmt->close();
            response(false, "Pasien sudah terdaftar pada jadwal tersebut.", null, 409);
        }

        $stmt->close();

        // Hitung jumlah pendaftar aktif
        $sql = "SELECT COUNT(*) AS total
                FROM kunjungan
                WHERE id_jadwal = ?
                  AND tanggal_kunjungan = ?
                  AND status_kunjungan = 'Terdaftar'";

        $stmt = $conn->prepare($sql);
        $stmt->bind_param("is", $idJadwal, $tanggal);
        $stmt->execute();

        $total = (int)$stmt->get_result()->fetch_assoc()["total"];
        $stmt->close();

        if ($total >= (int)$jadwal["kuota_antrean"]) {
            response(false, "Kuota antrean pada jadwal ini sudah penuh.", null, 409);
        }

        // Simpan kunjungan
        $sql = "INSERT INTO kunjungan
                (id_pasien, id_jadwal, tanggal_kunjungan,
                 keluhan_singkat, status_kunjungan)
                VALUES (?, ?, ?, ?, 'Terdaftar')";

        $stmt = $conn->prepare($sql);

        if (!$stmt) {
            throw new Exception($conn->error);
        }

        $stmt->bind_param(
            "iiss",
            $idPasien,
            $idJadwal,
            $tanggal,
            $keluhan
        );

        if (!$stmt->execute()) {
            throw new Exception($stmt->error);
        }

        $idKunjungan = $conn->insert_id;
        $stmt->close();

        response(true, "Pendaftaran kunjungan berhasil.", [
            "id_kunjungan" => $idKunjungan,
            "id_pasien" => $idPasien,
            "id_jadwal" => $idJadwal,
            "tanggal_kunjungan" => $tanggal,
            "status_kunjungan" => "Terdaftar"
        ], 201);
    }

    
// =====================================
// GET RIWAYAT KUNJUNGAN
// =====================================
if ($method === "GET" && $action === "riwayat") {

    if ($role === "PASIEN") {

        // Pasien hanya boleh melihat riwayat miliknya sendiri.
        $idPasien = (int)($user["id_pasien"] ?? 0);

        if ($idPasien <= 0) {
            response(
                false,
                "Akun login belum terhubung dengan data pasien.",
                null,
                403
            );
        }

    } else {

        // Petugas dapat melihat semua riwayat
        // atau riwayat pasien tertentu.
        $idPasien = (int)($_GET["id_pasien"] ?? 0);
    }

    $sql = "SELECT
                k.id_kunjungan,
                k.id_pasien,
                k.id_jadwal,
                k.tanggal_kunjungan,
                k.waktu_daftar,
                k.keluhan_singkat,
                k.status_kunjungan,
                d.nama_dokter,
                p.nama_poli,
                j.hari,
                j.jam_mulai,
                j.jam_selesai
            FROM kunjungan k
            INNER JOIN jadwal_praktik j
                ON k.id_jadwal = j.id_jadwal
            INNER JOIN dokter d
                ON j.id_dokter = d.id_dokter
            INNER JOIN poli p
                ON j.id_poli = p.id_poli";

    // Tambahkan filter jika pasien tertentu dipilih.
    if ($idPasien > 0) {
        $sql .= " WHERE k.id_pasien = ?";
    }

    $sql .= " ORDER BY
                k.tanggal_kunjungan DESC,
                k.waktu_daftar DESC";

    $stmt = $conn->prepare($sql);

    if (!$stmt) {
        throw new Exception($conn->error);
    }

    if ($idPasien > 0) {
        $stmt->bind_param("i", $idPasien);
    }

    $stmt->execute();

    $result = $stmt->get_result()->fetch_all(MYSQLI_ASSOC);

    $stmt->close();

    response(
        true,
        "Riwayat kunjungan berhasil diambil.",
        $result
    );
}

    // =====================================
    // PUT PEMBATALAN KUNJUNGAN
    // =====================================
    if ($method === "PUT" && $action === "batalkan") {

        $input = inputJson();

        $idKunjungan = (int)($input["id_kunjungan"] ?? 0);

        if ($idKunjungan <= 0) {
            response(false, "ID kunjungan tidak valid.", null, 400);
        }

        if ($role === "PASIEN") {
            $idPasienLogin = (int)($user["id_pasien"] ?? 0);
            if ($idPasienLogin <= 0) {
                response(false, "Akun login belum terhubung dengan data pasien.", null, 403);
            }
            $sql = "UPDATE kunjungan
                    SET status_kunjungan = 'Dibatalkan'
                    WHERE id_kunjungan = ?
                      AND id_pasien = ?
                      AND status_kunjungan = 'Terdaftar'";
            $stmt = $conn->prepare($sql);
            $stmt->bind_param("ii", $idKunjungan, $idPasienLogin);
        } else {
            $sql = "UPDATE kunjungan
                    SET status_kunjungan = 'Dibatalkan'
                    WHERE id_kunjungan = ?
                      AND status_kunjungan = 'Terdaftar'";
            $stmt = $conn->prepare($sql);
            $stmt->bind_param("i", $idKunjungan);
        }
        $stmt->execute();

        $affected = $stmt->affected_rows;
        $stmt->close();

        if ($affected === 0) {
            response(false, "Kunjungan tidak ditemukan atau sudah tidak aktif.", null, 404);
        }

        response(true, "Kunjungan berhasil dibatalkan.");
    }

    response(false, "Endpoint atau metode tidak ditemukan.", null, 404);

} catch (Throwable $e) {
    error_log("API Kunjungan: " . $e->getMessage());

    response(
        false,
        "Terjadi kesalahan server. Periksa log PHP.",
        null,
        500
    );
}
