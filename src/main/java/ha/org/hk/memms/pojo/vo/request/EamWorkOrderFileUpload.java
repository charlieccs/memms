package ha.org.hk.memms.pojo.vo.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class EamWorkOrderFileUpload {
    @JsonProperty("P_WO_NUMBER")
    private String P_WO_NUMBER;
    @JsonProperty("P_FILE_NAME")
    private String P_FILE_NAME;
    @JsonProperty("P_FILE_TYPE")
    private String P_FILE_TYPE;
    @JsonProperty("P_FILE_CONTENT")
    private String P_FILE_CONTENT;
    @JsonProperty("P_FILE_TITLE")
    private String P_FILE_TITLE;
    @JsonProperty("P_FILE_DESC")
    private String P_FILE_DESC;

}
