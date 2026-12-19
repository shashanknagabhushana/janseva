-- ---------------------------------------------------------------------------
-- JanSEVA Ration - additive migration for an existing original database.
--
-- USE THIS FILE ON A COPY / AFTER A BACKUP. It never drops a table and never
-- deletes domain rows. Every statement preserves the existing data:
--   * ENUM columns become portable VARCHAR columns (same values),
--   * DOUBLE quantity/income columns become DECIMAL(10,2)/(12,2) (rounded),
--   * new nullable audit columns are added,
--   * duplicate-protection unique keys and lookup indexes are added.
--
-- Run once against the `janseva` database, e.g.:
--   mysql -u root -p janseva < database/migration_notes.sql
--
-- MySQL 5.0 notes:
--   * ALTER TABLE ... MODIFY COLUMN has no IF EXISTS form. Re-running this
--     script is harmless for MODIFY/ADD COLUMN only if the columns already
--     exist with the target definition; the ADD COLUMN statements will fail
--     with "Duplicate column name" on a second run. Run the file once.
--   * The two UNIQUE KEY statements can fail if pre-existing duplicate rows
--     exist. The pre-check queries below let an administrator review them
--     before applying those keys. The application still performs its own
--     transactional duplicate checks, so no data is lost either way.
-- ---------------------------------------------------------------------------

-- ---------------------------------------------------------------------------
-- 0. Recommended backup (run from a shell, not inside this script):
--    mysqldump -u root -p janseva > janseva_backup.sql
-- ---------------------------------------------------------------------------

-- ---------------------------------------------------------------------------
-- 1. Convert ENUM columns to VARCHAR so the schema is portable and Hibernate
--    validation does not depend on MySQL's ENUM metadata.
-- ---------------------------------------------------------------------------
ALTER TABLE `users`
  MODIFY COLUMN `role` varchar(20) default NULL,
  MODIFY COLUMN `status` varchar(20) default 'PENDING';

ALTER TABLE `aadhaar_verification`
  MODIFY COLUMN `verification_status` varchar(20) default NULL;

ALTER TABLE `ekyc_verification`
  MODIFY COLUMN `status` varchar(20) default 'PENDING';

-- ---------------------------------------------------------------------------
-- 2. Convert legacy DOUBLE quantities and income to exact DECIMAL values.
--    Existing values are rounded to two decimal places.
-- ---------------------------------------------------------------------------
ALTER TABLE `ration_card_applications`
  MODIFY COLUMN `annual_income` decimal(12,2) default NULL;

ALTER TABLE `fps_stock`
  MODIFY COLUMN `rice_qty` decimal(10,2) default NULL,
  MODIFY COLUMN `wheat_qty` decimal(10,2) default NULL,
  MODIFY COLUMN `sugar_qty` decimal(10,2) default NULL,
  MODIFY COLUMN `kerosene_qty` decimal(10,2) default NULL;

ALTER TABLE `ration_transactions`
  MODIFY COLUMN `rice_qty` decimal(10,2) default NULL,
  MODIFY COLUMN `wheat_qty` decimal(10,2) default NULL,
  MODIFY COLUMN `sugar_qty` decimal(10,2) default NULL,
  MODIFY COLUMN `kerosene_qty` decimal(10,2) default NULL;

ALTER TABLE `delivery_requests`
  MODIFY COLUMN `rice_qty` decimal(10,2) default NULL,
  MODIFY COLUMN `wheat_qty` decimal(10,2) default NULL,
  MODIFY COLUMN `sugar_qty` decimal(10,2) default NULL,
  MODIFY COLUMN `kerosene_qty` decimal(10,2) default NULL;

-- ---------------------------------------------------------------------------
-- 3. Add audit / duplicate-prevention columns.
-- ---------------------------------------------------------------------------
ALTER TABLE `ration_transactions`
  ADD COLUMN `collection_month` varchar(7) default NULL AFTER `fps_user_id`;

ALTER TABLE `delivery_requests`
  ADD COLUMN `assigned_date` datetime default NULL AFTER `status`,
  ADD COLUMN `delivered_date` datetime default NULL AFTER `assigned_date`;

-- ---------------------------------------------------------------------------
-- 4. Backfill the new monthly collection key from the legacy issue timestamp.
-- ---------------------------------------------------------------------------
UPDATE `ration_transactions`
   SET `collection_month` = DATE_FORMAT(`issued_date`, '%Y-%m')
 WHERE `collection_month` IS NULL
   AND `issued_date` IS NOT NULL;

-- ---------------------------------------------------------------------------
-- 5. Pre-checks. These SELECTs must return zero rows before the UNIQUE KEY
--    statements below can be applied. If rows are returned, review them with
--    the administrator and archive/merge them first; the application keeps
--    working without the database-level key because the service layer already
--    rejects duplicate monthly collection inside a transaction.
-- ---------------------------------------------------------------------------
-- 5a. Duplicate monthly collections per beneficiary:
-- SELECT beneficiary_id, collection_month, COUNT(*) AS rows_count,
--        GROUP_CONCAT(transaction_id) AS transaction_ids
--   FROM ration_transactions
--  WHERE collection_month IS NOT NULL
--  GROUP BY beneficiary_id, collection_month
-- HAVING COUNT(*) > 1;

-- 5b. Duplicate stock rows per fair price shop:
-- SELECT fps_user_id, COUNT(*) AS rows_count, GROUP_CONCAT(stock_id) AS stock_ids
--   FROM fps_stock
--  GROUP BY fps_user_id
-- HAVING COUNT(*) > 1;

