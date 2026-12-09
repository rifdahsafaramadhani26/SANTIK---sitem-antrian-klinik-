<?php
require_once __DIR__ . '/../dao/PasienDAO.php';
require_once __DIR__ . '/../core/ServiceExceptions.php';

class PasienService {
    private PasienDAO $dao;

    public function __construct(PasienDAO $dao) {
        $this->dao = $dao;
    }

    public static function validasiPasien(array $input): array {
        $nama = trim($input['nama_pasien'] ?? '');
        $tanggalLahir = trim($input['tanggal_lahir'] ?? '');
        $jenisKelamin = trim($input['jenis_kelamin'] ?? '');
        $noTelepon = trim($input['no_telepon'] ?? '');
        $alamat = trim($input['alamat'] ?? '');

        if ($nama === '') {
            throw new InvalidArgumentException('Nama pasien wajib diisi');
        }
        if (mb_strlen($nama, 'UTF-8') > 100) {
            throw new InvalidArgumentException('Nama maksimal 100 karakter');
        }
        if ($tanggalLahir !== '') {
            $tanggal = DateTime::createFromFormat('!Y-m-d', $tanggalLahir);
            if (!$tanggal || $tanggal->format('Y-m-d') !== $tanggalLahir) {
                throw new InvalidArgumentException('Format tanggal harus YYYY-MM-DD');
            }
        } else {
            $tanggalLahir = null;
        }
        if ($jenisKelamin !== '' && !in_array($jenisKelamin, ['L', 'P'], true)) {
            throw new InvalidArgumentException('Jenis kelamin harus L atau P');
        }
        $jenisKelamin = $jenisKelamin === '' ? null : $jenisKelamin;
        $noTelepon = $noTelepon === '' ? null : $noTelepon;
        if ($noTelepon !== null && strlen($noTelepon) > 20) {
            throw new InvalidArgumentException('Nomor telepon maksimal 20 karakter');
        }
        $alamat = $alamat === '' ? null : $alamat;
        return ['nama_pasien' => $nama, 'tanggal_lahir' => $tanggalLahir,
            'jenis_kelamin' => $jenisKelamin, 'no_telepon' => $noTelepon, 'alamat' => $alamat];
    }

    private function validasiId(array $input): int {
        $id = (int) ($input['id_pasien'] ?? 0);
        if ($id <= 0) {
            throw new InvalidArgumentException('ID pasien tidak valid');
        }
        return $id;
    }

    public function daftar(array $query): array {
        $keyword = trim($query['search'] ?? '');
        $limit = max(1, min((int) ($query['limit'] ?? 50), 10000));
        $page = max(1, (int) ($query['page'] ?? 1));
        $data = $this->dao->cari($keyword, $limit, ($page - 1) * $limit);
        return ['page' => $page, 'limit' => $limit,
            'total_data_ditampilkan' => count($data), 'data' => $data];
    }

    public function tambah(array $input): array {
        $pasien = self::validasiPasien($input);
        return $this->dao->transaksi(function () use ($pasien) {
            $nomorSementara = 'TMP-' . bin2hex(random_bytes(12));
            $id = $this->dao->tambah($pasien, $nomorSementara);
            $nomor = 'RM-' . $id;
            $this->dao->ubahNomorRekamMedis($id, $nomor);
            return ['id_pasien' => $id, 'no_rekam_medis' => $nomor,
                'nama_pasien' => $pasien['nama_pasien']];
        });
    }

    public function ubah(array $input): array {
        $id = $this->validasiId($input);
        $pasien = self::validasiPasien($input);
        return $this->dao->transaksi(function () use ($id, $pasien) {
            if (!$this->dao->ada($id)) {
                throw new InvalidArgumentException('Data pasien tidak ditemukan');
            }
            $this->dao->ubah($id, $pasien);
            return ['id_pasien' => $id] + $pasien;
        });
    }

    public function hapus(array $input): array {
        $id = $this->validasiId($input);
        return $this->dao->transaksi(function () use ($id) {
            if (!$this->dao->ada($id)) {
                throw new InvalidArgumentException('Data pasien tidak ditemukan');
            }

            if ($this->dao->memilikiKunjungan($id)) {
                throw new ResourceConflictException(
                    'Data pasien tidak dapat dihapus karena sudah memiliki riwayat kunjungan. ' .
                    'Riwayat medis tetap harus disimpan. Jika pasien tidak lagi aktif, ' .
                    'data dapat dipertahankan dan fitur penonaktifan dibuat terpisah.'
                );
            }

            try {
                $this->dao->hapus($id);
            } catch (mysqli_sql_exception $e) {
                // Fallback for any other table that still references this patient.
                if ((int) $e->getCode() === 1451) {
                    throw new ResourceConflictException(
                        'Data pasien tidak dapat dihapus karena masih terhubung dengan data kunjungan atau riwayat pelayanan.'
                    );
                }
                throw $e;
            }

            return ['id_pasien' => $id];
        });
    }
}

// Pertahankan fungsi lama jika dipanggil oleh kode lain.
function validasiPasien($input) {
    return PasienService::validasiPasien($input);
}
