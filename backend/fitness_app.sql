-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Generation Time: May 04, 2025 at 10:47 PM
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
  `metric1` decimal(10,0) DEFAULT NULL,
  `metric2` decimal(10,0) DEFAULT NULL,
  `metric3` decimal(10,0) DEFAULT NULL,
  `calories` decimal(10,0) DEFAULT NULL,
  `goal` text,
  `exercise` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `progress`
--

INSERT INTO `progress` (`id`, `metric1`, `metric2`, `metric3`, `calories`, `goal`, `exercise`) VALUES
(37, 5, 5, 5, 2, '50', 'Cycling'),
(37, 234, 343, 234, 64064, '50', 'Rowing'),
(37, 345, 345, 534, 123309, '50', 'Running'),
(37, 345, 345, 435, 1334567, '50', 'Swimming'),
(37, 345, 34, 5345, 67844, '50', 'Walking'),
(37, 5, 5, 5, 0, '50', 'Weight Lifting'),
(38, 0, 0, 0, 0, '200', 'Cycling'),
(38, 0, 0, 0, 0, '200', 'Rowing'),
(38, 0, 0, 0, 0, '200', 'Running'),
(38, 0, 0, 0, 0, '200', 'Swimming'),
(38, 0, 0, 0, 0, '200', 'Walking'),
(38, 0, 0, 0, 0, '200', 'Weight Lifting'),
(39, 10, 40, 50, 16, '500', 'Cycling'),
(39, 100, 5, 10000, 5000, '500', 'Rowing'),
(39, 100, 100, 70, 10360, '500', 'Running'),
(39, 10, 70, 100, 32, '500', 'Swimming'),
(39, 0, 0, 0, 0, '500', 'Walking'),
(39, 0, 0, 0, 0, '500', 'Weight Lifting');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int NOT NULL,
  `username` text,
  `password` text
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`) VALUES
(1, 'john', 'john'),
(1, 'peter', 'peter');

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
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=40;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
