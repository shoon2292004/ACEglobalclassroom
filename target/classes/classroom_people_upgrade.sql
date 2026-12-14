-- MySQL DDL Upgrade for People Tab (Mute Members & Invitation Roles)
-- Run in MySQL Workbench against schema `globalclassroom`

USE `globalclassroom`;

ALTER TABLE `globalclassroom`.`classroom_members`
  ADD COLUMN `is_muted` TINYINT(1) NOT NULL DEFAULT 0 AFTER `status`;

ALTER TABLE `globalclassroom`.`classroom_invitations`
  ADD COLUMN `invited_role` ENUM('TEACHER', 'STUDENT') NOT NULL DEFAULT 'STUDENT' AFTER `invited_email`;
