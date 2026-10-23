<?php
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);
require_once __DIR__.'/../api_endpoints/Constants.php';
$name='fitness_test_'.bin2hex(random_bytes(6));
if(!preg_match('/^fitness_test_[a-f0-9]{12}$/D',$name)) throw new RuntimeException('Invalid test database');
$conn=new mysqli(DB_HOST,DB_USER,DB_PASSWORD);
$conn->query("CREATE DATABASE ".$name." CHARACTER SET utf8mb4");
function check($ok,$message) { if(!$ok) throw new RuntimeException($message); echo "PASS: ".$message."\n"; }
try {
 $conn->select_db($name);
 $dump=file_get_contents(__DIR__.'/../api_endpoints/fitness_app.sql');
 preg_match_all('/CREATE TABLE.*?;/s',$dump,$creates);
 foreach($creates[0] as $sql) $conn->query($sql);
 preg_match_all('/ALTER TABLE.*?;/s',$dump,$alters);
 foreach($alters[0] as $sql) $conn->query($sql);
 preg_match('/INSERT INTO `activities`.*?;/s',$dump,$activities);
 $conn->query($activities[0]);
 $conn->query("INSERT INTO users(username,password) VALUES ('test-user','unchanged')");
 $id=$conn->insert_id;

 $conn->query("INSERT INTO progress (id,exercise,metric1,metric2,metric3,calories,goal) VALUES (".$id.",'Walking',10,2,3,40,'100')");
 // Migration runs in a subprocess with only FITNESS_DB_NAME overridden.
 $command=[PHP_BINARY,'-n','-d','extension_dir='.ini_get('extension_dir'),'-d','extension=mysqli',__DIR__.'/../migrate_workouts.php'];
 $previous=getenv('FITNESS_DB_NAME');
 putenv('FITNESS_DB_NAME='.$name);
 $process=proc_open($command,[1=>['pipe','w'],2=>['pipe','w']],$pipes);
 $output=stream_get_contents($pipes[1]); $error=stream_get_contents($pipes[2]);
 fclose($pipes[1]); fclose($pipes[2]); $exit=proc_close($process);
 check($exit===0,'history migration succeeds in isolated database: '.$output);
 check($conn->query("SELECT COUNT(*) AS n FROM workout_records")->fetch_assoc()['n']==1,'legacy progress preserved');
 $process=proc_open($command,[1=>['pipe','w'],2=>['pipe','w']],$pipes);
 stream_get_contents($pipes[1]); stream_get_contents($pipes[2]); fclose($pipes[1]); fclose($pipes[2]);
 check(proc_close($process)===0 && $conn->query("SELECT COUNT(*) AS n FROM workout_records")->fetch_assoc()['n']==1,'migration can be rerun without duplicates');
 // Exercise API through subprocesses so the application's database is never selected.
 function api($post) {
  $code='$_SERVER["REQUEST_METHOD"]="POST";$_POST='.var_export($post,true).';require '.var_export(realpath(__DIR__.'/../api_endpoints/API_endpoint.php'),true).';';
  $proc=proc_open([PHP_BINARY,'-n','-d','extension_dir='.ini_get('extension_dir'),'-d','extension=mysqli','-r',$code],[1=>['pipe','w'],2=>['pipe','w']],$pipes);
  $out=stream_get_contents($pipes[1]); $err=stream_get_contents($pipes[2]);
  fclose($pipes[1]); fclose($pipes[2]);
  if(proc_close($proc)!==0) throw new RuntimeException('API failed: '.$err);
  return json_decode($out,true,512,JSON_THROW_ON_ERROR);
 }
 $post=['action'=>'updateSession','id'=>(string)$id,'metric1'=>'100','metric2'=>'2','metric3'=>'30','cal'=>'999999',
  'workout'=>'Walking','body_weight'=>'70','duration_minutes'=>'30','request_id'=>'11111111-1111-1111-1111-111111111111'];
 check(api($post)['error']===false,'workout save accepted');
 check(api($post)['error']===false,'same save safely replayed');
 $post['request_id']='22222222-2222-2222-2222-222222222222'; $post['duration_minutes']='60';
 check(api($post)['error']===false,'second save accepted');
 $rows=api(['action'=>'retrieveHistory','id'=>(string)$id,'workout'=>'Walking'])['data'];
 check(count($rows)===3,'history includes legacy record and two new workouts');
 check((float)$rows[0]['calories']===279.3,'server calculates calories instead of trusting client value');
 check((float)$rows[1]['calories']===139.65,'weight and duration formula verified');
 check($rows[0]['recorded_at']!==null && $rows[2]['recorded_at']===null,'new workouts dated and legacy dates left unknown');
 check((float)api(['action'=>'retrieveProgress','id'=>(string)$id,'workout'=>'Walking'])['calories']===279.3,'latest progress matches latest save');
 check($conn->query('SELECT goal FROM progress WHERE id='.$id)->fetch_assoc()['goal']==='100','existing goal preserved');
 $post['metric1']='-1'; check(api($post)['error']===true,'negative metric rejected');
 $post['metric1']='NaN'; check(api($post)['error']===true,'nonfinite metric rejected');
 $post['metric1']='100'; $post['duration_minutes']='0'; check(api($post)['error']===true,'zero duration rejected');
 $post['duration_minutes']='60'; $post['workout']='Unknown'; check(api($post)['error']===true,'unknown workout rejected');
 check(api(['action'=>'login','username'=>'test-user','password'=>'unchanged'])['login']===true,'existing login behavior retained');
 putenv($previous===false ? 'FITNESS_DB_NAME' : 'FITNESS_DB_NAME='.$previous);
 echo "All workout checks passed.\n";
} finally {
 // Only the generated and validated test database is removed.
 $conn->query("DROP DATABASE ".$name);
}