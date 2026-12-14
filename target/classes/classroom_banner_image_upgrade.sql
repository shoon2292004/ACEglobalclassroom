-- MySQL DDL Upgrade for Classroom Custom & Preset Banner Images
-- Run in MySQL Workbench against schema `globalclassroom`

USE `globalclassroom`;

ALTER TABLE `globalclassroom`.`classrooms`
  ADD COLUMN `banner_image_url` VARCHAR(500) NULL AFTER `banner_theme`;
