CREATE DATABASE IF NOT EXISTS janseva;
USE janseva;

-- =========================================================
-- 1. USERS TABLE
-- =========================================================
CREATE TABLE `users` (
    `user_id` INT(11) NOT NULL AUTO_INCREMENT,
    `full_name` VARCHAR(100) DEFAULT NULL,
    `email` VARCHAR(100) DEFAULT NULL,
    `mobile` VARCHAR(15) DEFAULT NULL,
    `password` VARCHAR(255) DEFAULT NULL,
    `role` VARCHAR(20) DEFAULT NULL,
    `status` VARCHAR(20) DEFAULT 'PENDING',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_users_email` (`email`),
    KEY `idx_users_role_status` (`role`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 2. BENEFICIARIES TABLE
-- =========================================================
CREATE TABLE `beneficiaries` (
    `beneficiary_id` INT(11) NOT NULL AUTO_INCREMENT,
    `user_id` INT(11) DEFAULT NULL,
    `gender` VARCHAR(10) DEFAULT NULL,
    `dob` DATE DEFAULT NULL,
    `address` MEDIUMTEXT,
    `district` VARCHAR(50) DEFAULT NULL,
    `pincode` VARCHAR(10) DEFAULT NULL,

    PRIMARY KEY (`beneficiary_id`),
    KEY `idx_beneficiaries_user` (`user_id`),

    CONSTRAINT `fk_beneficiaries_user`
        FOREIGN KEY (`user_id`)
        REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 3. AADHAAR VERIFICATION TABLE
-- =========================================================
CREATE TABLE `aadhaar_verification` (
    `verification_id` INT(11) NOT NULL AUTO_INCREMENT,
    `beneficiary_id` INT(11) DEFAULT NULL,
    `aadhaar_no` VARCHAR(20) DEFAULT NULL,
    `aadhaar_file` VARCHAR(255) DEFAULT NULL,
    `verification_status` VARCHAR(20) DEFAULT NULL,
    `verified_date` DATE DEFAULT NULL,

    PRIMARY KEY (`verification_id`),
    KEY `idx_aadhaar_beneficiary` (`beneficiary_id`),
    KEY `idx_aadhaar_status` (`verification_status`),

    CONSTRAINT `fk_aadhaar_beneficiary`
        FOREIGN KEY (`beneficiary_id`)
        REFERENCES `beneficiaries` (`beneficiary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 4. BENEFICIARY NOTIFICATIONS TABLE
-- =========================================================
CREATE TABLE `beneficiary_notifications` (
    `notification_id` INT(11) NOT NULL AUTO_INCREMENT,
    `beneficiary_id` INT(11) NOT NULL,
    `title` VARCHAR(120) NOT NULL,
    `message` VARCHAR(1000) NOT NULL,
    `notification_type` VARCHAR(30) DEFAULT NULL,
    `created_at` DATETIME NOT NULL,
    `read_status` TINYINT(1) NOT NULL DEFAULT '0',

    PRIMARY KEY (`notification_id`),
    KEY `idx_beneficiary_notifications_beneficiary` (`beneficiary_id`),
    KEY `idx_beneficiary_notifications_created` (`created_at`),

    CONSTRAINT `fk_beneficiary_notifications_beneficiary`
        FOREIGN KEY (`beneficiary_id`)
        REFERENCES `beneficiaries` (`beneficiary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 5. COMPLAINTS TABLE
-- =========================================================
CREATE TABLE `complaints` (
    `complaint_id` INT(11) NOT NULL AUTO_INCREMENT,
    `beneficiary_id` INT(11) DEFAULT NULL,
    `subject` VARCHAR(200) DEFAULT NULL,
    `description` MEDIUMTEXT,
    `complaint_date` DATETIME DEFAULT NULL,
    `status` VARCHAR(30) DEFAULT 'PENDING',
    `admin_remarks` MEDIUMTEXT,

    PRIMARY KEY (`complaint_id`),
    KEY `idx_complaints_beneficiary` (`beneficiary_id`),
    KEY `idx_complaints_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 6. DELIVERY REQUESTS TABLE
-- =========================================================
CREATE TABLE `delivery_requests` (
    `delivery_id` INT(11) NOT NULL AUTO_INCREMENT,
    `beneficiary_id` INT(11) DEFAULT NULL,
    `ration_card_no` VARCHAR(50) DEFAULT NULL,
    `delivery_person_id` INT(11) DEFAULT NULL,
    `delivery_address` MEDIUMTEXT,
    `mobile` VARCHAR(15) DEFAULT NULL,
    `rice_qty` DECIMAL(10,2) DEFAULT NULL,
    `wheat_qty` DECIMAL(10,2) DEFAULT NULL,
    `sugar_qty` DECIMAL(10,2) DEFAULT NULL,
    `kerosene_qty` DECIMAL(10,2) DEFAULT NULL,
    `request_date` DATETIME DEFAULT NULL,
    `status` VARCHAR(30) DEFAULT 'PENDING',
    `assigned_date` DATETIME DEFAULT NULL,
    `delivered_date` DATETIME DEFAULT NULL,
    `delivery_otp_hash` VARCHAR(100) DEFAULT NULL,
    `delivery_otp_expires_at` DATETIME DEFAULT NULL,
    `delivery_otp_sent_at` DATETIME DEFAULT NULL,
    `delivery_otp_attempts` INT(11) NOT NULL DEFAULT '0',
    `delivery_otp_window_started_at` DATETIME DEFAULT NULL,
    `delivery_otp_request_count` INT(11) NOT NULL DEFAULT '0',
    `delivery_attempt_reason` VARCHAR(500) DEFAULT NULL,
    `delivery_attempted_date` DATETIME DEFAULT NULL,

    PRIMARY KEY (`delivery_id`),
    KEY `idx_delivery_beneficiary` (`beneficiary_id`),
    KEY `idx_delivery_person` (`delivery_person_id`),
    KEY `idx_delivery_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 7. E-KYC VERIFICATION TABLE
-- =========================================================
CREATE TABLE `ekyc_verification` (
    `ekyc_id` INT(11) NOT NULL AUTO_INCREMENT,
    `beneficiary_id` INT(11) NOT NULL,
    `photo_file` VARCHAR(255) DEFAULT NULL,
    `status` VARCHAR(20) DEFAULT 'PENDING',
    `submitted_date` DATETIME DEFAULT NULL,
    `verified_date` DATETIME DEFAULT NULL,

    PRIMARY KEY (`ekyc_id`),
    KEY `idx_ekyc_beneficiary` (`beneficiary_id`),
    KEY `idx_ekyc_status` (`status`),

    CONSTRAINT `fk_ekyc_beneficiary`
        FOREIGN KEY (`beneficiary_id`)
        REFERENCES `beneficiaries` (`beneficiary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 8. FAMILY MEMBERS TABLE
-- =========================================================
CREATE TABLE `family_members` (
    `member_id` INT(11) NOT NULL AUTO_INCREMENT,
    `beneficiary_id` INT(11) DEFAULT NULL,
    `member_name` VARCHAR(100) DEFAULT NULL,
    `age` INT(11) DEFAULT NULL,
    `relation` VARCHAR(50) DEFAULT NULL,
    `aadhaar_no` VARCHAR(20) DEFAULT NULL,

    PRIMARY KEY (`member_id`),
    KEY `idx_family_beneficiary` (`beneficiary_id`),

    CONSTRAINT `fk_family_beneficiary`
        FOREIGN KEY (`beneficiary_id`)
        REFERENCES `beneficiaries` (`beneficiary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 9. FPS DEALERS TABLE
-- =========================================================
CREATE TABLE `fps_dealers` (
    `fps_id` INT(11) NOT NULL AUTO_INCREMENT,
    `user_id` INT(11) DEFAULT NULL,
    `shop_name` VARCHAR(100) DEFAULT NULL,
    `shop_address` MEDIUMTEXT,
    `district` VARCHAR(50) DEFAULT NULL,
    `license_no` VARCHAR(50) DEFAULT NULL,

    PRIMARY KEY (`fps_id`),
    KEY `idx_fps_dealers_user` (`user_id`),

    CONSTRAINT `fk_fps_dealers_user`
        FOREIGN KEY (`user_id`)
        REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 10. FPS STOCK TABLE
-- =========================================================
CREATE TABLE `fps_stock` (
    `stock_id` INT(11) NOT NULL AUTO_INCREMENT,
    `fps_user_id` INT(11) DEFAULT NULL,
    `rice_qty` DECIMAL(10,2) DEFAULT NULL,
    `wheat_qty` DECIMAL(10,2) DEFAULT NULL,
    `sugar_qty` DECIMAL(10,2) DEFAULT NULL,
    `kerosene_qty` DECIMAL(10,2) DEFAULT NULL,
    `last_updated` DATETIME DEFAULT NULL,

    PRIMARY KEY (`stock_id`),
    UNIQUE KEY `uk_fps_stock_user` (`fps_user_id`),

    CONSTRAINT `fk_fps_stock_user`
        FOREIGN KEY (`fps_user_id`)
        REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 10A. STOCK ALLOCATIONS TABLE
-- Required by StockAllocation entity. Without this table the
-- application fails at startup with ddl-auto=validate.
-- =========================================================
CREATE TABLE `stock_allocations` (
    `allocation_id` INT(11) NOT NULL AUTO_INCREMENT,
    `fps_id` INT(11) DEFAULT NULL,
    `rice_qty` DECIMAL(10,2) DEFAULT NULL,
    `wheat_qty` DECIMAL(10,2) DEFAULT NULL,
    `sugar_qty` DECIMAL(10,2) DEFAULT NULL,
    `allocation_date` DATE DEFAULT NULL,

    PRIMARY KEY (`allocation_id`),
    KEY `idx_stock_allocations_fps` (`fps_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 11. OTP VERIFICATION TABLE
-- =========================================================
CREATE TABLE `otp_verification` (
    `otp_id` INT(11) NOT NULL AUTO_INCREMENT,
    `email` VARCHAR(100) DEFAULT NULL,
    `otp_hash` VARCHAR(255) DEFAULT NULL,
    `created_time` DATETIME DEFAULT NULL,
    `expires_time` DATETIME DEFAULT NULL,
    `attempts` INT(11) DEFAULT '0',
    `status` VARCHAR(20) DEFAULT 'PENDING',
    `purpose` VARCHAR(30) DEFAULT 'REGISTRATION',

    PRIMARY KEY (`otp_id`),
    KEY `idx_otp_email_status` (`email`, `status`),
    KEY `idx_otp_expires` (`expires_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 12. RATINGS TABLE
-- =========================================================
CREATE TABLE `ratings` (
    `rating_id` INT(11) NOT NULL AUTO_INCREMENT,
    `beneficiary_id` INT(11) DEFAULT NULL,
    `target_type` VARCHAR(20) DEFAULT NULL,
    `target_id` INT(11) DEFAULT NULL,
    `rating` INT(11) DEFAULT NULL,
    `feedback` MEDIUMTEXT,
    `rating_date` DATETIME DEFAULT NULL,

    PRIMARY KEY (`rating_id`),
    UNIQUE KEY `uk_rating_beneficiary_target`
        (`beneficiary_id`, `target_type`, `target_id`),
    KEY `idx_rating_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 13. RATION CARD APPLICATIONS TABLE
-- =========================================================
CREATE TABLE `ration_card_applications` (
    `application_id` INT(11) NOT NULL AUTO_INCREMENT,
    `beneficiary_id` INT(11) NOT NULL,
    `card_type` VARCHAR(20) DEFAULT NULL,
    `family_count` INT(11) DEFAULT NULL,
    `annual_income` DECIMAL(12,2) DEFAULT NULL,
    `application_date` DATETIME DEFAULT NULL,
    `status` VARCHAR(20) DEFAULT 'PENDING',
    `ration_card_no` VARCHAR(50) DEFAULT NULL,
    `remarks` VARCHAR(255) DEFAULT NULL,
    `approved_date` DATETIME DEFAULT NULL,
    `category_assigned_date` DATETIME DEFAULT NULL,

    PRIMARY KEY (`application_id`),
    KEY `idx_ration_card_beneficiary` (`beneficiary_id`),
    KEY `idx_ration_card_status` (`status`),

    CONSTRAINT `fk_ration_card_beneficiary`
        FOREIGN KEY (`beneficiary_id`)
        REFERENCES `beneficiaries` (`beneficiary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 14. RATION TRANSACTIONS TABLE
-- =========================================================
CREATE TABLE `ration_transactions` (
    `transaction_id` INT(11) NOT NULL AUTO_INCREMENT,
    `beneficiary_id` INT(11) DEFAULT NULL,
    `ration_card_no` VARCHAR(50) DEFAULT NULL,
    `rice_qty` DECIMAL(10,2) DEFAULT NULL,
    `wheat_qty` DECIMAL(10,2) DEFAULT NULL,
    `sugar_qty` DECIMAL(10,2) DEFAULT NULL,
    `kerosene_qty` DECIMAL(10,2) DEFAULT NULL,
    `issued_date` DATETIME DEFAULT NULL,
    `fps_user_id` INT(11) DEFAULT NULL,
    `collection_month` VARCHAR(7) DEFAULT NULL,

    PRIMARY KEY (`transaction_id`),
    UNIQUE KEY `uk_ration_tx_beneficiary_month`
        (`beneficiary_id`, `collection_month`),
    KEY `idx_ration_tx_issued` (`issued_date`),
    KEY `idx_ration_tx_fps` (`fps_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- =========================================================
-- 15. SLOT BOOKINGS TABLE
-- =========================================================
CREATE TABLE `slot_bookings` (
    `booking_id` INT(11) NOT NULL AUTO_INCREMENT,
    `beneficiary_id` INT(11) NOT NULL,
    `fps_user_id` INT(11) NOT NULL,
    `booking_date` DATE DEFAULT NULL,
    `time_slot` VARCHAR(50) DEFAULT NULL,
    `status` VARCHAR(20) DEFAULT 'PENDING',
    `created_date` DATETIME DEFAULT NULL,

    PRIMARY KEY (`booking_id`),
    KEY `idx_slot_beneficiary` (`beneficiary_id`),
    KEY `idx_slot_fps` (`fps_user_id`),

    CONSTRAINT `fk_slot_beneficiary`
        FOREIGN KEY (`beneficiary_id`)
        REFERENCES `beneficiaries` (`beneficiary_id`),

    CONSTRAINT `fk_slot_fps`
        FOREIGN KEY (`fps_user_id`)
        REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;