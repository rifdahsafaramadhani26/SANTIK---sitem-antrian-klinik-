<?php
require_once __DIR__ . '/../dao/KunjunganDAO.php';
require_once __DIR__ . '/../core/ServiceResult.php';

class KunjunganService {
    public function __construct(private KunjunganDAO $dao) {}

    private function readInput(string $rawInput): array {
        $input = json_decode($rawInput, true);
        if (!is_array($input) || json_last_error() !== JSON_ERROR_NONE) {
            throw new ServiceRejection(new ServiceResult(false, "Format JSON tidak valid.", null, 400));
        }
        return $input;
    }

    public function hariIndonesia($tanggal) {
        $hari = [
            1 => "Senin",
            2 => "Selasa",
            3 => "Rabu",
            4 => "Kamis",
            5 => "Jumat",
            6 => "Sabtu",
            7 => "Minggu"
        ];
        return $hari[(int)date("N", strtotime($tanggal))];
    }

    public function penggunaLogin() {
        if (!isset($_SESSION["user"]) || !is_array($_SESSION["user"])) {
            throw new ServiceRejection(new ServiceResult(false, "Sesi login tidak ditemukan. Silakan login kembali.", null, 401));
        }
        return $_SESSION["user"];
    }

    public function roleDiizinkan($user) {
        $role = strtoupper(trim($user["nama_role"] ?? ""));
        if (!in_array($role, ["ADMIN", "PETUGAS", "PETUGAS KLINIK", "PASIEN"], true)) {
            throw new ServiceRejection(new ServiceResult(false, "Role tidak memiliki akses ke Modul Kunjungan.", null, 403));
        }
        return $role;
    }

