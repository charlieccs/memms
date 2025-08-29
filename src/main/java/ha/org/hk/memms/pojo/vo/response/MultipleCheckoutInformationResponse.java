package ha.org.hk.memms.pojo.vo.response;

import ha.org.hk.memms.pojo.entity.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class MultipleCheckoutInformationResponse {
    MemmsWorkOrder memmsWorkOrder;
    ServiceEvent serviceEvent;
    MemmsEquipment memmsEquipment;
    List<ServiceEventFile> serviceEventFiles;
    private Boolean haveFile;

    public MultipleCheckoutInformationResponse(MemmsWorkOrder memmsWorkOrder, ServiceEvent serviceEvent, MemmsEquipment memmsEquipment, List<ServiceEventFile> serviceEventFiles, Boolean haveFile) {
        this.memmsWorkOrder = memmsWorkOrder;
        this.serviceEvent = serviceEvent;
        this.memmsEquipment = memmsEquipment;
        this.serviceEventFiles = serviceEventFiles;
        this.haveFile = haveFile;
    }
}