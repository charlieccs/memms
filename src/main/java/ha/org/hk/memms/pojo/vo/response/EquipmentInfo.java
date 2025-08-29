package ha.org.hk.memms.pojo.vo.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class EquipmentInfo {
    private int assetNumber;
    private String status;
    private int serialNumber;
    private String assetDescription;
    private String model;
    private String brand;
    private String maintenanceContractor;
    private String nextPmDate;
}
