<?php
require_once __DIR__ . '/../services/PasienService.php';

class PasienController {
    private PasienService $service;

    public function __construct(PasienService $service) {
        $this->service = $service;
    }

    public static function responseJson($status, $message, $data = null, $httpCode = 200): void {
        http_response_code($httpCode);
        $response = ['status' => $status, 'message' => $message];
        if ($data !== null) {
            $response['data'] = $data;
        }
        echo json_encode($response, JSON_UNESCAPED_UNICODE);
    }

    private function bacaInputJson(): array {
        $input = json_decode(file_get_contents('php://input'), true);
        if (!is_array($input) || json_last_error() !== JSON_ERROR_NONE) {
            throw new InvalidArgumentException('Format data JSON tidak valid');
        }
        return $input;
    }

    public function handle(string $method): void {
        switch ($method) {
            case 'GET':
                $hasil = $this->service->daftar($_GET);
                http_response_code(200);
                echo json_encode(['status' => true, 'message' => 'Data pasien berhasil diambil']
                    + $hasil, JSON_UNESCAPED_UNICODE);
                break;
            case 'POST':
                self::responseJson(true, 'Pasien berhasil ditambahkan',
                    $this->service->tambah($this->bacaInputJson()), 201);
                break;
            case 'PUT':
                self::responseJson(true, 'Data pasien berhasil diperbarui',
                    $this->service->ubah($this->bacaInputJson()));
                break;
            case 'DELETE':
                self::responseJson(true, 'Data pasien berhasil dihapus',
                    $this->service->hapus($this->bacaInputJson()));
                break;
            default:
                self::responseJson(false, 'Method tidak diizinkan', null, 405);
        }
    }
}

// Entry point tetap dapat dipanggil melalui public/pasien/index.php atau router lama.
header('Content-Type: application/json; charset=UTF-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type');

$method = $_SERVER['REQUEST_METHOD'] ?? '';
if ($method === 'OPTIONS') {
    http_response_code(200);
    exit;
}

try {
    $controller = new PasienController(new PasienService(new PasienDAO()));
    $controller->handle($method);
} catch (ResourceConflictException $e) {
    PasienController::responseJson(false, $e->getMessage(), null, 409);
} catch (InvalidArgumentException $e) {
    PasienController::responseJson(false, $e->getMessage(), null, 400);
} catch (Throwable $e) {
    error_log('Pasien API Error: ' . $e->getMessage());
    PasienController::responseJson(false, 'Terjadi kesalahan pada server: ' . $e->getMessage(), null, 500);
}
exit;
