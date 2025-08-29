package ha.org.hk.memms.pojo.vo.request;

import ha.org.hk.memms.pojo.entity.MaintServInfo;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class WorkOrderForm {
    private int isSubmit;
    private MaintServInfo maintServInfo;
    private CompletionDetails completionDetails;
    private AdditionalInformation additionalInformation;
}
