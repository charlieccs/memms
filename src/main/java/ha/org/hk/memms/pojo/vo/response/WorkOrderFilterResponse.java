package ha.org.hk.memms.pojo.vo.response;

import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@ToString
public class WorkOrderFilterResponse {
    Integer totalRecords;
    Integer totalPages;
    List<WorkOrderInfo> workOrderInfoList;
}
