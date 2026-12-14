-- Grade history now records both score and assignment-record status transitions.
-- Run in MySQL Workbench against schema `globalclassroom`.
USE `globalclassroom`;

SET @history_col_count = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA='globalclassroom' AND TABLE_NAME='grade_change_history' AND COLUMN_NAME='assignment_record_id');
SET @history_sql = IF(@history_col_count=0,
  'ALTER TABLE `globalclassroom`.`grade_change_history` ADD COLUMN `assignment_record_id` INT NULL AFTER `submission_id`', 'SELECT 1');
PREPARE history_stmt FROM @history_sql; EXECUTE history_stmt; DEALLOCATE PREPARE history_stmt;

SET @history_col_count = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA='globalclassroom' AND TABLE_NAME='grade_change_history' AND COLUMN_NAME='old_status');
SET @history_sql = IF(@history_col_count=0,
  'ALTER TABLE `globalclassroom`.`grade_change_history` ADD COLUMN `old
_status` VARCHAR(20) NULL', 'SELECT 1');
PREPARE history_stmt FROM @history_sql; EXECUTE history_stmt; DEALLOCATE PREPARE history_stmt;

SET @history_col_count = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA='globalclassroom' AND TABLE_NAME='grade_change_history' AND COLUMN_NAME='new_status');
SET @history_sql = IF(@history_col_count=0,
  'ALTER TABLE `globalclassroom`.`grade_change_history` ADD COLUMN `new_status` VARCHAR(20) NULL', 'SELECT 1');
PREPARE history_stmt FROM @history_sql; EXECUTE history_stmt; DEALLOCATE PREPARE history_stmt;

ALTER TABLE `globalclassroom`.`grade_change_history`
  MODIFY COLUMN `submission_id` INT NULL;

SET @history_fk_count = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
  WHERE CONSTRAINT_SCHEMA='globalclassroom' AND TABLE_NAME='grade_change_history'
    AND CONSTRAINT_NAME='fk_grade_change_history_assignment_record');
SET @history_sql = IF(@history_fk_count=0,
  'ALTER TABLE `globalclassroom`.`grade_change_history` ADD CONSTRAINT `fk_grade_change_history_assignment_record` FOREIGN KEY (`assignment_record_id`) REFERENCES `assignment_student_records` (`id`) ON DELETE CASCADE', 'SELECT 1');
PREPARE history_stmt FROM @history_sql; EXECUTE history_stmt; DEALLOCATE PREPARE history_stmt;
