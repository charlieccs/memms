package ha.org.hk.memms.pojo.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "mbm")
@Data
public class MBM implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Integer id;

    @Basic
    @Column(name = "item_code", nullable = false)
    private Integer itemCode;

    @Basic
    @Column(name = "manufacturer")
    private String manufacturer;

    @Basic
    @Column(name = "brand")
    private String brand;

    @Basic
    @Column(name = "model")
    private String model;

    @Basic
    @Column(name = "medical_equipment")
    private String medicalEquipment;

    @Basic
    @Column(name = "active_equipment")
    private Integer activeEquipment;

    @Basic
    @Column(name = "created_by")
    private String createdBy;

    @Basic
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_dtm")
    private Date createdDTM;

    @Basic
    @Column(name = "modified_by")
    private String modifiedBy;

    @Basic
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "modified_dtm")
    private Date modifiedDTM;
}
