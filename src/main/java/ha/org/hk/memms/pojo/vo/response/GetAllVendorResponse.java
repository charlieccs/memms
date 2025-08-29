package ha.org.hk.memms.pojo.vo.response;

import ha.org.hk.memms.pojo.entity.MaintStaff;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GetAllVendorResponse {
    private Integer totalRecords;
    private Integer totalPages;
    private List<MaintStaff> maintStaffList;
}
