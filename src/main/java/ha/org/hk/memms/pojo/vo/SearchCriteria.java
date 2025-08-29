package ha.org.hk.memms.pojo.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class SearchCriteria implements Serializable {
    private static final long serialVersionUID = 1L;
    private String description = "";
    private Boolean descriptionExact = false;
    private String manufacturer = "";
    private Boolean manufacturerExact = false;
    private List<String> riskLevel = new ArrayList<>();
    private String brand = "";
    private Boolean brandExact = false;
    private String model = "";
    private boolean activeEquipment = true;
    private boolean medicalEquipment = true;
    private Boolean modelExact = false;
    private String sortByField = "";
    // 0: asc, 1: desc
    private int sortByOrder = 1;
    private int pageSize = 200;
    private int pageNumber = 1;
}
