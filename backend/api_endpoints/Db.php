<?php

Class DbOperations{

    private $conn;
    public $export;

    function __construct(){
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
        if ($this->checkUser($username)){
            return "exists";
        }

        $statement = $this->conn->prepare("INSERT INTO `users`( `username`, `password`) VALUES (?,?);");
        if (!$statement) return false;
        $statement->bind_param("ss", $username, $pass);

        if ($statement->execute()){
            $statement2 = $this->conn->prepare("SELECT * from `users` where `username` = ? and `password` = ?");
            if ($statement2) {
                $statement2->bind_param("ss", $username, $pass);
                $statement2->execute();
                $this->export = $statement2->get_result()->fetch_assoc();
            }
            return "added";
        } else {
            return false;
        }
    }
    // create user

    // login
    function login($username, $pass){
        $statement = $this->conn->prepare("SELECT * from `users` where `username` = ? and `password` = ?");
        if (!$statement) return false;
        $statement->bind_param("ss", $username, $pass);
        $statement->execute();
        $result = $statement->get_result();
        if (!$result) return false;
        if ($result->num_rows > 0) {
            return $result->fetch_assoc();
        } else {
            return false;
        }
    }
    // login


    // update workout session
    function updateSession($id, $metric1, $metric2, $metric3, $cal, $workout, $requestId, $weight, $duration){
        $this->conn->begin_transaction();
        try {
            $iid = (int)$id;
            $lock = $this->conn->prepare("SELECT id FROM users WHERE id=? FOR UPDATE");
            $lock->bind_param("i",$iid);
            $lock->execute();
            if (!$lock->get_result()->fetch_assoc()) throw new InvalidArgumentException("Unknown user");
            $existing = $this->conn->prepare("SELECT session_id FROM workout_records WHERE user_id=? AND request_id=?");
            $existing->bind_param("is",$iid,$requestId);
            $existing->execute();
            if (!$existing->get_result()->fetch_assoc()) {
                $m1=(float)$metric1; $m2=(float)$metric2; $m3=(float)$metric3; $c=(float)$cal;
                $statement=$this->conn->prepare("INSERT INTO workout_records
                    (user_id,exercise,metric1,metric2,metric3,calories,request_id,body_weight,duration_minutes,recorded_at)
                    VALUES (?,?,?,?,?,?,?,?,?,UTC_TIMESTAMP())");
                $statement->bind_param("isddddsdd",$iid,$workout,$m1,$m2,$m3,$c,$requestId,$weight,$duration);
                $statement->execute();
                $statement=$this->conn->prepare("INSERT INTO progress (id,exercise,metric1,metric2,metric3,calories,goal)
                    VALUES (?,?,?,?,?,?,'0') ON DUPLICATE KEY UPDATE metric1=?,metric2=?,metric3=?,calories=?");
                $statement->bind_param("isdddddddd",$iid,$workout,$m1,$m2,$m3,$c,$m1,$m2,$m3,$c);
                $statement->execute();
            }
            $this->conn->commit();
            return true;
        } catch (Throwable $e) { $this->conn->rollback(); throw $e; }
    }
    function retrieveHistory($id,$workout){
        $statement=$this->conn->prepare("SELECT session_id,metric1,metric2,metric3,calories,body_weight,duration_minutes,recorded_at
            FROM workout_records WHERE user_id=? AND exercise=? ORDER BY session_id DESC LIMIT 100");
        $statement->bind_param("is",$id,$workout);
        $statement->execute();
        return $statement->get_result()->fetch_all(MYSQLI_ASSOC);
    }
     // update workout session

    // update goal
    function updateGoal($id, $goal){
        $statement = $this->conn->prepare("UPDATE `progress` SET  `goal` = ? WHERE `id` = ?");
        // goal is stored as text in the schema; bind as string, id as integer
        $statement->bind_param("si", $goal, $id);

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
        $statement = $this->conn->prepare("INSERT INTO `progress`(`id`, `metric1`, `metric2`, `metric3`,`calories`,`goal`,`exercise`) VALUES (?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE id=progress.id");
        if (!$statement) return false;
        for($i = 0; $i < count($arrWorkout); $i++){
            // id: int, metrics/calories: double, goal: string, exercise: string
            $goalVal = (string)$v;
            $iid = (int)$id;
            $statement->bind_param("iddddss", $iid, $v, $v, $v, $v, $goalVal, $arrWorkout[$i]['name']);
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
        if (!$statement) return null;
        $iid = (int)$id;
        $statement->bind_param("is", $iid, $workout);
        $statement->execute();
        $res = $statement->get_result();
        if (!$res) return null;
        return $res->fetch_assoc();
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
