package ha.org.hk.memms.pojo.vo.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class ReturnWorkshopSeRequest {
    private List<Integer[]> woSePair; // Array of [Int, int] pairs
    private Integer seEquipmentStatus; // Integer to store SeEquipmentStatus
}