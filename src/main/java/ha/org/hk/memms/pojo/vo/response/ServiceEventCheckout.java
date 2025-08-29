package ha.org.hk.memms.pojo.vo.response;


import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class ServiceEventCheckout {

    private List<ServiceEventConfirm> serviceEventConfirmList = new ArrayList<>();
}
