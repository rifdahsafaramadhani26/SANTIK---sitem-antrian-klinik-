<?php
// Shared controller loader; dispatch only explicitly registered clinic modules.
class Controller {
    public static function dispatch(string $module): void {
        $routes = [
            'auth' => 'Auth', 'pasien' => 'Pasien', 'dokter' => 'Dokter',
            'poli' => 'Poli', 'jadwal_praktik' => 'JadwalPraktik',
            'kunjungan' => 'Kunjungan', 'antrean' => 'Antrean',
            'pemeriksaan' => 'Pemeriksaan'
        ];
        if (!isset($routes[$module])) {
            http_response_code(404);
            header('Content-Type: application/json');
            echo json_encode(['status' => false, 'message' => 'Modul tidak ditemukan']);
            return;
        }
        require __DIR__ . '/../controllers/' . $routes[$module] . 'Controller.php';
    }
}
