package ha.org.hk.memms.pojo.vo;

import lombok.Data;

import java.util.Date;

@Data
public class ServiceEventStat {
    private Integer workOrderNumber;
    private Integer serviceEventCount;
    private Integer infoSeCount;

    public ServiceEventStat() {}
    public ServiceEventStat(Integer workOrderNumber, Long serviceEventCount, Long infoSeCount) {
        this.workOrderNumber = workOrderNumber;
        this.serviceEventCount = Math.toIntExact(serviceEventCount);
        this.infoSeCount = Math.toIntExact(infoSeCount);;
    }
}
