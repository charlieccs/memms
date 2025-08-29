-- Step 1: Set NULL values to 'Unattended'

alter table service_event
    add wo_old_sub_status varchar(255) null after se_new_equipment_status;

UPDATE service_event
SET wo_old_sub_status = 'Unattended'
WHERE wo_old_sub_status IS NULL;

-- Step 2: Update wo_old_sub_status based on your logic
UPDATE service_event se
    LEFT JOIN (
    SELECT
    se1.id AS current_id,
    (
    SELECT se2.wo_new_sub_status
    FROM service_event se2
    WHERE se2.work_order_number = se1.work_order_number
    AND se2.id < se1.id
    AND se2.se_type NOT IN ('HA Info', 'Supplementary')
    ORDER BY se2.id DESC
    LIMIT 1
    ) AS prev_wo_new_sub_status
    FROM service_event se1
    ) sub ON se.id = sub.current_id
    SET se.wo_old_sub_status = sub.prev_wo_new_sub_status
WHERE sub.prev_wo_new_sub_status IS NOT NULL;


INSERT INTO email_template (template_id, email_title, email_body)
VALUES (
           7,
           'Remote Service Pending Checkout Notification',
           '{
         "Environment": "TESTING",
         "WONumber": "{WONumber}",
         "AssetNumber": "{AssetNumber}",
         "Cluster": "{Cluster}",
         "Hospital": "{Hospital}",
         "AssetOwner": "{AssetOwner}",
         "LocationCode": "{LocationCode}",
         "AssetDescription": "{AssetDescription}",
         "Manufacturer": "{Manufacturer}",
         "Brand": "{Brand}",
         "Model": "{Model}",
         "SerialNumber": "{SerialNumber}",
         "WORequesterEmail": "{WORequesterEmail}",
         "MaintenanceBody": "{MaintenanceBody}",
         "SECheckInTime": "{SECheckInTime}",
         "SECheckInBy": "{SECheckInBy}",
         "VendorEmail": "{VendorEmail}",
         "AlertReason": "Remote Service Pending Checkout"
       }
       '
       );


UPDATE MEMMS.email_template t
SET t.email_body = '{
    "Environment": "TESTING",
    "WONumber": "{WONumber}",
    "AssetNumber": "{AssetNumber}",
    "Cluster": "{Cluster}",
    "Hospital": "{Hospital}",
    "AssetOwner": "{AssetOwner}",
    "LocationCode": "{LocationCode}",
    "AssetDescription": "{AssetDescription}",
    "Manufacturer": "{Manufacturer}",
    "Brand": "{Brand}",
    "Model": "{Model}",
    "SerialNumber": "{SerialNumber}",
    "WORequesterEmail": "{WORequesterEmail}",
    "MaintenanceBody": "{MaintenanceBody}",
    "SECheckInTime": "{SECheckInTime}",
    "SECheckInBy": "{SECheckInBy}",
    "VendorEmail": "{VendorEmail}",
    "SECheckOutTime": "{SECheckOutTime}",
    "SECheckOutBy": "{SECheckOutBy}",
    "SECheckOutStaffEmail": "{SECheckOutStaffEmail}",
    "AlertReason": "{AlertReason}",
    "EquipmentStatus": "{EquipmentStatus}",
    "FollowUpActions": "{FollowUpActions}",
    "Remarks": "{Remarks}"
}'
WHERE t.template_id = 4;

UPDATE MEMMS.email_template t
SET t.email_body = '{
    "Environment": "PRODUCTION",
    "AssetNumber": "{AssetNumber}",
    "Cluster": "{Cluster}",
    "Hospital": "{Hospital}",
    "AssetOwner": "{AssetOwner}",
    "LocationCode": "{LocationCode}",
    "AssetDescription": "{AssetDescription}",
    "Manufacturer": "{Manufacturer}",
    "Brand": "{Brand}",
    "Model": "{Model}",
    "SerialNumber": "{SerialNumber}",
    "MaintenanceBody": "{MaintenanceBody}",
    "MaintenanceBodyContactEmail": "{MaintenanceBodyContactEmail}",
    "AlertReason": "{AlertReason}",
    "EquipmentStatus": "{EquipmentStatus}",
    "FunctionalCheckPerformedOn": "{FunctionalCheckPerformedOn}",
    "FunctionalCheckPerformedBy": "{FunctionalCheckPerformedBy}",
    "FunctionalCheckPerformedByEmail": "{FunctionalCheckPerformedByEmail}",
    "AffectedWO": {AffectedWO}
}'
WHERE t.template_id = 5;

alter table memms_work_order_additional_info
    add constraint memms_work_order_additional_info_pk
        unique (work_order_number);