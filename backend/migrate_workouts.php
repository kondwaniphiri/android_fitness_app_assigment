<?php
if (PHP_SAPI !== 'cli') { http_response_code(404); exit; }
require_once __DIR__.'/api_endpoints/Connection.php';
$conn=(new Connection())->connect();
if (!$conn) throw new RuntimeException('Database unavailable');
$conn->query("CREATE TABLE IF NOT EXISTS workout_records (
 session_id BIGINT AUTO_INCREMENT PRIMARY KEY,user_id INT NOT NULL,exercise VARCHAR(100) NOT NULL,
 metric1 DECIMAL(10,2) NOT NULL,metric2 DECIMAL(10,2) NOT NULL,metric3 DECIMAL(10,2) NOT NULL,
 calories DECIMAL(10,2) NOT NULL,request_id VARCHAR(64) NOT NULL,
 body_weight DECIMAL(10,2) NULL,duration_minutes DECIMAL(10,2) NULL,recorded_at DATETIME NULL,
 UNIQUE KEY unique_request(user_id,request_id),INDEX(user_id,exercise)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
$conn->query("INSERT IGNORE INTO workout_records (user_id,exercise,metric1,metric2,metric3,calories,request_id,recorded_at)
 SELECT id,exercise,COALESCE(metric1,0),COALESCE(metric2,0),COALESCE(metric3,0),COALESCE(calories,0),
 CONCAT('legacy:',exercise),NULL FROM progress
 WHERE COALESCE(metric1,0)<>0 OR COALESCE(metric2,0)<>0 OR COALESCE(metric3,0)<>0 OR COALESCE(calories,0)<>0");
$conn->query("UPDATE activities SET unit2='km/h',metric3='Elevation Gain' WHERE name='Cycling'");
$conn->query("UPDATE activities SET unit2='steps/sec',unit3='bpm' WHERE name='Running'");
$conn->query("UPDATE activities SET unit2='bpm' WHERE name='Swimming'");
echo "Workout history ready. Existing progress preserved; login unchanged.\n";
