create table if not exists MEMMS.erp_work_order_file
(
    id                int auto_increment
    primary key,
    work_order_number int                    null,
    file_name         varchar(255)           null,
    file_content      longtext               null,
    created_by        varchar(255)           null,
    created_dtm       datetime               null,
    is_synced_smb     varchar(1) default 'N' null
    );

INSERT INTO MEMMS.quartz_control (last_update_time, input, status, job_name, details)
VALUES ('2025-05-28 15:20:20', '""', 2, 'UploadErpWorkOrderFile', null);