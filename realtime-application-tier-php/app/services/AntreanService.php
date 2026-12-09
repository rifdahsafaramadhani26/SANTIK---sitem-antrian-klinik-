<?php
require_once __DIR__ . '/../dao/AntreanDAO.php';
require_once __DIR__ . '/../core/ServiceResult.php';

class AntreanService {
    public function __construct(private AntreanDAO $dao) {}

    private function readInput(string $rawInput): array {
        $input = json_decode($rawInput, true);
        if (!is_array($input) || json_last_error() !== JSON_ERROR_NONE) {
            throw new InvalidArgumentException("Format JSON tidak valid");
        }
        return $input;
    }

    public function buatAntrean( int $idKunjungan): array {

        // Cari poli berdasarkan kunjungan.
        $awal = $this->dao->poliKunjungan($idKunjungan);

        if (!$awal) {

            throw new AntreanValidationException(
                "Kunjungan tidak ditemukan.",
                404
            );
        }

        $idPoli = (int)$awal["id_poli"];

        $this->dao->beginTransaction();

        try {

            // Mengunci poli untuk mencegah benturan nomor.
            $poli = $this->dao->kunciPoli($idPoli);

            if (!$poli) {

                throw new AntreanValidationException(
                    "Poli tidak ditemukan.",
                    404
                );
            }

            // Periksa kembali data kunjungan.
            $kunjungan = $this->dao->kunciKunjunganDanPoli($idKunjungan);

            if (!$kunjungan ||
                (int)$kunjungan["id_poli"] !== $idPoli) {

                throw new AntreanValidationException(
                    "Data kunjungan berubah. Muat ulang data.",
                    409
                );
            }

            // Hanya kunjungan aktif yang boleh mendapat antrean.
            if ($kunjungan["status_kunjungan"] !== "Terdaftar") {

                throw new AntreanValidationException(
                    "Kunjungan harus berstatus Terdaftar.",
                    409
                );
            }

            $tanggal = $kunjungan["tanggal_kunjungan"];

            $hariIni = (
                new DateTimeImmutable(
                    "now",
                    new DateTimeZone("Asia/Jakarta")
                )
            )->format("Y-m-d");

            if ($tanggal < $hariIni) {

                throw new AntreanValidationException(
                    "Tanggal kunjungan sudah lewat.",
                    409
                );
            }

            // =====================================
            // CEGAH ANTREAN GANDA
            // =====================================

            $sudahAda = $this->dao->antreanKunjungan($idKunjungan);

            if ($sudahAda) {

                throw new AntreanValidationException(
                    "Kunjungan sudah memiliki nomor antrean.",
                    409
                );
            }

            // =====================================
            // AMBIL STATUS AWAL MENUNGGU
            // =====================================

            $status = $this->dao->statusMenunggu();

            if (!$status) {

                throw new RuntimeException(
                    "Status MENUNGGU tidak ditemukan."
                );
            }

            $idStatus = (int)$status["id_status"];

            // =====================================
            // HITUNG URUTAN ANTREAN
            // =====================================

            $terakhir = $this->dao->urutanTerakhir($idPoli, $tanggal);
            $urutan = (int)$terakhir["terakhir"] + 1;

            // Format: ID POLI - TANGGAL - URUTAN
            // Contoh: 01-261207-001

            $nomor = sprintf(
                "%02d-%s-%03d",
                $idPoli,
                (new DateTimeImmutable($tanggal))->format("ymd"),
                $urutan
            );

            // Pastikan nomor antrean belum digunakan.
            $nomorSudahAda = $this->dao->cariNomorAntrean($nomor);

            if ($nomorSudahAda) {

                throw new AntreanValidationException(
                    "Nomor antrean sudah digunakan. "
                    . "Periksa format nomor lama.",
                    409
                );
            }

            // =====================================
            // SIMPAN ANTREAN KE DATABASE
            // =====================================

            $this->dao->tambahAntrean($idKunjungan, $idStatus, $nomor, $urutan);

            $idAntrean = $this->dao->insertId();

            $this->dao->commit();

            return [
                "id_antrean" => $idAntrean,
                "id_kunjungan" => $idKunjungan,
                "id_status" => $idStatus,
                "nomor_antrean" => $nomor,
                "urutan_antrean" => $urutan,
                "kode_status" => "MENUNGGU",
                "tanggal_kunjungan" => $tanggal
            ];

        } catch (Throwable $e) {

            $this->dao->rollback();

            throw $e;
        }
    }

