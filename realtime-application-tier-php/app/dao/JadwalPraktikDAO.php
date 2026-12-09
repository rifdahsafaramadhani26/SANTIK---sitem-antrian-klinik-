<?php
require_once __DIR__ . '/BaseDAO.php';
class JadwalPraktikDAO extends BaseDAO {
    public function cari(string $keyword, int $idDokter, int $idPoli, int $limit, int $offset): array {
        $cekKuota = $this->connection()->query(
            "SHOW COLUMNS FROM `db_antrian_klinik`.`jadwal_praktik`
             LIKE 'kuota_antrean'"
        );

        if (!$cekKuota) {
            throw new RuntimeException(
                "Gagal memeriksa kolom kuota: " . $this->connection()->error
            );
        }

        // Jika kolom tersedia, ambil nilainya.
        // Jika tidak tersedia, gunakan nilai default 20.
        $kolomKuota = $cekKuota->num_rows > 0
            ? "j.kuota_antrean"
            : "20";
        $cekKuota->free();

        $sql = "SELECT
                    j.id_jadwal,
                    j.id_dokter,
                    j.id_poli,
                    d.nama_dokter,
                    p.nama_poli,
                    j.hari,
                    j.jam_mulai,
                    j.jam_selesai,
                    $kolomKuota AS kuota_antrian,
                    j.aktif
                FROM `db_antrian_klinik`.`jadwal_praktik` j
                INNER JOIN `db_antrian_klinik`.`dokter` d
                    ON j.id_dokter = d.id_dokter
                INNER JOIN `db_antrian_klinik`.`poli` p
                    ON j.id_poli = p.id_poli
                WHERE 1=1";


                $params = [];
                $types = "";

                if ($keyword !== '') {
                    $sql .= " AND (
                        d.nama_dokter LIKE ?
                        OR p.nama_poli LIKE ?
                        OR j.hari LIKE ?
                    )";

                    $search = "%$keyword%";

                    $params[] = $search;
                    $params[] = $search;
                    $params[] = $search;

                    $types .= "sss";
                }

                if ($idDokter > 0) {
                    $sql .= " AND j.id_dokter = ?";
                    $params[] = $idDokter;
                    $types .= "i";
                }

                if ($idPoli > 0) {
                    $sql .= " AND j.id_poli = ?";
                    $params[] = $idPoli;
                    $types .= "i";
                }

                $sql .= " ORDER BY j.id_jadwal DESC LIMIT ? OFFSET ?";

                $params[] = $limit;
                $params[] = $offset;
                $types .= "ii";

                $stmt = $this->connection()->prepare($sql);

        if (!$stmt) {
            throw new RuntimeException(
                "Query GET gagal: " . $this->connection()->error
            );
        }

        $stmt->bind_param($types, ...$params);
                $stmt->execute();

                $result = $stmt->get_result();
                $data = $result->fetch_all(MYSQLI_ASSOC);

                $stmt->close();
        return $data;
    }
    public function tambah(array $jadwal): int {
        $this->change('INSERT INTO `db_antrian_klinik`.`jadwal_praktik` (id_dokter,id_poli,hari,jam_mulai,jam_selesai,kuota_antrean,aktif) VALUES (?,?,?,?,?,?,?)', 'iisssii',
            [$jadwal['id_dokter'],$jadwal['id_poli'],$jadwal['hari'],$jadwal['jam_mulai'],$jadwal['jam_selesai'],$jadwal['kuota_antrian'],$jadwal['aktif']]);
        return $this->insertId();
    }
    public function ubah(int $id,array $jadwal): int {
        return $this->change('UPDATE `db_antrian_klinik`.`jadwal_praktik` SET id_dokter=?,id_poli=?,hari=?,jam_mulai=?,jam_selesai=?,kuota_antrean=?,aktif=? WHERE id_jadwal=?', 'iisssiii',
            [$jadwal['id_dokter'],$jadwal['id_poli'],$jadwal['hari'],$jadwal['jam_mulai'],$jadwal['jam_selesai'],$jadwal['kuota_antrian'],$jadwal['aktif'],$id]);
    }
    public function hapus(int $id): int {
        return $this->change('DELETE FROM jadwal_praktik WHERE id_jadwal=?','i',[$id]);
    }
}
