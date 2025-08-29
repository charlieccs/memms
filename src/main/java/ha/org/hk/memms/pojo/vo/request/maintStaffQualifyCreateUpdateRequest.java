package ha.org.hk.memms.pojo.vo.request;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class maintStaffQualifyCreateUpdateRequest {

    private Integer staffId;
    private String maintContractNum;
    private String itemCode;
    private String manufacturer;
    private String brand;
    private String model;
    private String itemDesc;
    private String remark;

}
