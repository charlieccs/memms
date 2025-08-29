package ha.org.hk.memms.pojo.vo.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class EditWorkshopSeRequest {
    private Integer seNum;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date expectedCollectionDate;
}
