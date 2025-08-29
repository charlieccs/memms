package ha.org.hk.memms.pojo.vo.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GetAllVendorRequest {
    private Integer pageNumber;
    private Integer pageSize;
    private Integer orderBy;
    private Integer orderType;
}