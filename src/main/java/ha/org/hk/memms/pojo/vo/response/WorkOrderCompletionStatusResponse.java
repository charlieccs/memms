package ha.org.hk.memms.pojo.vo.response;


import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class WorkOrderCompletionStatusResponse {
    private int work_order;
    private String work_order_status;

    public WorkOrderCompletionStatusResponse(int work_order, String work_order_status) {
        this.work_order = work_order;
        this.work_order_status = work_order_status;
    }
}
