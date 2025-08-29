package ha.org.hk.memms.pojo.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "maint_staff")
public class MaintStaff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "staff_id", nullable = false)
    private Integer staffId;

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

    @Column(name = "login_attempt")
    private Integer loginAttempt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_dtm")
    private Date createdDtm;

    @Column(name = "modified_by")
    private String modifiedBy;

    @Column(name = "modified_dtm")
    private Date modifiedDtm;

    @Column(name = "password_modified_dtm")
    private Date passwordModifiedDtm;

    @Column(name = "last_login_datetime")
    private Date lastLoginDatetime;

    @Column(name = "staff_role")
    private String staffRole;

    @Column(name = "staff_card_id")
    private String staffCardId;
}