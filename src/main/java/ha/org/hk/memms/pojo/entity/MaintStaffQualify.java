package ha.org.hk.memms.pojo.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "maint_staff_qualify")
public class MaintStaffQualify {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "qualify_id", nullable = false)
    private Integer id;

    @Column(name = "staff_id", nullable = false, length = 50)
    private Integer staffId;

    @Column(name = "status", length = 50)
    private String status;

    @Column(name = "maint_contract_num", nullable = false, length = 50)
    private String maintContractNum;

    @Column(name = "item_code", nullable = false)
    private String itemCode;

    @Column(name = "manufacturer")
    private String manufacturer;

    @Column(name = "brand")
    private String brand;

    @Column(name = "model")
    private String model;

    @Column(name = "item_desc", length = 50)
    private String itemDesc;

    @Column(name = "remark")
    private String remark;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_dtm")
    private Date createdDtm;

    @Column(name = "modified_by")
    private String modifiedBy;

    @Column(name = "modified_dtm")
    private Date modifiedDtm;

}