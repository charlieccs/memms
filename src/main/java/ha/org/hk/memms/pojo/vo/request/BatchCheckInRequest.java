package ha.org.hk.memms.pojo.vo.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class BatchCheckInRequest {
    private Integer workOrderNumber;
    private Integer serviceEventNumber;
}
