package ha.org.hk.memms.pojo.dto;

import ha.org.hk.memms.pojo.entity.MaintVendor;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.util.Date;

@Data
public class MainStaffInfo {
    private Integer staffId;
    private String firstName;
    private String lastName;
    private String maintenanceBody;
    private String status;
    private String jobTitle;
    private String staffNum;
    private String email;
    private Integer phoneNum;
    private Integer loginAttempt;
    private String createdBy;
    private Date createdDtm;
    private String modifiedBy;
    private Date modifiedDtm;
    // vendor info
    private String vendorCode;
    private String vendorName;
    private String vendorGln;
    private String haGln;
    private String vendorGs1;
    private String dataToEam;
    private String vendorStatus;
    private String staffRole;
    private String staffCardId;
}
