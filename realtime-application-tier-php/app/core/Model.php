<?php
require_once __DIR__ . '/../config/Database.php';

// Common data-access entry point for all SANTIK modules.
class Model {
    public static function connection(): mysqli {
        return (new Database())->getConnection();
    }
}
