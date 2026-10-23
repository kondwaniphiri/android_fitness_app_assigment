<?php

// For API responses we must avoid sending PHP warnings/notices to stdout
// (they often contain HTML like <br> and break JSON parsing on the client).
ini_set('display_errors', 0);
ini_set('display_startup_errors', 0);
ini_set('log_errors', 1);
error_reporting(E_ALL);

include_once __DIR__ . '/Db.php'; // correct file that defines class DbOperations

$response = array();


if($_SERVER['REQUEST_METHOD']=='POST'){

    if($_POST['action']=="test"){
        $db = new DbOperations();
        $bucho = $db->addSession($_POST['id']);
        $response = $bucho;
    }

// login
if($_POST['action']=="login"){
    $db = new DbOperations();
    // call login once and reuse the result
    $loginResult = $db->login($_POST['username'],$_POST['password']);
    if($loginResult){
        $response = $loginResult;
        $response["login"] = true;
        $response["error"] = false;
        $response["message"] = "welcome ".$_POST['username'];
    }else{
        $response["login"] = false ;
        $response["error"] = true ;
        $response["message"] = "Wrong password or username entered, please try again" ;
    }
}
// login


// add user
    if($_POST['action']=="register"){
        $db = new DbOperations();
        // avoid calling createUser multiple times (it would re-run DB logic)
        $createResult = $db->createUser($_POST['username'],$_POST['password']);
        if($createResult == "added"){
                $response = $db->export;
                $response ["error"] = "false";
                $response ["message"] = "User Successfully added!";
            }else if($createResult == "exists"){
                $response ["error"] = "true";
                $response ["message"] = "Username ".$_POST['username']." already exists, please try a different username";
            }else{
                $response["error"] = "true";
                $response["message"] = "Something went wrong, try again";
            }
    }
// add user


// Save a dated workout and retain the latest progress.
if (($_POST['action'] ?? '') === 'updateSession') {
    header('Content-Type: application/json; charset=utf-8');
    try {
        require_once __DIR__ . '/CalorieCalculator.php';
        $id=filter_var($_POST['id'] ?? null,FILTER_VALIDATE_INT,['options'=>['min_range'=>1]]);
        $workout=$_POST['workout'] ?? '';
        $requestId=$_POST['request_id'] ?? '';
        if (!$id || !is_string($workout) || !is_string($requestId) ||
            !preg_match('/^[a-f0-9-]{36}$/D',$requestId)) throw new InvalidArgumentException('Invalid workout request');
        $m1=workoutNumber('metric1'); $m2=workoutNumber('metric2'); $m3=workoutNumber('metric3');
        $weight=workoutNumber('body_weight'); $duration=workoutNumber('duration_minutes');
        $cal=estimateCalories($workout,$weight,$duration);
        $db=new DbOperations();
        $db->updateSession($id,$m1,$m2,$m3,$cal,$workout,$requestId,$weight,$duration);
        echo json_encode(['error'=>false,'message'=>'Workout saved']);
    } catch (InvalidArgumentException $e) {
        echo json_encode(['error'=>true,'message'=>$e->getMessage()]);
    } catch (Throwable $e) {
        error_log((string)$e);
        echo json_encode(['error'=>true,'message'=>'Could not save workout. Check database setup.']);
    }
    exit;
}
if (($_POST['action'] ?? '') === 'retrieveHistory') {
    header('Content-Type: application/json; charset=utf-8');
    try {
        $db=new DbOperations();
        echo json_encode(['error'=>false,'data'=>$db->retrieveHistory((int)($_POST['id'] ?? 0),$_POST['workout'] ?? '')]);
    } catch (Throwable $e) {
        error_log((string)$e);
        echo json_encode(['error'=>true,'message'=>'Could not load workout history']);
    }
    exit;
}
// add session

// update Goal
if($_POST['action']=="updateGoal"){
    $db = new DbOperations();
    if($db->updateGoal($_POST['id'],  $_POST['goal'])){
            $response ["error"] = "false";
            $response ["message"] = " Goal successfully updated!";
        }else{
            $response["error"] = "true";
            $response["message"] = "Something went wrong, try again";
        }
}
// add Goal



// add session
if($_POST['action']=="addSession"){
    $db = new DbOperations();
    if($db->addSession($_POST['id'])){
            $response ["error"] = "false";
            $response ["message"] = " Successfully added!";
        }else{
            $response["error"] = "true";
            $response["message"] = "Something went wrong, try again";
        }
}
// add session

// retrieve all workouts
if($_POST['action']=="retrieveWorkouts"){
    $db = new DbOperations();
    $response = $db->retrieveWorkout();
}
// retrieve all workouts


// retrieve progress

if($_POST['action']=="retrieveProgress"){

    $db = new DbOperations();
    if($db->retrieveProgress($_POST['id'],$_POST['workout'])){
        $response = $db->retrieveProgress($_POST['id'], $_POST['workout']);
    }else{
        $response['error'] = true;
    }
}
// retrieve progress

// retrieve progress

if($_POST['action']=="retrieveGoal"){

    $db = new DbOperations();
    if($db->retrieveGoal($_POST['id'])){

        $response['data'] = $db->retrieveGoal($_POST['id']);
    }else{
        $response['error'] = true;
    }
}
// retrieve progress


}

echo json_encode($response);

?>
