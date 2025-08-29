package ha.org.hk.memms.pojo.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "maint_staff_application")
public class MaintStaffApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "ref_id")
    private Integer applicationRefId;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "maintenance_body")
    private String maintenanceBody;

    @Column(name = "status", length = 25)
    private String status;

    @Column(name = "job_title")
    private String jobTitle;

    @Column(name = "staff_num", length = 25)
    private String staffNum;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "phone_num")
    private Integer phoneNum;

    @Column(name = "applicant_remarks")
    private String applicantRemarks;

    @Column(name = "approver_remarks")
    private String approverRemarks;

    @Column(name = "approve_by")
    private String approverName;

    @Column(name = "approved_dtm")
    private Date approvedDtm;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_dtm")
    private Date createdDtm;

    @Column(name = "modified_by")
    private String modifiedBy;

    @Column(name = "modified_dtm")
    private Date modifiedDtm;

}