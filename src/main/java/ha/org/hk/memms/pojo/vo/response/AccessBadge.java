package ha.org.hk.memms.pojo.vo.response;


import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class AccessBadge {
    private String vendorName;
    private String technician_name;
    private int work_order_no;
    private String location;
    private String asset_description;
    private String model;
    private String brand;

    public AccessBadge(String vendorName, String technician_name, int work_order_no, String location, String asset_description, String model, String brand) {
        this.vendorName = vendorName;
        this.technician_name = technician_name;
        this.work_order_no = work_order_no;
        this.location = location;
        this.asset_description = asset_description;
        this.model = model;
        this.brand = brand;
    }
}
