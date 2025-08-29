UPDATE MEMMS.email_template t
SET t.email_body = '{
    "Environment": "TESTING",
    "WONumber": "{WONumber}",
    "AssetNumber": "{AssetNumber}",
    "Hospital": "{Hospital}",
    "LocationCode": "{LocationCode}",
    "AssetDescription": "{AssetDescription}",
    "Manufacturer": "{Manufacturer}",
    "Brand": "{Brand}",
    "Model": "{Model}",
    "SerialNumber": "{SerialNumber}",
    "MaintenanceBody": "{MaintenanceBody}",
    "SECheckInTime": "{SECheckInTime}",
    "SECheckInBy": "{SECheckInBy}",
    "Vendor Email": "{VendorEmail}",
    "SECheckOutTime": "{SECheckOutTime}",
    "SECheckOutBy": "{SECheckOutBy}",
    "SECheckOutStaffEmail": "{SECheckOutStaffEmail}",
    "AlertReason": "{AlertReason}",
    "EquipmentStatus": "{EquipmentStatus}",
    "FollowUpActions": "{FollowUpActions}",
    "Remarks": "{Remarks}"
}'
WHERE t.template_id = 4;

alter table service_event
    add se_check_out_confirmed_by_email varchar(255) null after se_check_out_confirmed_by;