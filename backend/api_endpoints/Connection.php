<?php

class Connection{

    private $conn;

    function __construct(){
        
    }

    function connect(){
        include_once dirname(__FILE__).'/Constants.php';
        $this->conn = new mysqli(DB_HOST, DB_USER, DB_PASSWORD, DB_NAME);

        if($this->conn->connect_errno){
            // Log connection error to server log but do NOT echo it (echo would corrupt JSON API responses)
            error_log("Database failed to connect: " . $this->conn->connect_error);
            return false;
        }
        return $this->conn;
    }
}

?>