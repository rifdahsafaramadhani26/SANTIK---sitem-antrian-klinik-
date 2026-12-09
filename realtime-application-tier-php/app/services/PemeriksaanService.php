<?php
require_once __DIR__ . '/../dao/PemeriksaanDAO.php';
require_once __DIR__ . '/../core/ServiceResult.php';

class PemeriksaanService {
    public function __construct(private PemeriksaanDAO $dao) {}

    private function readInput(string $rawInput): array {
        $input = json_decode($rawInput, true);
        if (!is_array($input) || json_last_error() !== JSON_ERROR_NONE) {
            throw new InvalidArgumentException("Format JSON tidak valid");
        }
        return $input;
    }

    public function validasiId($nilai): int {

        $id = filter_var(
            $nilai,
            FILTER_VALIDATE_INT,
            [
                "options" => [
                    "min_range" => 1
                ]
            ]
        );

        if ($id === false) {

            throw new PemeriksaanValidationException(
                "ID tidak valid.",
                400
            );
        }

        return (int)$id;
    }

    public function validasiTanggal(string $tanggal): bool {

        $date = DateTime::createFromFormat(
            "!Y-m-d",
            $tanggal
        );

        return $date &&
            $date->format("Y-m-d") === $tanggal;
    }

    public function validasiCatatan($catatan): ?string {

        if ($catatan === null) {
            return null;
        }

        if (
            !is_string($catatan) ||
            strlen($catatan) > 20000
        ) {

            throw new PemeriksaanValidationException(
                "Catatan layanan tidak valid.",
                400
            );
        }

        return trim($catatan);
    }

    public function ambilDokterLogin(
        array $user
    ): array {

        $idPengguna = (int)(
            $user["id_pengguna"] ?? 0
        );

        if ($idPengguna <= 0) {

            throw new PemeriksaanValidationException(
                "Silakan login kembali.",
                401
            );
        }

        $data = $this->dao->cariDokterLogin($idPengguna);

        if (count($data) !== 1) {

            throw new PemeriksaanValidationException(
                "Akun belum terhubung ke dokter aktif.",
                403
            );
        }

        return $data[0];
    }

    public function aksesDokterUji(array $user): bool {
        if (!in_array($_SERVER["REMOTE_ADDR"] ?? "", ["127.0.0.1", "::1"], true)) {
            return false;
        }

        $file = "C:/laragon/santik-pemeriksaan-test.ini";
        if (!is_file($file) || !is_readable($file)) {
            return false;
        }

        $config = @parse_ini_file($file, false, INI_SCANNER_RAW);
        if (!is_array($config) || ($config["enabled"] ?? "") !== "1") {
            return false;
        }

        $idUji = filter_var($config["id_pengguna"] ?? null,
            FILTER_VALIDATE_INT, ["options" => ["min_range" => 1]]);
        if ($idUji === false || (int)($user["id_pengguna"] ?? 0) !== $idUji) {
            return false;
        }

        $akun = $this->dao->cariAkunUji($idUji);

        return count($akun) === 1;
    }

    public function logAksiDokterUji(bool $aksesUji, array $user, string $action,
        int $idDokterTujuan, int $idAntrean): void {
        if ($aksesUji) {
            error_log(sprintf("SANTIK TEST: actor_id=%d action=%s dokter_tujuan=%d antrean=%d",
                (int)$user["id_pengguna"], $action, $idDokterTujuan, $idAntrean));
        }
    }

    public function mulaiPemeriksaan(
        int $idAntrean,
        int $idDokter
    ): array {

        $this->dao->beginTransaction();

        try {

            $data = $this->dao->ambilDetailAntrean($idAntrean,
                $idDokter,
                true
            );

            if (
                $data["tanggal_kunjungan"]
                !== date("Y-m-d")
            ) {

                throw new PemeriksaanValidationException(
                    "Pemeriksaan hanya dapat dimulai pada tanggal kunjungan.",
                    409
                );
            }

            if (
                $data["kode_status_antrean"]
                !== "DIPANGGIL"
            ) {

                throw new PemeriksaanValidationException(
                    "Pasien harus dipanggil terlebih dahulu.",
                    409
                );
            }

            if (
                $data["status_kunjungan"]
                !== "Terdaftar"
            ) {

                throw new PemeriksaanValidationException(
                    "Kunjungan pasien sudah tidak aktif.",
                    409
                );
            }

            $waktu = date("Y-m-d H:i:s");

            $idPemeriksaan = (int)(
                $data["id_pemeriksaan"] ?? 0
            );

            if ($idPemeriksaan <= 0) {

                $this->dao->tambahPemeriksaan($idAntrean, $idDokter, $waktu);

            } else {

                if (
                    $data["status_pemeriksaan"]
                    !== "Belum Dimulai"
                ) {

                    throw new PemeriksaanValidationException(
                        "Pemeriksaan sudah pernah dimulai.",
                        409
                    );
                }

                $this->dao->mulaiUlangPemeriksaan($waktu, $idPemeriksaan, $idDokter);
            }

            // Perbarui status Modul 5.

            $idStatus = $this->dao->cariIdStatusAntrean("DIPERIKSA"
            );

            $this->dao->ubahStatusAntreanMulai($idStatus, $idAntrean);

            $hasil = $this->dao->ambilDetailAntrean($idAntrean,
                $idDokter
            );

            $this->dao->commit();

            return $hasil;

        } catch (Throwable $e) {

            $this->dao->rollback();

            throw $e;
        }
    }

