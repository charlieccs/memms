package ha.org.hk.memms.pojo.vo.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@NoArgsConstructor
@ToString
public class CompletionDetails {
    private Integer workOrderNum;
    private String workOrderType;
    private String vendorReferenceNo;
    private String serviceReportRef;
    private String failureSymptomCode;
    private String failureCauseCode;
    private String repairResolutionCode;

    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date pmScheduleDate;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date attendanceDtm;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date equipmentReceiveDtm;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date pmCompletionDtm;
    private Double sparePartCost;
    private Double laborCost;
    private String technicianName;
    private String completedBy;
    private String resultActionTaken;
    private String disinfectionStatus;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date callReceivedDateTime;
    private String pmNonComplianceReason;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date cmReinstatementDateTime;
    private String equipmentCondition;
    private String sparePartDescription;
    private Double additionalMaterialCost;
    private Double additionalLaborCost;
    private String additionalMaterialDescription;
    private Date cmBreakdownDateTime;


}
