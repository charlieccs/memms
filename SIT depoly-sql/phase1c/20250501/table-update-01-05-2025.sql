alter table memms_work_order
    add last_attended_by varchar(255) null after last_updated_by;

alter table memms_work_order
    add last_attended_by_staffNum varchar(255) null after last_attended_by;

UPDATE MEMMS.memms_work_order wo
    JOIN (
    SELECT
    se.work_order_number,
    se.maint_staff_name
    FROM MEMMS.service_event se
    INNER JOIN (
    SELECT
    work_order_number,
    MAX(modified_dtm) AS latest_modified_dtm
    FROM MEMMS.service_event
    GROUP BY work_order_number
    ) latest_se ON se.work_order_number = latest_se.work_order_number
    AND se.modified_dtm = latest_se.latest_modified_dtm
    ) latest_event ON wo.work_order_number = latest_event.work_order_number
    SET wo.last_attended_by = latest_event.maint_staff_name;

UPDATE MEMMS.memms_work_order wo
    JOIN (
    SELECT
    se.work_order_number,
    ms.staff_num
    FROM MEMMS.service_event se
    INNER JOIN (
    SELECT
    work_order_number,
    MAX(modified_dtm) AS latest_modified_dtm
    FROM MEMMS.service_event
    GROUP BY work_order_number
    ) latest_se ON se.work_order_number = latest_se.work_order_number
    AND se.modified_dtm = latest_se.latest_modified_dtm
    LEFT JOIN MEMMS.maint_staff ms ON se.maint_staff_id = ms.staff_id
    ) latest_event ON wo.work_order_number = latest_event.work_order_number
    SET wo.last_attended_by_staffNum = latest_event.staff_num;

alter table service_event
    add maint_staff_phone int null after maint_staff_name;
alter table service_event
    add maint_staff_email varchar(100) null after maint_staff_phone;

UPDATE service_event se
    JOIN MEMMS.maint_staff ms
ON se.maint_staff_id = ms.staff_id
    SET se.maint_staff_phone = ms.phone_num,
        se.maint_staff_email = ms.email;

INSERT INTO `status_code` (`id`, `group_code`, `sorting`, `item_code`, `item_description`, `created_by`, `created_dtm`, `updated_by`, `updated_dtm`)
VALUES
    (NULL, 'RETURN WO', 1, 'Missing PM checklist', 'Missing PM checklist', 'system', '2025-03-27 02:23:48', 'system', '2025-03-27 02:23:48'),
    (NULL, 'RETURN WO', 2, 'Inaccurate / incomplete PM checklist', 'Inaccurate / incomplete PM checklist', 'system', '2025-03-27 02:23:48', 'system', '2025-03-27 02:23:48'),
    (NULL, 'RETURN WO', 3, 'Missing User verification', 'Missing User verification', 'system', '2025-03-27 02:23:48', 'system', '2025-03-27 02:23:48'),
    (NULL, 'RETURN WO', 4, 'Inaccurate / incomplete report', 'Inaccurate / incomplete report', 'system', '2025-03-27 02:23:48', 'system', '2025-03-27 02:23:48'),
    (NULL, 'RETURN WO', 5, 'Others', 'Others', 'system', '2025-03-27 02:23:48', 'system', '2025-03-27 02:23:48');