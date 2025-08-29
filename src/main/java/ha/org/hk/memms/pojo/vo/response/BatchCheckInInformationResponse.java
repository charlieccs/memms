package ha.org.hk.memms.pojo.vo.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class BatchCheckInInformationResponse {
    private String workOrderNumber;
    private String assetNumber;
    private String WOType;
    private String serialNumber;
    private String workOrderStatus;
}
