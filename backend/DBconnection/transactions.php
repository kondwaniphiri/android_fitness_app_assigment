<?php

include_once 'DbOperations.php';

$response = array();




if($_SERVER['REQUEST_METHOD']=='POST'){

    if($_POST['action']=="test"){
        $db = new DbOperations();
        $db->__constuct();
        $bucho = $db->addSession($_POST['id']);
        $response = $bucho;
    }

// login
if($_POST['action']=="login"){
    $db = new DbOperations();
    $db->__constuct();
    if($db->login($_POST['username'],$_POST['password'])){
        $response = $db->login($_POST['username'],$_POST['password']);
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
        $db->__constuct();
        if($db->createUser($_POST['username'],$_POST['password']) == "added"){
                $response = $db->export;
                $response ["error"] = "false";
                $response ["message"] = "User Successfully added!";
            }else if($db->createUser($_POST['username'],$_POST['password']) == "exists"){
                $response ["error"] = "true";
                $response ["message"] = "Username ".$_POST['username']." already exists, please try a different username";
            }else{
                $response["error"] = "true";
                $response["message"] = "Something went wrong, try again";
            }
    }
// add user


// update session
if($_POST['action']=="updateSession"){
    $db = new DbOperations();
    $db->__constuct();
    if($db->updateSession($_POST['id'], $_POST['metric1'], $_POST['metric2'], $_POST['metric3'], $_POST['cal'], $_POST['workout'])){
            $response ["error"] = "false";
            $response ["message"] = " Successfully updated!";
        }else{
            $response["error"] = "true";
            $response["message"] = "Something went wrong, try again";
        }
}
// add session

// update Goal
if($_POST['action']=="updateGoal"){
    $db = new DbOperations();
    $db->__constuct();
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
    $db->__constuct();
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
    $db->__constuct();
    $response = $db->retrieveWorkout();
}
// retrieve all workouts


// retrieve progress

if($_POST['action']=="retrieveProgress"){

    $db = new DbOperations();
    $db->__constuct();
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
    $db->__constuct();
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