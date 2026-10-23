<?php
$localPath = __DIR__ . '/config.local.php';
$local = is_file($localPath) ? require $localPath : [];
foreach (['NAME' => 'fitness_app', 'HOST' => 'localhost', 'USER' => 'root', 'PASSWORD' => ''] as $key => $default) {
    $value = getenv('FITNESS_DB_' . $key);
    define('DB_' . $key, $value !== false ? $value : ($local[strtolower($key)] ?? $default));
}
