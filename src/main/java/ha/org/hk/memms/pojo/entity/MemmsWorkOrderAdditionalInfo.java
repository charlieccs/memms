package ha.org.hk.memms.pojo.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "memms_work_order_additional_info")
public class MemmsWorkOrderAdditionalInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "work_order_number", nullable = false, length = 50)
    private int workOrderNumber;

    @Column(name = "replacement_requirement", length = 50)
    private String replacementRequirement;

    @Column(name = "acknowledgement", nullable = false)
    private Integer acknowledgement;

    @Column(name = "vendor_confirm_checked", nullable = false)
    private Integer vendorConfirmChecked;

    @Column(name = "parts_replacement_info", length = 2000)
    private String partsReplacementInfo;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_dtm")
    private Date createdDtm;

    @Column(name = "modified_by")
    private String modifiedBy;

    @Column(name = "modified_dtm")
    private Date modifiedDtm;

    @Column(name = "work_order_file_remark")
    private String workOrderFileRemark;

}