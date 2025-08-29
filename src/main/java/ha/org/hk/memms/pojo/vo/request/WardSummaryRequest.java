package ha.org.hk.memms.pojo.vo.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class WardSummaryRequest {
    private String hospital;
    private String location;
}
