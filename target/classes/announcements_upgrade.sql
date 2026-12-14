-- MySQL DDL Upgrade for Role-Aware Stream Announcements
-- Run in MySQL Workbench against schema `globalclassroom`

USE `globalclassroom`;

ALTER TABLE `globalclassroom`.`announcements`
  ADD COLUMN `target_all_students` TINYINT(1) NOT NULL DEFAULT 1 AFTER `status`;

CREATE TABLE IF NOT EXISTS `globalclassroom`.`announcement_attachments` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `announcement_id` INT NOT NULL,
  `attachment_type` ENUM('YOUTUBE', 'FILE', 'LINK') NOT NULL,
  `title` VARCHAR(255) NULL,
  `url` VARCHAR(1000) NULL,
  `original_file_name` VARCHAR(255) NULL,
  `stored_file_name` VARCHAR(255) NULL,
  `file_path` VARCHAR(500) NULL,
  `mime_type` VARCHAR(150) NULL,
  `file_size_bytes` BIGINT NULL,
  `youtube_video_id` VARCHAR(32) NULL,
  `created_at_utc` DATETIME(6) NOT NULL,
  PRIMARY KEY (`id`),
  INDEX `idx_ann_att_announcement_id` (`announcement_id` ASC),
  CONSTRAINT `fk_ann_attachments_announcement`
    FOREIGN KEY (`announcement_id`)
    REFERENCES `globalclassroom`.`announcements` (`id`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `globalclassroom`.`announcement_recipients` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `announcement_id` INT NOT NULL,
  `student_id` INT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uq_ann_recipient` (`announcement_id` ASC, `student_id` ASC),
  INDEX `idx_ann_recipient_student` (`student_id` ASC),
  CONSTRAINT `fk_ann_recipients_announcement`
    FOREIGN KEY (`announcement_id`)
    REFERENCES `globalclassroom`.`announcements` (`id`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_ann_recipients_student`
    FOREIGN KEY (`student_id`)
    REFERENCES `globalclassroom`.`users` (`id`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
