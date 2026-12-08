<?php
require_once __DIR__ . '/../core/Model.php';
require_once __DIR__ . '/../services/DokterService.php';

header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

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

try {
    $conn = Model::connection();
    $conn->set_charset("utf8mb4");
    $service = new DokterService(new DokterDAO($conn));
    $result = $service->handle($_SERVER["REQUEST_METHOD"] ?? "", $_GET, file_get_contents("php://input"));
    if ($result->raw !== null) {
        http_response_code($result->code);
        echo json_encode($result->raw, JSON_UNESCAPED_UNICODE);
        exit;
    }
    responseJson($result->status, $result->message, $result->data, $result->code);
} catch (ServiceRejection $e) {
    $r = $e->result;
    responseJson($r->status, $r->message, $r->data, $r->code);
} // =============================================
// ERROR VALIDASI
// =============================================

catch (InvalidArgumentException $e) {

    responseJson(
        false,
        $e->getMessage(),
        null,
        400
    );
}

catch (Throwable $e) {

    error_log("Dokter API Error: " . $e->getMessage());

    responseJson(
        false,
        "Terjadi kesalahan pada server: " . $e->getMessage(),
        null,
        500
    );
}

?>
