package ha.org.hk.memms.pojo.vo.response;

import ha.org.hk.memms.pojo.dto.EquipmentList;
import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import lombok.Data;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;

import java.util.List;

@Data
public class EquipmentListResponse {
    Integer totalRecords;
    Integer totalPages;
    List<EquipmentList> equipmentList;

    public EquipmentListResponse(){}

    public EquipmentListResponse(Integer totalPages, Long totalRecords, List<EquipmentList> equipmentList){
        this.equipmentList = equipmentList;
        this.totalPages = totalPages;
        this.totalRecords = Math.toIntExact(totalRecords);
    }
}
