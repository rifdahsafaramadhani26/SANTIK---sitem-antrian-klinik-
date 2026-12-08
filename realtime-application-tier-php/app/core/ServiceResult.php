<?php
// Internal result; only controllers serialize HTTP responses.
final class ServiceResult {
    public function __construct(public bool $status, public string $message,
        public mixed $data = null, public int $code = 200,
        public ?array $raw = null) {}
    public static function raw(array $body): self {
        return new self((bool)$body['status'], $body['message'], raw: $body);
    }
}
final class ServiceRejection extends RuntimeException {
    public function __construct(public ServiceResult $result) {
        parent::__construct($result->message, $result->code);
    }
}
