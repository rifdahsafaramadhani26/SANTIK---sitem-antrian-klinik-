# SANTIK -- Sistem Antrian Klinik

SANTIK (Sistem Antrian Klinik) merupakan aplikasi desktop untuk
mengelola pelayanan dan antrian pasien pada klinik secara terintegrasi
dan real-time. Aplikasi ini dikembangkan menggunakan Java Swing sebagai
client, PHP Native sebagai application tier, MySQL sebagai database
management system, serta Node.js WebSocket Server untuk mendukung
komunikasi real-time.

Pengembangan sistem menggunakan pendekatan **3-Tier Architecture
Pattern** (client-tier, application-tier, data-tier) dan **Layered
Architecture Pattern** (presentation layer, business logic layer, data
access layer, dan data source layer).

## 3-Tier Architecture Pattern + WebSocket Server

### 1. Realtime Client-Tier (Java Swing)

**Presentation Layer (MVC Pattern)**

-   `model/` -- Mengelola struktur dan representasi data aplikasi.
-   `view/` -- Menampilkan antarmuka pengguna (GUI).
-   `controller/` -- Menghubungkan tampilan dengan proses aplikasi.
-   `api/` -- Mengelola komunikasi HTTP dengan PHP Application Tier.
-   `realtime/` -- Menangani komunikasi dan pembaruan data secara
    real-time.

**Teknologi:** Java, Java Swing, HTTP Client, JSON, WebSocket Client.

Folder: [`realtime-client-tier-swing/`](./realtime-client-tier-swing/)

### 2. Realtime Application-Tier (PHP Native)

**Business Logic Layer (Service Layer Pattern)**

-   `app/services/` -- Menangani proses bisnis dan aturan aplikasi.
-   `app/controllers/` -- Mengatur alur request dan response API.
-   `app/core/` -- Menyediakan komponen inti aplikasi dan pengelolaan
    hasil layanan.

**Data Access Layer (DAO Pattern)**

-   `app/dao/` -- Menangani operasi akses data ke database.
-   `app/core/Model.php` -- Menyediakan koneksi database untuk proses
    akses data.
-   `app/models/` -- Menyimpan model data yang digunakan aplikasi.

**Public API**

-   `public/` -- Menjadi entry point untuk mengakses endpoint API.

**Teknologi:** PHP Native, MySQLi, REST API, JSON, DAO Pattern, Service
Layer Pattern.

Folder:
[`realtime-application-tier-php/`](./realtime-application-tier-php/)

### 3. Data-Tier (DBMS MySQL)

**Data Source Layer**

-   Database Engine -- Mengelola penyimpanan dan pengolahan data.
-   `db_antrian_klinik.sql` -- Database utama sistem antrian klinik.
-   `schema.sql` -- Struktur tabel dan relasi database.
-   `migrations/` -- Menyimpan perubahan struktur database.
-   `seeds/` -- Menyediakan data awal untuk kebutuhan pengujian.

**Teknologi:** MySQL, Relational Database, SQL.

Folder: [`data-tier-mysql/`](./data-tier-mysql/)

### 4. Realtime WebSocket Server (Node.js + WebSocket)

**Realtime Communication Layer**

-   `server.js` -- Menjalankan server WebSocket.
-   `package.json` -- Mengelola dependensi dan konfigurasi proyek
    Node.js.
-   WebSocket Connection -- Menangani koneksi antara server dan client.
-   Realtime Event -- Mendukung pengiriman pembaruan informasi antrian
    secara langsung.

**Teknologi:** Node.js, WebSocket (WS).

Folder: [`realtime-websocket-server/`](./realtime-websocket-server/)

------------------------------------------------------------------------

## Fitur Utama Sistem

1.  Login dan autentikasi pengguna berdasarkan hak akses.
2.  Manajemen akun admin, petugas, dan dokter.
3.  Manajemen data pasien.
4.  Manajemen data dokter dan poli.
5.  Pengelolaan jadwal praktik dokter.
6.  Pendaftaran kunjungan pasien.
7.  Pengelolaan nomor dan status antrian.
8.  Manajemen pemeriksaan pasien.
9.  Riwayat kunjungan dan pemeriksaan.
10. Pembaruan informasi antrian secara real-time menggunakan WebSocket.

## Akun Login untuk Pengujian

Berikut merupakan akun yang dapat digunakan untuk mencoba aplikasi
SANTIK berdasarkan masing-masing role.

### 1. Login Admin

  No.   Username         Password
  ----- ---------------- --------------------
  1     `admin`          `SantikAdmin2026!`
  2     `rani Permana`   `rani123`

### 2. Login Petugas

  No.   Username         Password
  ----- ---------------- --------------
  1     `petugas coba`   `petugas123`

### 3. Login Dokter

  No.   Username        Password
  ----- --------------- ---------------
  1     `Dokter_coba`   `dokter123`
  2     `shevrina`      `shevrina123`

> **Catatan:** Akun di atas disediakan untuk keperluan demonstrasi dan
> pengujian aplikasi. Jangan menggunakan atau mengunggah password akun
> produksi ke repository publik. Untuk penggunaan sebenarnya, gunakan
> akun masing-masing dan ganti password bawaan.

## Alur Komunikasi Sistem

1.  Pengguna berinteraksi melalui aplikasi desktop Java Swing.
2.  Client mengirimkan request ke PHP Application Tier melalui REST API.
3.  Controller meneruskan proses ke Service untuk menjalankan business
    logic.
4.  Service menggunakan DAO untuk mengakses database MySQL.
5.  Database mengembalikan data yang diminta melalui DAO dan Service.
6.  PHP mengirimkan response dalam format JSON kepada client.
7.  WebSocket Server mendukung distribusi pembaruan informasi antrian
    secara real-time kepada client yang terhubung.

## Teknologi yang Digunakan

  Komponen                  Teknologi
  ------------------------- -----------------------------
  Client Tier               Java Swing
  Application Tier          PHP Native
  Data Access               DAO Pattern
  Business Logic            Service Layer Pattern
  Database                  MySQL
  Realtime Server           Node.js + WebSocket
  API Communication         REST API, HTTP, JSON
  Development Environment   Laragon, Visual Studio Code

## Struktur Repository

``` text
SANTIK/
│
├── realtime-client-tier-swing/
│   ├── lib/
│   └── src/
│       ├── api/
│       ├── controller/
│       ├── model/
│       ├── realtime/
│       └── view/
│
├── realtime-application-tier-php/
│   ├── app/
│   │   ├── config/
│   │   ├── controllers/
│   │   ├── core/
│   │   ├── dao/
│   │   ├── models/
│   │   └── services/
│   ├── public/
│   └── tests/
│
├── data-tier-mysql/
│   ├── db_antrian_klinik.sql
│   ├── schema.sql
│   ├── migrations/
│   └── seeds/
│
├── realtime-websocket-server/
│   ├── server.js
│   └── package.json
│
└── README.md
```

## Tujuan Pengembangan

Sistem ini dikembangkan untuk menerapkan konsep arsitektur perangkat
lunak berbasis tiga tier, pemisahan tanggung jawab menggunakan Layered
Architecture, pengelolaan data menggunakan DAO Pattern, serta komunikasi
real-time menggunakan WebSocket Server.

Dengan arsitektur tersebut, setiap komponen memiliki tanggung jawab
masing-masing sehingga sistem lebih terstruktur, mudah dikembangkan, dan
mudah dipelihara.
