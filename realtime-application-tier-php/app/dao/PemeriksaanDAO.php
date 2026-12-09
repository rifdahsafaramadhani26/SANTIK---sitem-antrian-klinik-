<?php
require_once __DIR__ . "/BaseDAO.php";
require_once __DIR__ . "/../core/ServiceExceptions.php";
class PemeriksaanDAO extends BaseDAO {
    public function daftarPemeriksaan($action, $tanggal, $idDokter, $aksesUji): array {
        $sql = $this->queryDasarPemeriksaan() . "
                WHERE (j.id_dokter = ? OR ? = 1)
                  AND (
                      pm.id_dokter IS NULL
                      OR pm.id_dokter = j.id_dokter
                  )
            ";

            $types = "ii";

            $params = [
                $idDokter,
                (int)$aksesUji
            ];

            // ======================================
            // DAFTAR PASIEN DIPANGGIL
            // ======================================

            if ($action !== "riwayat") {

                $sql .= "
                    AND sa.kode_status IN (
                        'DIPANGGIL',
                        'DIPERIKSA'
                    )

                    AND k.status_kunjungan = 'Terdaftar'
                ";

            } else {

                // RIWAYAT PEMERIKSAAN

                $sql .= "
                    AND pm.id_pemeriksaan IS NOT NULL
                ";
            }

            if (
                $tanggal !== "" &&
                $tanggal !== "semua"
            ) {

                $sql .= "
                    AND k.tanggal_kunjungan = ?
                ";

                $types .= "s";

                $params[] = $tanggal;
            }

            if ($action === "riwayat") {

                $sql .= "
                    ORDER BY
                        pm.waktu_mulai DESC,
                        pm.id_pemeriksaan DESC

                    LIMIT 200
                ";

            } else {

                $sql .= "
                    ORDER BY
                        a.waktu_dipanggil ASC,
                        a.id_antrean ASC

                    LIMIT 200
                ";
            }

            $data = $this->rows(
                $sql,
                $types,
                $params
            );


        return $data;
    }

