package ha.org.hk.memms.pojo.vo.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ErpEamWorkOrderGet {
    @JsonProperty("P_IN_ORG_CODE")
    private String P_IN_ORG_CODE;
    @JsonProperty("P_IN_MAINT_BODY_CODE")
    private String P_IN_MAINT_BODY_CODE;
    @JsonProperty("P_IN_LAST_UPD_DATE_FROM")
    private String P_IN_LAST_UPD_DATE_FROM;

    public ErpEamWorkOrderGet(String ORG_CODE, String MAINT_BODY_CODE, String LAST_UPD_DATE_FROM) {
        this.P_IN_ORG_CODE = ORG_CODE;
        this.P_IN_MAINT_BODY_CODE = MAINT_BODY_CODE;
        this.P_IN_LAST_UPD_DATE_FROM = LAST_UPD_DATE_FROM;
    }
    public ErpEamWorkOrderGet() {

    }
}
