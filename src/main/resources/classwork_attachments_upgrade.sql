-- Run in MySQL Workbench against schema `globalclassroom` before deploying
-- classwork attachment support.
USE `globalclassroom`;

CREATE TABLE IF NOT EXISTS `classwork_attachments` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `assignment_id` INT NULL,
  `material_id` INT NULL,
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
  INDEX `idx_classwork_attachment_assignment` (`assignment_id`),
  INDEX `idx_classwork_attachment_material` (`material_id`),
  CONSTRAINT `fk_classwork_attachment_assignment` FOREIGN KEY (`assignment_id`)
    REFERENCES `assignments` (`id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_classwork_attachment_material` FOREIGN KEY (`material_id`)
    REFERENCES `materials` (`id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `chk_classwork_attachment_parent` CHECK (
    (`assignment_id` IS NOT NULL AND `material_id` IS NULL) OR
    (`assignment_id` IS NULL AND `material_id` IS NOT NULL)
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
