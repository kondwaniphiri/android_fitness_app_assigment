<?php
header('Content-Type: application/json');
http_response_code(200);
echo json_encode([
    'ok' => true,
    'server_time' => date('c'),
    'message' => 'ping response from server'
]);
?>