package ha.org.hk.memms.pojo.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.Size;

@Getter
@Setter
@Entity
@Table(name = "maint_serv_info")
public class MaintServInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "item_code")
    private Integer itemCode;

    @Size(max = 250)
    @Column(name = "asset_desc", length = 250)
    private String assetDesc;

    @Size(max = 200)
    @Column(name = "manufacturer", length = 200)
    private String manufacturer;

    @Size(max = 200)
    @Column(name = "brand", length = 200)
    private String brand;

    @Size(max = 200)
    @Column(name = "model", length = 200)
    private String model;

    @Size(max = 50)
    @Column(name = "mfg_pm_interval_months", length = 50)
    private String mfgPmIntervalMonths;

    @Column(name = "parts_replace_requirement")
    private String partsReplaceRequirement;

    @Column(name = "required_tools")
    private String requiredTools;

    @Column(name = "remarks")
    private String remarks;

}