    public function ubahStatusPemeriksaan(
        int $idPemeriksaan,
        int $idDokter,
        string $statusBaru,
        ?string $catatan
    ): array {

        if (!in_array($statusBaru, [
            "Sedang Berlangsung",
            "Selesai"
        ], true)) {

            throw new PemeriksaanValidationException(
                "Status pemeriksaan tidak valid.",
                400
            );
        }

        $this->dao->beginTransaction();

        try {

            $row = $this->dao->cariAntreanMilikDokter($idPemeriksaan, $idDokter);

            if (!$row) {

                throw new PemeriksaanValidationException(
                    "Pemeriksaan tidak ditemukan.",
                    404
                );
            }

            $idAntrean = (int)$row[0]["id_antrean"];

            $data = $this->dao->ambilDetailAntrean($idAntrean,
                $idDokter,
                true
            );

            if (
                (int)$data["id_pemeriksaan"]
                !== $idPemeriksaan
            ) {

                throw new PemeriksaanValidationException(
                    "Identitas pemeriksaan tidak sesuai.",
                    409
                );
            }

            if (
                $data["status_pemeriksaan"]
                    !== "Sedang Berlangsung" ||

                $data["kode_status_antrean"]
                    !== "DIPERIKSA" ||

                $data["status_kunjungan"]
                    !== "Terdaftar"
            ) {

                throw new PemeriksaanValidationException(
                    "Pemeriksaan tidak sedang berlangsung.",
                    409
                );
            }

            // ==================================
            // PERBARUI CATATAN LAYANAN
            // ==================================

            if ($statusBaru === "Sedang Berlangsung") {

                $this->dao->ubahCatatan($catatan, $idPemeriksaan, $idDokter);

            } else {

                // ==================================
                // SELESAIKAN PEMERIKSAAN
                // ==================================

                $waktu = date("Y-m-d H:i:s");

                $this->dao->selesaikanPemeriksaan($waktu, $catatan, $idPemeriksaan, $idDokter);

                // ==================================
                // SELESAIKAN ANTREAN MODUL 5
                // ==================================

                $idStatus = $this->dao->cariIdStatusAntrean("SELESAI"
                );

                $this->dao->ubahStatusAntreanSelesai($idStatus, $idAntrean);

                // ==================================
                // SELESAIKAN KUNJUNGAN MODUL 4
                // ==================================

                $idKunjungan = (int)(
                    $data["id_kunjungan"]
                );

                $this->dao->selesaikanKunjungan($idKunjungan);
            }

            $hasil = $this->dao->ambilDetailAntrean($idAntrean,
                $idDokter
            );

            $this->dao->commit();

            return $hasil;

        } catch (Throwable $e) {

            $this->dao->rollback();

            throw $e;
        }
    }

