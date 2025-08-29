package ha.org.hk.memms.pojo.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "service_event")
public class ServiceEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "work_order_number")
    private Integer workOrderNumber;

    @Column(name = "se_num")
    private Integer seNum;

    @Column(name = "se_status")
    private String seStatus;

    @Column(name = "se_service_result")
    private String seServiceResult;

    @Column(name = "se_equipment_status")
    private String seOldEquipmentStatus;

    @Column(name = "se_new_equipment_status")
    private String seCurrentEquipmentStatus;

    @Column(name = "wo_old_sub_status")
    private String woOldSubStatus;

    @Column(name = "wo_sub_status")
    private String woSubStatus;

    @Column(name = "wo_new_sub_status")
    private String woNewSubStatus;

    @Column(name = "service_status")
    private String serviceStatus;

    @Column(name = "follow_up_actions")
    private String followUpActions;

    @Column(name = "quotation_acknowledgement")
    private Integer quotation_acknowledgment;

    @Column(name = "condemnation_acknowledgement")
    private Integer condemnation_acknowledgment;

    @Column(name = "next_follow_up_details")
    private String nextFollowUpDetails;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @Column(name = "nextService_ExpectedComplete_dtm")
    private Date nextServiceExpectedCompleteDtm;

    @Column(name = "maint_staff_id")
    private Integer maintStaffId;

    @Column(name = "corp_id")
    private String corpId;

    @Column(name = "maint_staff_name")
    private String maintStaffName;

    @Column(name = "maint_staff_phone")
    private Integer maintStaffPhone;

    @Column(name = "maint_staff_email")
    private String maintStaffEmail;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @Column(name = "se_check_in_datetime")
    private Date seCheckInDatetime;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @Column(name = "se_check_out_datetime")
    private Date seCheckOutDatetime;

    @Column(name = "se_check_out_confirmed_by")
    private String seCheckOutConfirmedBy;

    @Column(name = "se_check_out_confirmed_by_email")
    private String seCheckOutConfirmedByEmail;

    @Column(name = "se_remark")
    private String seRemark;

    @Column(name = "created_by")
    private String createdBy;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @Column(name = "created_dtm")
    private Date createdDtm;

    @Column(name = "modified_by")
    private String modifiedBy;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @Column(name = "modified_dtm")
    private Date modifiedDtm;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @Column(name = "last_saved_dtm")
    private Date lastSavedDtm;

    @Column(name = "canUpdate")
    private Boolean canUpdate;

    @Column(name = "se_type")
    private String seType;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @Column(name = "scheduled_collected_date")
    private Date scheduledCollectedDate;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @Column(name = "requested_time")
    private Date requestedTime;

    @Column(name = "requested_by")
    private String requestedBy;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @Column(name = "collection_time")
    private Date collectionTime;

    @Column(name = "collection_confirmed")
    private String collectionConfirmed;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @Column(name = "attendance_time")
    private Date attendanceTime;

    @Column(name = "attended_by")
    private String attendedBy;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @Column(name = "return_time")
    private Date returnTime;

    @Column(name = "return_confirmed")
    private String returnConfirmed;

    @Column(name = "info_type")
    private String infoType;

}