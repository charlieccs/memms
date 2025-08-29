package ha.org.hk.memms.pojo.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class DocumentDetails implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private Integer mbmId;
    private String status;
    private String description;
    private String riskLevel;
    private String manufacturer;
    private String brand;
    private String model;
    private String fileName;
    private String filePath;
    private String fileIdentifier;
    private String type;
    private String remark;
    private String version;
    private Date publishDate;
    private Date uploadDate;
    private String uploadBy;
    private String createdBy;
    private Date createdDTM;
    private String modifiedBy;
    private Date modifiedDTM;
}
