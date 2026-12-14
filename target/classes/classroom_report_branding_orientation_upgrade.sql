-- Adds saved certificate page orientation to classroom report branding.
-- Run in MySQL Workbench against schema `globalclassroom`.
USE `globalclassroom`;

SET @orientation_column_exists = (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = 'globalclassroom'
    AND TABLE_NAME = 'classroom_report_branding'
    AND COLUMN_NAME = 'cert_orientation'
);
SET @orientation_sql = IF(
  @orientation_column_exists = 0,
  'ALTER TABLE `globalclassroom`.`classroom_report_branding` ADD COLUMN `cert_orientation` VARCHAR(15) NULL AFTER `cert_template`',
  'SELECT 1'
);
PREPARE orientation_stmt FROM @orientation_sql;
EXECUTE orientation_stmt;
DEALLOCATE PREPARE orientation_stmt;
