-- MySQL DDL Upgrade for Classroom Banner Appearance Theme
-- Run in MySQL Workbench against schema `globalclassroom`

USE `globalclassroom`;

ALTER TABLE `globalclassroom`.`classrooms`
  ADD COLUMN `banner_theme` VARCHAR(40) NULL AFTER `class_code`;
