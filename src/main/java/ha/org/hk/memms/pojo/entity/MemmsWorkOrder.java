package ha.org.hk.memms.pojo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Data
@Table(name = "memms_work_order")
public class MemmsWorkOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "work_order_number", nullable = false)
    private Integer workOrderNumber;

    @Column(name = "wo_saved_to_eam", length = 10)
    private String woSavedToEam;

    @Column(name = "work_order_status", nullable = false)
    private String workOrderStatus;

    @Column(name = "BESS_Review_Staff")
    private String bessReviewStaff;

    @Column(name = "BESS_Review_Remark")
    private String bessReviewRemark;

    @Column(name = "hospital_code")
    private String hospitalCode;

    @Column(name = "work_order_type")
    private String workOrderType;

    @Column(name = "maintenance_body")
    private String maintenanceBody;

    @Column(name = "asset_number", nullable = false)
    private Integer assetNumber;

    @Column(name = "serial_number")
    private String serialNumber;

    @Column(name = "work_request_number")
    private Integer workRequestNumber;

    @Column(name = "asset_description")
    private String assetDescription;

    @Column(name = "item_code")
    private Integer itemCode;

    @Column(name = "manufacturer")
    private String manufacturer;

    @Column(name = "brand")
    private String brand;

    @Column(name = "model")
    private String model;

    @Column(name = "location_code")
    private String locationCode;

    @Column(name = "disinfection_status")
    private String disinfectionStatus;

    @Column(name = "wo_description")
    private String woDescription;

    @Column(name = "cm_breakdown_date_time")
    private Date cmBreakdownDateTime;

    @Column(name = "call_received_date_time")
    private Date callReceivedDateTime;

    @Column(name = "equip_received_date_time")
    private Date equipReceivedDateTime;

    @Column(name = "attendance_date_time")
    private Date attendanceDateTime;

    @Column(name = "cm_reinstatement_date_time")
    private Date cmReinstatementDateTime;

    @Column(name = "technician_name")
    private String technicianName;

    @Column(name = "response_date_time")
    private Date responseDateTime;

    @Column(name = "failure_cause_code")
    private String failureCauseCode;

    @Column(name = "failure_symptom_code")
    private String failureSymptomCode;

    @Column(name = "repair_resolution_code")
    private String repairResolutionCode;

    @Column(name = "labour_cost")
    private Double labourCost;

    @Column(name = "spare_part_cost")
    private Double sparePartCost;

    @Column(name = "spare_part_description")
    private String sparePartDescription;

    @Column(name = "work_order_description")
    private String workOrderDescription;

    @Column(name = "pm_scheduled_date_time")
    private Date pmScheduledDateTime;

    @Column(name = "equipment_sent_to_workshop")
    private String equipmentSentToWorkshop;

    @Column(name = "ha_contact_person_and_phone")
    private String haContactPersonAndPhone;

    @Column(name = "ha_contact_email")
    private String haContactEmail;

    @Column(name = "maintenance_contract_number")
    private String maintenanceContractNumber;

    @Column(name = "maintenance_contract_line_number")
    private String maintenanceContractLineNumber;

    @Column(name = "maintenance_interval_months")
    private String maintenanceIntervalMonths;

    @Column(name = "supplier_agreement_number")
    private String supplierAgreementNumber;

    @Column(name = "equipment_condition")
    private String equipmentCondition;

    @Column(name = "equipement_received_date_time")
    private Date equipementReceivedDateTime;

    @Column(name = "result_and_action_taken")
    private String resultAndActionTaken;

    @Column(name = "service_report_reference")
    private String serviceReportReference;

    @Column(name = "additional_labour_cost")
    private Double additionalLabourCost;

    @Column(name = "additional_material_cost")
    private Double additionalMaterialCost;

    @Column(name = "additional_material_description")
    private String additionalMaterialDescription;

    @Column(name = "pm_completion_date_time")
    private Date pmCompletionDateTime;

    @Column(name = "pm_non_compliance_reason")
    private String pmNonComplianceReason;

    @Column(name = "work_order_completed_by")
    private String workOrderCompletedBy;

    @Column(name = "vendor_reference_number")
    private String vendorReferenceNumber;

    @Column(name = "remark_for_vendor")
    private String remarkForVendor;

    @Column(name = "remark_for_user")
    private String remarkForUser;

    @Column(name = "remark_for_admin")
    private String remarkForAdmin;

    @Column(name = "work_order_creation_date_time", nullable = false)
    private Date workOrderCreationDateTime;

    @Column(name = "work_order_creation_by", nullable = false)
    private String workOrderCreationBy;

    @Column(name = "last_update_date_time", nullable = false)
    private Date lastUpdateDateTime;

    @Column(name = "last_updated_by", nullable = false)
    private String lastUpdatedBy;

    @Column(name = "last_attended_by", nullable = false)
    private String lastAttendedBy;

    @Column(name = "last_attended_by_staffNum", nullable = false)
    private String lastAttendedByStaffNum;

    @Column(name = "need_memms_complete", nullable = false)
    private String needMemmsComplete = "Y";

    @Column(name = "eam_completed", nullable = false)
    private String eAMCompleted = "N";

    @Column(name = "synced_eam", nullable = false)
    private String syncedEAM = "N";

    @Column(name = "synced_eam_file", nullable = false)
    private String syncedEAMFile = "N";

    @Column(name = "work_order_version")
    private Integer workOrderVersion;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_number", referencedColumnName = "asset_number", updatable = false, insertable = false)
    MemmsEquipment memmsEquipment;

    public void versionIncrement(){
        if (workOrderVersion == null){
            this.workOrderVersion = 1;
        } else {
            this.workOrderVersion++;
        }

    }

}