<?php
require_once __DIR__ . '/BaseDAO.php';
class DokterDAO extends BaseDAO {
    public function cari(string $keyword, int $limit, int $offset): array {
        $sql = 'SELECT id_dokter, id_pengguna, nama_dokter, no_sip, spesialisasi, aktif FROM dokter';
        if ($keyword !== '') {
            $search = '%' . $keyword . '%';
            return $this->rows($sql . ' WHERE nama_dokter LIKE ? OR no_sip LIKE ? OR spesialisasi LIKE ? ORDER BY id_dokter DESC LIMIT ? OFFSET ?',
                'sssii', [$search, $search, $search, $limit, $offset]);
        }
        return $this->rows($sql . ' ORDER BY id_dokter DESC LIMIT ? OFFSET ?', 'ii', [$limit, $offset]);
    }
    public function tambah(array $data): int {
        $this->change('INSERT INTO dokter (id_pengguna, nama_dokter, no_sip, spesialisasi, aktif) VALUES (?, ?, ?, ?, ?)', 'isssi', [$data['id_pengguna'], $data['nama_dokter'], $data['no_sip'], $data['spesialisasi'], $data['aktif']]);
        return $this->insertId();
    }
    public function ada(int $id): bool {
        return $this->row('SELECT id_dokter FROM dokter WHERE id_dokter = ?', 'i', [$id]) !== null;
    }
    public function ubah(int $id, array $data): int {
        return $this->change('UPDATE dokter SET id_pengguna = ?, nama_dokter = ?, no_sip = ?, spesialisasi = ?, aktif = ? WHERE id_dokter = ?', 'isssii', [$data['id_pengguna'], $data['nama_dokter'], $data['no_sip'], $data['spesialisasi'], $data['aktif'], $id]);
    }
    public function hapus(int $id): int {
        return $this->change('DELETE FROM dokter WHERE id_dokter = ?', 'i', [$id]);
    }
}
