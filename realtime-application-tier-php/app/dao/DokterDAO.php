<?php
require_once __DIR__ . '/BaseDAO.php';

class DokterDAO extends BaseDAO {

    public function cari(string $keyword, int $limit, int $offset): array {
        $sql = 'SELECT id_dokter, id_pengguna, nama_dokter, no_sip, spesialisasi, aktif FROM dokter';

        if ($keyword !== '') {
            $search = '%' . $keyword . '%';

            return $this->rows(
                $sql . ' WHERE nama_dokter LIKE ? OR no_sip LIKE ? OR spesialisasi LIKE ? ORDER BY id_dokter DESC LIMIT ? OFFSET ?',
                'sssii',
                [$search, $search, $search, $limit, $offset]
            );
        }

        return $this->rows(
            $sql . ' ORDER BY id_dokter DESC LIMIT ? OFFSET ?',
            'ii',
            [$limit, $offset]
        );
    }

    public function tambah(array $data): int {
        $this->change(
            'INSERT INTO dokter (id_pengguna, nama_dokter, no_sip, spesialisasi, aktif) VALUES (?, ?, ?, ?, ?)',
            'isssi',
            [
                $data['id_pengguna'],
                $data['nama_dokter'],
                $data['no_sip'],
                $data['spesialisasi'],
                $data['aktif']
            ]
        );

        return $this->insertId();
    }

    public function ada(int $id): bool {
        return $this->row(
            'SELECT id_dokter FROM dokter WHERE id_dokter = ?',
            'i',
            [$id]
        ) !== null;
    }

    public function ubah(int $id, array $data): int {
        return $this->change(
            'UPDATE dokter SET id_pengguna = ?, nama_dokter = ?, no_sip = ?, spesialisasi = ?, aktif = ? WHERE id_dokter = ?',
            'isssii',
            [
                $data['id_pengguna'],
                $data['nama_dokter'],
                $data['no_sip'],
                $data['spesialisasi'],
                $data['aktif'],
                $id
            ]
        );
    }

    // Menghapus dokter secara permanen
    // Dokter yang memiliki riwayat tidak dapat dihapus
    public function hapus(int $id): int {

        $this->beginTransaction();

        try {

            // Memastikan dokter tersedia
            if (!$this->ada($id)) {
                throw new RuntimeException(
                    'Data dokter tidak ditemukan.'
                );
            }

            // Menghapus jadwal praktik dokter
            // Jika jadwal memiliki riwayat terkait,
            // database akan menolak penghapusan.
            $this->change(
                'DELETE FROM jadwal_praktik WHERE id_dokter = ?',
                'i',
                [$id]
            );

            // Menghapus data dokter secara permanen
            $hasil = $this->change(
                'DELETE FROM dokter WHERE id_dokter = ?',
                'i',
                [$id]
            );

            // Menyimpan transaksi jika semua berhasil
            $this->commit();

            return $hasil;

        } catch (Throwable $e) {

            // Membatalkan seluruh penghapusan jika gagal
            $this->rollback();

            // Menampilkan pesan khusus jika terhalang relasi
            if (
                stripos($e->getMessage(), 'foreign key constraint') !== false
            ) {
                throw new RuntimeException(
                    'Dokter tidak dapat dihapus karena masih memiliki riwayat kunjungan atau pemeriksaan.'
                );
            }

            throw $e;
        }
    }

    // Memeriksa apakah ID pengguna tersedia
    public function penggunaAda(int $id): bool {
        return $this->row(
            'SELECT id_pengguna FROM pengguna WHERE id_pengguna = ? LIMIT 1',
            'i',
            [$id]
        ) !== null;
    }

    // Memeriksa apakah ID pengguna sudah digunakan dokter lain
    public function penggunaSudahDipakai(
        int $id,
        ?int $kecualiDokter = null
    ): bool {

        $sql = 'SELECT id_dokter FROM dokter WHERE id_pengguna = ?';
        $params = [$id];
        $types = 'i';

        if ($kecualiDokter !== null) {
            $sql .= ' AND id_dokter <> ?';
            $params[] = $kecualiDokter;
            $types .= 'i';
        }

        return $this->row(
            $sql,
            $types,
            $params
        ) !== null;
    }
}