    public function kelolaAntrean(

        int $idAntrean,
        string $aksi,
        ?string $catatan = null
    ): array {

        // Cari kunjungan yang terhubung dengan antrean.
        $awal = $this->dao->kunjunganAntrean($idAntrean);

        if (!$awal) {

            throw new AntreanValidationException(
                "Data antrean tidak ditemukan.",
                404
            );
        }

        $idKunjungan = (int)$awal["id_kunjungan"];

        $this->dao->beginTransaction();

        try {

            // =====================================
            // KUNCI DATA KUNJUNGAN
            // =====================================

            $kunjungan = $this->dao->kunciKunjungan($idKunjungan);

            if (!$kunjungan) {

                throw new AntreanValidationException(
                    "Data kunjungan tidak ditemukan.",
                    404
                );
            }

            // =====================================
            // KUNCI DATA ANTREAN
            // =====================================

            $antrean = $this->dao->kunciAntrean($idAntrean, $idKunjungan);

            if (!$antrean) {

                throw new AntreanValidationException(
                    "Data antrean tidak ditemukan.",
                    404
                );
            }

            // =====================================
            // AMBIL STATUS DARI DATABASE
            // =====================================

            $result = $this->dao->petaStatus();

            $statusMap = [];

            foreach ($result as $row) {

                $statusMap[$row["kode_status"]] =
                    (int)$row["id_status"];
            }

            foreach ([
                "MENUNGGU",
                "DIPANGGIL",
                "TIDAK_HADIR",
                "DIBATALKAN"
            ] as $kode) {

                if (!isset($statusMap[$kode])) {

                    throw new RuntimeException(
                        "Status antrean tidak lengkap."
                    );
                }
            }

            $statusLama = (int)$antrean["id_status"];

            // =====================================
            // WAKTU INDONESIA BARAT
            // =====================================

            $sekarang = new DateTimeImmutable(
                "now",
                new DateTimeZone("Asia/Jakarta")
            );

            $hariIni = $sekarang->format("Y-m-d");

            $statusKunjungan =
                $kunjungan["status_kunjungan"];

            // =====================================
            // VALIDASI STATUS KUNJUNGAN
            // =====================================

            if (
                $statusKunjungan !== "Terdaftar" &&
                !(
                    $aksi === "batalkan" &&
                    $statusKunjungan === "Dibatalkan"
                )
            ) {

                throw new AntreanValidationException(
                    "Kunjungan sudah tidak aktif.",
                    409
                );
            }

            // Pemanggilan hanya pada tanggal kunjungan.
            if (
                $aksi !== "batalkan" &&
                $kunjungan["tanggal_kunjungan"] !== $hariIni
            ) {

                throw new AntreanValidationException(
                    "Antrean hanya dapat diproses "
                    . "pada tanggal kunjungan.",
                    409
                );
            }

            $waktu = null;

            $tambahPanggilan = 0;

            switch ($aksi) {

                // =====================================
                // PANGGIL PASIEN
                // =====================================

                case "panggil":

                    if (
                        $statusLama !==
                        $statusMap["MENUNGGU"]
                    ) {

                        throw new AntreanValidationException(
                            "Antrean harus berstatus Menunggu.",
                            409
                        );
                    }

                    $kodeBaru = "DIPANGGIL";

                    $waktu = $sekarang->format(
                        "Y-m-d H:i:s"
                    );

                    $tambahPanggilan = 1;

                    $pesan = "Pasien berhasil dipanggil.";

                    break;

                // =====================================
                // PANGGIL ULANG PASIEN
                // =====================================

                case "panggil_ulang":

                    if (
                        $statusLama !==
                        $statusMap["DIPANGGIL"]
                    ) {

                        throw new AntreanValidationException(
                            "Pasien belum pernah dipanggil "
                            . "atau status sudah berubah.",
                            409
                        );
                    }

                    $kodeBaru = "DIPANGGIL";

                    $waktu = $sekarang->format(
                        "Y-m-d H:i:s"
                    );

                    $tambahPanggilan = 1;

                    $pesan = "Pasien berhasil dipanggil ulang.";

                    break;

                // =====================================
                // PASIEN TIDAK HADIR
                // =====================================

                case "tidak_hadir":

                    if (
                        $statusLama !==
                        $statusMap["DIPANGGIL"]
                    ) {

                        throw new AntreanValidationException(
                            "Pasien harus dipanggil terlebih dahulu.",
                            409
                        );
                    }

                    $kodeBaru = "TIDAK_HADIR";

                    $pesan = "Pasien ditandai tidak hadir.";

                    break;

                // =====================================
                // BATALKAN ANTREAN
                // =====================================

                case "batalkan":

                    if (!in_array($statusLama, [
                        $statusMap["MENUNGGU"],
                        $statusMap["DIPANGGIL"]
                    ], true)) {

                        throw new AntreanValidationException(
                            "Antrean tidak dapat dibatalkan.",
                            409
                        );
                    }

                    $kodeBaru = "DIBATALKAN";

                    $pesan = "Antrean berhasil dibatalkan.";

                    break;

                default:

                    throw new AntreanValidationException(
                        "Aksi antrean tidak valid.",
                        400
                    );
            }

            $idStatusBaru = $statusMap[$kodeBaru];

            // =====================================
            // SIMPAN PERUBAHAN ANTREAN
            // =====================================

            $this->dao->ubahAntrean($idStatusBaru, $waktu, $catatan, $tambahPanggilan, $idAntrean);

            // =====================================
            // SINKRONISASI PEMBATALAN KUNJUNGAN
            // =====================================

            if ($aksi === "batalkan") {

                $this->dao->batalkanKunjungan($idKunjungan);

            }

            // =====================================
            // AMBIL DATA ANTREAN TERBARU
            // =====================================

            $data = $this->dao->ambilAntrean($idAntrean);

            $data["kode_status"] = $kodeBaru;

            $this->dao->commit();

            return [
                "message" => $pesan,
                "data" => $data
            ];

        } catch (Throwable $e) {

            $this->dao->rollback();

            throw $e;
        }
    }

