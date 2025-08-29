package ha.org.hk.memms.pojo.vo.response;

import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class WardSummaryResponse {
    int pendingCount;
    int outOfServiceCount;
    List<Integer> pending = new ArrayList<>();
    List<Integer> outOfService = new ArrayList<>();

}
