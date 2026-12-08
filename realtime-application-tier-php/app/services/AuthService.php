<?php
require_once __DIR__ . '/../dao/AuthDAO.php';
require_once __DIR__ . '/../core/ServiceResult.php';

class AuthService {
    public function __construct(private AuthDAO $dao) {}

    private function readInput(string $rawInput): array {
        $input = json_decode($rawInput, true);
        if (!is_array($input) || json_last_error() !== JSON_ERROR_NONE) {
            throw new InvalidArgumentException("Format JSON tidak valid");
        }
        return $input;
    }

    public function daftarModul() {
        return [
            "DASHBOARD",
            "PASIEN",
            "ANTRIAN",
            "PENGGUNA"
        ];
    }

    public function cekLogin() {

        if (!isset($_SESSION["user"])) {
            throw new ServiceRejection(new ServiceResult(
                false,
                "Silakan login terlebih dahulu.",
                null,
                401
            ));
        }

        return $_SESSION["user"];
    }

    public function cekAdmin() {

        $user = $this->cekLogin();

        if (strtoupper($user["nama_role"]) !== "ADMIN") {
            throw new ServiceRejection(new ServiceResult(
                false,
                "Anda tidak memiliki hak akses.",
                null,
                403
            ));
        }

        return $user;
    }

    public function cekHakAkses( $namaModul, $jenisIzin) {

        $user = $this->cekLogin();

        $kolomIzin = [
            "lihat" => "boleh_lihat",
            "tambah" => "boleh_tambah",
            "ubah" => "boleh_ubah",
            "hapus" => "boleh_hapus"
        ];

        if (!isset($kolomIzin[$jenisIzin])) {
            throw new ServiceRejection(new ServiceResult(
                false,
                "Jenis izin tidak valid.",
                null,
                400
            ));
        }

        if (strtoupper($user["nama_role"]) === "ADMIN") {
            return true;
        }

        $kolom = $kolomIzin[$jenisIzin];

        $akses = $this->dao->cekIzinModul($kolom, $user["id_role"], $namaModul);

        if (!$akses || (int)$akses["diizinkan"] !== 1) {
            throw new ServiceRejection(new ServiceResult(
                false,
                "Anda tidak memiliki izin untuk melakukan tindakan ini.",
                null,
                403
            ));
        }

        return true;
    }

