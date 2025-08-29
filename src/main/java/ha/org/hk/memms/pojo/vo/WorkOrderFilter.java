package ha.org.hk.memms.pojo.vo;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class WorkOrderFilter {
    private String workOrderNo;
    private String workOrderType;
    private String workOrderStatus;
    private String eamWOStatus;
    // Asset Contractor means maintenance body
    private String maintenanceBody;
    private String hospitalCode;
    private String scheduledDateTimeStart;
    private String scheduledDateTimeEnd;
    private Integer pageNumber;
    private Integer pageSize;
    private Integer orderBy;
    private Integer orderType;
    private String assetNumber;
    private String equipmentStatus;
    private String locationCode;
    private String maintenanceContractor;
    private String mBM;
    private Integer activeSE;
    private String nextFollowUpTimeStart;
    private String nextFollowUpTimeEnd;
    private String serialNo;
    private String woInMemms;
    private String cluster;
    // Asset Departments means asset Owner
    private String assetOwner;
    private String assetDescription;
    private String maintenanceContractNumber;
    private String lastAttendedBy;
}
