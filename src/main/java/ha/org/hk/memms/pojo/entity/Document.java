package ha.org.hk.memms.pojo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "document")
@Data
public class Document implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_id")
    private Integer id;

    @Column(name = "mbm_id")
    private Integer mbmId;

    @Basic
    @Column(name = "document_type")
    private String type;

    @Basic
    @Column(name = "status")
    private String status;

    @Basic
    @Column(name = "file_name")
    private String fileName;

    @Basic
    @JsonIgnore
    @Column(name = "file_path")
    private String filePath;

    @Basic
    @JsonIgnore
    @Column(name = "file_identifier")
    private String fileIdentifier;

    @Basic
    @Column(name = "remark")
    private String remark;

    @Basic
    @Column(name = "version")
    private String version;

    @Basic
    @Column(name = "publish_date")
    private Date publishDate;

    @Basic
    @Column(name = "upload_date")
    private Date uploadDate;

    @Basic
    @Column(name = "upload_by")
    private String uploadBy;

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
