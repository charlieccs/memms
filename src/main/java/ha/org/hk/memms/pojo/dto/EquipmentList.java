package ha.org.hk.memms.pojo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class EquipmentList {
    private Integer assetNumber;
    @JsonProperty("equipment")
    private String assetDescription;
    private Integer itemCode;
    private String manufacturer;
    private String brand;
    private String model;
    private String serialNumber;
}