    public function handle(string $method, array $query, string $rawInput): ServiceResult {
        // ======================================
            // VALIDASI LOGIN
            // ======================================

            $user = $_SESSION["user"] ?? null;

            if (!is_array($user)) {

                return new ServiceResult(
                    false,
                    "Silakan login kembali.",
                    null,
                    401
                );
            }

            $role = strtoupper(
                trim($user["nama_role"] ?? "")
            );

            if ($role !== "DOKTER") {

                return new ServiceResult(
                    false,
                    "Hanya dokter yang memiliki akses pemeriksaan.",
                    null,
                    403
                );
            }

            session_write_close();

            // ======================================
            // KONEKSI DATABASE
            // ======================================

        $dokter = $this->ambilDokterLogin($user
            );

            $idDokter = (int)$dokter["id_dokter"];
            $aksesUji = $this->aksesDokterUji($user);

        $action = $query["action"] ?? "daftar";

            if (!in_array($method, [
                "GET",
                "POST"
            ], true)) {

                return new ServiceResult(
                    false,
                    "Metode tidak didukung.",
                    null,
                    405
                );
            }

            // ======================================
            // IDENTITAS DOKTER
            // ======================================

            if (
                $method === "GET" &&
                $action === "dokter_login"
            ) {

                return new ServiceResult(
                    true,
                    "Identitas dokter berhasil diambil.",
                    $dokter
                );
            }

            // ======================================
            // POST REQUEST
            // ======================================

            if ($method === "POST") {

                if (!in_array($action, [
                    "mulai",
                    "ubah_status",
                    "selesai"
                ], true)) {

                    return new ServiceResult(
                        false,
                        "Endpoint tidak ditemukan.",
                        null,
                        404
                    );
                }

                $input = json_decode(
                    $rawInput,
                    true
                );

                if (!is_array($input)) {

                    return new ServiceResult(
                        false,
                        "Format JSON tidak valid.",
                        null,
                        400
                    );
                }

                // MULAI PEMERIKSAAN

                if ($action === "mulai") {

                    $idAntrean = $this->validasiId(
                        $input["id_antrean"] ?? null
                    );

                    $idDokterAksi = $this->dao->dokterTujuanUji($idAntrean, $idDokter, $aksesUji);
                    $data = $this->mulaiPemeriksaan($idAntrean,
                        $idDokterAksi
                    );
                    $this->logAksiDokterUji($aksesUji, $user, "mulai", $idDokterAksi, $idAntrean);

                    return new ServiceResult(
                        true,
                        "Pemeriksaan pasien berhasil dimulai.",
                        $data
                    );
                }

                // UBAH STATUS DAN SELESAIKAN

                $idPemeriksaan = $this->validasiId(
                    $input["id_pemeriksaan"] ?? null
                );

                $catatan = $this->validasiCatatan(
                    $input["catatan_layanan"] ?? null
                );

                $statusBaru = "Selesai";

                if ($action === "ubah_status") {

                    $statusBaru =
                        $input["status_pemeriksaan"] ?? "";

                    if (!is_string($statusBaru)) {

                        return new ServiceResult(
                            false,
                            "Status tidak valid.",
                            null,
                            400
                        );
                    }

                    $statusBaru = trim($statusBaru);
                }

                $idDokterAksi = $this->dao->dokterPemeriksaanUji($idPemeriksaan, $idDokter, $aksesUji);
                $data = $this->ubahStatusPemeriksaan($idPemeriksaan,
                    $idDokterAksi,
                    $statusBaru,
                    $catatan
                );
                $this->logAksiDokterUji($aksesUji, $user, $action, $idDokterAksi, (int)$data["id_antrean"]);

                return new ServiceResult(
                    true,
                    $statusBaru === "Selesai"
                        ? "Pemeriksaan pasien berhasil diselesaikan."
                        : "Pemeriksaan berhasil diperbarui.",
                    $data
                );
            }

            // ======================================
            // GET DETAIL
            // ======================================

            if ($action === "detail") {

                if (isset($query["id_antrean"])) {

                    $idAntrean = $this->validasiId(
                        $query["id_antrean"]
                    );

                } elseif (isset($query["id_pemeriksaan"])) {

                    $idPemeriksaan = $this->validasiId(
                        $query["id_pemeriksaan"]
                    );

                    $row = $this->dao->cariAntreanPemeriksaan($idPemeriksaan, $idDokter, (int)$aksesUji);

                    if (!$row) {

                        return new ServiceResult(
                            false,
                            "Pemeriksaan tidak ditemukan.",
                            null,
                            404
                        );
                    }

                    $idAntrean = (int)$row[0]["id_antrean"];

                } else {

                    return new ServiceResult(
                        false,
                        "ID antrean atau pemeriksaan wajib diisi.",
                        null,
                        400
                    );
                }

                $idDokterAksi = $this->dao->dokterTujuanUji($idAntrean, $idDokter, $aksesUji);
                $data = $this->dao->ambilDetailAntrean($idAntrean,
                    $idDokterAksi
                );

                return new ServiceResult(
                    true,
                    "Detail pemeriksaan berhasil diambil.",
                    $data
                );
            }

            // ======================================
            // VALIDASI ENDPOINT
            // ======================================

            if (!in_array($action, [
                "daftar",
                "pasien_dipanggil",
                "riwayat"
            ], true)) {

                return new ServiceResult(
                    false,
                    "Endpoint tidak ditemukan.",
                    null,
                    404
                );
            }

            // ======================================
            // FILTER TANGGAL
            // ======================================

            $tanggal = trim($query["tanggal"] ?? "");

            if (
                $tanggal === "" &&
                $action !== "riwayat"
            ) {
                $tanggal = date("Y-m-d");
            }

            if (
                $tanggal !== "" &&
                $tanggal !== "semua" &&
                !$this->validasiTanggal($tanggal)
            ) {

                return new ServiceResult(
                    false,
                    "Format tanggal harus YYYY-MM-DD.",
                    null,
                    400
                );
            }

            // ======================================
            // FILTER DOKTER BERDASARKAN SESI LOGIN
            // ======================================

            $data = $this->dao->daftarPemeriksaan($action, $tanggal, $idDokter, $aksesUji);

            return new ServiceResult(
                true,
                $action === "riwayat"
                    ? "Riwayat pemeriksaan berhasil diambil."
                    : "Daftar pasien pemeriksaan berhasil diambil.",
                $data
            );
    }
}
