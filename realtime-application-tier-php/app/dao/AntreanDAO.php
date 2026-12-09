<?php
require_once __DIR__ . "/BaseDAO.php";
require_once __DIR__ . "/../core/ServiceExceptions.php";
class AntreanDAO extends BaseDAO {
    public function cariAntreanDanCalon($action, $tanggal, $idPoli): array {
        $sql = "SELECT
                        k.id_kunjungan,
                        k.id_pasien,
                        k.id_jadwal,
                        k.tanggal_kunjungan,
                        k.waktu_daftar,
                        k.status_kunjungan,
                        j.id_poli,
                        p.nama_poli,
                        j.id_dokter,
                        d.nama_dokter";

            if ($action === "daftar") {

                $sql .= ",
                        a.id_antrean,
                        a.id_status,
                        a.nomor_antrean,
                        a.urutan_antrean,
                        a.waktu_dipanggil,
                        a.jumlah_panggilan,
                        a.catatan_petugas,
                        s.kode_status,
                        s.nama_status";
            }

            $sql .= " FROM kunjungan k
                      INNER JOIN jadwal_praktik j
                          ON k.id_jadwal = j.id_jadwal
                      INNER JOIN poli p
                          ON j.id_poli = p.id_poli
                      INNER JOIN dokter d
                          ON j.id_dokter = d.id_dokter";

            // =====================================
            // GET DAFTAR ANTREAN
            // =====================================

            if ($action === "daftar") {

                $sql .= " INNER JOIN antrean a
                              ON k.id_kunjungan = a.id_kunjungan
                          INNER JOIN status_antrean s
                              ON a.id_status = s.id_status
                          WHERE 1 = 1";

            } else {

                // =====================================
                // KUNJUNGAN YANG BELUM MEMILIKI ANTREAN
                // =====================================

                $sql .= " LEFT JOIN antrean a
                              ON k.id_kunjungan = a.id_kunjungan
                          WHERE a.id_antrean IS NULL
                            AND k.status_kunjungan = 'Terdaftar'";
            }

            $params = [];

            $types = "";

            // =====================================
            // FILTER BERDASARKAN TANGGAL
            // =====================================

            if ($tanggal !== "") {

                $sql .= " AND k.tanggal_kunjungan = ?";

                $params[] = $tanggal;

                $types .= "s";
            }

            // =====================================
            // FILTER BERDASARKAN POLI
            // =====================================

            if ($idPoli > 0) {

                $sql .= " AND j.id_poli = ?";

                $params[] = $idPoli;

                $types .= "i";
            }

            // =====================================
            // URUTKAN DATA
            // =====================================

            if ($action === "daftar") {

                $sql .= " ORDER BY
                            k.tanggal_kunjungan DESC,
                            j.id_poli,
                            a.urutan_antrean,
                            a.id_antrean";

            } else {

                $sql .= " ORDER BY
                            k.tanggal_kunjungan DESC,
                            k.waktu_daftar,
                            k.id_kunjungan";
            }

            // Batasi jumlah data yang ditampilkan.
            $sql .= " LIMIT 200";

            $stmt = $this->connection()->prepare($sql);

            if ($params) {

                $stmt->bind_param(
                    $types,
                    ...$params
                );
            }

            $stmt->execute();

            $data = $stmt
                ->get_result()
                ->fetch_all(MYSQLI_ASSOC);

            $stmt->close();
        return $data;
    }