    public function handle(string $method, array $query, string $rawInput): ServiceResult {
        // =====================================
            // CEK SESSION LOGIN
            // =====================================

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

            // =====================================
            // VALIDASI HAK AKSES
            // =====================================

            if (!in_array($role, [
                "ADMIN",
                "PETUGAS",
                "PETUGAS KLINIK"
            ], true)) {

                return new ServiceResult(
                    false,
                    "Role tidak memiliki akses ke Modul Antrean.",
                    null,
                    403
                );
            }

            session_write_close();

            // =====================================
            // VALIDASI METHOD
            // =====================================

        if (!in_array($method, [
                "GET",
                "POST"
            ], true)) {

                return new ServiceResult(
                    false,
                    "Metode belum didukung.",
                    null,
                    405
                );
            }

            // =====================================
            // KONEKSI DATABASE
            // =====================================

        $action = $query["action"] ?? "daftar";

            // =====================================
            // POST: PENGELOLAAN ANTREAN
            // =====================================

            if ($method === "POST") {

                if (!in_array($action, [
                    "buat",
                    "panggil",
                    "panggil_ulang",
                    "tidak_hadir",
                    "batalkan"
                ], true)) {

                    return new ServiceResult(
                        false,
                        "Endpoint tidak ditemukan.",
                        null,
                        404
                    );
                }

                // Hanya petugas yang boleh mengelola antrean.
                if (!in_array($role, [
                    "PETUGAS",
                    "PETUGAS KLINIK"
                ], true)) {

                    return new ServiceResult(
                        false,
                        "Hanya petugas yang boleh mengelola antrean.",
                        null,
                        403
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

                // =====================================
                // POST: MEMBUAT NOMOR ANTREAN
                // =====================================

                if ($action === "buat") {

                    $idKunjungan = filter_var(
                        $input["id_kunjungan"] ?? null,
                        FILTER_VALIDATE_INT,
                        [
                            "options" => [
                                "min_range" => 1
                            ]
                        ]
                    );

                    if ($idKunjungan === false) {

                        return new ServiceResult(
                            false,
                            "ID kunjungan tidak valid.",
                            null,
                            400
                        );
                    }

                    $data = $this->buatAntrean(
                        $idKunjungan
                    );

                    return new ServiceResult(
                        true,
                        "Nomor antrean berhasil dibuat.",
                        $data,
                        201
                    );
                }

                // =====================================
                // POST: PERUBAHAN STATUS ANTREAN
                // =====================================

                $idAntrean = filter_var(
                    $input["id_antrean"] ?? null,
                    FILTER_VALIDATE_INT,
                    [
                        "options" => [
                            "min_range" => 1
                        ]
                    ]
                );

                if ($idAntrean === false) {

                    return new ServiceResult(
                        false,
                        "ID antrean tidak valid.",
                        null,
                        400
                    );
                }

                $catatan = $input["catatan_petugas"] ?? null;

                if ($catatan !== null) {

                    if (!is_string($catatan) ||
                        strlen($catatan) > 2000) {

                        return new ServiceResult(
                            false,
                            "Catatan petugas tidak valid.",
                            null,
                            400
                        );
                    }

                    $catatan = trim($catatan);
                }

                $hasil = $this->kelolaAntrean(
                    $idAntrean,
                    $action,
                    $catatan
                );

                return new ServiceResult(
                    true,
                    $hasil["message"],
                    $hasil["data"]
                );
            }

            // =====================================
            // GET STATUS ANTREAN
            // =====================================

            if ($action === "status") {

                $result = $this->dao->daftarStatus();

                return new ServiceResult(
                    true,
                    "Status antrean berhasil diambil.",
                    $result
                );
            }

            // =====================================
            // GET DATA POLI
            // =====================================

            if ($action === "poli") {

                $result = $this->dao->daftarPoli();

                return new ServiceResult(
                    true,
                    "Data poli berhasil diambil.",
                    $result
                );
            }

            // =====================================
            // VALIDASI ENDPOINT
            // =====================================

            if (!in_array($action, [
                "daftar",
                "calon"
            ], true)) {

                return new ServiceResult(
                    false,
                    "Endpoint tidak ditemukan.",
                    null,
                    404
                );
            }

            // =====================================
            // FILTER TANGGAL DAN POLI
            // =====================================

            $tanggal = trim($query["tanggal"] ?? "");

            $idPoli = filter_var(
                $query["id_poli"] ?? 0,
                FILTER_VALIDATE_INT
            );

            if ($idPoli === false || $idPoli < 0) {

                return new ServiceResult(
                    false,
                    "ID poli tidak valid.",
                    null,
                    400
                );
            }

            if ($tanggal !== "") {

                $date = DateTime::createFromFormat(
                    "!Y-m-d",
                    $tanggal
                );

                if (!$date ||
                    $date->format("Y-m-d") !== $tanggal) {

                    return new ServiceResult(
                        false,
                        "Format tanggal harus YYYY-MM-DD.",
                        null,
                        400
                    );
                }
            }

            // =====================================
            // DATA KUNJUNGAN DAN ANTREAN
            // =====================================

            $data = $this->dao->cariAntreanDanCalon($action, $tanggal, $idPoli);

            return new ServiceResult(
                true,
                "Data berhasil diambil.",
                $data
            );
    }
}
