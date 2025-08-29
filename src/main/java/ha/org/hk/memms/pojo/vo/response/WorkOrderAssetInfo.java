package ha.org.hk.memms.pojo.vo.response;

import ha.org.hk.memms.pojo.dto.AssetDetails;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class WorkOrderAssetInfo {
    private int workOrderNumber;
    private String workOrderType;
    private String workOrderStatus;
    private int assetNo;
    private AssetDetails assetDetails = new AssetDetails();
}
