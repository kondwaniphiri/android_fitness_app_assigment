<?php

Class DbOperations{

    private $conn;
    public $export;

    function __constuct(){
        require_once dirname(__FILE__).'/Connection.php';
        $db = new Connection();
        $this->conn = $db->connect();
    }

    // check user
    function checkUser($username){
        $statement = $this->conn->prepare("SELECT * from `users` where `username` = ?");
        $statement->bind_param("s",$username);
        $statement->execute();
        $statement->store_result();
        if($statement->num_rows>0){
        return true;
        }else{
            return false;
        }
    }

    // check user

    // create user
    function createUser($username, $pass){
        $statement = $this->conn->prepare("INSERT INTO `users`( `username`, `password`) VALUES (?,?);");
        $statement->bind_param("ss",$username,$pass);

        if($this->checkUser($username)){
            return "exists";
        }else if($statement->execute()){
            $statement2 = $this->conn->prepare("SELECT * from `users` where `username` = ? and `password` = ?");
            $statement2->bind_param("ss",$username,$pass);
            $statement2->execute();
            $this->export = $statement2->get_result()->fetch_assoc();
            return "added";
        }else{
            return false;
        }
    }
    // create user

    // login
    function login($username, $pass){
        $statement = $this->conn->prepare("SELECT * from `users` where `username` = ? and `password` = ?");
        $statement->bind_param("ss",$username,$pass);
        $statement->execute();
        $export = $statement->get_result()->fetch_assoc();
        $statement->execute();
        $statement->store_result();
        
        if($statement->num_rows>0){
        return $export;
        }else{
            return false;
        }
    }
    // login


    // update workout session
    function updateSession($id, $metric1, $metric2, $metric3, $cal, $workout){
        $statement = $this->conn->prepare("UPDATE `progress` SET `metric1` = ?, `metric2` = ?, `metric3` = ?, `calories` = ?  WHERE `id` = ? and `exercise` = ?");
        $statement->bind_param("iiiiis", $metric1, $metric2, $metric3, $cal, $id,$workout);
        
        if($statement->execute()){
            return true;
        } else {
            return false;
        }
    }
     // update workout session
     
    // update goal
    function updateGoal($id, $goal){
        $statement = $this->conn->prepare("UPDATE `progress` SET  `goal` = ? WHERE `id` = ?");
        $statement->bind_param("ii", $goal, $id);
        
        if($statement->execute()){
            return true;
        } else {
            return false;
        }
    }
    // update goal


    //  addsession
     function addSession($id){
        $v = 0;
        $arrWorkout = $this->retrieveWorkout();
        $statement = $this->conn->prepare("INSERT INTO `progress`(`id`, `metric1`, `metric2`, `metric3`,`calories`,`goal`,`exercise`) VALUES (?,?,?,?,?,?,?)");
        
        for($i = 0; $i<6; $i++){
            $statement->bind_param("iiiiiis",$id, $v, $v, $v, $v, $v, $arrWorkout[$i]['name']);
            $statement->execute();
        }
        return true;

    }
    //  addsession


     // retrieve all workouts
     function retrieveWorkout(){
        $statement = $this->conn->prepare("SELECT * FROM `activities`");
        $statement->execute();
        $result = $statement->get_result();
        return $result->fetch_all(MYSQLI_ASSOC); // returns array of associative arrays
    }
    
     // retrieve all workouts  

     // retrieve progress
     function retrieveProgress($id, $workout){
         $statement = $this->conn->prepare("SELECT * FROM `progress` where `id` = ? and `exercise` =?");
         $statement->bind_param("is",$id,$workout);
         $statement->execute();
         $result = $statement->get_result()->fetch_assoc();
         return $result;
     }
     function retrieveGoal($id){
        $statement = $this->conn->prepare("SELECT * FROM `progress` where `id` = ?");
        $statement->bind_param("i",$id);
        $statement->execute();
        $result = $statement->get_result();
        return $result->fetch_all(MYSQLI_ASSOC);
    }
     // retrieve progress

}

?>