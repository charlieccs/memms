package ha.org.hk.memms.pojo.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.NaturalId;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "memms_equipment")
public class MemmsEquipment implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @NaturalId
    @Column(name = "asset_number", nullable = false)
    private Integer assetNumber;

    @Column(name = "asset_description")
    private String assetDescription;

    @Column(name = "asset_owner")
    private String assetOwner;

    @Column(name = "equipment_status")
    private String equipmentStatus;

    @Column(name = "serial_number", nullable = false)
    private String serialNumber;

    @Column(name = "asset_remark")
    private String assetRemark;

    @Column(name = "item_code")
    private Integer itemCode;

    @Column(name = "manufacturer")
    private String manufacturer;

    @Column(name = "brand")
    private String brand;

    @Column(name = "model")
    private String model;

    @Column(name = "MED_EQUIP_FLAG")
    private String medEquipFlag;

    @Column(name = "ASSET_INSTL_METHOD")
    private String assetInstlMethod;

    @Column(name = "ASSET_SPEC_RISK")
    private String assetSpecRisk;

    @Column(name = "risk_level")
    private String riskLevel;

    @Column(name= "location_code")
    private String locationCode;

    @Column(name= "hospital_code")
    private String hospitalCode;

    @Column(name= "memms_asset")
    private String memmsAsset;

    @Column(name= "cluster_code")
    private String clusterCode;

    @Column(name= "DOB")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date DOB;

    @Column(name= "maint_contract_number")
    private String maintContractNumber;

    @Column(name= "maint_body")
    private String maintBody;

    @Column(name= "maint_join_date")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date maintJointDate;

    @Column(name= "maint_expiry_date")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date maintExpiryDate;

    @Column(name= "response_time")
    private String responseTime;

    @Column(name= "max_repair_time")
    private String maxRepairTime;

    @Column(name= "last_pm_date")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date lastPmDate;

    @Column(name= "maint_contact_person")
    private String maintContractPerson;

    @Column(name= "maint_contact_email")
    private String maintContractEmail;

    @Column(name= "maint_contact_phone")
    private String maintContractPhone;

    @Column(name= "equipment_collected_by")
    private String equipmentCollectedBy;




}