-- Create Database Script for Getepay Microservice
-- File: 01_create_database.sql
-- Purpose: Create the main database for the Getepay application

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS getepay_ms
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- Switch to the newly created database
USE getepay_ms;

-- Display confirmation message
SELECT 'Database getepay_ms created and selected successfully' as Status;
