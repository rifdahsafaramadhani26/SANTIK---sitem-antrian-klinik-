<?php
require_once __DIR__ . '/../dao/DokterDAO.php';
require_once __DIR__ . '/../core/ServiceResult.php';

class DokterService {

    public function __construct(private DokterDAO $dao) {}

    private function readInput(string $rawInput): array {
        $input = json_decode($rawInput, true);

        if (!is_array($input) || json_last_error() !== JSON_ERROR_NONE) {
            throw new InvalidArgumentException("Format JSON tidak valid");
        }

        return $input;
    }

    public function validasiDokter($input): array {

        $idPengguna = $input['id_pengguna'] ?? null;
        $nama = trim($input['nama_dokter'] ?? '');
        $noSip = trim($input['no_sip'] ?? '');
        $spesialisasi = trim($input['spesialisasi'] ?? '');
        $aktif = isset($input['aktif']) ? (int)$input['aktif'] : 1;

        if ($nama === '') {
            throw new InvalidArgumentException("Nama dokter wajib diisi");
        }

        if (mb_strlen($nama, 'UTF-8') > 100) {
            throw new InvalidArgumentException("Nama dokter maksimal 100 karakter");
        }

        if ($noSip !== '' && mb_strlen($noSip, 'UTF-8') > 50) {
            throw new InvalidArgumentException("Nomor SIP maksimal 50 karakter");
        }

        if ($spesialisasi !== '' && mb_strlen($spesialisasi, 'UTF-8') > 100) {
            throw new InvalidArgumentException("Spesialisasi maksimal 100 karakter");
        }

        // ID Pengguna boleh menggunakan angka bebas
        // Tidak perlu terdaftar di tabel pengguna
        if ($idPengguna !== null && $idPengguna !== '') {

            if (!filter_var($idPengguna, FILTER_VALIDATE_INT) || (int)$idPengguna <= 0) {
                throw new InvalidArgumentException("ID pengguna tidak valid");
            }

            $idPengguna = (int)$idPengguna;

        } else {
            $idPengguna = null;
        }

        if (!in_array($aktif, [0, 1], true)) {
            throw new InvalidArgumentException("Status aktif harus 0 atau 1");
        }

        return [
            "id_pengguna" => $idPengguna,
            "nama_dokter" => $nama,
            "no_sip" => $noSip !== '' ? $noSip : null,
            "spesialisasi" => $spesialisasi !== '' ? $spesialisasi : null,
            "aktif" => $aktif
        ];
    }

    public function handle(string $method, array $query, string $rawInput): ServiceResult {

        switch ($method) {

            case 'GET':

                $keyword = trim($query['search'] ?? '');
                $limit = max(1, min((int)($query['limit'] ?? 50), 10000));
                $page = max(1, (int)($query['page'] ?? 1));

                $data = $this->dao->cari(
                    $keyword,
                    $limit,
                    ($page - 1) * $limit
                );

                return ServiceResult::raw([
                    'status' => true,
                    'message' => 'Data dokter berhasil diambil',
                    'page' => $page,
                    'limit' => $limit,
                    'total_data_ditampilkan' => count($data),
                    'data' => $data
                ]);

            case 'POST':

                $data = $this->validasiDokter(
                    $this->readInput($rawInput)
                );

                $id = $this->dao->tambah($data);

                return new ServiceResult(
                    true,
                    'Dokter berhasil ditambahkan',
                    [
                        'id_dokter' => $id,
                        'nama_dokter' => $data['nama_dokter']
                    ],
                    201
                );

            case 'PUT':

                $input = $this->readInput($rawInput);

                $id = (int)($input['id_dokter'] ?? 0);

                if ($id <= 0) {
                    throw new InvalidArgumentException('ID dokter tidak valid');
                }

                $data = $this->validasiDokter($input);

                if (
                    $this->dao->ubah($id, $data) === 0
                    && !$this->dao->ada($id)
                ) {
                    throw new InvalidArgumentException('Data dokter tidak ditemukan');
                }

                return new ServiceResult(
                    true,
                    'Data dokter berhasil diperbarui',
                    [
                        'id_dokter' => $id,
                        'nama_dokter' => $data['nama_dokter']
                    ]
                );

            case 'DELETE':

                $input = $this->readInput($rawInput);

                $id = (int)($input['id_dokter'] ?? 0);

                if ($id <= 0) {
                    throw new InvalidArgumentException('ID dokter tidak valid');
                }

                if ($this->dao->hapus($id) === 0) {
                    throw new InvalidArgumentException('Data dokter tidak ditemukan');
                }

                return new ServiceResult(
                    true,
                    'Data dokter berhasil dihapus',
                    ['id_dokter' => $id]
                );

            default:

                return new ServiceResult(
                    false,
                    'Method tidak diizinkan',
                    null,
                    405
                );
        }
    }
}
