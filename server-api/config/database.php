
<?php

class Database {

    private $host = "localhost";
    private $username = "root";
    private $password = "";
    private $database = "db_antrian_klinik";

    public function getConnection() {

        $connection = new mysqli(
            $this->host,
            $this->username,
            $this->password,
            $this->database
        );

        if ($connection->connect_error) {
            die("Koneksi gagal: " . $connection->connect_error);
        }

        return $connection;
    }
}
