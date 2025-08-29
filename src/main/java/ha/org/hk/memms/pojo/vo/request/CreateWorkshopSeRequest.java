package ha.org.hk.memms.pojo.vo.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class CreateWorkshopSeRequest {
    private Integer assetNumber;
    private Integer workOrderNumber;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date expectedCollectionDate;
    private Boolean isCollected;
}
