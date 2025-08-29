package ha.org.hk.memms.pojo.vo.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class MaintenanceVisitCheckoutReq {
    private List<Integer> checkOutList = new ArrayList<>();
}
