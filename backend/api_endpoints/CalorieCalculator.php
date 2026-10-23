<?php
function workoutNumber($key) {
 $v=$_POST[$key] ?? null;
 if(!is_string($v)||!is_numeric($v)||!is_finite((float)$v)||(float)$v<0||(float)$v>99999999.99)
  throw new InvalidArgumentException('Invalid number: '.$key);
 return (float)$v;
}
function estimateCalories($activity,$kg,$minutes) {
 $mets=['Walking'=>3.8,'Running'=>8.0,'Cycling'=>7.0,'Swimming'=>5.8,'Rowing'=>5.0,'Weight Lifting'=>3.5];
 if(!isset($mets[$activity])||!is_finite($kg)||!is_finite($minutes)||$kg<=0||$kg>500||$minutes<=0||$minutes>1440)
  throw new InvalidArgumentException('Enter a valid workout, body weight and duration');
 return round($mets[$activity]*3.5*$kg/200*$minutes,2);
}