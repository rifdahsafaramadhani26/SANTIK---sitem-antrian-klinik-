<?php
require_once __DIR__ . "/BaseDAO.php";
class AuthDAO extends BaseDAO {
    public function cariAkunLogin($username): ?array {
        return $this->row("
                SELECT
                    p.id_pengguna,
                    p.id_role,
                    p.username,
                    p.password_hash,
                    p.nama_lengkap,
                    p.aktif,
                    r.nama_role,
                    r.aktif AS role_aktif,
                    ps.id_pasien
                FROM pengguna p
                JOIN role r
                    ON p.id_role = r.id_role
                LEFT JOIN pasien ps
                    ON ps.id_pengguna = p.id_pengguna
                WHERE p.username = ?
                LIMIT 1
            ", "s", [$username]);
    }

    public function perbaruiHash($newHash, $id_pengguna): int {
        return $this->change("
                    UPDATE pengguna
                    SET password_hash = ?
                    WHERE id_pengguna = ?
                ", "si", [$newHash, $id_pengguna]);
    }

    public function daftarRole(): array {
        return $this->rows("
                SELECT
                    id_role,
                    nama_role,
                    deskripsi,
                    aktif
                FROM role
                WHERE aktif = 1
                ORDER BY id_role ASC
            ");
    }

    public function daftarAkun(): array {
        return $this->rows("
                SELECT
                    p.id_pengguna,
                    p.id_role,
                    p.username,
                    p.nama_lengkap,
                    p.aktif,
                    p.created_at,
                    r.nama_role
                FROM pengguna p
                JOIN role r ON p.id_role = r.id_role
                ORDER BY p.id_pengguna ASC
            ");
    }

    public function cariRole($idRole): ?array {
        return $this->row("
                    SELECT id_role, nama_role
                    FROM role
                    WHERE id_role = ?
                ", "i", [$idRole]);
    }

    public function hakAksesRole($idRole): array {
        return $this->rows("
                    SELECT
                        h.id_hak_akses,
                        h.id_role,
                        r.nama_role,
                        h.nama_modul,
                        h.boleh_lihat,
                        h.boleh_tambah,
                        h.boleh_ubah,
                        h.boleh_hapus
                    FROM hak_akses h
                    JOIN role r ON h.id_role = r.id_role
                    WHERE h.id_role = ?
                    ORDER BY h.id_hak_akses ASC
                ", "i", [$idRole]);
    }

    public function daftarHakAkses(): array {
        return $this->rows("
                    SELECT
                        h.id_hak_akses,
                        h.id_role,
                        r.nama_role,
                        h.nama_modul,
                        h.boleh_lihat,
                        h.boleh_tambah,
                        h.boleh_ubah,
                        h.boleh_hapus
                    FROM hak_akses h
                    JOIN role r ON h.id_role = r.id_role
                    ORDER BY h.id_role ASC, h.id_hak_akses ASC
                ");
    }

    public function cariRoleAktif($idRole): ?array {
        return $this->row("
                SELECT id_role
                FROM role
                WHERE id_role = ?
                AND aktif = 1
            ", "i", [$idRole]);
    }

    public function simpanHakAkses($idRole, $namaModul, $bolehLihat, $bolehTambah, $bolehUbah, $bolehHapus): int {
        return $this->change("
                    INSERT INTO hak_akses (
                        id_role,
                        nama_modul,
                        boleh_lihat,
                        boleh_tambah,
                        boleh_ubah,
                        boleh_hapus
                    )
                    VALUES (?, ?, ?, ?, ?, ?)

                    ON DUPLICATE KEY UPDATE
                        boleh_lihat = VALUES(boleh_lihat),
                        boleh_tambah = VALUES(boleh_tambah),
                        boleh_ubah = VALUES(boleh_ubah),
                        boleh_hapus = VALUES(boleh_hapus)
                ", "isiiii", [$idRole, $namaModul, $bolehLihat, $bolehTambah, $bolehUbah, $bolehHapus]);
    }

    public function cariUsername($username): ?array {
        return $this->row("
                SELECT id_pengguna
                FROM pengguna
                WHERE username = ?
            ", "s", [$username]);
    }

    public function cariRoleAktifUntukTambah($idRole): ?array {
        return $this->row("
                SELECT id_role
                FROM role
                WHERE id_role = ?
                AND aktif = 1
            ", "i", [$idRole]);
    }

    public function tambahAkun($idRole, $username, $passwordHash, $namaLengkap): int {
        return $this->change("
                INSERT INTO pengguna (
                    id_role,
                    username,
                    password_hash,
                    nama_lengkap,
                    aktif,
                    created_at
                )
                VALUES (?, ?, ?, ?, 1, NOW())
            ", "isss", [$idRole, $username, $passwordHash, $namaLengkap]);
    }

    public function cariIdAkun($idPengguna): ?array {
        return $this->row("
                SELECT id_pengguna
                FROM pengguna
                WHERE id_pengguna = ?
            ", "i", [$idPengguna]);
    }

    public function cariUsernameAkunLain($username, $idPengguna): ?array {
        return $this->row("
                SELECT id_pengguna
                FROM pengguna
                WHERE username = ?
                AND id_pengguna != ?
            ", "si", [$username, $idPengguna]);
    }

    public function cariRoleAktifUntukUbah($idRole): ?array {
        return $this->row("
                SELECT id_role
                FROM role
                WHERE id_role = ?
                AND aktif = 1
            ", "i", [$idRole]);
    }

    public function ubahAkunDanPassword($username, $namaLengkap, $idRole, $passwordHash, $idPengguna): int {
        return $this->change("
                    UPDATE pengguna
                    SET
                        username = ?,
                        nama_lengkap = ?,
                        id_role = ?,
                        password_hash = ?
                    WHERE id_pengguna = ?
                ", "ssisi", [$username, $namaLengkap, $idRole, $passwordHash, $idPengguna]);
    }

    public function ubahAkun($username, $namaLengkap, $idRole, $idPengguna): int {
        return $this->change("
                    UPDATE pengguna
                    SET
                        username = ?,
                        nama_lengkap = ?,
                        id_role = ?
                    WHERE id_pengguna = ?
                ", "ssii", [$username, $namaLengkap, $idRole, $idPengguna]);
    }

    public function cariAkunAktif($idPengguna): ?array {
        return $this->row("
                SELECT
                    p.id_pengguna,
                    r.nama_role
                FROM pengguna p
                JOIN role r ON p.id_role = r.id_role
                WHERE p.id_pengguna = ?
                AND p.aktif = 1
            ", "i", [$idPengguna]);
    }

    public function jumlahAdminAktif(): ?array {
        return $this->row("
                    SELECT COUNT(*) AS total
                    FROM pengguna p
                    JOIN role r ON p.id_role = r.id_role
                    WHERE p.aktif = 1
                    AND r.nama_role = 'ADMIN'
                ");
    }

    public function nonaktifkanAkun($idPengguna): int {
        return $this->change("
                UPDATE pengguna
                SET aktif = 0
                WHERE id_pengguna = ?
            ", "i", [$idPengguna]);
    }

    public function aktifkanAkun($idPengguna): int {
        return $this->change("
                UPDATE pengguna
                SET aktif = 1
                WHERE id_pengguna = ?
            ", "i", [$idPengguna]);
    }

    public function cariStatusAkun($idPengguna): ?array {
        return $this->row("
                    SELECT id_pengguna, aktif
                    FROM pengguna
                    WHERE id_pengguna = ?
                ", "i", [$idPengguna]);
    }

    public function cekIzinModul($kolom, $id_role, $namaModul) {
        if (!in_array($kolom, ["boleh_lihat", "boleh_tambah", "boleh_ubah", "boleh_hapus"], true)) {
            throw new InvalidArgumentException("Kolom izin tidak valid");
        }
        return $this->row("
                SELECT $kolom AS diizinkan
                FROM hak_akses
                WHERE id_role = ?
                AND nama_modul = ?
                LIMIT 1
            ", "is", [$id_role, $namaModul]);
    }
}
