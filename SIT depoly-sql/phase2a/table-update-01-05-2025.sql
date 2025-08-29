alter table service_event
    add requested_time datetime null;

alter table service_event
    add requested_by varchar(255) null;

alter table service_event
    add collection_time datetime null;

alter table service_event
    add collection_confirmed varchar(255) null;

alter table service_event
    add attendance_time datetime null;

alter table service_event
    add attended_by varchar(255) null;

alter table service_event
    add return_time datetime null;

alter table service_event
    add return_confirmed varchar(255) null;

UPDATE MEMMS.service_event t
SET t.se_type = 'On Site'
WHERE t.se_type IS NULL;

create table MEMMS.barcode_1d
(
    id            int auto_increment
        primary key,
    checkout_info varchar(500) null,
    hashcode      varchar(10)  null,
    create_dt     datetime     null
);


INSERT INTO MEMMS.quartz_control (last_update_time, input, status, job_name, details)
VALUES ('2025-05-13 10:20:48', '""', 0, 'DeleteBarcode1DTask', null);

alter table service_event
    add corp_id varchar(10) null after maint_staff_id;