    public function handle(string $method, array $query, string $rawInput): ServiceResult {
        $user = $this->penggunaLogin();
            $role = $this->roleDiizinkan($user);

        $action = $query["action"] ?? "";

            // =====================================
            // GET DATA POLI
            // =====================================
            if ($method === "GET" && $action === "poli") {

                $result = $this->dao->daftarPoli();

                return new ServiceResult(true, "Data poli berhasil diambil.",
                    $result);
            }

            // =====================================
            // GET DATA DOKTER BERDASARKAN POLI
            // =====================================
            if ($method === "GET" && $action === "dokter") {

                $idPoli = (int)($query["id_poli"] ?? 0);

                if ($idPoli <= 0) {
                    return new ServiceResult(false, "ID poli tidak valid.", null, 400);
                }

                $result = $this->dao->dokterBerdasarkanPoli($idPoli);

                return new ServiceResult(true, "Data dokter berhasil diambil.", $result);
            }

            // =====================================
            // GET JADWAL PRAKTIK
            // =====================================
            if ($method === "GET" && $action === "jadwal") {

                $idPoli = (int)($query["id_poli"] ?? 0);
                $idDokter = (int)($query["id_dokter"] ?? 0);

                $result = $this->dao->cariJadwal($idPoli, $idDokter);

                return new ServiceResult(true, "Jadwal praktik berhasil diambil.", $result);
            }

            // =====================================
            // POST PENDAFTARAN KUNJUNGAN
            // =====================================
            if ($method === "POST" && $action === "daftar") {

                $input = $this->readInput($rawInput);

                // Pasien tidak boleh mengirim/mengganti ID pasien milik orang lain.
                if ($role === "PASIEN") {
                    $idPasien = (int)($user["id_pasien"] ?? 0);
                    if ($idPasien <= 0) {
                        return new ServiceResult(false, "Akun login belum terhubung dengan data pasien.", null, 403);
                    }
                } else {
                    $idPasien = (int)($input["id_pasien"] ?? 0);
                }
                $idJadwal = (int)($input["id_jadwal"] ?? 0);
                $tanggal = trim($input["tanggal_kunjungan"] ?? "");
                $keluhan = trim($input["keluhan_singkat"] ?? "");

                if ($idPasien <= 0 || $idJadwal <= 0 || $tanggal === "") {
                    return new ServiceResult(false, "Pasien, jadwal, dan tanggal wajib diisi.", null, 400);
                }

                $date = DateTime::createFromFormat("!Y-m-d", $tanggal);

                if (!$date || $date->format("Y-m-d") !== $tanggal) {
                    return new ServiceResult(false, "Format tanggal harus YYYY-MM-DD.", null, 400);
                }

                if ($tanggal < date("Y-m-d")) {
                    return new ServiceResult(false, "Tanggal kunjungan tidak boleh sudah lewat.", null, 400);
                }

                // Pastikan pasien tersedia
                $pasien = $this->dao->cariPasien($idPasien);

                if (!$pasien) {

                    return new ServiceResult(false, "Data pasien tidak ditemukan.", null, 404);
                }

                // Periksa jadwal dan kuota
                $jadwal = $this->dao->cariJadwalAktif($idJadwal);

                if (!$jadwal) {
                    return new ServiceResult(false, "Jadwal tidak ditemukan atau tidak aktif.", null, 404);
                }

                if ($jadwal["hari"] !== $this->hariIndonesia($tanggal)) {
                    return new ServiceResult(false, "Tanggal tidak sesuai hari praktik dokter.", null, 400);
                }

                // Cegah pendaftaran ganda
                $sudahTerdaftar = $this->dao->cekKunjunganGanda($idPasien, $idJadwal, $tanggal);

                if ($sudahTerdaftar) {

                    return new ServiceResult(false, "Pasien sudah terdaftar pada jadwal tersebut.", null, 409);
                }

                // Hitung jumlah pendaftar aktif
                $jumlah = $this->dao->hitungPendaftar($idJadwal, $tanggal);
                $total = (int)$jumlah["total"];

                if ($total >= (int)$jadwal["kuota_antrean"]) {
                    return new ServiceResult(false, "Kuota antrean pada jadwal ini sudah penuh.", null, 409);
                }

                // Simpan kunjungan
                $this->dao->tambahKunjungan($idPasien, $idJadwal, $tanggal, $keluhan);

                $idKunjungan = $this->dao->insertId();

                return new ServiceResult(true, "Pendaftaran kunjungan berhasil.", [
                    "id_kunjungan" => $idKunjungan,
                    "id_pasien" => $idPasien,
                    "id_jadwal" => $idJadwal,
                    "tanggal_kunjungan" => $tanggal,
                    "status_kunjungan" => "Terdaftar"
                ], 201);
            }

        // =====================================
        // GET RIWAYAT KUNJUNGAN
        // =====================================
        if ($method === "GET" && $action === "riwayat") {

            if ($role === "PASIEN") {

                // Pasien hanya boleh melihat riwayat miliknya sendiri.
                $idPasien = (int)($user["id_pasien"] ?? 0);

                if ($idPasien <= 0) {
                    return new ServiceResult(
                        false,
                        "Akun login belum terhubung dengan data pasien.",
                        null,
                        403
                    );
                }

            } else {

                // Petugas dapat melihat semua riwayat
                // atau riwayat pasien tertentu.
                $idPasien = (int)($query["id_pasien"] ?? 0);
            }

            $result = $this->dao->riwayatKunjungan($idPasien);

            return new ServiceResult(
                true,
                "Riwayat kunjungan berhasil diambil.",
                $result
            );
        }

            // =====================================
            // PUT PEMBATALAN KUNJUNGAN
            // =====================================
            if ($method === "PUT" && $action === "batalkan") {

                $input = $this->readInput($rawInput);

                $idKunjungan = (int)($input["id_kunjungan"] ?? 0);

                if ($idKunjungan <= 0) {
                    return new ServiceResult(false, "ID kunjungan tidak valid.", null, 400);
                }

                if ($role === "PASIEN") {
                    $idPasienLogin = (int)($user["id_pasien"] ?? 0);
                    if ($idPasienLogin <= 0) {
                        return new ServiceResult(false, "Akun login belum terhubung dengan data pasien.", null, 403);
                    }
                    $affected = $this->dao->batalkanMilikPasien($idKunjungan, $idPasienLogin);
                } else {
                    $affected = $this->dao->batalkanKunjungan($idKunjungan);
                }

                if ($affected === 0) {
                    return new ServiceResult(false, "Kunjungan tidak ditemukan atau sudah tidak aktif.", null, 404);
                }

                return new ServiceResult(true, "Kunjungan berhasil dibatalkan.");
            }

            return new ServiceResult(false, "Endpoint atau metode tidak ditemukan.", null, 404);
    }
}
