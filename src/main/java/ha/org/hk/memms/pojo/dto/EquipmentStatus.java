package ha.org.hk.memms.pojo.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;

@Data
public class EquipmentStatus {
    private Integer assetNumber;
    private String equipmentStatus;
    @JsonProperty("equipment")
    private String assetDescription;
    private String brand;
    private String model;
    private String manufacturer;
    private Integer itemCode;
    private String serialNumber;
    @JsonProperty("maintenanceContractor")
    private String maintenanceBody;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @JsonProperty("nextPMDate")
    private Date pmScheduledDateTime;
}
