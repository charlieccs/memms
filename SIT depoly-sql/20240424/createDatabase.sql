CREATE DATABASE memms_sit;

USE memms_sit;

CREATE TABLE item(
 `item_code` int NOT NULL AUTO_INCREMENT PRIMARY KEY,
 `description` varchar(255),
 `risk_level` varchar(50) COMMENT '0(N/A), 1(I), 2(II), 3(III), 4(IV)',
 `created_by` varchar(255),
 `created_dtm` datetime ,
 `modified_by` varchar(255),
 `modified_dtm` datetime
) AUTO_INCREMENT = 1000000;

CREATE TABLE mbm(
 `id` int NOT NULL AUTO_INCREMENT PRIMARY KEY,
 `item_code` int NOT NULL,
 `manufacturer` varchar(255),
 `brand` varchar(255),
 `model` varchar(255),
 `created_by` varchar(255),
 `created_dtm` datetime ,
 `modified_by` varchar(255),
 `modified_dtm` datetime,
 KEY `idx_item_code` (`item_code`)
) AUTO_INCREMENT = 1000000;

CREATE TABLE document(
 `document_id` int NOT NULL AUTO_INCREMENT PRIMARY KEY,
 `mbm_id` int NOT NULL,
 `document_type` varchar(255),
 `status` varchar(1) COMMENT 'A (Active) or I (Inactive)',
 `file_name` varchar(255),
 `file_path` varchar(255),
 `file_identifier` varchar(255) COMMENT 'SHA256',
 `version` varchar(255),
 `remark` varchar(255),
 `publish_date` datetime,
 `upload_date` datetime,
 `upload_by` varchar(255),
 `created_by` varchar(255),
 `created_dtm` datetime ,
 `modified_by` varchar(255),
 `modified_dtm` datetime,
 KEY `idx_mbm_id` (`mbm_id`)
) AUTO_INCREMENT = 1000000;

CREATE TABLE user_profile(
 `id` int NOT NULL AUTO_INCREMENT PRIMARY KEY,
 `user_id` varchar(50) NOT NULL,
 `user_role` varchar(50),
 `created_by` varchar(255),
 `created_dtm` datetime,
 `modified_by` varchar(255),
 `modified_dtm` datetime,
 KEY `idx_user_id` (`user_id`)
);

CREATE TABLE asset_record(
 `asset_number` int NOT NULL AUTO_INCREMENT PRIMARY KEY,
 `item_code` int NOT NULL,
 `owner` varchar(255),
 `location` varchar(255),
 `created_by` varchar(255),
 `created_dtm` datetime ,
 `modified_by` varchar(255),
 `modified_dtm` datetime,
 KEY `idx_mbm_code` (`item_code`)
)AUTO_INCREMENT = 1000000;

