package ha.org.hk.memms.pojo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class AssetDetails {
    private String equipmentStatus;
    private String serialNo;
    private String hospital;
    private String location;
    private String manufacturer;
    private String assetDescription;
    private String assetOwner;
    private String assetDepartment;
    private String assetContractor;
    private String model;
    private String brand;
    private String clusterCode;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date DOB;
    private String maintContractNumber;
    private String maintBody;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date maintJointDate;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date maintExpiryDate;
    private String responseTime;
    private String maxRepairTime;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date lastPmDate;
    private String maintContractPerson;
    private String maintContractEmail;
    private String maintContractPhone;
}
