package ha.org.hk.memms.pojo.vo.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class ServiceEventSubmitReq {
    private Integer seNum;
    private Integer  serviceStatus;
    private Integer  followUpActions;
    private Integer  quotationAcknowledgement;
    private Integer  condemnationAcknowledgement;
    private Integer  nextFollowUpDetails;
    private Integer infoType;
    private Date nextServiceDate;
    private String  seRemark;
    private String seEquipmentStatus;
    private Boolean canUpdate;
    private List<Integer> fileId;

}
