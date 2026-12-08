<?php
require_once __DIR__ . '/../dao/JadwalPraktikDAO.php';
require_once __DIR__ . '/../core/ServiceResult.php';

class JadwalPraktikService {
    public function __construct(private JadwalPraktikDAO $dao) {}

    private function readInput(string $rawInput): array {
        $input = json_decode($rawInput, true);
        if (!is_array($input) || json_last_error() !== JSON_ERROR_NONE) {
            throw new InvalidArgumentException("Format JSON tidak valid");
        }
        return $input;
    }

    public function validasiJadwal($input) {

        $idDokter = (int)($input['id_dokter'] ?? 0);
        $idPoli = (int)($input['id_poli'] ?? 0);
        $hari = trim($input['hari'] ?? '');
        $mulai = trim($input['jam_mulai'] ?? '');
        $selesai = trim($input['jam_selesai'] ?? '');
        $kuota = isset($input['kuota_antrian'])
            ? (int)$input['kuota_antrian'] : 20;
        $aktif = isset($input['aktif'])
            ? (int)$input['aktif'] : 1;

        $daftarHari = [
            'Senin', 'Selasa', 'Rabu',
            'Kamis', 'Jumat', 'Sabtu', 'Minggu'
        ];

        if ($idDokter <= 0 || $idPoli <= 0) {
            throw new InvalidArgumentException(
                "Dokter dan poli wajib dipilih"
            );
        }

        if (!in_array($hari, $daftarHari, true)) {
            throw new InvalidArgumentException("Hari tidak valid");
        }

        foreach ([$mulai, $selesai] as $jam) {
            if (!preg_match('/^(?:[01]\d|2[0-3]):[0-5]\d(?::[0-5]\d)?$/', $jam)) {
                throw new InvalidArgumentException("Format jam tidak valid");
            }
        }

        if (strlen($mulai) === 5) $mulai .= ':00';
        if (strlen($selesai) === 5) $selesai .= ':00';

        if ($mulai >= $selesai) {
            throw new InvalidArgumentException(
                "Jam selesai harus setelah jam mulai"
            );
        }

        if ($kuota <= 0) {
            throw new InvalidArgumentException(
                "Kuota antrean harus lebih dari 0"
            );
        }

        if (!in_array($aktif, [0, 1], true)) {
            throw new InvalidArgumentException("Status tidak valid");
        }

        return [
            "id_dokter" => $idDokter,
            "id_poli" => $idPoli,
            "hari" => $hari,
            "jam_mulai" => $mulai,
            "jam_selesai" => $selesai,
            "kuota_antrian" => $kuota,
            "aktif" => $aktif
        ];
    }

    public function handle(string $method, array $query, string $rawInput): ServiceResult {
        switch ($method) {
            case 'GET':
                $keyword = trim($query['search'] ?? '');
                $idDokter = (int)($query['id_dokter'] ?? 0);
                $idPoli = (int)($query['id_poli'] ?? 0);
                $page = max(1, (int)($query['page'] ?? 1));
                $limit = max(1, min(100, (int)($query['limit'] ?? 10)));
                $data = $this->dao->cari($keyword, $idDokter, $idPoli, $limit, ($page - 1) * $limit);
                return new ServiceResult(true, 'Data jadwal berhasil diambil', ['page'=>$page,'limit'=>$limit,'total_data_ditampilkan'=>count($data),'data'=>$data]);
            case 'POST':
                $id = $this->dao->tambah($this->validasiJadwal($this->readInput($rawInput)));
                return new ServiceResult(true,'Jadwal berhasil ditambahkan',['id_jadwal'=>$id],201);
            case 'PUT':
                $input = $this->readInput($rawInput); $id = (int)($input['id_jadwal'] ?? 0);
                if ($id <= 0) { throw new InvalidArgumentException('ID jadwal tidak valid'); }
                $this->dao->ubah($id,$this->validasiJadwal($input));
                return new ServiceResult(true,'Jadwal praktik berhasil diperbarui',['id_jadwal'=>$id]);
            case 'DELETE':
                $input = $this->readInput($rawInput); $id = (int)($input['id_jadwal'] ?? 0);
                if ($id <= 0) { throw new InvalidArgumentException('ID jadwal tidak valid'); }
                if ($this->dao->hapus($id) === 0) { throw new InvalidArgumentException('Jadwal tidak ditemukan'); }
                return new ServiceResult(true,'Jadwal praktik berhasil dihapus',['id_jadwal'=>$id]);
            default: return new ServiceResult(false,'Method tidak diizinkan',null,405);
        }
    }
}
