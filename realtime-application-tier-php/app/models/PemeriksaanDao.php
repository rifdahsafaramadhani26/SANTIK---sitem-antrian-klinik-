<?php

function queryPemeriksaan(
    mysqli $conn,
    string $sql,
    string $types = "",
    array $params = []
): array {

    $stmt = $conn->prepare($sql);

    if ($types !== "") {
        $stmt->bind_param($types, ...$params);
    }

    $stmt->execute();

    $data = $stmt->get_result()
        ->fetch_all(MYSQLI_ASSOC);

    $stmt->close();

    return $data;
}

function eksekusiPemeriksaan(
    mysqli $conn,
    string $sql,
    string $types,
    array $params
): void {

    $stmt = $conn->prepare($sql);

    $stmt->bind_param($types, ...$params);

    $stmt->execute();

    $stmt->close();
}

function cariIdStatusAntrean(
    mysqli $conn,
    string $kode
): int {

    $data = queryPemeriksaan(
        $conn,
        "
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

function queryDasarPemeriksaan(): string {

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

function dokterTujuanUji(mysqli $conn, int $idAntrean,
    int $idDokterLogin, bool $aksesUji): int {
    if (!$aksesUji) {
        return $idDokterLogin;
    }
    $data = queryPemeriksaan($conn,
        "SELECT j.id_dokter FROM antrean a
         INNER JOIN kunjungan k ON a.id_kunjungan = k.id_kunjungan
         INNER JOIN jadwal_praktik j ON k.id_jadwal = j.id_jadwal
         WHERE a.id_antrean = ? LIMIT 1", "i", [$idAntrean]);
    if (!$data) {
        throw new PemeriksaanValidationException("Antrean tidak ditemukan.", 404);
    }
    return (int)$data[0]["id_dokter"];
}

function dokterPemeriksaanUji(mysqli $conn, int $idPemeriksaan,
    int $idDokterLogin, bool $aksesUji): int {
    if (!$aksesUji) {
        return $idDokterLogin;
    }
    $data = queryPemeriksaan($conn,
        "SELECT id_dokter FROM pemeriksaan WHERE id_pemeriksaan = ? LIMIT 1",
        "i", [$idPemeriksaan]);
    if (!$data) {
        throw new PemeriksaanValidationException("Pemeriksaan tidak ditemukan.", 404);
    }
    return (int)$data[0]["id_dokter"];
}

function ambilDetailAntrean(
    mysqli $conn,
    int $idAntrean,
    int $idDokter,
    bool $kunci = false
): array {

    $sql = queryDasarPemeriksaan() . "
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

    $data = queryPemeriksaan(
        $conn,
        $sql,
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
