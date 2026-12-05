<?php

header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(200);
    exit;
}

session_start();

// ==========================================
// RESPONSE JSON
// ==========================================

function response($success, $message, $data = null, $status = 200) {
    http_response_code($status);

    echo json_encode([
        "success" => $success,
        "message" => $message,
        "data" => $data
    ]);

    exit;
}

// ==========================================
// KONEKSI DATABASE
// ==========================================

try {
    require_once __DIR__ . "/../../config/database.php";

    $database = new Database();
    $conn = $database->getConnection();
    $conn->set_charset("utf8mb4");

} catch (Throwable $e) {
    response(false, "Koneksi database gagal.", null, 500);
}

// ==========================================
// INPUT JSON
// ==========================================

$input = json_decode(file_get_contents("php://input"), true);

if (!is_array($input)) {
    $input = [];
}

$action = $_GET["action"] ?? $input["action"] ?? "";

// ==========================================
// DAFTAR MODUL YANG TERSEDIA
// ==========================================

function daftarModul() {
    return [
        "DASHBOARD",
        "PASIEN",
        "ANTRIAN",
        "PENGGUNA"
    ];
}

// ==========================================
// CEK LOGIN
// ==========================================

function cekLogin() {

    if (!isset($_SESSION["user"])) {
        response(
            false,
            "Silakan login terlebih dahulu.",
            null,
            401
        );
    }

    return $_SESSION["user"];
}

// ==========================================
// CEK HAK AKSES ADMIN
// ==========================================

function cekAdmin() {

    $user = cekLogin();

    if (strtoupper($user["nama_role"]) !== "ADMIN") {
        response(
            false,
            "Anda tidak memiliki hak akses.",
            null,
            403
        );
    }

    return $user;
}

// ==========================================
// CEK IZIN MODUL PENGGUNA
// ==========================================

