package ha.org.hk.memms.pojo.vo.response;

import ha.org.hk.memms.pojo.entity.MemmsWorkOrderApprovalLog;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ServiceEventGetAllResponse {
    List<ServiceEventRecord> serviceEventRecords;
    List<MemmsWorkOrderApprovalLog> approvalLogs;
}