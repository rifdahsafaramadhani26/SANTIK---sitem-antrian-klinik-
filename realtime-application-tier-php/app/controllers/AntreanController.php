<?php
require_once __DIR__ . '/../core/Model.php';
require_once __DIR__ . '/../services/AntreanService.php';

header("Content-Type: application/json; charset=UTF-8");
header("Cache-Control: no-store");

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
    mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);
    $service = new AntreanService(new AntreanDAO());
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
} catch (AntreanValidationException $e) {

    response(
        false,
        $e->getMessage(),
        null,
        $e->getCode()
    );

} catch (Throwable $e) {

    error_log(
        "API Antrean: " . $e->getMessage()
    );

    response(
        false,
        "Terjadi kesalahan server. Periksa log PHP.",
        null,
        500
    );
}