    public function cariAntreanPemeriksaan($idPemeriksaan, $idDokter, $aksesUji): array {
        return $this->rows("
                        SELECT id_antrean
                        FROM pemeriksaan

                        WHERE id_pemeriksaan = ?
                          AND (id_dokter = ? OR ? = 1)
                        ", "iii", [$idPemeriksaan, $idDokter, $aksesUji]);
    }

    public function cariDokterLogin($idPengguna): array {
        return $this->rows("
                SELECT
                    d.id_dokter,
                    d.nama_dokter

                FROM dokter d

                INNER JOIN pengguna u
                    ON d.id_pengguna = u.id_pengguna

                INNER JOIN role r
                    ON u.id_role = r.id_role

                WHERE d.id_pengguna = ?
                  AND d.aktif = 1
                  AND u.aktif = 1
                  AND r.aktif = 1
                  AND UPPER(r.nama_role) = 'DOKTER'

                LIMIT 2
                ", "i", [$idPengguna]);
    }

    public function cariAkunUji($idUji): array {
        return $this->rows("SELECT id_pengguna FROM pengguna
                 WHERE id_pengguna = ? AND LOWER(username) = 'dokter_coba' AND aktif = 1", "i", [$idUji]);
    }

    public function tambahPemeriksaan($idAntrean, $idDokter, $waktu): int {
        return $this->change("
                        INSERT INTO pemeriksaan (
                            id_antrean,
                            id_dokter,
                            waktu_mulai,
                            status_pemeriksaan
                        )
                        VALUES (
                            ?, ?, ?,
                            'Sedang Berlangsung'
                        )
                        ", "iis", [$idAntrean, $idDokter, $waktu]);
    }

    public function mulaiUlangPemeriksaan($waktu, $idPemeriksaan, $idDokter): int {
        return $this->change("
                        UPDATE pemeriksaan

                        SET
                            waktu_mulai = ?,
                            waktu_selesai = NULL,
                            status_pemeriksaan =
                                'Sedang Berlangsung'

                        WHERE id_pemeriksaan = ?
                          AND id_dokter = ?
                        ", "sii", [$waktu, $idPemeriksaan, $idDokter]);
    }

    public function ubahStatusAntreanMulai($idStatus, $idAntrean): int {
        return $this->change("
                    UPDATE antrean
                    SET id_status = ?
                    WHERE id_antrean = ?
                    ", "ii", [$idStatus, $idAntrean]);
    }

    public function cariAntreanMilikDokter($idPemeriksaan, $idDokter): array {
        return $this->rows("
                    SELECT id_antrean
                    FROM pemeriksaan

                    WHERE id_pemeriksaan = ?
                      AND id_dokter = ?

                    LIMIT 1
                    ", "ii", [$idPemeriksaan, $idDokter]);
    }

    public function ubahCatatan($catatan, $idPemeriksaan, $idDokter): int {
        return $this->change("
                        UPDATE pemeriksaan

                        SET catatan_layanan =
                            COALESCE(?, catatan_layanan)

                        WHERE id_pemeriksaan = ?
                          AND id_dokter = ?
                        ", "sii", [$catatan, $idPemeriksaan, $idDokter]);
    }

    public function selesaikanPemeriksaan($waktu, $catatan, $idPemeriksaan, $idDokter): int {
        return $this->change("
                        UPDATE pemeriksaan

                        SET
                            status_pemeriksaan = 'Selesai',
                            waktu_selesai = ?,

                            catatan_layanan =
                                COALESCE(?, catatan_layanan)

                        WHERE id_pemeriksaan = ?
                          AND id_dokter = ?
                        ", "ssii", [$waktu, $catatan, $idPemeriksaan, $idDokter]);
    }

    public function ubahStatusAntreanSelesai($idStatus, $idAntrean): int {
        return $this->change("
                        UPDATE antrean

                        SET id_status = ?

                        WHERE id_antrean = ?
                        ", "ii", [$idStatus, $idAntrean]);
    }

    public function selesaikanKunjungan($idKunjungan): int {
        return $this->change("
                        UPDATE kunjungan

                        SET status_kunjungan = 'Selesai'

                        WHERE id_kunjungan = ?
                          AND status_kunjungan = 'Terdaftar'
                        ", "i", [$idKunjungan]);
    }

    public function cariIdStatusAntrean(
        string $kode
    ): int {

        $data = $this->rows("
            SELECT id_status
            FROM status_antrean
            WHERE kode_status = ?
            LIMIT 1
            ",
            "s",
            [$kode]
        );

        if (!$data) {

            throw new RuntimeException(
                "Status antrean tidak ditemukan."
            );
        }

        return (int)$data[0]["id_status"];
    }

    public function queryDasarPemeriksaan(): string {

        return "
            SELECT

                a.id_antrean,
                a.nomor_antrean,
                a.urutan_antrean,
                a.waktu_dipanggil,
                a.jumlah_panggilan,

                sa.kode_status AS kode_status_antrean,
                sa.nama_status AS nama_status_antrean,

                k.id_kunjungan,
                k.id_pasien AS id_pasien_kunjungan,
                k.tanggal_kunjungan,
                k.waktu_daftar,
                k.status_kunjungan,
                k.keluhan_singkat,

                p.id_pasien,
                p.nama_pasien,

                j.id_jadwal,
                j.id_dokter,
                j.id_poli,

                d.nama_dokter,
                po.nama_poli,

                pm.id_pemeriksaan,
                pm.id_dokter AS id_dokter_pemeriksaan,
                pm.waktu_mulai,
                pm.waktu_selesai,
                pm.status_pemeriksaan,
                pm.catatan_layanan

            FROM antrean a

            INNER JOIN status_antrean sa
                ON a.id_status = sa.id_status

            INNER JOIN kunjungan k
                ON a.id_kunjungan = k.id_kunjungan

            INNER JOIN pasien p
                ON k.id_pasien = p.id_pasien

            INNER JOIN jadwal_praktik j
                ON k.id_jadwal = j.id_jadwal

            INNER JOIN dokter d
                ON j.id_dokter = d.id_dokter

            INNER JOIN poli po
                ON j.id_poli = po.id_poli

            LEFT JOIN pemeriksaan pm
                ON a.id_antrean = pm.id_antrean
        ";
    }

    public function dokterTujuanUji(int $idAntrean,
        int $idDokterLogin, bool $aksesUji): int {
        if (!$aksesUji) {
            return $idDokterLogin;
        }
        $data = $this->rows("SELECT j.id_dokter FROM antrean a
             INNER JOIN kunjungan k ON a.id_kunjungan = k.id_kunjungan
             INNER JOIN jadwal_praktik j ON k.id_jadwal = j.id_jadwal
             WHERE a.id_antrean = ? LIMIT 1", "i", [$idAntrean]);
        if (!$data) {
            throw new PemeriksaanValidationException("Antrean tidak ditemukan.", 404);
        }
        return (int)$data[0]["id_dokter"];
    }

    public function dokterPemeriksaanUji(int $idPemeriksaan,
        int $idDokterLogin, bool $aksesUji): int {
        if (!$aksesUji) {
            return $idDokterLogin;
        }
        $data = $this->rows("SELECT id_dokter FROM pemeriksaan WHERE id_pemeriksaan = ? LIMIT 1",
            "i", [$idPemeriksaan]);
        if (!$data) {
            throw new PemeriksaanValidationException("Pemeriksaan tidak ditemukan.", 404);
        }
        return (int)$data[0]["id_dokter"];
    }

    public function ambilDetailAntrean(
        int $idAntrean,
        int $idDokter,
        bool $kunci = false
    ): array {

        $sql = $this->queryDasarPemeriksaan() . "
            WHERE a.id_antrean = ?
              AND j.id_dokter = ?
              AND (
                  pm.id_dokter IS NULL
                  OR pm.id_dokter = ?
              )
            LIMIT 1
        ";

        if ($kunci) {
            $sql .= " FOR UPDATE";
        }

        $data = $this->rows($sql,
            "iii",
            [
                $idAntrean,
                $idDokter,
                $idDokter
            ]
        );

        if (!$data) {

            throw new PemeriksaanValidationException(
                "Data pasien tidak ditemukan atau bukan pasien Anda.",
                404
            );
        }

        return $data[0];
    }
}
