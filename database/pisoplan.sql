-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 11, 2026 at 02:01 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `pisoplan`
--

-- --------------------------------------------------------

--
-- Table structure for table `allowances`
--

CREATE TABLE `allowances` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `allowance_type` varchar(50) NOT NULL,
  `date_received` date NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `allowances`
--

INSERT INTO `allowances` (`id`, `user_id`, `amount`, `allowance_type`, `date_received`, `created_at`) VALUES
(1, 1, 100.00, 'Weekly', '2026-11-21', '2026-11-21 03:25:16'),
(2, 1, 1500.00, 'Weekly', '2026-11-21', '2026-11-21 03:29:16'),
(3, 1, 100.00, 'Weekly', '2026-11-21', '2026-11-21 03:56:52'),
(4, 1, 50.00, 'Weekly', '2026-12-10', '2026-12-10 15:30:24'),
(5, 1, 400.00, 'Weekly', '2026-12-11', '2026-12-10 16:44:31'),
(7, 2, 2000.00, 'Weekly', '2026-12-11', '2026-12-10 17:01:39'),
(8, 2, 2000.00, 'Weekly', '2026-12-11', '2026-12-11 11:42:23'),
(9, 2, 2000.00, 'Weekly', '2026-12-11', '2026-12-11 12:09:42');

-- --------------------------------------------------------

--
-- Table structure for table `budgets`
--

CREATE TABLE `budgets` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `category` varchar(50) NOT NULL,
  `budget_amount` decimal(10,2) NOT NULL,
  `budget_month` date NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `budgets`
--

INSERT INTO `budgets` (`id`, `user_id`, `category`, `budget_amount`, `budget_month`, `created_at`) VALUES
(2, 2, 'Bills', 2500.00, '2026-12-01', '2026-12-10 18:20:45'),
(3, 2, 'School', 2000.00, '2027-01-01', '2026-12-10 18:44:47');

-- --------------------------------------------------------

--
-- Table structure for table `expenses`
--

CREATE TABLE `expenses` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `expense_name` varchar(100) NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `category` varchar(50) NOT NULL,
  `expense_date` date NOT NULL,
  `payment_method` varchar(50) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `expenses`
--

INSERT INTO `expenses` (`id`, `user_id`, `expense_name`, `amount`, `category`, `expense_date`, `payment_method`, `created_at`) VALUES
(10, 2, 'FLYNN', 1000.00, 'Entertainment', '2026-12-11', 'Cash', '2026-12-10 18:19:53'),
(11, 2, 'Transportation', 100.00, 'Transportation', '2026-12-11', 'Cash', '2026-12-11 11:06:04'),
(12, 2, 'Transportation', 50.00, 'Transportation', '2026-12-13', 'Cash', '2026-12-11 11:13:24');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `full_name`, `email`, `password`, `created_at`) VALUES
(1, 'Zachary', 'zacharynazareno8@gmail.com', '$2y$10$hfHaRV5OkecsX3xYLdajyOsy5SLPQFNp82mu83is9vN0n5/A19ZIi', '2026-11-21 03:19:15'),
(2, 'DAKOG ULO SI EJAY', 'zacharywinston.nazareno@hcdc.edu.ph', '$2a$10$vtT8XG0jUOyMJ3vnpHAcTOi8tvSckp1az2P9RENWye6VbJcNCUjr2', '2026-12-10 16:51:23');

-- --------------------------------------------------------

--
-- Table structure for table `weekly_allowance_requests`
--

CREATE TABLE `weekly_allowance_requests` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `scheduled_date` date NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `status` enum('PENDING','ACCEPTED','SKIPPED') NOT NULL DEFAULT 'PENDING',
  `allowance_id` int(11) DEFAULT NULL,
  `decided_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `weekly_allowance_requests`
--

INSERT INTO `weekly_allowance_requests` (`id`, `user_id`, `scheduled_date`, `amount`, `status`, `allowance_id`, `decided_at`, `created_at`) VALUES
(1, 2, '2026-12-11', 2000.00, 'ACCEPTED', 9, '2026-12-11 12:09:42', '2026-12-11 11:52:18');

-- --------------------------------------------------------

--
-- Table structure for table `weekly_allowance_settings`
--

CREATE TABLE `weekly_allowance_settings` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `weekly_amount` decimal(10,2) NOT NULL,
  `allowance_day` tinyint(4) NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT 1,
  `next_due_date` date NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `weekly_allowance_settings`
--

INSERT INTO `weekly_allowance_settings` (`id`, `user_id`, `weekly_amount`, `allowance_day`, `active`, `next_due_date`, `created_at`, `updated_at`) VALUES
(1, 2, 1200.00, 4, 1, '2026-12-17', '2026-12-11 11:43:31', '2026-12-11 12:11:19');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `allowances`
--
ALTER TABLE `allowances`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `budgets`
--
ALTER TABLE `budgets`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `expenses`
--
ALTER TABLE `expenses`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `weekly_allowance_requests`
--
ALTER TABLE `weekly_allowance_requests`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `unique_weekly_request` (`user_id`,`scheduled_date`),
  ADD KEY `fk_weekly_request_allowance` (`allowance_id`);

--
-- Indexes for table `weekly_allowance_settings`
--
ALTER TABLE `weekly_allowance_settings`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `user_id` (`user_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `allowances`
--
ALTER TABLE `allowances`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `budgets`
--
ALTER TABLE `budgets`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `expenses`
--
ALTER TABLE `expenses`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `weekly_allowance_requests`
--
ALTER TABLE `weekly_allowance_requests`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `weekly_allowance_settings`
--
ALTER TABLE `weekly_allowance_settings`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `allowances`
--
ALTER TABLE `allowances`
  ADD CONSTRAINT `allowances_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Constraints for table `budgets`
--
ALTER TABLE `budgets`
  ADD CONSTRAINT `budgets_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Constraints for table `expenses`
--
ALTER TABLE `expenses`
  ADD CONSTRAINT `expenses_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Constraints for table `weekly_allowance_requests`
--
ALTER TABLE `weekly_allowance_requests`
  ADD CONSTRAINT `fk_weekly_request_allowance` FOREIGN KEY (`allowance_id`) REFERENCES `allowances` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_weekly_request_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `weekly_allowance_settings`
--
ALTER TABLE `weekly_allowance_settings`
  ADD CONSTRAINT `fk_weekly_settings_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
