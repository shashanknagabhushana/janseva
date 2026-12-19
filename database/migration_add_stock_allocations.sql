-- JanSEVA: safe, repeatable migration for an EXISTING database.
-- MySQL 5.x compatible. Creates the stock_allocations table required by
-- com.janseva.entity.StockAllocation. Without it, Hibernate schema validation
-- (spring.jpa.hibernate.ddl-auto=validate) fails application startup.
--
-- Run against the same database named in spring.datasource.url /
-- JANSEVA_DB_URL. Already-existing tables are left untouched.

USE janseva;

CREATE TABLE IF NOT EXISTS `stock_allocations` (
  `allocation_id` INT(11) NOT NULL AUTO_INCREMENT,
  `fps_id` INT(11) DEFAULT NULL,
  `rice_qty` DECIMAL(10,2) DEFAULT NULL,
  `wheat_qty` DECIMAL(10,2) DEFAULT NULL,
  `sugar_qty` DECIMAL(10,2) DEFAULT NULL,
  `allocation_date` DATE DEFAULT NULL,
  PRIMARY KEY (`allocation_id`),
  KEY `idx_stock_allocations_fps` (`fps_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

SHOW CREATE TABLE `stock_allocations`;
