-- JanSEVA: safe, repeatable migration for an EXISTING database.
-- MySQL 5.0 compatible. Does not drop tables or delete existing records.
-- Run against the same schema configured in spring.datasource.url.
USE janseva;

-- Ensure delivery_requests exists before running this migration.
-- The helper checks information_schema before adding each column, so it can
-- be safely re-run even if some columns were added manually earlier.
DROP PROCEDURE IF EXISTS janseva_add_column_if_missing;
DELIMITER $$
CREATE PROCEDURE janseva_add_column_if_missing(
    IN p_table_name VARCHAR(64),
    IN p_column_name VARCHAR(64),
    IN p_column_definition VARCHAR(255)
)
BEGIN
    DECLARE v_count INT DEFAULT 0;

    SELECT COUNT(*)
      INTO v_count
      FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE()
       AND TABLE_NAME = p_table_name
       AND COLUMN_NAME = p_column_name;

    IF v_count = 0 THEN
        SET @janseva_ddl = CONCAT(
            'ALTER TABLE `', p_table_name,
            '` ADD COLUMN `', p_column_name, '` ',
            p_column_definition
        );
        PREPARE janseva_stmt FROM @janseva_ddl;
        EXECUTE janseva_stmt;
        DEALLOCATE PREPARE janseva_stmt;
    END IF;
END$$
DELIMITER ;

CALL janseva_add_column_if_missing('delivery_requests', 'delivery_otp_hash',
    'VARCHAR(100) DEFAULT NULL');
CALL janseva_add_column_if_missing('delivery_requests', 'delivery_otp_expires_at',
    'DATETIME DEFAULT NULL');
CALL janseva_add_column_if_missing('delivery_requests', 'delivery_otp_sent_at',
    'DATETIME DEFAULT NULL');
CALL janseva_add_column_if_missing('delivery_requests', 'delivery_otp_attempts',
    'INT(11) NOT NULL DEFAULT 0');
CALL janseva_add_column_if_missing('delivery_requests', 'delivery_otp_window_started_at',
    'DATETIME DEFAULT NULL');
CALL janseva_add_column_if_missing('delivery_requests', 'delivery_otp_request_count',
    'INT(11) NOT NULL DEFAULT 0');
CALL janseva_add_column_if_missing('delivery_requests', 'delivery_attempt_reason',
    'VARCHAR(500) DEFAULT NULL');
CALL janseva_add_column_if_missing('delivery_requests', 'delivery_attempted_date',
    'DATETIME DEFAULT NULL');

DROP PROCEDURE IF EXISTS janseva_add_column_if_missing;

-- Create beneficiary in-app notifications table if it is not already present.
CREATE TABLE IF NOT EXISTS `beneficiary_notifications` (
  `notification_id` int(11) NOT NULL auto_increment,
  `beneficiary_id` int(11) NOT NULL,
  `title` varchar(120) NOT NULL,
  `message` varchar(1000) NOT NULL,
  `notification_type` varchar(30) default NULL,
  `created_at` datetime NOT NULL,
  `read_status` tinyint(1) NOT NULL default 0,
  PRIMARY KEY (`notification_id`),
  KEY `idx_beneficiary_notifications_beneficiary` (`beneficiary_id`),
  KEY `idx_beneficiary_notifications_created` (`created_at`),
  CONSTRAINT `fk_beneficiary_notifications_beneficiary`
    FOREIGN KEY (`beneficiary_id`) REFERENCES `beneficiaries` (`beneficiary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

-- Align legacy BIT/TINYINT metadata with BeneficiaryNotification.readStatus (Byte).
ALTER TABLE `beneficiary_notifications`
  MODIFY COLUMN `read_status` TINYINT(1) NOT NULL DEFAULT 0;

-- Verify the columns after migration.
SHOW COLUMNS FROM `delivery_requests`;
SHOW COLUMNS FROM `beneficiary_notifications`;
