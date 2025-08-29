package ha.org.hk.memms.pojo.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "equipment_status_log")
public class EquipmentStatusLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @NotNull
    @Column(name = "asset_number", nullable = false)
    private Integer assetNumber;

    @Size(max = 255)
    @Column(name = "equipment_status_old")
    private String equipmentStatusOld;

    @Size(max = 255)
    @Column(name = "equipment_status_new")
    private String equipmentStatusNew;

    @Column(name = "work_order_number")
    private Integer workOrderNumber;

    @Column(name = "se_num")
    private Integer seNum;

    @Size(max = 255)
    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_dtm")
    private Date createdDtm;

    @Column(name = "status_change_details")
    private String statusChangeDetails;

}