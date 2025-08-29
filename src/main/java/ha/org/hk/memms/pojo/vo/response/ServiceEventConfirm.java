package ha.org.hk.memms.pojo.vo.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class ServiceEventConfirm {
    private Long seNum;
    private String seStatus;
}
