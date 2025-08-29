package ha.org.hk.memms.pojo.vo.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

@Data
public class ViewWorkOrderFormRequest {
    @JsonAlias({"workOrderNumber"})
    private Integer workOrderNumber;
    @JsonAlias({"isMemms"})
    private boolean isMemms;
}
