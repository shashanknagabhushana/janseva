-- Run this once on an existing JanSEVA database before starting the updated application.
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
  CONSTRAINT `fk_beneficiary_notifications_beneficiary` FOREIGN KEY (`beneficiary_id`) REFERENCES `beneficiaries` (`beneficiary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;
