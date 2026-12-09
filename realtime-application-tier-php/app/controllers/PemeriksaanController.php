<?php
require_once __DIR__ . '/../core/Model.php';
require_once __DIR__ . '/../services/PemeriksaanService.php';

header("Content-Type: application/json; charset=UTF-8");
header("Cache-Control: no-store");

if (session_status() !== PHP_SESSION_ACTIVE) {
    session_start();
}

date_default_timezone_set("Asia/Jakarta");

mysqli_report(
    MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT
);

function response(
    $status,
    $message,
    $data = null,
    $httpCode = 200
) {
    http_response_code($httpCode);

    echo json_encode([
        "status" => $status,
        "message" => $message,
        "data" => $data
    ], JSON_UNESCAPED_UNICODE |
       JSON_INVALID_UTF8_SUBSTITUTE);

    exit;
}

// Akses khusus demo: hanya akun Dokter_coba yang diizinkan secara lokal.
// File konfigurasi di luar web root dan repository; default: nonaktif.

// Untuk mode uji, identitas dokter tujuan diambil dari database, bukan request.

try {
    $service = new PemeriksaanService(new PemeriksaanDAO(null, true));
    $result = $service->handle($_SERVER["REQUEST_METHOD"] ?? "", $_GET, file_get_contents("php://input"));
    if ($result->code === 405) { header("Allow: GET, POST"); }
    if ($result->raw !== null) {
        http_response_code($result->code);
        echo json_encode($result->raw, JSON_UNESCAPED_UNICODE);
        exit;
    }
    response($result->status, $result->message, $result->data, $result->code);
} catch (ServiceRejection $e) {
    $r = $e->result;
    response($r->status, $r->message, $r->data, $r->code);
} catch (PemeriksaanValidationException $e) {

    response(
        false,
        $e->getMessage(),
        null,
        $e->getCode() ?: 400
    );

} catch (Throwable $e) {

    error_log(
        "API Pemeriksaan: " . $e->getMessage()
    );

    response(
        false,
        "Terjadi kesalahan server. Periksa log PHP.",
        null,
        500
    );
}