    public function daftarStatus(): array {
        return $this->rows("SELECT
                        id_status,
                        kode_status,
                        nama_status,
                        keterangan
                     FROM status_antrean
                     ORDER BY id_status");
    }

    public function daftarPoli(): array {
        return $this->rows("SELECT
                        id_poli,
                        nama_poli
                     FROM poli
                     ORDER BY nama_poli");
    }

    public function poliKunjungan($idKunjungan): ?array {
        return $this->row("SELECT j.id_poli
                 FROM kunjungan k
                 INNER JOIN jadwal_praktik j
                     ON k.id_jadwal = j.id_jadwal
                 WHERE k.id_kunjungan = ?", "i", [$idKunjungan]);
    }

    public function kunciPoli($idPoli): ?array {
        return $this->row("SELECT id_poli
                     FROM poli
                     WHERE id_poli = ?
                     FOR UPDATE", "i", [$idPoli]);
    }

    public function kunciKunjunganDanPoli($idKunjungan): ?array {
        return $this->row("SELECT
                        k.tanggal_kunjungan,
                        k.status_kunjungan,
                        j.id_poli
                     FROM kunjungan k
                     INNER JOIN jadwal_praktik j
                         ON k.id_jadwal = j.id_jadwal
                     WHERE k.id_kunjungan = ?
                     FOR UPDATE", "i", [$idKunjungan]);
    }

    public function antreanKunjungan($idKunjungan): ?array {
        return $this->row("SELECT id_antrean
                     FROM antrean
                     WHERE id_kunjungan = ?", "i", [$idKunjungan]);
    }

    public function statusMenunggu(): ?array {
        return $this->row("SELECT id_status
                     FROM status_antrean
                     WHERE kode_status = 'MENUNGGU'", '', []);
    }

    public function urutanTerakhir($idPoli, $tanggal): ?array {
        return $this->row("SELECT
                        COALESCE(MAX(a.urutan_antrean), 0)
                            AS terakhir
                     FROM antrean a
                     INNER JOIN kunjungan k
                         ON a.id_kunjungan = k.id_kunjungan
                     INNER JOIN jadwal_praktik j
                         ON k.id_jadwal = j.id_jadwal
                     WHERE j.id_poli = ?
                       AND k.tanggal_kunjungan = ?", "is", [$idPoli, $tanggal]);
    }

    public function cariNomorAntrean($nomor): ?array {
        return $this->row("SELECT id_antrean
                     FROM antrean
                     WHERE nomor_antrean = ?
                     LIMIT 1", "s", [$nomor]);
    }

    public function tambahAntrean($idKunjungan, $idStatus, $nomor, $urutan): int {
        return $this->change("INSERT INTO antrean (
                        id_kunjungan,
                        id_status,
                        nomor_antrean,
                        urutan_antrean,
                        jumlah_panggilan
                     )
                     VALUES (?, ?, ?, ?, 0)", "iisi", [$idKunjungan, $idStatus, $nomor, $urutan]);
    }

    public function kunjunganAntrean($idAntrean): ?array {
        return $this->row("SELECT id_kunjungan
                 FROM antrean
                 WHERE id_antrean = ?", "i", [$idAntrean]);
    }

    public function kunciKunjungan($idKunjungan): ?array {
        return $this->row("SELECT
                        tanggal_kunjungan,
                        status_kunjungan
                     FROM kunjungan
                     WHERE id_kunjungan = ?
                     FOR UPDATE", "i", [$idKunjungan]);
    }

    public function kunciAntrean($idAntrean, $idKunjungan): ?array {
        return $this->row("SELECT
                        id_antrean,
                        id_status,
                        nomor_antrean
                     FROM antrean
                     WHERE id_antrean = ?
                       AND id_kunjungan = ?
                     FOR UPDATE", "ii", [$idAntrean, $idKunjungan]);
    }

    public function petaStatus(): array {
        return $this->rows("SELECT id_status, kode_status
                     FROM status_antrean");
    }

    public function ubahAntrean($idStatusBaru, $waktu, $catatan, $tambahPanggilan, $idAntrean): int {
        return $this->change("UPDATE antrean
                     SET id_status = ?,
                         waktu_dipanggil =
                            COALESCE(?, waktu_dipanggil),
                         catatan_petugas =
                            COALESCE(?, catatan_petugas),
                         jumlah_panggilan =
                            COALESCE(jumlah_panggilan, 0) + ?
                     WHERE id_antrean = ?", "issii", [$idStatusBaru, $waktu, $catatan, $tambahPanggilan, $idAntrean]);
    }

    public function batalkanKunjungan($idKunjungan): int {
        return $this->change("UPDATE kunjungan
                         SET status_kunjungan = 'Dibatalkan'
                         WHERE id_kunjungan = ?
                           AND status_kunjungan = 'Terdaftar'", "i", [$idKunjungan]);
    }

    public function ambilAntrean($idAntrean): ?array {
        return $this->row("SELECT *
                     FROM antrean
                     WHERE id_antrean = ?", "i", [$idAntrean]);
    }
}
