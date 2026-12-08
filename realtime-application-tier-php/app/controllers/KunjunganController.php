<?php
require_once __DIR__ . '/../core/Model.php';
require_once __DIR__ . '/../services/KunjunganService.php';

header("Content-Type: application/json; charset=UTF-8");

// Menggunakan session PHP yang sama dengan endpoint auth.
if (session_status() !== PHP_SESSION_ACTIVE) {
    session_start();
}

function response($status, $message, $data = null, $httpCode = 200) {
    http_response_code($httpCode);

    echo json_encode([
        "status" => $status,
        "message" => $message,
        "data" => $data
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

try {
    $service = new KunjunganService(new KunjunganDAO());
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
    error_log("API Kunjungan: " . $e->getMessage());

    response(
        false,
        "Terjadi kesalahan server. Periksa log PHP.",
        null,
        500
    );
}
