package ha.org.hk.memms.pojo.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "item")
@Data
public class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
//    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "item_code", nullable = false)
    private Integer itemCode;

    @Basic
    @Column(name = "description")
    private String description;

    @Basic
    @Column(name = "risk_level")
    private String riskLevel;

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
