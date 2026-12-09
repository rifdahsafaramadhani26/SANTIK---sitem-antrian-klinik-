<?php
require_once __DIR__ . '/../app/core/Model.php';
$conn = Model::connection();
echo 'Koneksi PHP ke MySQL berhasil!';
$conn->close();
