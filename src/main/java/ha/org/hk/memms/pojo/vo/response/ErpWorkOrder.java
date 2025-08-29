package ha.org.hk.memms.pojo.vo.response;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;import javax.persistence.Column;
import java.io.Serializable;
import java.util.Date;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ErpWorkOrder implements Serializable {
    @JsonAlias({"WORK_ORDER_NUMBER"})
    @JsonProperty("workOrderNumber")
    private Integer WORK_ORDER_NUMBER;

    @JsonAlias({"HOSPITAL_CODE"})
    @JsonProperty("hospitalCode")
    private String HOSPITAL_CODE;

    @JsonAlias({"WORK_ORDER_TYPE"})
    @JsonProperty("workOrderType")
    private String WORK_ORDER_TYPE;

    @JsonAlias({"WORK_ORDER_STATUS"})
    @JsonProperty("workOrderStatus")
    private String WORK_ORDER_STATUS;

    @JsonAlias({"MAINTENANCE_BODY"})
    @JsonProperty("maintenanceBody")
    private String MAINTENANCE_BODY;

    @JsonAlias({"ASSET_NUMBER"})
    @JsonProperty("assetNumber")
    private Integer ASSET_NUMBER;

    @JsonAlias({"SERIAL_NUMBER"})
    @JsonProperty("serialNumber")
    private String SERIAL_NUMBER;

    @JsonAlias({"WORK_REQUEST_NUM"})
    @JsonProperty("workRequestNumber")
    private Integer WORK_REQUEST_NUM;

    @JsonAlias({"UNKNOWN"})
    @JsonProperty("assetDescription")
    private String assetDescription;

    @JsonAlias({"ITEM_CODE"})
    @JsonProperty("itemCode")
    private Integer ITEM_CODE;

    @JsonAlias({"ITEM_MANUFACTURER"})
    @JsonProperty("manufacturer")
    private String ITEM_MANUFACTURER;


    @JsonAlias("ITEM_BRAND")
    @JsonProperty("brand")
    private String ITEM_BRAND;

    @JsonAlias({"ITEM_MODEL"})
    @JsonProperty("model")
    private String ITEM_MODEL;

    @JsonAlias({"UNKNOWN"})
    @JsonProperty("locationCode")
    private String locationCode;

    @JsonAlias({"DISINFECTION_STATUS"})
    @JsonProperty("disinfectionStatus")
    private String DISINFECTION_STATUS;

    @JsonAlias({"UNKNOWN"})
    @JsonProperty("woDescription")
    private String woDescription;

    @JsonAlias({"UNKNOWN"})
    @JsonProperty("woSentMethod")
    private String woSentMethod;

    @JsonAlias({"CM_BREAKDOWN_DATE_TIME"})
    @JsonProperty("cmBreakdownDateTime")
    private Date CM_BREAKDOWN_DATE_TIME;

    @JsonAlias({"CALL_RECEIVED_DATE_TIME"})
    @JsonProperty("callReceivedDateTime")
    private Date CALL_RECEIVED_DATE_TIME;

    @JsonAlias({"EQUIP_RECEIVED_DATE_TIME"})
    @JsonProperty("equipReceivedDateTime")
    private Date EQUIP_RECEIVED_DATE_TIME;

    @JsonAlias({"ATTENDANCE_DATE_TIME"})
    @JsonProperty("attendanceDateTime")
    private Date ATTENDANCE_DATE_TIME;

    @JsonAlias({"CM_REINSTATEMENT_DATE_TIME"})
    @JsonProperty("cmReinstatementDateTime")
    private Date CM_REINSTATEMENT_DATE_TIME;

    @JsonAlias({"TECHNICIAN_NAME"})
    @JsonProperty("technicianName")
    private String TECHNICIAN_NAME;

    @JsonAlias({"RESPONSE_DATE_TIME"})
    @JsonProperty("responseDateTime")
    private Date RESPONSE_DATE_TIME;

    @JsonAlias({"FAILURE_CAUSE_CODE"})
    @JsonProperty("failureCauseCode")
    private String FAILURE_CAUSE_CODE;

    @JsonAlias({"FAILURE_SYMPTOM_CODE"})
    @JsonProperty("failureSymptomCode")
    private String FAILURE_SYMPTOM_CODE;

    @JsonAlias({"REPAIR_RESOLUTION_CODE"})
    @JsonProperty("repairResolutionCode")
    private String REPAIR_RESOLUTION_CODE;

    @JsonAlias({"LABOUR_COST"})
    @JsonProperty("labourCost")
    private Double LABOUR_COST;

    @JsonAlias({"SPARE_PART_COST"})
    @JsonProperty("sparePartCost")
    private Double SPARE_PART_COST;

    @JsonAlias({"SPARE_PART_DESCRIPTION"})
    @JsonProperty("sparePartDescription")
    private String SPARE_PART_DESCRIPTION;

    @JsonAlias({"WORK_ORDER_DESCRIPTION"})
    @JsonProperty("workOrderDescription")
    private String WORK_ORDER_DESCRIPTION;

    @JsonAlias({"PM_SCHEDULED_DATE_TIME"})
    @JsonProperty("pmScheduledDateTime")
    private Date PM_SCHEDULED_DATE_TIME;

    @JsonAlias({"EQUIPMENT_SENT_TO_WORKSHOP"})
    @JsonProperty("equipmentSentToWorkshop")
    private String EQUIPMENT_SENT_TO_WORKSHOP;

    @JsonAlias({"HA_CONTACT_PERSON_AND_PHONE"})
    @JsonProperty("haContactPersonAndPhone")
    private String HA_CONTACT_PERSON_AND_PHONE;

    @JsonAlias({"HA_CONTACT_EMAIL"})
    @JsonProperty("haContactEmail")
    private String HA_CONTACT_EMAIL;

    @JsonAlias({"MAINTENANCE_CONTRACT_NUMBER"})
    @JsonProperty("maintenanceContractNumber")
    private String MAINTENANCE_CONTRACT_NUMBER;

    @JsonAlias({"UNKNOWN"})
    @JsonProperty("maintenanceContractLineNumber")
    private String MAINTENANCE_CONTRACT_LINE_NUMBER;

    @JsonAlias({"UNKNOWN"})
    @JsonProperty("maintenanceIntervalMonths")
    private String maintenanceIntervalMonths;

    @JsonAlias({"SUPPLIER_AGREEMENT_NUMBER"})
    @JsonProperty("supplierAgreementNumber")
    private String SUPPLIER_AGREEMENT_NUMBER;

    @JsonAlias({"EQUIPMENT_CONDITION"})
    @JsonProperty("equipmentCondition")
    private String EQUIPMENT_CONDITION;

    @JsonAlias({"UNKNOWN"})
    @JsonProperty("equipementReceivedDateTime")
    private Date equipementReceivedDateTime;

    @JsonAlias({"RESULT_AND_ACTION_TAKEN"})
    @JsonProperty("resultAndActionTaken")
    private String RESULT_AND_ACTION_TAKEN;

    @JsonAlias({"SERVICE_REPORT_REFERENCE"})
    @JsonProperty("serviceReportReference")
    private String SERVICE_REPORT_REFERENCE;

    @JsonAlias({"ADDITIONAL_LABOUR_COST"})
    @JsonProperty("additionalLabourCost")
    private Double ADDITIONAL_LABOUR_COST;

    @JsonAlias({"ADDITIONAL_MATERIAL_COST"})
    @JsonProperty("additionalMaterialCost")
    private Double ADDITIONAL_MATERIAL_COST;

    @JsonAlias({"ADDITIONAL_MATERIAL_DESCRIPTION"})
    @JsonProperty("additionalMaterialDescription")
    private String ADDITIONAL_MATERIAL_DESCRIPTION;

    @JsonAlias({"PM_COMPLETION_DATE_TIME"})
    @JsonProperty("pmCompletionDateTime")
    private Date PM_COMPLETION_DATE_TIME;

    @JsonAlias({"PM_NON_COMPLIANCE_REASON"})
    @JsonProperty("pmNonComplianceReason")
    private String PM_NON_COMPLIANCE_REASON;

    @JsonAlias({"WORK_ORDER_COMPLETED_BY"})
    @JsonProperty("workOrderCompletedBy")
    private String WORK_ORDER_COMPLETED_BY;

    @JsonAlias({"VENDOR_REFERENCE_NUMBER"})
    @JsonProperty("vendorReferenceNumber")
    private String VENDOR_REFERENCE_NUMBER;

    @JsonAlias({"REMARK_FOR_VENDOR"})
    @JsonProperty("remarkForVendor")
    private String REMARK_FOR_VENDOR;

    @JsonAlias({"REMARK_FOR_USER"})
    @JsonProperty("remarkForUser")
    private String REMARK_FOR_USER;

    @JsonAlias({"UNKNOWN"})
    @JsonProperty("remarkForAdmin")
    private String remarkForAdmin;

    @JsonAlias({"WORK_ORDER_CREATION_DATE_TIME"})
    @JsonProperty("workOrderCreationDateTime")
    private Date WORK_ORDER_CREATION_DATE_TIME;

    @JsonAlias({"WORK_ORDER_CREATION_BY"})
    @JsonProperty("workOrderCreationBy")
    private String WORK_ORDER_CREATION_BY;

    @JsonAlias({"LAST_UPDATE_DATE_TIME"})
    @JsonProperty("lastUpdateDateTime")
    private Date LAST_UPDATE_DATE_TIME;

    @JsonAlias({"LAST_UPDATED_BY"})
    @JsonProperty("lastUpdatedBy")
    private String LAST_UPDATED_BY;
}
