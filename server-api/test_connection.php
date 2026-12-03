
<?php

require_once __DIR__ . "/config/database.php";

$database = new Database();
$conn = $database->getConnection();

echo "Koneksi PHP ke MySQL berhasil!";

$conn->close();
