<?php
require_once __DIR__ . '/BaseDAO.php';
class PoliDAO extends BaseDAO {
    public function cari(string $keyword, int $limit, int $offset): array {
        $sql = 'SELECT id_poli, kode_poli, nama_poli, keterangan, aktif FROM poli';
        if ($keyword !== '') {
            $search = '%' . $keyword . '%';
            return $this->rows($sql . ' WHERE kode_poli LIKE ? OR nama_poli LIKE ? OR keterangan LIKE ? ORDER BY id_poli DESC LIMIT ? OFFSET ?',
                'sssii', [$search, $search, $search, $limit, $offset]);
        }
        return $this->rows($sql . ' ORDER BY id_poli DESC LIMIT ? OFFSET ?', 'ii', [$limit, $offset]);
    }
    public function tambah(array $data): int {
        $this->change('INSERT INTO poli (kode_poli, nama_poli, keterangan, aktif) VALUES (?, ?, ?, ?)', 'sssi', [$data['kode_poli'], $data['nama_poli'], $data['keterangan'], $data['aktif']]);
        return $this->insertId();
    }
    public function ada(int $id): bool {
        return $this->row('SELECT id_poli FROM poli WHERE id_poli = ?', 'i', [$id]) !== null;
    }
    public function ubah(int $id, array $data): int {
        return $this->change('UPDATE poli SET kode_poli = ?, nama_poli = ?, keterangan = ?, aktif = ? WHERE id_poli = ?', 'sssii', [$data['kode_poli'], $data['nama_poli'], $data['keterangan'], $data['aktif'], $id]);
    }
    public function hapus(int $id): int {
        return $this->change('DELETE FROM poli WHERE id_poli = ?', 'i', [$id]);
    }
}
