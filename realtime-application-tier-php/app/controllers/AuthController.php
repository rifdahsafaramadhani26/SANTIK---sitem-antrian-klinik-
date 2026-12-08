<?php
require_once __DIR__ . '/../core/Model.php';
require_once __DIR__ . '/../services/AuthService.php';

header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(200);
    exit;
}

session_start();

function response($success, $message, $data = null, $status = 200) {
    http_response_code($status);

    echo json_encode([
        "success" => $success,
        "message" => $message,
        "data" => $data
    ]);

    exit;
}

try {
    

    $conn = Model::connection();
    $conn->set_charset("utf8mb4");

} catch (Throwable $e) {
    response(false, "Koneksi database gagal.", null, 500);
}

try {
    $service = new AuthService(new AuthDAO($conn));
    $result = $service->handle($_SERVER["REQUEST_METHOD"] ?? "", $_GET, file_get_contents("php://input"));
    if ($result->raw !== null) {
        http_response_code($result->code);
        echo json_encode($result->raw, JSON_UNESCAPED_UNICODE);
        exit;
    }
    response($result->status, $result->message, $result->data, $result->code);
} catch (ServiceRejection $e) {
    $r = $e->result;
    response($r->status, $r->message, $r->data, $r->code);
} catch (Throwable $e) {
    error_log("Auth API: " . $e->getMessage());
    response(false, "Terjadi kesalahan server. Periksa log PHP.", null, 500);
}