    public function handle(string $method, array $query, string $rawInput): ServiceResult {
        $input = json_decode($rawInput, true);

        if (!is_array($input)) {
            $input = [];
        }

        $action = $query["action"] ?? $input["action"] ?? "";

        // ==========================================
        // DAFTAR MODUL YANG TERSEDIA
        // ==========================================

        // ==========================================
        // CEK LOGIN
        // ==========================================

        // ==========================================
        // CEK HAK AKSES ADMIN
        // ==========================================

        // ==========================================
        // CEK IZIN MODUL PENGGUNA
        // ==========================================

        // ==========================================
        // LOGIN
        // ==========================================

        if ($action === "login") {

            $username = trim($input["username"] ?? "");
            $password = $input["password"] ?? "";

            if ($username === "" || $password === "") {
                return new ServiceResult(
                    false,
                    "Username dan password wajib diisi.",
                    null,
                    400
                );
            }

            $user = $this->dao->cariAkunLogin($username);

            if (!$user) {
                return new ServiceResult(
                    false,
                    "Username atau password salah.",
                    null,
                    401
                );
            }

            if ((int)$user["aktif"] !== 1) {
                return new ServiceResult(
                    false,
                    "Akun sudah dinonaktifkan.",
                    null,
                    403
                );
            }

            if ((int)$user["role_aktif"] !== 1) {
                return new ServiceResult(
                    false,
                    "Role pengguna tidak aktif.",
                    null,
                    403
                );
            }

            // VERIFIKASI PASSWORD

            $storedHash = $user["password_hash"];

            $validPassword = password_verify(
                $password,
                $storedHash
            );

            // DUKUNGAN HASH SHA-256 LAMA

            $legacyHash = hash("sha256", $password);

            if (
                !$validPassword &&
                hash_equals($storedHash, $legacyHash)
            ) {

                $validPassword = true;

                $newHash = password_hash(
                    $password,
                    PASSWORD_DEFAULT
                );

                $this->dao->perbaruiHash($newHash, $user["id_pengguna"]);
            }

            if (!$validPassword) {
                return new ServiceResult(
                    false,
                    "Username atau password salah.",
                    null,
                    401
                );
            }

            session_regenerate_id(true);

            unset($user["password_hash"]);
            unset($user["role_aktif"]);

            $_SESSION["user"] = $user;

            return new ServiceResult(
                true,
                "Login berhasil.",
                $user
            );
        }

        // ==========================================
        // LOGOUT
        // ==========================================

        if ($action === "logout") {

            session_unset();
            session_destroy();

            return new ServiceResult(
                true,
                "Logout berhasil."
            );
        }

        // ==========================================
        // CEK SESI LOGIN
        // ==========================================

        if ($action === "me") {

            $user = $this->cekLogin();

            return new ServiceResult(
                true,
                "Data pengguna berhasil ditemukan.",
                $user
            );
        }

        // ==========================================
        // DAFTAR ROLE
        // ==========================================

        if ($action === "roles") {

            $this->cekAdmin();

            $result = $this->dao->daftarRole();

            $roles = [];

            foreach ($result as $row) {
                $roles[] = $row;
            }

            return new ServiceResult(
                true,
                "Daftar role berhasil diambil.",
                $roles
            );
        }

        // ==========================================
        // DAFTAR AKUN
        // ==========================================

        if ($action === "list") {

            $this->cekAdmin();

            $result = $this->dao->daftarAkun();

            $accounts = [];

            foreach ($result as $row) {
                $accounts[] = $row;
            }

            return new ServiceResult(
                true,
                "Daftar akun berhasil diambil.",
                $accounts
            );
        }

        // ==========================================
        // FITUR KELOLA HAK AKSES
        // MENGAMBIL DATA HAK AKSES
        // ==========================================

        if ($action === "hak_akses_list") {

            $this->cekAdmin();

            $idRole = (int)($query["id_role"] ?? 0);

            if ($idRole > 0) {

                $check = $this->dao->cariRole($idRole);

                if (!$check) {
                    return new ServiceResult(
                        false,
                        "Role tidak ditemukan.",
                        null,
                        404
                    );
                }

                $result = $this->dao->hakAksesRole($idRole);

            } else {

                $result = $this->dao->daftarHakAkses();
            }

            $akses = [];

            foreach ($result as $row) {

                $row["id_hak_akses"] = (int)$row["id_hak_akses"];
                $row["id_role"] = (int)$row["id_role"];

                $row["boleh_lihat"] = (int)$row["boleh_lihat"];
                $row["boleh_tambah"] = (int)$row["boleh_tambah"];
                $row["boleh_ubah"] = (int)$row["boleh_ubah"];
                $row["boleh_hapus"] = (int)$row["boleh_hapus"];

                $akses[] = $row;
            }

            return new ServiceResult(
                true,
                "Data hak akses berhasil diambil.",
                $akses
            );
        }

        // ==========================================
        // FITUR KELOLA HAK AKSES
        // SIMPAN / PERBARUI HAK AKSES
        // ==========================================

        if ($action === "hak_akses_simpan") {

            $this->cekAdmin();

            $idRole = (int)($input["id_role"] ?? 0);

            $namaModul = strtoupper(
                trim($input["nama_modul"] ?? "")
            );

            $bolehLihat = (int)($input["boleh_lihat"] ?? 0);
            $bolehTambah = (int)($input["boleh_tambah"] ?? 0);
            $bolehUbah = (int)($input["boleh_ubah"] ?? 0);
            $bolehHapus = (int)($input["boleh_hapus"] ?? 0);

            // VALIDASI ROLE

            if ($idRole <= 0) {
                return new ServiceResult(
                    false,
                    "Role harus dipilih.",
                    null,
                    400
                );
            }

            // VALIDASI NAMA MODUL

            if (!in_array($namaModul, $this->daftarModul(), true)) {
                return new ServiceResult(
                    false,
                    "Nama modul tidak valid.",
                    null,
                    400
                );
            }

            // VALIDASI NILAI IZIN

            $daftarIzin = [
                $bolehLihat,
                $bolehTambah,
                $bolehUbah,
                $bolehHapus
            ];

            foreach ($daftarIzin as $izin) {

                if ($izin !== 0 && $izin !== 1) {
                    return new ServiceResult(
                        false,
                        "Nilai hak akses hanya boleh 0 atau 1.",
                        null,
                        400
                    );
                }
            }

            // CEK ROLE

            $roleCheck = $this->dao->cariRoleAktif($idRole);

            if (!$roleCheck) {
                return new ServiceResult(
                    false,
                    "Role tidak ditemukan atau tidak aktif.",
                    null,
                    404
                );
            }

            // SIMPAN DENGAN UPSERT
            // MENGGUNAKAN UNIQUE KEY (id_role, nama_modul)

            try {

                $this->dao->simpanHakAkses($idRole, $namaModul, $bolehLihat, $bolehTambah, $bolehUbah, $bolehHapus);

                return new ServiceResult(
                    true,
                    "Hak akses berhasil disimpan.",
                    [
                        "id_role" => $idRole,
                        "nama_modul" => $namaModul,
                        "boleh_lihat" => $bolehLihat,
                        "boleh_tambah" => $bolehTambah,
                        "boleh_ubah" => $bolehUbah,
                        "boleh_hapus" => $bolehHapus
                    ]
                );

            } catch (Throwable $e) {

                return new ServiceResult(
                    false,
                    "Gagal menyimpan hak akses.",
                    null,
                    500
                );
            }
        }

        // ==========================================
        // TAMBAH AKUN
        // ==========================================

        if ($action === "create") {

            $this->cekAdmin();

            $username = trim($input["username"] ?? "");
            $password = $input["password"] ?? "";
            $namaLengkap = trim($input["nama_lengkap"] ?? "");
            $idRole = (int)($input["id_role"] ?? 0);

            if (
                $username === "" ||
                $password === "" ||
                $namaLengkap === "" ||
                $idRole <= 0
            ) {
                return new ServiceResult(
                    false,
                    "Semua data akun wajib diisi.",
                    null,
                    400
                );
            }

            if (strlen($username) < 3 || strlen($username) > 50) {
                return new ServiceResult(
                    false,
                    "Username harus terdiri dari 3-50 karakter.",
                    null,
                    400
                );
            }

            if (strlen($password) < 6) {
                return new ServiceResult(
                    false,
                    "Password minimal 6 karakter.",
                    null,
                    400
                );
            }

            $check = $this->dao->cariUsername($username);

            if ($check !== null) {
                return new ServiceResult(
                    false,
                    "Username sudah digunakan.",
                    null,
                    409
                );
            }

            $roleCheck = $this->dao->cariRoleAktifUntukTambah($idRole);

            if (!$roleCheck) {
                return new ServiceResult(
                    false,
                    "Role tidak ditemukan atau tidak aktif.",
                    null,
                    400
                );
            }

            $passwordHash = password_hash(
                $password,
                PASSWORD_DEFAULT
            );

            $this->dao->tambahAkun($idRole, $username, $passwordHash, $namaLengkap);

            return new ServiceResult(
                true,
                "Akun berhasil ditambahkan.",
                [
                    "id_pengguna" => $this->dao->insertId()
                ]
            );
        }

        // ==========================================
        // UBAH AKUN
        // ==========================================

        if ($action === "update") {

            $this->cekAdmin();

            $idPengguna = (int)($input["id_pengguna"] ?? 0);
            $username = trim($input["username"] ?? "");
            $namaLengkap = trim($input["nama_lengkap"] ?? "");
            $idRole = (int)($input["id_role"] ?? 0);
            $password = $input["password"] ?? "";

            if (
                $idPengguna <= 0 ||
                $username === "" ||
                $namaLengkap === "" ||
                $idRole <= 0
            ) {
                return new ServiceResult(
                    false,
                    "Data akun tidak lengkap.",
                    null,
                    400
                );
            }

            $check = $this->dao->cariIdAkun($idPengguna);

            if (!$check) {
                return new ServiceResult(
                    false,
                    "Akun tidak ditemukan.",
                    null,
                    404
                );
            }

            $check = $this->dao->cariUsernameAkunLain($username, $idPengguna);

            if ($check !== null) {
                return new ServiceResult(
                    false,
                    "Username sudah digunakan akun lain.",
                    null,
                    409
                );
            }

            $roleCheck = $this->dao->cariRoleAktifUntukUbah($idRole);

            if (!$roleCheck) {
                return new ServiceResult(
                    false,
                    "Role tidak ditemukan atau tidak aktif.",
                    null,
                    400
                );
            }

            if ($password !== "") {

                if (strlen($password) < 6) {
                    return new ServiceResult(
                        false,
                        "Password minimal 6 karakter.",
                        null,
                        400
                    );
                }

                $passwordHash = password_hash(
                    $password,
                    PASSWORD_DEFAULT
                );

                $this->dao->ubahAkunDanPassword($username, $namaLengkap, $idRole, $passwordHash, $idPengguna);

            } else {

                $this->dao->ubahAkun($username, $namaLengkap, $idRole, $idPengguna);
            }

            return new ServiceResult(
                true,
                "Data akun berhasil diubah."
            );
        }

        // ==========================================
        // NONAKTIFKAN AKUN
        // ==========================================

        if ($action === "deactivate") {

            $admin = $this->cekAdmin();

            $idPengguna = (int)($input["id_pengguna"] ?? 0);

            if ($idPengguna <= 0) {
                return new ServiceResult(
                    false,
                    "ID pengguna tidak valid.",
                    null,
                    400
                );
            }

            if ($idPengguna === (int)$admin["id_pengguna"]) {
                return new ServiceResult(
                    false,
                    "Anda tidak dapat menonaktifkan akun sendiri.",
                    null,
                    400
                );
            }

            $check = $this->dao->cariAkunAktif($idPengguna);

            $account = $check;

            if (!$account) {
                return new ServiceResult(
                    false,
                    "Akun tidak ditemukan atau sudah nonaktif.",
                    null,
                    404
                );
            }

            if (strtoupper($account["nama_role"]) === "ADMIN") {

                $adminCount = $this->dao->jumlahAdminAktif();

                if ((int)$adminCount["total"] <= 1) {
                    return new ServiceResult(
                        false,
                        "Tidak dapat menonaktifkan ADMIN terakhir.",
                        null,
                        400
                    );
                }
            }

            $this->dao->nonaktifkanAkun($idPengguna);

            return new ServiceResult(
                true,
                "Akun berhasil dinonaktifkan."
            );
        }

        // ==========================================
        // AKTIFKAN KEMBALI AKUN
        // ==========================================

        if ($action === "activate") {

            $this->cekAdmin();

            $idPengguna = (int)($input["id_pengguna"] ?? 0);

            if ($idPengguna <= 0) {
                return new ServiceResult(
                    false,
                    "ID pengguna tidak valid.",
                    null,
                    400
                );
            }

            $affected = $this->dao->aktifkanAkun($idPengguna);

            if ($affected === 0) {

                $check = $this->dao->cariStatusAkun($idPengguna);

                $account = $check;

                if (!$account || (int)$account["aktif"] === 1) {
                    return new ServiceResult(
                        false,
                        "Akun tidak ditemukan atau sudah aktif.",
                        null,
                        404
                    );
                }
            }

            return new ServiceResult(
                true,
                "Akun berhasil diaktifkan kembali."
            );
        }

        // ==========================================
        // ACTION TIDAK DIKENAL
        // ==========================================

        return new ServiceResult(
            false,
            "Action tidak ditemukan.",
            null,
            404
        );
    }
}
