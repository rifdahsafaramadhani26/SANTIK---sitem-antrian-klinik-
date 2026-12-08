# SANTIK — Sistem Antrian Klinik

Empat folder mengikuti acuan dosen: Java Swing, PHP Application Tier, Node.js WebSocket, MySQL Data Tier. Satu repository Git untuk mempertahankan hash commit asli kelompok.

1. [Client Swing](realtime-client-tier-swing/README.md)
2. [Application PHP](realtime-application-tier-php/README.md)
3. [WebSocket Node.js](realtime-websocket-server/README.md)
4. [Data MySQL](data-tier-mysql/README.md)

## Menjalankan
Ekstrak folder ke `C:\laragon\www\SANTIK-SISTEM-ANTRIAN-KLINIK`, aktifkan Apache/MySQL, impor database bila perlu, jalankan WebSocket (`npm install`, `npm start` di folder server), kemudian jalankan Swing sesuai README. Jangan jalankan server Java dan Node pada port yang sama.

## Riwayat dan batasan
ZIP sumber berakhir di `d2cfd12`. Commit asli dipertahankan, tanpa penulisan ulang author/hash. Dua commit baru dibuat oleh asisten migrasi, bukan anggota kelompok. Update GitHub `339cd4c` tidak ada dalam ZIP dan harus digabung sebelum publikasi. Remote lama diganti nama menjadi `source` dan push ke sana dinonaktifkan. Jangan push sebelum menyelesaikan integrasi dan memeriksa data serta konfigurasi. Semua modul perlu diuji di Laragon. DAO belum dipisahkan sepenuhnya.
