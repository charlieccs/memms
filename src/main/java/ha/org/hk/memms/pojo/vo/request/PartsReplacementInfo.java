package ha.org.hk.memms.pojo.vo.request;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.IOException;
import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class PartsReplacementInfo {
    private String partsDescription;
    private long nextReplacementDate;
    private String partRefNo;
    private int qty;
    private String reason;


    public static List<PartsReplacementInfo> convertJsonStringToList(String jsonString) {
        ObjectMapper objectMapper = new ObjectMapper();
        List<PartsReplacementInfo> partsReplacementInfoList = null;
        try {
            partsReplacementInfoList = objectMapper.readValue(jsonString, new TypeReference<List<PartsReplacementInfo>>() {});
        } catch (IOException e) {
            e.printStackTrace();
        }
        return partsReplacementInfoList;
    }
}
