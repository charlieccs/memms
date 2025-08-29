package ha.org.hk.memms.pojo.vo.request;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class MaintStaffApplicationFilter {

    private String maintenance_body;
    private String status;
    private String email;
    private Integer phone_num;
    private Integer pageNumber;
    private Integer pageSize;
    private Integer orderBy;
    private Integer orderType;
}