function cekHakAkses($conn, $namaModul, $jenisIzin) {

    $user = cekLogin();

    $kolomIzin = [
        "lihat" => "boleh_lihat",
        "tambah" => "boleh_tambah",
        "ubah" => "boleh_ubah",
        "hapus" => "boleh_hapus"
    ];

    if (!isset($kolomIzin[$jenisIzin])) {
        response(
            false,
            "Jenis izin tidak valid.",
            null,
            400
        );
    }

    if (strtoupper($user["nama_role"]) === "ADMIN") {
        return true;
    }

    $kolom = $kolomIzin[$jenisIzin];

    $stmt = $conn->prepare("
        SELECT $kolom AS diizinkan
        FROM hak_akses
        WHERE id_role = ?
        AND nama_modul = ?
        LIMIT 1
    ");

    $stmt->bind_param(
        "is",
        $user["id_role"],
        $namaModul
    );

    $stmt->execute();

    $result = $stmt->get_result();
    $akses = $result->fetch_assoc();

    if (!$akses || (int)$akses["diizinkan"] !== 1) {
        response(
            false,
            "Anda tidak memiliki izin untuk melakukan tindakan ini.",
            null,
            403
        );
    }

    return true;
}

// ==========================================
// LOGIN
// ==========================================

if ($action === "login") {

    $username = trim($input["username"] ?? "");
    $password = $input["password"] ?? "";

    if ($username === "" || $password === "") {
        response(
            false,
            "Username dan password wajib diisi.",
            null,
            400
        );
    }

    $stmt = $conn->prepare("
        SELECT
            p.id_pengguna,
            p.id_role,
            p.username,
            p.password_hash,
            p.nama_lengkap,
            p.aktif,
            r.nama_role,
            r.aktif AS role_aktif,
            ps.id_pasien
        FROM pengguna p
        JOIN role r
            ON p.id_role = r.id_role
        LEFT JOIN pasien ps
            ON ps.id_pengguna = p.id_pengguna
        WHERE p.username = ?
        LIMIT 1
    ");

    $stmt->bind_param("s", $username);
    $stmt->execute();

    $result = $stmt->get_result();

    if ($result->num_rows === 0) {
        response(
            false,
            "Username atau password salah.",
            null,
            401
        );
    }

    $user = $result->fetch_assoc();

    if ((int)$user["aktif"] !== 1) {
        response(
            false,
            "Akun sudah dinonaktifkan.",
            null,
            403
        );
    }

    if ((int)$user["role_aktif"] !== 1) {
        response(
            false,
            "Role pengguna tidak aktif.",
            null,
            403
        );
    }

    // VERIFIKASI PASSWORD

    $storedHash = $user["password_hash"];

    $validPassword = password_verify(
        $password,
        $storedHash
    );

    // DUKUNGAN HASH SHA-256 LAMA

    $legacyHash = hash("sha256", $password);

    if (
        !$validPassword &&
        hash_equals($storedHash, $legacyHash)
    ) {

        $validPassword = true;

        $newHash = password_hash(
            $password,
            PASSWORD_DEFAULT
        );

        $update = $conn->prepare("
            UPDATE pengguna
            SET password_hash = ?
            WHERE id_pengguna = ?
        ");

        $update->bind_param(
            "si",
            $newHash,
            $user["id_pengguna"]
        );

        $update->execute();
    }

    if (!$validPassword) {
        response(
            false,
            "Username atau password salah.",
            null,
            401
        );
    }

    session_regenerate_id(true);

    unset($user["password_hash"]);
    unset($user["role_aktif"]);

    $_SESSION["user"] = $user;

    response(
        true,
        "Login berhasil.",
        $user
    );
}

// ==========================================
// LOGOUT
// ==========================================

if ($action === "logout") {

    session_unset();
    session_destroy();

    response(
        true,
        "Logout berhasil."
    );
}

// ==========================================
// CEK SESI LOGIN
// ==========================================

if ($action === "me") {

    $user = cekLogin();

    response(
        true,
        "Data pengguna berhasil ditemukan.",
        $user
    );
}

// ==========================================
// DAFTAR ROLE
// ==========================================

if ($action === "roles") {

    cekAdmin();

    $result = $conn->query("
        SELECT
            id_role,
            nama_role,
            deskripsi,
            aktif
        FROM role
        WHERE aktif = 1
        ORDER BY id_role ASC
    ");

    $roles = [];

    while ($row = $result->fetch_assoc()) {
        $roles[] = $row;
    }

    response(
        true,
        "Daftar role berhasil diambil.",
        $roles
    );
}

// ==========================================
// DAFTAR AKUN
// ==========================================

if ($action === "list") {

    cekAdmin();

    $result = $conn->query("
        SELECT
            p.id_pengguna,
            p.id_role,
            p.username,
            p.nama_lengkap,
            p.aktif,
            p.created_at,
            r.nama_role
        FROM pengguna p
        JOIN role r ON p.id_role = r.id_role
        ORDER BY p.id_pengguna ASC
    ");

    $accounts = [];

    while ($row = $result->fetch_assoc()) {
        $accounts[] = $row;
    }

    response(
        true,
        "Daftar akun berhasil diambil.",
        $accounts
    );
}

// ==========================================
// FITUR KELOLA HAK AKSES
// MENGAMBIL DATA HAK AKSES
// ==========================================

if ($action === "hak_akses_list") {

    cekAdmin();

    $idRole = (int)($_GET["id_role"] ?? 0);

    if ($idRole > 0) {

        $check = $conn->prepare("
            SELECT id_role, nama_role
            FROM role
            WHERE id_role = ?
        ");

        $check->bind_param("i", $idRole);
        $check->execute();

        if ($check->get_result()->num_rows === 0) {
            response(
                false,
                "Role tidak ditemukan.",
                null,
                404
            );
        }

        $stmt = $conn->prepare("
            SELECT
                h.id_hak_akses,
                h.id_role,
                r.nama_role,
                h.nama_modul,
                h.boleh_lihat,
                h.boleh_tambah,
                h.boleh_ubah,
                h.boleh_hapus
            FROM hak_akses h
            JOIN role r ON h.id_role = r.id_role
            WHERE h.id_role = ?
            ORDER BY h.id_hak_akses ASC
        ");

        $stmt->bind_param("i", $idRole);
        $stmt->execute();

        $result = $stmt->get_result();

    } else {

        $result = $conn->query("
            SELECT
                h.id_hak_akses,
                h.id_role,
                r.nama_role,
                h.nama_modul,
                h.boleh_lihat,
                h.boleh_tambah,
                h.boleh_ubah,
                h.boleh_hapus
            FROM hak_akses h
            JOIN role r ON h.id_role = r.id_role
            ORDER BY h.id_role ASC, h.id_hak_akses ASC
        ");
    }

    $akses = [];

    while ($row = $result->fetch_assoc()) {

        $row["id_hak_akses"] = (int)$row["id_hak_akses"];
        $row["id_role"] = (int)$row["id_role"];

        $row["boleh_lihat"] = (int)$row["boleh_lihat"];
        $row["boleh_tambah"] = (int)$row["boleh_tambah"];
        $row["boleh_ubah"] = (int)$row["boleh_ubah"];
        $row["boleh_hapus"] = (int)$row["boleh_hapus"];

        $akses[] = $row;
    }

    response(
        true,
        "Data hak akses berhasil diambil.",
        $akses
    );
}

// ==========================================
// FITUR KELOLA HAK AKSES
// SIMPAN / PERBARUI HAK AKSES
// ==========================================

if ($action === "hak_akses_simpan") {

    cekAdmin();

    $idRole = (int)($input["id_role"] ?? 0);

    $namaModul = strtoupper(
        trim($input["nama_modul"] ?? "")
    );

    $bolehLihat = (int)($input["boleh_lihat"] ?? 0);
    $bolehTambah = (int)($input["boleh_tambah"] ?? 0);
    $bolehUbah = (int)($input["boleh_ubah"] ?? 0);
    $bolehHapus = (int)($input["boleh_hapus"] ?? 0);

    // VALIDASI ROLE

    if ($idRole <= 0) {
        response(
            false,
            "Role harus dipilih.",
            null,
            400
        );
    }

    // VALIDASI NAMA MODUL

    if (!in_array($namaModul, daftarModul(), true)) {
        response(
            false,
            "Nama modul tidak valid.",
            null,
            400
        );
    }

    // VALIDASI NILAI IZIN

    $daftarIzin = [
        $bolehLihat,
        $bolehTambah,
        $bolehUbah,
        $bolehHapus
    ];

    foreach ($daftarIzin as $izin) {

        if ($izin !== 0 && $izin !== 1) {
            response(
                false,
                "Nilai hak akses hanya boleh 0 atau 1.",
                null,
                400
            );
        }
    }

    // CEK ROLE

    $roleCheck = $conn->prepare("
        SELECT id_role
        FROM role
        WHERE id_role = ?
        AND aktif = 1
    ");

    $roleCheck->bind_param("i", $idRole);
    $roleCheck->execute();

    if ($roleCheck->get_result()->num_rows === 0) {
        response(
            false,
            "Role tidak ditemukan atau tidak aktif.",
            null,
            404
        );
    }

    // SIMPAN DENGAN UPSERT
    // MENGGUNAKAN UNIQUE KEY (id_role, nama_modul)

    try {

        $stmt = $conn->prepare("
            INSERT INTO hak_akses (
                id_role,
                nama_modul,
                boleh_lihat,
                boleh_tambah,
                boleh_ubah,
                boleh_hapus
            )
            VALUES (?, ?, ?, ?, ?, ?)

            ON DUPLICATE KEY UPDATE
                boleh_lihat = VALUES(boleh_lihat),
                boleh_tambah = VALUES(boleh_tambah),
                boleh_ubah = VALUES(boleh_ubah),
                boleh_hapus = VALUES(boleh_hapus)
        ");

        $stmt->bind_param(
            "isiiii",
            $idRole,
            $namaModul,
            $bolehLihat,
            $bolehTambah,
            $bolehUbah,
            $bolehHapus
        );

        $stmt->execute();

        response(
            true,
            "Hak akses berhasil disimpan.",
            [
                "id_role" => $idRole,
                "nama_modul" => $namaModul,
                "boleh_lihat" => $bolehLihat,
                "boleh_tambah" => $bolehTambah,
                "boleh_ubah" => $bolehUbah,
                "boleh_hapus" => $bolehHapus
            ]
        );

    } catch (Throwable $e) {

        response(
            false,
            "Gagal menyimpan hak akses.",
            null,
            500
        );
    }
}

// ==========================================
// TAMBAH AKUN
// ==========================================

if ($action === "create") {

    cekAdmin();

    $username = trim($input["username"] ?? "");
    $password = $input["password"] ?? "";
    $namaLengkap = trim($input["nama_lengkap"] ?? "");
    $idRole = (int)($input["id_role"] ?? 0);

    if (
        $username === "" ||
        $password === "" ||
        $namaLengkap === "" ||
        $idRole <= 0
    ) {
        response(
            false,
            "Semua data akun wajib diisi.",
            null,
            400
        );
    }

    if (strlen($username) < 3 || strlen($username) > 50) {
        response(
            false,
            "Username harus terdiri dari 3-50 karakter.",
            null,
            400
        );
    }

    if (strlen($password) < 6) {
        response(
            false,
            "Password minimal 6 karakter.",
            null,
            400
        );
    }

    $check = $conn->prepare("
        SELECT id_pengguna
        FROM pengguna
        WHERE username = ?
    ");

    $check->bind_param("s", $username);
    $check->execute();

    if ($check->get_result()->num_rows > 0) {
        response(
            false,
            "Username sudah digunakan.",
            null,
            409
        );
    }

    $roleCheck = $conn->prepare("
        SELECT id_role
        FROM role
        WHERE id_role = ?
        AND aktif = 1
    ");

    $roleCheck->bind_param("i", $idRole);
    $roleCheck->execute();

    if ($roleCheck->get_result()->num_rows === 0) {
        response(
            false,
            "Role tidak ditemukan atau tidak aktif.",
            null,
            400
        );
    }

    $passwordHash = password_hash(
        $password,
        PASSWORD_DEFAULT
    );

    $stmt = $conn->prepare("
        INSERT INTO pengguna (
            id_role,
            username,
            password_hash,
            nama_lengkap,
            aktif,
            created_at
        )
        VALUES (?, ?, ?, ?, 1, NOW())
    ");

    $stmt->bind_param(
        "isss",
        $idRole,
        $username,
        $passwordHash,
        $namaLengkap
    );

    if (!$stmt->execute()) {
        response(
            false,
            "Gagal menambahkan akun.",
            null,
            500
        );
    }

    response(
        true,
        "Akun berhasil ditambahkan.",
        [
            "id_pengguna" => $conn->insert_id
        ]
    );
}

// ==========================================
// UBAH AKUN
// ==========================================

if ($action === "update") {

    cekAdmin();

    $idPengguna = (int)($input["id_pengguna"] ?? 0);
    $username = trim($input["username"] ?? "");
    $namaLengkap = trim($input["nama_lengkap"] ?? "");
    $idRole = (int)($input["id_role"] ?? 0);
    $password = $input["password"] ?? "";

    if (
        $idPengguna <= 0 ||
        $username === "" ||
        $namaLengkap === "" ||
        $idRole <= 0
    ) {
        response(
            false,
            "Data akun tidak lengkap.",
            null,
            400
        );
    }

    $check = $conn->prepare("
        SELECT id_pengguna
        FROM pengguna
        WHERE id_pengguna = ?
    ");

    $check->bind_param("i", $idPengguna);
    $check->execute();

    if ($check->get_result()->num_rows === 0) {
        response(
            false,
            "Akun tidak ditemukan.",
            null,
            404
        );
    }

    $check = $conn->prepare("
        SELECT id_pengguna
        FROM pengguna
        WHERE username = ?
        AND id_pengguna != ?
    ");

    $check->bind_param(
        "si",
        $username,
        $idPengguna
    );

    $check->execute();

    if ($check->get_result()->num_rows > 0) {
        response(
            false,
            "Username sudah digunakan akun lain.",
            null,
            409
        );
    }

    $roleCheck = $conn->prepare("
        SELECT id_role
        FROM role
        WHERE id_role = ?
        AND aktif = 1
    ");

    $roleCheck->bind_param("i", $idRole);
    $roleCheck->execute();

    if ($roleCheck->get_result()->num_rows === 0) {
        response(
            false,
            "Role tidak ditemukan atau tidak aktif.",
            null,
            400
        );
    }

    if ($password !== "") {

        if (strlen($password) < 6) {
            response(
                false,
                "Password minimal 6 karakter.",
                null,
                400
            );
        }

        $passwordHash = password_hash(
            $password,
            PASSWORD_DEFAULT
        );

        $stmt = $conn->prepare("
            UPDATE pengguna
            SET
                username = ?,
                nama_lengkap = ?,
                id_role = ?,
                password_hash = ?
            WHERE id_pengguna = ?
        ");

        $stmt->bind_param(
            "ssisi",
            $username,
            $namaLengkap,
            $idRole,
            $passwordHash,
            $idPengguna
        );

    } else {

        $stmt = $conn->prepare("
            UPDATE pengguna
            SET
                username = ?,
                nama_lengkap = ?,
                id_role = ?
            WHERE id_pengguna = ?
        ");

        $stmt->bind_param(
            "ssii",
            $username,
            $namaLengkap,
            $idRole,
            $idPengguna
        );
    }

    if (!$stmt->execute()) {
        response(
            false,
            "Gagal mengubah akun.",
            null,
            500
        );
    }

    response(
        true,
        "Data akun berhasil diubah."
    );
}

// ==========================================
// NONAKTIFKAN AKUN
// ==========================================

if ($action === "deactivate") {

    $admin = cekAdmin();

    $idPengguna = (int)($input["id_pengguna"] ?? 0);

    if ($idPengguna <= 0) {
        response(
            false,
            "ID pengguna tidak valid.",
            null,
            400
        );
    }

    if ($idPengguna === (int)$admin["id_pengguna"]) {
        response(
            false,
            "Anda tidak dapat menonaktifkan akun sendiri.",
            null,
            400
        );
    }

    $check = $conn->prepare("
        SELECT
            p.id_pengguna,
            r.nama_role
        FROM pengguna p
        JOIN role r ON p.id_role = r.id_role
        WHERE p.id_pengguna = ?
        AND p.aktif = 1
    ");

    $check->bind_param("i", $idPengguna);
    $check->execute();

    $account = $check->get_result()->fetch_assoc();

    if (!$account) {
        response(
            false,
            "Akun tidak ditemukan atau sudah nonaktif.",
            null,
            404
        );
    }

    if (strtoupper($account["nama_role"]) === "ADMIN") {

        $adminCount = $conn->query("
            SELECT COUNT(*) AS total
            FROM pengguna p
            JOIN role r ON p.id_role = r.id_role
            WHERE p.aktif = 1
            AND r.nama_role = 'ADMIN'
        ")->fetch_assoc();

        if ((int)$adminCount["total"] <= 1) {
            response(
                false,
                "Tidak dapat menonaktifkan ADMIN terakhir.",
                null,
                400
            );
        }
    }

    $stmt = $conn->prepare("
        UPDATE pengguna
        SET aktif = 0
        WHERE id_pengguna = ?
    ");

    $stmt->bind_param("i", $idPengguna);

    if (!$stmt->execute()) {
        response(
            false,
            "Gagal menonaktifkan akun.",
            null,
            500
        );
    }

    response(
        true,
        "Akun berhasil dinonaktifkan."
    );
}

// ==========================================
// AKTIFKAN KEMBALI AKUN
// ==========================================

if ($action === "activate") {

    cekAdmin();

    $idPengguna = (int)($input["id_pengguna"] ?? 0);

    if ($idPengguna <= 0) {
        response(
            false,
            "ID pengguna tidak valid.",
            null,
            400
        );
    }

    $stmt = $conn->prepare("
        UPDATE pengguna
        SET aktif = 1
        WHERE id_pengguna = ?
    ");

    $stmt->bind_param("i", $idPengguna);
    $stmt->execute();

    if ($stmt->affected_rows === 0) {

        $check = $conn->prepare("
            SELECT id_pengguna, aktif
            FROM pengguna
            WHERE id_pengguna = ?
        ");

        $check->bind_param("i", $idPengguna);
        $check->execute();

        $account = $check->get_result()->fetch_assoc();

        if (!$account || (int)$account["aktif"] === 1) {
            response(
                false,
                "Akun tidak ditemukan atau sudah aktif.",
                null,
                404
            );
        }
    }

    response(
        true,
        "Akun berhasil diaktifkan kembali."
    );
}

// ==========================================
// ACTION TIDAK DIKENAL
// ==========================================

response(
    false,
    "Action tidak ditemukan.",
    null,
    404
);

?>