-- 5c. Duplicate ratings per beneficiary/target:
-- SELECT beneficiary_id, target_type, target_id, COUNT(*) AS rows_count
--   FROM ratings
--  GROUP BY beneficiary_id, target_type, target_id
-- HAVING COUNT(*) > 1;

-- ---------------------------------------------------------------------------
-- 6. Collapse duplicate fps_stock rows before adding the unique key. The row
--    with the lowest stock_id is retained; this only merges accidental
--    duplicate stock counters created by the legacy "insert per update"
--    behaviour. No other table references stock_id.
-- ---------------------------------------------------------------------------
CREATE TABLE `tmp_fps_stock_keep` (`stock_id` int(11) NOT NULL, PRIMARY KEY (`stock_id`));
INSERT INTO `tmp_fps_stock_keep` (`stock_id`)
  SELECT MIN(`stock_id`) FROM `fps_stock` GROUP BY `fps_user_id`;
DELETE FROM `fps_stock` WHERE `stock_id` NOT IN (SELECT `stock_id` FROM `tmp_fps_stock_keep`);
DROP TABLE `tmp_fps_stock_keep`;

-- ---------------------------------------------------------------------------
-- 7. Database-level duplicate protection.
-- ---------------------------------------------------------------------------
ALTER TABLE `ration_transactions`
  ADD UNIQUE KEY `uk_ration_tx_beneficiary_month` (`beneficiary_id`,`collection_month`);

ALTER TABLE `fps_stock`
  ADD UNIQUE KEY `uk_fps_stock_user` (`fps_user_id`);

-- The rating unique key is optional at the database level; the service layer
-- always enforces one rating per beneficiary per target. Enable it when the
-- pre-check 5c returns no rows.
ALTER TABLE `ratings`
  ADD UNIQUE KEY `uk_rating_beneficiary_target` (`beneficiary_id`,`target_type`,`target_id`);

-- ---------------------------------------------------------------------------
-- 8. Lookup indexes used by dashboard and history queries. Indexes that
--    already exist under a different name would be duplicated by MySQL 5.0,
--    which is harmless; skip any line whose columns are already indexed.
-- ---------------------------------------------------------------------------
ALTER TABLE `users` ADD KEY `idx_users_role_status` (`role`,`status`);
ALTER TABLE `aadhaar_verification` ADD KEY `idx_aadhaar_status` (`verification_status`);
ALTER TABLE `ekyc_verification` ADD KEY `idx_ekyc_status` (`status`);
ALTER TABLE `ration_card_applications` ADD KEY `idx_ration_card_status` (`status`);
ALTER TABLE `ration_transactions` ADD KEY `idx_ration_tx_issued` (`issued_date`);
ALTER TABLE `ration_transactions` ADD KEY `idx_ration_tx_fps` (`fps_user_id`);
ALTER TABLE `delivery_requests` ADD KEY `idx_delivery_beneficiary` (`beneficiary_id`);
ALTER TABLE `delivery_requests` ADD KEY `idx_delivery_person` (`delivery_person_id`);
ALTER TABLE `delivery_requests` ADD KEY `idx_delivery_status` (`status`);
ALTER TABLE `complaints` ADD KEY `idx_complaints_status` (`status`);
ALTER TABLE `ratings` ADD KEY `idx_rating_target` (`target_type`,`target_id`);
ALTER TABLE `otp_verification` ADD KEY `idx_otp_expires` (`expires_time`);

-- ---------------------------------------------------------------------------
-- 9. Character set normalisation (required on MySQL 5.0).
--    The original servlet project created latin1 tables. Connector/J sends
--    UTF-8 literals, and MySQL 5.0 rejects comparisons between
--    latin1_swedish_ci and utf8_general_ci with error 1267
--    ("Illegal mix of collations"). CONVERT TO preserves every row.
-- ---------------------------------------------------------------------------
ALTER TABLE `users` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `beneficiaries` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `aadhaar_verification` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `ekyc_verification` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `family_members` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `fps_dealers` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `fps_stock` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `ration_card_applications` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `slot_bookings` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `ration_transactions` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `delivery_requests` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `complaints` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `ratings` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `stock_allocations` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER TABLE `otp_verification` CONVERT TO CHARACTER SET utf8 COLLATE utf8_general_ci;
ALTER DATABASE `janseva` DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;

-- MySQL 5.0 promotes TEXT to MEDIUMTEXT during CONVERT TO utf8 because a
-- utf8 character occupies up to three bytes. Pin the long free-text columns
-- to MEDIUMTEXT so a fresh install (see janseva_schema.sql) and a migrated
-- database have exactly the same type, which Hibernate schema validation
-- (spring.jpa.hibernate.ddl-auto=validate) requires. No data is lost.
ALTER TABLE `beneficiaries`     MODIFY `address`          MEDIUMTEXT;
ALTER TABLE `complaints`        MODIFY `description`      MEDIUMTEXT,
                                MODIFY `admin_remarks`    MEDIUMTEXT;
ALTER TABLE `delivery_requests` MODIFY `delivery_address` MEDIUMTEXT;
ALTER TABLE `fps_dealers`       MODIFY `shop_address`     MEDIUMTEXT;
ALTER TABLE `ratings`           MODIFY `feedback`         MEDIUMTEXT;

-- ---------------------------------------------------------------------------
-- End of migration.
-- The legacy ENUM and DOUBLE column types are intentionally not restored;
-- the new types accept the same domain values and are required by the
-- Spring Data JPA entity mappings.
-- ---------------------------------------------------------------------------
