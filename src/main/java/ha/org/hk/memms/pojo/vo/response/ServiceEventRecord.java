package ha.org.hk.memms.pojo.vo.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import ha.org.hk.memms.pojo.entity.MemmsWorkOrderApprovalLog;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class ServiceEventRecord {
    private Integer seNum;
    private String seStatus;
    private String seType;
    private String maintenanceBody;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date scheduledCollectedDate;
    private String serviceStatus;
    private String maintStaffName;
    private String engineerName;
    private Integer engineerPhone;
    private String engineerEmail;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date seCheckInDateTime;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date seCheckOutDateTime;
    private String seRemark;
    private String seEquipmentStatus;
    private String followUpActions;
    private String nextFollowUpDetails;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date nextServiceDate;
    private boolean haveFile;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date lastSavedDtm;
    private String checkOutBy;
    private Boolean canUpdate;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date requestedTime;
    private String requestedBy;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date collectionTime;
    private String collectionConfirmed;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date attendanceTime;
    private String attendedBy;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date returnTime;
    private String returnConfirmed;
}
