<?php
require_once __DIR__ . "/BaseDAO.php";
class KunjunganDAO extends BaseDAO {
    public function cariJadwal($idPoli, $idDokter): array {
        $sql = "SELECT
                            j.id_jadwal,
                            j.id_dokter,
                            j.id_poli,
                            d.nama_dokter,
                            p.nama_poli,
                            j.hari,
                            j.jam_mulai,
                            j.jam_selesai,
                            j.kuota_antrean,
                            j.aktif
                        FROM jadwal_praktik j
                        INNER JOIN dokter d
                            ON j.id_dokter = d.id_dokter
                        INNER JOIN poli p
                            ON j.id_poli = p.id_poli
                        WHERE j.aktif = 1";

                $params = [];
                $types = "";

                if ($idPoli > 0) {
                    $sql .= " AND j.id_poli = ?";
                    $params[] = $idPoli;
                    $types .= "i";
                }

                if ($idDokter > 0) {
                    $sql .= " AND j.id_dokter = ?";
                    $params[] = $idDokter;
                    $types .= "i";
                }

                $sql .= " ORDER BY
                            FIELD(j.hari,
                            'Senin','Selasa','Rabu','Kamis',
                            'Jumat','Sabtu','Minggu'),
                            j.jam_mulai";

                $stmt = $this->connection()->prepare($sql);

                if (!$stmt) {
                    throw new Exception($this->connection()->error);
                }

                if (!empty($params)) {
                    $stmt->bind_param($types, ...$params);
                }

                $stmt->execute();

                $result = $stmt->get_result()->fetch_all(MYSQLI_ASSOC);

                $stmt->close();
        return $result;
    }

    public function riwayatKunjungan($idPasien): array {
        $sql = "SELECT
                        k.id_kunjungan,
                        k.id_pasien,
                        k.id_jadwal,
                        k.tanggal_kunjungan,
                        k.waktu_daftar,
                        k.keluhan_singkat,
                        k.status_kunjungan,
                        d.nama_dokter,
                        p.nama_poli,
                        j.hari,
                        j.jam_mulai,
                        j.jam_selesai
                    FROM kunjungan k
                    INNER JOIN jadwal_praktik j
                        ON k.id_jadwal = j.id_jadwal
                    INNER JOIN dokter d
                        ON j.id_dokter = d.id_dokter
                    INNER JOIN poli p
                        ON j.id_poli = p.id_poli";

            // Tambahkan filter jika pasien tertentu dipilih.
            if ($idPasien > 0) {
                $sql .= " WHERE k.id_pasien = ?";
            }

            $sql .= " ORDER BY
                        k.tanggal_kunjungan DESC,
                        k.waktu_daftar DESC";

            $stmt = $this->connection()->prepare($sql);

            if (!$stmt) {
                throw new Exception($this->connection()->error);
            }

            if ($idPasien > 0) {
                $stmt->bind_param("i", $idPasien);
            }

            $stmt->execute();

            $result = $stmt->get_result()->fetch_all(MYSQLI_ASSOC);

            $stmt->close();
        return $result;
    }

    public function daftarPoli(): array {
        return $this->rows("SELECT id_poli, nama_poli
                        FROM poli
                        ORDER BY nama_poli");
    }

    public function dokterBerdasarkanPoli($idPoli): array {
        return $this->rows("SELECT DISTINCT d.id_dokter, d.nama_dokter
                        FROM dokter d
                        INNER JOIN jadwal_praktik j
                            ON d.id_dokter = j.id_dokter
                        WHERE j.id_poli = ?
                          AND j.aktif = 1
                        ORDER BY d.nama_dokter", "i", [$idPoli]);
    }

    public function cariPasien($idPasien): ?array {
        return $this->row("SELECT id_pasien FROM pasien WHERE id_pasien = ?", "i", [$idPasien]);
    }

    public function cariJadwalAktif($idJadwal): ?array {
        return $this->row("SELECT id_jadwal, hari, kuota_antrean
                        FROM jadwal_praktik
                        WHERE id_jadwal = ? AND aktif = 1", "i", [$idJadwal]);
    }

    public function cekKunjunganGanda($idPasien, $idJadwal, $tanggal): ?array {
        return $this->row("SELECT id_kunjungan
                        FROM kunjungan
                        WHERE id_pasien = ?
                          AND id_jadwal = ?
                          AND tanggal_kunjungan = ?
                          AND status_kunjungan = 'Terdaftar'", "iis", [$idPasien, $idJadwal, $tanggal]);
    }

    public function hitungPendaftar($idJadwal, $tanggal): ?array {
        return $this->row("SELECT COUNT(*) AS total
                        FROM kunjungan
                        WHERE id_jadwal = ?
                          AND tanggal_kunjungan = ?
                          AND status_kunjungan = 'Terdaftar'", "is", [$idJadwal, $tanggal]);
    }

    public function tambahKunjungan($idPasien, $idJadwal, $tanggal, $keluhan): int {
        return $this->change("INSERT INTO kunjungan
                        (id_pasien, id_jadwal, tanggal_kunjungan,
                         keluhan_singkat, status_kunjungan)
                        VALUES (?, ?, ?, ?, 'Terdaftar')", "iiss", [$idPasien, $idJadwal, $tanggal, $keluhan]);
    }

    public function batalkanMilikPasien($idKunjungan, $idPasienLogin): int {
        return $this->change("UPDATE kunjungan
                            SET status_kunjungan = 'Dibatalkan'
                            WHERE id_kunjungan = ?
                              AND id_pasien = ?
                              AND status_kunjungan = 'Terdaftar'", "ii", [$idKunjungan, $idPasienLogin]);
    }

    public function batalkanKunjungan($idKunjungan): int {
        return $this->change("UPDATE kunjungan
                            SET status_kunjungan = 'Dibatalkan'
                            WHERE id_kunjungan = ?
                              AND status_kunjungan = 'Terdaftar'", "i", [$idKunjungan]);
    }
}
