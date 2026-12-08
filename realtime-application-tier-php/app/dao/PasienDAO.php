<?php
require_once __DIR__ . '/../core/Model.php';

class PasienDAO {
    private mysqli $conn;

    public function __construct(?mysqli $conn = null) {
        $this->conn = $conn ?? Model::connection();
        $this->conn->set_charset('utf8mb4');
    }

    public function transaksi(callable $proses) {
        $this->conn->begin_transaction();
        try {
            $hasil = $proses();
            $this->conn->commit();
            return $hasil;
        } catch (Throwable $e) {
            $this->conn->rollback();
            throw $e;
        }
    }

    public function cari(string $keyword, int $limit, int $offset): array {
        $sql = 'SELECT id_pasien, no_rekam_medis, nama_pasien,
                       tanggal_lahir, jenis_kelamin, no_telepon, alamat FROM pasien';
        if ($keyword !== '') {
            $sql .= ' WHERE nama_pasien LIKE ? OR no_rekam_medis LIKE ?';
            $sql .= ' ORDER BY id_pasien DESC LIMIT ? OFFSET ?';
            $stmt = $this->conn->prepare($sql);
            $search = '%' . $keyword . '%';
            $stmt->bind_param('ssii', $search, $search, $limit, $offset);
        } else {
            $sql .= ' ORDER BY id_pasien DESC LIMIT ? OFFSET ?';
            $stmt = $this->conn->prepare($sql);
            $stmt->bind_param('ii', $limit, $offset);
        }
        try {
            $stmt->execute();
            return $stmt->get_result()->fetch_all(MYSQLI_ASSOC);
        } finally {
            $stmt->close();
        }
    }

    public function tambah(array $pasien, string $nomorSementara): int {
        $stmt = $this->conn->prepare('INSERT INTO pasien
            (no_rekam_medis, nama_pasien, tanggal_lahir, jenis_kelamin, no_telepon, alamat)
            VALUES (?, ?, ?, ?, ?, ?)');
        try {
            $stmt->bind_param('ssssss', $nomorSementara, $pasien['nama_pasien'],
                $pasien['tanggal_lahir'], $pasien['jenis_kelamin'], $pasien['no_telepon'], $pasien['alamat']);
            $stmt->execute();
            return (int) $this->conn->insert_id;
        } finally {
            $stmt->close();
        }
    }

    public function ubahNomorRekamMedis(int $id, string $nomor): void {
        $stmt = $this->conn->prepare('UPDATE pasien SET no_rekam_medis = ? WHERE id_pasien = ?');
        try {
            $stmt->bind_param('si', $nomor, $id);
            $stmt->execute();
        } finally {
            $stmt->close();
        }
    }

    public function ada(int $id): bool {
        $stmt = $this->conn->prepare('SELECT id_pasien FROM pasien WHERE id_pasien = ?');
        try {
            $stmt->bind_param('i', $id);
            $stmt->execute();
            return $stmt->get_result()->num_rows > 0;
        } finally {
            $stmt->close();
        }
    }

    public function ubah(int $id, array $pasien): void {
        $stmt = $this->conn->prepare('UPDATE pasien SET nama_pasien = ?, tanggal_lahir = ?,
            jenis_kelamin = ?, no_telepon = ?, alamat = ? WHERE id_pasien = ?');
        try {
            $stmt->bind_param('sssssi', $pasien['nama_pasien'], $pasien['tanggal_lahir'],
                $pasien['jenis_kelamin'], $pasien['no_telepon'], $pasien['alamat'], $id);
            $stmt->execute();
        } finally {
            $stmt->close();
        }
    }

    public function memilikiKunjungan(int $id): bool {
        $stmt = $this->conn->prepare(
            'SELECT 1 FROM kunjungan WHERE id_pasien = ? LIMIT 1'
        );
        try {
            $stmt->bind_param('i', $id);
            $stmt->execute();
            return $stmt->get_result()->num_rows > 0;
        } finally {
            $stmt->close();
        }
    }

    public function hapus(int $id): void {
        $stmt = $this->conn->prepare('DELETE FROM pasien WHERE id_pasien = ?');
        try {
            $stmt->bind_param('i', $id);
            $stmt->execute();
        } finally {
            $stmt->close();
        }
    }
}
