package ha.org.hk.memms.pojo.vo.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class WorkshopConfirmCheckoutRequest {
    private List<Integer[]> woSePair; // Array of [Int, int] pairs
    private Integer assetNumber;
    private String inputStatusRemark;
}
