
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

require_once __DIR__ . "/../../config/database.php";

// ==========================================
// KONEKSI DATABASE
// ==========================================

try {
    $database = new Database();
    $conn = $database->getConnection();
    $conn->set_charset("utf8mb4");
} catch (Throwable $e) {
    response(false, "Koneksi database gagal.");
}

// ==========================================
// FUNGSI RESPONSE JSON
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
// MEMBACA INPUT JSON
// ==========================================

$input = json_decode(file_get_contents("php://input"), true);

if (!is_array($input)) {
    $input = [];
}

$action = $_GET["action"] ?? $input["action"] ?? "";

// ==========================================
// CEK LOGIN
// ==========================================

function cekLogin() {
    if (!isset($_SESSION["user"])) {
        response(false, "Silakan login terlebih dahulu.", null, 401);
    }

    return $_SESSION["user"];
}

// ==========================================
// CEK HAK AKSES ADMIN
// ==========================================

function cekAdmin() {
    $user = cekLogin();

    if (strtoupper($user["nama_role"]) !== "ADMIN") {
        response(false, "Anda tidak memiliki hak akses.", null, 403);
    }

    return $user;
}

// ==========================================
// LOGIN
// ==========================================

if ($action === "login") {

    $username = trim($input["username"] ?? "");
    $password = $input["password"] ?? "";

    if ($username === "" || $password === "") {
        response(false, "Username dan password wajib diisi.", null, 400);
    }

    $stmt = $conn->prepare("
        SELECT
            p.id_pengguna,
            p.id_role,
            p.username,
            p.password_hash,
            p.nama_lengkap,
            p.aktif,
            r.nama_role
        FROM pengguna p
        JOIN role r ON p.id_role = r.id_role
        WHERE p.username = ?
        LIMIT 1
    ");

    $stmt->bind_param("s", $username);
    $stmt->execute();

    $result = $stmt->get_result();

    if ($result->num_rows === 0) {
        response(false, "Username atau password salah.", null, 401);
    }

    $user = $result->fetch_assoc();

    if ((int)$user["aktif"] !== 1) {
        response(false, "Akun sudah dinonaktifkan.", null, 403);
    }

    if ((int)$user["aktif"] !== 1) {
        response(false, "Role pengguna tidak aktif.", null, 403);
    }

    $storedHash = $user["password_hash"];

    // Mendukung password_hash PHP dan SHA-256 lama.
    $validPassword = password_verify($password, $storedHash);

    $legacyHash = hash("sha256", $password);

    if (!$validPassword && hash_equals($storedHash, $legacyHash)) {
        $validPassword = true;

        // Perbarui hash lama ke password_hash PHP.
        $newHash = password_hash($password, PASSWORD_DEFAULT);

        $update = $conn->prepare("
            UPDATE pengguna
            SET password_hash = ?
            WHERE id_pengguna = ?
        ");

        $update->bind_param("si", $newHash, $user["id_pengguna"]);
        $update->execute();
    }

    if (!$validPassword) {
        response(false, "Username atau password salah.", null, 401);
    }

    session_regenerate_id(true);

    unset($user["password_hash"]);

    $_SESSION["user"] = $user;

    response(true, "Login berhasil.", $user);
}

// ==========================================
// LOGOUT
// ==========================================

if ($action === "logout") {

    session_unset();
    session_destroy();

    response(true, "Logout berhasil.");
}

// ==========================================
// CEK STATUS LOGIN
// ==========================================

if ($action === "me") {

    $user = cekLogin();

    response(true, "Data pengguna berhasil ditemukan.", $user);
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

    response(true, "Daftar role berhasil diambil.", $roles);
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

    response(true, "Daftar akun berhasil diambil.", $accounts);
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

    if ($username === "" || $password === "" || $namaLengkap === "" || $idRole <= 0) {
        response(false, "Semua data akun wajib diisi.", null, 400);
    }

    if (strlen($username) < 3 || strlen($username) > 50) {
        response(false, "Username harus terdiri dari 3-50 karakter.", null, 400);
    }

    if (strlen($password) < 6) {
        response(false, "Password minimal 6 karakter.", null, 400);
    }

    // Cek username sudah digunakan.
    $check = $conn->prepare("
        SELECT id_pengguna
        FROM pengguna
        WHERE username = ?
    ");

    $check->bind_param("s", $username);
    $check->execute();

    if ($check->get_result()->num_rows > 0) {
        response(false, "Username sudah digunakan.", null, 409);
    }

    // Cek role.
    $roleCheck = $conn->prepare("
        SELECT id_role
        FROM role
        WHERE id_role = ? AND aktif = 1
    ");

    $roleCheck->bind_param("i", $idRole);
    $roleCheck->execute();

    if ($roleCheck->get_result()->num_rows === 0) {
        response(false, "Role tidak ditemukan atau tidak aktif.", null, 400);
    }

    $passwordHash = password_hash($password, PASSWORD_DEFAULT);

    $stmt = $conn->prepare("
        INSERT INTO pengguna
        (id_role, username, password_hash, nama_lengkap, aktif, created_at)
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
        response(false, "Gagal menambahkan akun.", null, 500);
    }

    response(true, "Akun berhasil ditambahkan.", [
        "id_pengguna" => $conn->insert_id
    ]);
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

    if ($idPengguna <= 0 || $username === "" || $namaLengkap === "" || $idRole <= 0) {
        response(false, "Data akun tidak lengkap.", null, 400);
    }

    // Pastikan akun tersedia.
    $check = $conn->prepare("
        SELECT id_pengguna
        FROM pengguna
        WHERE id_pengguna = ?
    ");

    $check->bind_param("i", $idPengguna);
    $check->execute();

    if ($check->get_result()->num_rows === 0) {
        response(false, "Akun tidak ditemukan.", null, 404);
    }

    // Cek username duplikat.
    $check = $conn->prepare("
        SELECT id_pengguna
        FROM pengguna
        WHERE username = ? AND id_pengguna != ?
    ");

    $check->bind_param("si", $username, $idPengguna);
    $check->execute();

    if ($check->get_result()->num_rows > 0) {
        response(false, "Username sudah digunakan akun lain.", null, 409);
    }

    // Cek role.
    $roleCheck = $conn->prepare("
        SELECT id_role
        FROM role
        WHERE id_role = ? AND aktif = 1
    ");

    $roleCheck->bind_param("i", $idRole);
    $roleCheck->execute();

    if ($roleCheck->get_result()->num_rows === 0) {
        response(false, "Role tidak ditemukan atau tidak aktif.", null, 400);
    }

    if ($password !== "") {

        if (strlen($password) < 6) {
            response(false, "Password minimal 6 karakter.", null, 400);
        }

        $passwordHash = password_hash($password, PASSWORD_DEFAULT);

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
        response(false, "Gagal mengubah akun.", null, 500);
    }

    response(true, "Data akun berhasil diubah.");
}

// ==========================================
// NONAKTIFKAN AKUN
// ==========================================

if ($action === "deactivate") {

    $admin = cekAdmin();

    $idPengguna = (int)($input["id_pengguna"] ?? 0);

    if ($idPengguna <= 0) {
        response(false, "ID pengguna tidak valid.", null, 400);
    }

    if ($idPengguna === (int)$admin["id_pengguna"]) {
        response(false, "Anda tidak dapat menonaktifkan akun sendiri.", null, 400);
    }

    $check = $conn->prepare("
        SELECT p.id_pengguna, r.nama_role
        FROM pengguna p
        JOIN role r ON p.id_role = r.id_role
        WHERE p.id_pengguna = ? AND p.aktif = 1
    ");

    $check->bind_param("i", $idPengguna);
    $check->execute();

    $account = $check->get_result()->fetch_assoc();

    if (!$account) {
        response(false, "Akun tidak ditemukan atau sudah nonaktif.", null, 404);
    }

    // Jangan menonaktifkan admin aktif terakhir.
    if (strtoupper($account["nama_role"]) === "ADMIN") {

        $adminCount = $conn->query("
            SELECT COUNT(*) AS total
            FROM pengguna p
            JOIN role r ON p.id_role = r.id_role
            WHERE p.aktif = 1
            AND r.nama_role = 'ADMIN'
        ")->fetch_assoc();

        if ((int)$adminCount["total"] <= 1) {
            response(false, "Tidak dapat menonaktifkan ADMIN terakhir.", null, 400);
        }
    }

    $stmt = $conn->prepare("
        UPDATE pengguna
        SET aktif = 0
        WHERE id_pengguna = ?
    ");

    $stmt->bind_param("i", $idPengguna);

    if (!$stmt->execute()) {
        response(false, "Gagal menonaktifkan akun.", null, 500);
    }

    response(true, "Akun berhasil dinonaktifkan.");
}

// ==========================================
// AKTIFKAN KEMBALI AKUN
// ==========================================

if ($action === "activate") {

    cekAdmin();

    $idPengguna = (int)($input["id_pengguna"] ?? 0);

    if ($idPengguna <= 0) {
        response(false, "ID pengguna tidak valid.", null, 400);
    }

    $stmt = $conn->prepare("
        UPDATE pengguna
        SET aktif = 1
        WHERE id_pengguna = ?
    ");

    $stmt->bind_param("i", $idPengguna);
    $stmt->execute();

    if ($stmt->affected_rows === 0) {
        response(false, "Akun tidak ditemukan atau sudah aktif.", null, 404);
    }

    response(true, "Akun berhasil diaktifkan kembali.");
}

// ==========================================
// AKSI TIDAK DIKENAL
// ==========================================

response(false, "Action tidak ditemukan.", null, 404);

?>
