package ha.org.hk.memms.pojo.vo.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class ServiceEventView {
    private String serviceStatus;
    private String remarks;
    private String followUpActions;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date seCheckInDatetime;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date seCheckOutDatetime;
    private String seCheckOutConfirmedBy;
    private String engineerName;
    private String seStatus;
    private String seCurrentEquipmentStatus;
    private String seOldEquipmentStatus;
    private String woOldSubStatus;
    private String woSubStatus;
    private String woNewSubStatus;
    private Integer  quotationAcknowledgement;
    private Integer  condemnationAcknowledgement;
    private String  nextFollowUpDetails;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date nextServiceDate;
    private List<FileData> attachments = new ArrayList<>();
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date lastSavedDtm;
    private String engineerEmail;
    private Integer engineerPhone;
    // Additional fields for service event tracking (Workshop)
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date requestedTime;
    private String requestedBy;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date collectionTime;
    private String collectionConfirmed;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date attendanceTime;
    private String attendedBy;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date returnTime;
    private String returnConfirmed;
}
