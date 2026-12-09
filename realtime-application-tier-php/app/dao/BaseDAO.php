<?php
require_once __DIR__ . '/../core/Model.php';

abstract class BaseDAO {
    protected ?mysqli $conn;
    private bool $useUtf8;

    public function __construct(?mysqli $conn = null, bool $useUtf8 = false) {
        $this->conn = $conn;
        $this->useUtf8 = $useUtf8;
    }

    protected function connection(): mysqli {
        if ($this->conn === null) {
            $this->conn = Model::connection();
            if ($this->useUtf8) { $this->conn->set_charset('utf8mb4'); }
        }
        return $this->conn;
    }

    protected function statement(string $sql, string $types = '', array $params = []): mysqli_stmt {
        $stmt = $this->connection()->prepare($sql);
        if (!$stmt) { throw new RuntimeException($this->connection()->error); }
        if ($types !== '') { $stmt->bind_param($types, ...$params); }
        // Execute while bound parameters are still in scope.
        try {
            if (!$stmt->execute()) { throw new RuntimeException($stmt->error); }
            return $stmt;
        } catch (Throwable $e) { $stmt->close(); throw $e; }
    }

    protected function rows(string $sql, string $types = '', array $params = []): array {
        $stmt = $this->statement($sql, $types, $params);
        try { return $stmt->get_result()->fetch_all(MYSQLI_ASSOC); }
        finally { $stmt->close(); }
    }

    protected function row(string $sql, string $types = '', array $params = []): ?array {
        $stmt = $this->statement($sql, $types, $params);
        try { return $stmt->get_result()->fetch_assoc(); }
        finally { $stmt->close(); }
    }

    protected function change(string $sql, string $types = '', array $params = []): int {
        $stmt = $this->statement($sql, $types, $params);
        try { return $stmt->affected_rows; }
        finally { $stmt->close(); }
    }

    public function beginTransaction(): void { $this->connection()->begin_transaction(); }
    public function commit(): void { $this->connection()->commit(); }
    public function rollback(): void { $this->connection()->rollback(); }
    public function insertId(): int { return (int)$this->connection()->insert_id; }
}
