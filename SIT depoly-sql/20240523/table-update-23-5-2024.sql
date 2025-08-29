use memms_sit;

ALTER TABLE mbm ADD medical_equipment varchar(255) DEFAULT 'Yes';
ALTER TABLE mbm ADD active_equipment int DEFAULT 0;