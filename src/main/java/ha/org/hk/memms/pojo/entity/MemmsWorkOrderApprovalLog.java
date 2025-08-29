package ha.org.hk.memms.pojo.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.Instant;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "memms_work_order_approval_log")
public class MemmsWorkOrderApprovalLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "qpproval_id", nullable = false)
    private Integer id;

    @Column(name = "work_order_number", nullable = false)
    private Integer workOrderNumber;

    @Column(name = "approval_action", nullable = false, length = 10)
    private String approvalAction;

    @Column(name = "approval_remarks", length = 200)
    private String approvalRemarks;

    @Column(name = "approval_by", nullable = false, length = 200)
    private String approvalBy;

    @Column(name = "approval_at", nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date approvalAt;

}