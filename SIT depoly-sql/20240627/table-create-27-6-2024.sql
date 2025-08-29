use memms_sit;

CREATE TABLE `error_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `date_time` datetime DEFAULT NULL,
  `error_message` varchar(2000) DEFAULT NULL,
  `old_file_path` varchar(2000) DEFAULT NULL,
  `row` varchar(1000) DEFAULT NULL,
  `batch_uuid` varchar(255) DEFAULT NULL,
  `transfer_info` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1000000 DEFAULT CHARSET=utf8;

CREATE TABLE `error_log_erp` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `date_time` datetime DEFAULT NULL,
  `error_message` varchar(2000) DEFAULT NULL,
  `batch_uuid` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1000000 DEFAULT CHARSET=utf8;

