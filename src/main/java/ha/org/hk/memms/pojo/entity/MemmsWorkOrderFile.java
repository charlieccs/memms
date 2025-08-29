package ha.org.hk.memms.pojo.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "memms_work_order_file")
public class MemmsWorkOrderFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "work_order_number")
    private Integer workOrderNumber;

    @Column(name = "file_name", length = 50)
    private String fileName;

    @Column(name = "file_path", nullable = false, length = 50)
    private String filePath;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_dtm")
    private Date createdDtm;

    @Column(name = "modified_by")
    private String modifiedBy;

    @Column(name = "modified_dtm")
    private Date modifiedDtm;

}