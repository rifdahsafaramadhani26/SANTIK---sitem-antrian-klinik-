<?php
require_once __DIR__ . '/../app/core/Controller.php';
Controller::dispatch($_GET['module'] ?? '');
