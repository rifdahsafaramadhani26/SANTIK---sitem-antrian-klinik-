# SANTIK — Application Tier PHP

Endpoint publik berada di `public/<modul>/index.php`. `app/core/Controller.php` melakukan dispatch ke controller klinik. Koneksi MySQL melalui `app/core/Model.php` dan `app/config/Database.php`. Fungsi layanan yang sudah ada dipisah ke `app/services`; query pembantu pemeriksaan berada di `app/models/PemeriksaanDao.php`.

Refactoring DAO belum menyeluruh: beberapa query masih berada di controller/service agar perilaku modul asli tetap dipertahankan. Tidak ada endpoint Mahasiswa yang dipakai.

Laragon: aktifkan Apache dan MySQL, pastikan DB `db_antrian_klinik` tersedia. Uji `test_connection.php`. Konfigurasi default root lokal tanpa password mengikuti sumber; ubah untuk lingkungan lain.
