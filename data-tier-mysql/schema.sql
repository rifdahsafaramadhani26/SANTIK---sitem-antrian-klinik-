
-- =====================================================
-- SISTEM ANTRIAN KLINIK
-- Kelompok 7 - Tugas Besar PBO
-- Studi Kasus: Puskesmas Sindang
-- =====================================================

CREATE DATABASE IF NOT EXISTS db_antrian_klinik;

USE db_antrian_klinik;

-- =====================================================
-- MODUL 1: MANAJEMEN AKUN DAN HAK AKSES
-- Penanggung jawab: Shevrina
-- =====================================================

CREATE TABLE role (
    id_role INT AUTO_INCREMENT PRIMARY KEY,
    nama_role VARCHAR(50) NOT NULL UNIQUE,
    deskripsi VARCHAR(255),
    aktif BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    id_role INT NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    aktif BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_pengguna_role
        FOREIGN KEY (id_role)
        REFERENCES role(id_role)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =====================================================
-- MODUL 2: MANAJEMEN DATA PASIEN
-- Penanggung jawab: Shevrina
-- =====================================================

CREATE TABLE pasien (
    id_pasien INT AUTO_INCREMENT PRIMARY KEY,
    id_pengguna INT UNIQUE NULL,
    no_rekam_medis VARCHAR(30) NOT NULL UNIQUE,
    nama_pasien VARCHAR(100) NOT NULL,
    tanggal_lahir DATE,
    jenis_kelamin ENUM('L', 'P'),
    no_telepon VARCHAR(20),
    alamat TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_pasien_pengguna
        FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id_pengguna)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- =====================================================
-- MODUL 3: MANAJEMEN DOKTER, POLI, DAN JADWAL
-- Penanggung jawab: Alfia
-- =====================================================

CREATE TABLE poli (
    id_poli INT AUTO_INCREMENT PRIMARY KEY,
    kode_poli VARCHAR(20) NOT NULL UNIQUE,
    nama_poli VARCHAR(100) NOT NULL,
    keterangan TEXT,
    aktif BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE dokter (
    id_dokter INT AUTO_INCREMENT PRIMARY KEY,
    id_pengguna INT UNIQUE NULL,
    nama_dokter VARCHAR(100) NOT NULL,
    no_sip VARCHAR(50) UNIQUE,
    spesialisasi VARCHAR(100),
    aktif BOOLEAN DEFAULT TRUE,

    CONSTRAINT fk_dokter_pengguna
        FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id_pengguna)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE jadwal_praktik (
    id_jadwal INT AUTO_INCREMENT PRIMARY KEY,
    id_dokter INT NOT NULL,
    id_poli INT NOT NULL,
    hari ENUM(
        'Senin', 'Selasa', 'Rabu', 'Kamis',
        'Jumat', 'Sabtu', 'Minggu'
    ) NOT NULL,
    jam_mulai TIME NOT NULL,
    jam_selesai TIME NOT NULL,
    kuota_antrean INT NOT NULL DEFAULT 20,
    aktif BOOLEAN DEFAULT TRUE,

    CONSTRAINT fk_jadwal_dokter
        FOREIGN KEY (id_dokter)
        REFERENCES dokter(id_dokter)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_jadwal_poli
        FOREIGN KEY (id_poli)
        REFERENCES poli(id_poli)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_jam_praktik
        CHECK (jam_selesai > jam_mulai),

    CONSTRAINT chk_kuota
        CHECK (kuota_antrean > 0)
) ENGINE=InnoDB;

-- =====================================================
-- MODUL 4: PENDAFTARAN KUNJUNGAN PASIEN
-- Penanggung jawab: Alfia
-- =====================================================

CREATE TABLE kunjungan (
    id_kunjungan INT AUTO_INCREMENT PRIMARY KEY,
    id_pasien INT NOT NULL,
    id_jadwal INT NOT NULL,
    tanggal_kunjungan DATE NOT NULL,
    waktu_daftar TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    keluhan_singkat TEXT,
    status_kunjungan ENUM(
        'Terdaftar',
        'Dibatalkan',
        'Selesai'
    ) DEFAULT 'Terdaftar',

    CONSTRAINT fk_kunjungan_pasien
        FOREIGN KEY (id_pasien)
        REFERENCES pasien(id_pasien)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_kunjungan_jadwal
        FOREIGN KEY (id_jadwal)
        REFERENCES jadwal_praktik(id_jadwal)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    INDEX idx_tanggal_kunjungan (tanggal_kunjungan)
) ENGINE=InnoDB;

-- =====================================================
-- MODUL 5: MANAJEMEN DAN MONITORING ANTREAN
-- Penanggung jawab: Rifah
-- =====================================================

CREATE TABLE status_antrean (
    id_status INT AUTO_INCREMENT PRIMARY KEY,
    kode_status VARCHAR(30) NOT NULL UNIQUE,
    nama_status VARCHAR(50) NOT NULL,
    keterangan VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE antrean (
    id_antrean INT AUTO_INCREMENT PRIMARY KEY,
    id_kunjungan INT NOT NULL UNIQUE,
    id_status INT NOT NULL,
    nomor_antrean VARCHAR(20) NOT NULL,
    urutan_antrean INT NOT NULL,
    waktu_dipanggil DATETIME NULL,
    jumlah_panggilan INT DEFAULT 0,
    catatan_petugas TEXT,

    CONSTRAINT fk_antrean_kunjungan
        FOREIGN KEY (id_kunjungan)
        REFERENCES kunjungan(id_kunjungan)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_antrean_status
        FOREIGN KEY (id_status)
        REFERENCES status_antrean(id_status)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CHECK (urutan_antrean > 0),
    CHECK (jumlah_panggilan >= 0),

    INDEX idx_antrean_status (id_status)
) ENGINE=InnoDB;

-- =====================================================
-- MODUL 6: MANAJEMEN PELAYANAN PEMERIKSAAN
-- Penanggung jawab: Rifah
-- =====================================================

CREATE TABLE pemeriksaan (
    id_pemeriksaan INT AUTO_INCREMENT PRIMARY KEY,
    id_antrean INT NOT NULL UNIQUE,
    id_dokter INT NOT NULL,
    waktu_mulai DATETIME NULL,
    waktu_selesai DATETIME NULL,
    status_pemeriksaan ENUM(
        'Belum Dimulai',
        'Sedang Berlangsung',
        'Selesai'
    ) DEFAULT 'Belum Dimulai',
    catatan_layanan TEXT,

    CONSTRAINT fk_pemeriksaan_antrean
        FOREIGN KEY (id_antrean)
        REFERENCES antrean(id_antrean)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_pemeriksaan_dokter
        FOREIGN KEY (id_dokter)
        REFERENCES dokter(id_dokter)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =====================================================
-- DATA AWAL STATUS ANTREAN
-- =====================================================

INSERT INTO status_antrean
    (kode_status, nama_status, keterangan)
VALUES
    ('MENUNGGU', 'Menunggu', 'Pasien menunggu dipanggil'),
    ('DIPANGGIL', 'Dipanggil', 'Pasien sedang dipanggil'),
    ('DIPERIKSA', 'Sedang Diperiksa', 'Pasien sedang diperiksa'),
    ('SELESAI', 'Selesai', 'Pelayanan telah selesai'),
    ('TIDAK_HADIR', 'Tidak Hadir', 'Pasien tidak hadir'),
    ('DIBATALKAN', 'Dibatalkan', 'Antrean dibatalkan');

-- =====================================================
-- SELESAI MEMBUAT DATABASE DAN 10 TABEL
-- =====================================================
