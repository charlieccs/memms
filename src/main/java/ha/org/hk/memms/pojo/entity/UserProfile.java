package ha.org.hk.memms.pojo.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "user_profile")
@Data
public class UserProfile implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Basic
    @Column(name = "user_id")
    private String userId;

    @Basic
    @Column(name = "user_role")
    private String role;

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
