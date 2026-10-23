-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Generation Time: Apr 10, 2026 at 05:02 AM
-- Server version: 8.4.0
-- PHP Version: 8.3.8

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `fitness_app`
--

-- --------------------------------------------------------

--
-- Table structure for table `activities`
--

CREATE TABLE `activities` (
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `metric1` text,
  `unit1` text,
  `metric2` text,
  `unit2` text,
  `metric3` text,
  `unit3` text
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `activities`
--

INSERT INTO `activities` (`name`, `metric1`, `unit1`, `metric2`, `unit2`, `metric3`, `unit3`) VALUES
('Cycling', 'Distance Covered', 'km', 'Speed', 'km/s', 'Elevation on gain', 'm'),
('Rowing', 'Stroke Count', 'Strokes', 'Distance Rowed', 'km', 'Time Taken', 'sec'),
('Running', 'Distance Covered', 'km', 'Pace', 'Steps/sec', 'Heart Rate', 'Bps'),
('Swimming', 'Number of Laps', 'Laps', 'Average Heart Rate', 'Bps', 'Time Taken', 'mins'),
('Walking', 'Number of Steps', 'Steps', 'Distance', 'km', 'Time Taken', 'mins'),
('Weight Lifting', 'Number of Reps', 'Reps', 'Weight Lifted', 'Kg', 'Rest Time', 'sec');

-- --------------------------------------------------------

--
-- Table structure for table `progress`
--

CREATE TABLE `progress` (
  `id` int NOT NULL,
  `metric1` decimal(10,2) DEFAULT NULL,
  `metric2` decimal(10,2) DEFAULT NULL,
  `metric3` decimal(10,2) DEFAULT NULL,
  `calories` decimal(10,2) DEFAULT NULL,
  `goal` text,
  `exercise` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- No saved account or workout data included
--

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int NOT NULL,
  `username` text,
  `password` text,
  `forced_reset` tinyint(1) DEFAULT '0'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- No saved account or workout data included
--

--
-- Indexes for dumped tables
--

--
-- Indexes for table `activities`
--
ALTER TABLE `activities`
  ADD PRIMARY KEY (`name`);

--
-- Indexes for table `progress`
--
ALTER TABLE `progress`
  ADD PRIMARY KEY (`id`,`exercise`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=1;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
