<?php
require_once __DIR__ . '/../dao/PoliDAO.php';
require_once __DIR__ . '/../core/ServiceResult.php';

class PoliService {
    public function __construct(private PoliDAO $dao) {}

    private function readInput(string $rawInput): array {
        $input = json_decode($rawInput, true);
        if (!is_array($input) || json_last_error() !== JSON_ERROR_NONE) {
            throw new InvalidArgumentException("Format JSON tidak valid");
        }
        return $input;
    }

    public function validasiPoli($input) {

        $kode = trim($input['kode_poli'] ?? '');
        $nama = trim($input['nama_poli'] ?? '');
        $keterangan = trim($input['keterangan'] ?? '');
        $aktif = isset($input['aktif']) ? (int)$input['aktif'] : 1;

        if ($kode === '') {
            throw new InvalidArgumentException("Kode poli wajib diisi");
        }

        if ($nama === '') {
            throw new InvalidArgumentException("Nama poli wajib diisi");
        }

        if (!in_array($aktif, [0, 1], true)) {
            throw new InvalidArgumentException("Status aktif harus 0 atau 1");
        }

        return [
            "kode_poli" => $kode,
            "nama_poli" => $nama,
            "keterangan" => $keterangan !== '' ? $keterangan : null,
            "aktif" => $aktif
        ];
    }

    public function handle(string $method, array $query, string $rawInput): ServiceResult {
        switch ($method) {
            case 'GET':
                $keyword = trim($query['search'] ?? '');
                $limit = max(1, min((int)($query['limit'] ?? 50), 10000));
                $page = max(1, (int)($query['page'] ?? 1));
                $data = $this->dao->cari($keyword, $limit, ($page - 1) * $limit);
                return ServiceResult::raw(['status' => true, 'message' => 'Data poli berhasil diambil',
                    'page' => $page, 'limit' => $limit, 'total_data_ditampilkan' => count($data), 'data' => $data]);
            case 'POST':
                $data = $this->validasiPoli($this->readInput($rawInput));
                $id = $this->dao->tambah($data);
                return new ServiceResult(true, 'Poli berhasil ditambahkan', ['id_poli' => $id, 'nama_poli' => $data['nama_poli']], 201);
            case 'PUT':
                $input = $this->readInput($rawInput);
                $id = (int)($input['id_poli'] ?? 0);
                if ($id <= 0) { throw new InvalidArgumentException('ID poli tidak valid'); }
                $data = $this->validasiPoli($input);
                if ($this->dao->ubah($id, $data) === 0 && !$this->dao->ada($id)) {
                    throw new InvalidArgumentException('Data poli tidak ditemukan');
                }
                return new ServiceResult(true, 'Data poli berhasil diperbarui', ['id_poli' => $id, 'nama_poli' => $data['nama_poli']]);
            case 'DELETE':
                $input = $this->readInput($rawInput);
                $id = (int)($input['id_poli'] ?? 0);
                if ($id <= 0) { throw new InvalidArgumentException('ID poli tidak valid'); }
                if ($this->dao->hapus($id) === 0) { throw new InvalidArgumentException('Data poli tidak ditemukan'); }
                return new ServiceResult(true, 'Data poli berhasil dihapus', ['id_poli' => $id]);
            default: return new ServiceResult(false, 'Method tidak diizinkan', null, 405);
        }
    }
}
