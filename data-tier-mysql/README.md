# SANTIK — Data Tier MySQL

- `db_antrian_klinik.sql`: dump asli dari ZIP kelompok.
- `schema.sql`: struktur asli kelompok.
- `db_antrian_klinik_500k.local.sql`: dump besar yang diberikan sebelumnya, disimpan lokal dan diabaikan Git. Gunakan hanya setelah memastikan semua data dan akun aman untuk tujuan tugas. Jangan publikasikan data pasien asli atau kredensial.

Buat database `db_antrian_klinik` dahulu, kemudian impor salah satu dump ke database kosong (bukan keduanya). Untuk dump besar, gunakan terminal MySQL/Laragon: `mysql -u root db_antrian_klinik < db_antrian_klinik_500k.local.sql` (di Command Prompt, dari folder data-tier). Verifikasi dengan `SELECT COUNT(*) FROM pasien;`.
