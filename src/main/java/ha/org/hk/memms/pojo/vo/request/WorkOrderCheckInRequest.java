package ha.org.hk.memms.pojo.vo.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class WorkOrderCheckInRequest {
    private String workOrderNumber;
    private String assetNumber;
    private Integer fileId;
    private Integer seNum;
    private Integer seType;
    private Integer infoType;
    private String seRemark;
}