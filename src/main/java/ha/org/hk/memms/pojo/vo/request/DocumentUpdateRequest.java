package ha.org.hk.memms.pojo.vo.request;
import lombok.Data;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

@Data
public class DocumentUpdateRequest {

    private Integer id;
    private Integer mbmId;
    private String type;
    private String status;
    private String fileName;
    private String filePath;
    private String fileIdentifier;
    private String remark;
    private String version;
    private Date publishDate;
    private Date uploadDate;
    private String uploadBy;
    private String createdBy;
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdDTM;
    private String modifiedBy;
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDTM;
}
