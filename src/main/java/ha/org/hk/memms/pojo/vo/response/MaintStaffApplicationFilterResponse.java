package ha.org.hk.memms.pojo.vo.response;

import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import ha.org.hk.memms.pojo.entity.MaintStaffApplication;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class MaintStaffApplicationFilterResponse {
    Integer totalRecords;
    Integer totalPages;
    List<MaintStaffApplication> applicationsList;

}
